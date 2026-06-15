const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

const signatureOrigin = `host: ${host}\ndate: ${date}\nGET ${path} HTTP/1.1`
const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')
const authOrigin = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${signature}"`
const authorization = Buffer.from(authOrigin, 'utf-8').toString('base64')
const fullPath = `${path}?authorization=${encodeURIComponent(authorization)}&date=${encodeURIComponent(date)}&host=${host}`

console.log(`GET ${fullPath}`)
console.log()

const req = https.request({
  hostname: host,
  port: 443,
  path: fullPath,
  method: 'GET',
  headers: {
    'Upgrade': 'websocket',
    'Connection': 'Upgrade',
    'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
    'Sec-WebSocket-Version': '13',
    'Host': host
  }
}, (res) => {
  let body = ''
  res.on('data', chunk => body += chunk)
  res.on('end', () => {
    console.log(`HTTP ${res.statusCode}`)
    console.log(`响应: ${body}`)
    if (res.statusCode === 101) console.log('\n✅ 成功！WebSocket 连接可以建立')
    else console.log(`\n❌ 失败，状态码: ${res.statusCode}`)
  })
})

req.on('error', (e) => { console.log(`❌ 请求错误: ${e.message}`) })
req.setTimeout(15000, () => { console.log('❌ 超时'); req.destroy() })
req.end()
