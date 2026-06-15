const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'
const date = new Date().toUTCString()

// 不同的端点组合
const endpoints = [
  // 语音听写（流式版）
  { host: 'iat-api.xfyun.cn', path: '/v2/iat' },
  // 语音识别大模型
  { host: 'iat-api.xfyun.cn', path: '/v1/iat' },
  { host: 'iat-api.xfyun.cn', path: '/v2/iat/model' },
  { host: 'iat-api.xfyun.cn', path: '/v1/iat/model' },
  // 带端口号
  { host: 'iat-api.xfyun.cn:443', path: '/v2/iat' },
  { host: 'iat-api.xfyun.cn:443', path: '/v1/iat' },
  // 旧版
  { host: 'ws-api.xfyun.cn', path: '/v2/iat' },
]

function runTest(testName, endpoint, sigOrigBuilder, authFormat) {
  return new Promise((resolve) => {
    const sigOrig = sigOrigBuilder(endpoint.host, endpoint.path, date)
    const signature = crypto.createHmac('sha256', apiSecret).update(sigOrig).digest('base64')
    const authOrig = authFormat(apiKey, signature)
    const authorization = Buffer.from(authOrig, 'utf-8').toString('base64')
    const hostForUrl = endpoint.host.split(':')[0] // URL中的host不带端口
    const qs = '?authorization=' + encodeURIComponent(authorization) + '&date=' + encodeURIComponent(date) + '&host=' + hostForUrl

    const req = https.request({
      hostname: hostForUrl,
      port: 443,
      path: endpoint.path + qs,
      method: 'GET',
      headers: {
        'Upgrade': 'websocket',
        'Connection': 'Upgrade',
        'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
        'Sec-WebSocket-Version': '13',
        'Host': endpoint.host
      },
      timeout: 10000
    }, (res) => {
      let body = ''
      res.on('data', chunk => body += chunk)
      res.on('end', () => {
        resolve({ name: testName, status: res.statusCode, body: body.substring(0, 200) })
      })
    })

    req.on('error', (e) => { resolve({ name: testName, status: 'ERR', body: e.message }) })
    req.on('timeout', () => { req.destroy(); resolve({ name: testName, status: 'TO', body: '' }) })
    req.end()
  })
}

async function main() {
  console.log('date =', date)
  console.log('apiKey =', apiKey)
  console.log('apiSecret =', apiSecret)
  console.log()

  // 标准格式构建器
  const stdSigBuilder = (h, p, d) => `host: ${h}\ndate: ${d}\nGET ${p} HTTP/1.1`
  const stdAuthFormat = (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`

  for (const ep of endpoints) {
    const result = await runTest(`${ep.host}${ep.path}`, ep, stdSigBuilder, stdAuthFormat)
    const icon = result.status === 101 ? '✅' : result.status === 200 ? '✅' : '❌'
    console.log(`${icon} [${result.status}] ${result.name} => ${result.body}`)
  }

  // 额外测试：path中包含host参数
  console.log('\n--- 额外测试 ---')
  
  // 测试: host参数也带端口
  const ep1 = { host: 'iat-api.xfyun.cn', path: '/v2/iat' }
  const sig1 = `host: iat-api.xfyun.cn\ndate: ${date}\nGET /v2/iat HTTP/1.1`
  const hmac1 = crypto.createHmac('sha256', apiSecret).update(sig1).digest('base64')
  const auth1 = Buffer.from(`api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${hmac1}"`, 'utf-8').toString('base64')
  
  const extraTests = [
    { name: 'URL中host参数带端口', url: `wss://iat-api.xfyun.cn/v2/iat?authorization=${encodeURIComponent(auth1)}&date=${encodeURIComponent(date)}&host=iat-api.xfyun.cn:443` },
    { name: 'URL参数中authorization不编码', url: `wss://iat-api.xfyun.cn/v2/iat?authorization=${auth1}&date=${encodeURIComponent(date)}&host=iat-api.xfyun.cn` },
    { name: 'date不编码', url: `wss://iat-api.xfyun.cn/v2/iat?authorization=${encodeURIComponent(auth1)}&date=${date}&host=iat-api.xfyun.cn` },
  ]

  for (const t of extraTests) {
    await new Promise((resolve) => {
      const u = new URL(t.url)
      const req = https.request({
        hostname: u.hostname,
        port: 443,
        path: u.pathname + u.search,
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
          const icon = res.statusCode === 101 ? '✅' : '❌'
          console.log(`${icon} [${res.statusCode}] ${t.name} => ${body.substring(0, 200)}`)
          resolve()
        })
      })
      req.on('error', (e) => { console.log(`❌ [ERR] ${t.name} => ${e.message}`); resolve() })
      req.on('timeout', () => { req.destroy(); console.log(`❌ [TO] ${t.name}`); resolve() })
      req.end()
    })
  }
}

main()
