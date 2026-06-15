const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

// 尝试不同的变体
const tests = [
  // 1) 标准版：LF换行，apiSecret字符串直接作密钥，带引号
  {
    name: '标准: LF + apiSecret字符串 + 引号格式',
    newline: '\n',
    hmacKey: apiSecret,
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: true
  },
  // 2) CRLF换行
  {
    name: 'CRLF + apiSecret字符串 + 引号格式',
    newline: '\r\n',
    hmacKey: apiSecret,
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: true
  },
  // 3) apiSecret作base64解码后作密钥
  {
    name: 'LF + apiSecret(base64解码) + 引号格式',
    newline: '\n',
    hmacKey: Buffer.from(apiSecret, 'base64'),
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: true
  },
  // 4) apiKey作HMAC密钥（试错）
  {
    name: 'LF + apiKey作密钥 + 引号格式',
    newline: '\n',
    hmacKey: apiKey,
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: true
  },
  // 5) 无引号格式
  {
    name: 'LF + apiSecret字符串 + 无引号格式',
    newline: '\n',
    hmacKey: apiSecret,
    authFormat: (k, s) => `api_key=${k}, algorithm=hmac-sha256, headers=host date request-line, signature=${s}`,
    urlencodeAuth: true
  },
  // 6) authorization不进行urlencode
  {
    name: 'LF + apiSecret字符串 + 引号格式 + auth不urlencode',
    newline: '\n',
    hmacKey: apiSecret,
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: false
  },
  // 7) signatureOrigin最后带一个换行
  {
    name: 'LF + apiSecret字符串 + signatureOrigin末尾带换行',
    newline: '\n',
    hmacKey: apiSecret,
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: true,
    trailingNewline: true
  },
  // 8) 不同的host:值后面的空格
  {
    name: 'LF + apiSecret字符串 + host后面双空格',
    newline: '\n',
    hmacKey: apiSecret,
    authFormat: (k, s) => `api_key="${k}", algorithm="hmac-sha256", headers="host date request-line", signature="${s}"`,
    urlencodeAuth: true,
    hostSpace: '  '
  }
]

function runTest(t) {
  return new Promise((resolve) => {
    const hSpace = t.hostSpace || ' '
    const sigOrig = 'host:' + hSpace + host + t.newline + 'date:' + hSpace + date + t.newline + 'GET' + hSpace + path + hSpace + 'HTTP/1.1' + (t.trailingNewline ? t.newline : '')
    const signature = crypto.createHmac('sha256', t.hmacKey).update(sigOrig).digest('base64')
    const authOrig = t.authFormat(apiKey, signature)
    const authorization = Buffer.from(authOrig, 'utf-8').toString('base64')
    const authEnc = t.urlencodeAuth ? encodeURIComponent(authorization) : authorization
    const qs = '?authorization=' + authEnc + '&date=' + encodeURIComponent(date) + '&host=' + host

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
        resolve({ name: t.name, status: res.statusCode, body })
      })
    })

    req.on('error', (e) => {
      resolve({ name: t.name, status: 'ERROR', body: e.message })
    })
    req.on('timeout', () => { req.destroy(); resolve({ name: t.name, status: 'TIMEOUT', body: '' }) })
    req.end()
  })
}

async function main() {
  console.log('date =', date)
  console.log('apiKey =', apiKey)
  console.log('apiSecret =', apiSecret)
  console.log('host =', host)
  console.log('path =', path)
  console.log()

  for (const t of tests) {
    const result = await runTest(t)
    const icon = result.status === 101 ? '✅' : result.status === 200 ? '✅' : '❌'
    console.log(`${icon} [${result.status}] ${result.name}`)
    console.log(`   响应: ${result.body}`)
    console.log()
  }
}

main()
