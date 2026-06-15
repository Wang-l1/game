const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

function runTest(testName, signatureOrigin) {
  return new Promise((resolve) => {
    const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')
    const authOrig = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${signature}"`
    const authorization = Buffer.from(authOrig, 'utf-8').toString('base64')
    const qs = '?authorization=' + encodeURIComponent(authorization) + '&date=' + encodeURIComponent(date) + '&host=' + host

    const req = https.request({
      hostname: host,
      port: 443,
      path: path + qs,
      method: 'GET',
      headers: {
        'Upgrade': 'websocket',
        'Connection': 'Upgrade',
        'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
        'Sec-WebSocket-Version': '13'
      },
      timeout: 10000
    }, (res) => {
      let body = ''
      res.on('data', chunk => body += chunk)
      res.on('end', () => {
        resolve({ name: testName, status: res.statusCode, body: body.substring(0, 200), sig: signatureOrigin.substring(0, 120) })
      })
    })

    req.on('error', (e) => { resolve({ name: testName, status: 'ERR', body: e.message, sig: '' }) })
    req.on('timeout', () => { req.destroy(); resolve({ name: testName, status: 'TO', body: '', sig: '' }) })
    req.end()
  })
}

async function main() {
  console.log('date =', date)
  console.log()

  // 测试多种 signature_origin 格式
  const tests = [
    {
      name: '1. 标准（无查询参数）',
      orig: `host: ${host}\ndate: ${date}\nGET ${path} HTTP/1.1`
    },
    {
      name: '2. request-line 包含 date+host 查询参数',
      orig: `host: ${host}\ndate: ${date}\nGET ${path}?date=${encodeURIComponent(date)}&host=${host} HTTP/1.1`
    },
    {
      name: '3. request-line 包含完整查询参数（含 authorization 占位）',
      orig: `host: ${host}\ndate: ${date}\nGET ${path}?authorization=&date=${encodeURIComponent(date)}&host=${host} HTTP/1.1`
    },
    {
      name: '4. request-line 包含完整查询参数（带实际 authorization）',
      // 先计算一轮签名，再用它构建新路径，再签名
      getOrig: () => {
        const sig1 = crypto.createHmac('sha256', apiSecret).update(`host: ${host}\ndate: ${date}\nGET ${path} HTTP/1.1`).digest('base64')
        const authOrig = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${sig1}"`
        const auth1 = Buffer.from(authOrig, 'utf-8').toString('base64')
        return `host: ${host}\ndate: ${date}\nGET ${path}?authorization=${auth1}&date=${encodeURIComponent(date)}&host=${host} HTTP/1.1`
      }
    },
    {
      name: '5. 首字母大写 Host/Date',
      orig: `Host: ${host}\nDate: ${date}\nGET ${path} HTTP/1.1`
    },
    {
      name: '6. 全大写 HOST: + DATE:',
      orig: `HOST: ${host}\nDATE: ${date}\nGET ${path} HTTP/1.1`
    },
    {
      name: '7. 值前面有额外空格',
      orig: `host:  ${host}\ndate:  ${date}\nGET  ${path}  HTTP/1.1`
    },
    {
      name: '8. 冒号后无空格',
      orig: `host:${host}\ndate:${date}\nGET ${path} HTTP/1.1`
    },
    {
      name: '9. HTTP 请求行前面有空格',
      orig: `host: ${host}\ndate: ${date}\n GET ${path} HTTP/1.1`
    },
  ]

  for (const t of tests) {
    const orig = typeof t.orig === 'function' ? t.orig() : (t.getOrig ? t.getOrig() : t.orig)
    const result = await runTest(t.name, orig)
    const icon = result.status === 101 ? '✅' : result.status === 200 ? '✅' : '❌'
    console.log(`${icon} [${result.status}] ${t.name}`)
    console.log(`   sig_orig: ${JSON.stringify(orig)}`)
    console.log(`   响应: ${result.body}`)
    console.log()
  }
}

main()
