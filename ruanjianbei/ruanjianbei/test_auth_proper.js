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

const fullUrl = `${path}?authorization=${encodeURIComponent(authorization)}&date=${encodeURIComponent(date)}&host=${host}`

console.log('【测试讯飞语音识别鉴权】')
console.log(`APIKey: ${apiKey}`)
console.log(`APISecret: ${apiSecret}`)
console.log(`签名原文: ${JSON.stringify(signatureOrigin)}`)
console.log(`签名: ${signature}`)
console.log(`请求路径: ${fullUrl}`)
console.log('')
console.log('正在发送请求...')
console.log('')

const req = https.get({
  hostname: host,
  path: fullUrl,
  headers: {
    'Upgrade': 'websocket',
    'Connection': 'Upgrade',
    'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
    'Sec-WebSocket-Version': '13'
  }
}, (res) => {
  console.log(`服务器响应: HTTP ${res.statusCode}`)
  console.log('响应头:')
  Object.entries(res.headers).forEach(([k, v]) => {
    console.log(`  ${k}: ${v}`)
  })
  
  let body = ''
  res.on('data', chunk => body += chunk)
  res.on('end', () => {
    console.log(`\n响应体: ${body}`)
    console.log('')
    if (res.statusCode === 101) {
      console.log('✅ WebSocket 握手成功！鉴权通过')
    } else if (res.statusCode === 401) {
      console.log('❌ 401 未授权 - 鉴权失败')
      if (body.includes('HMAC signature does not match')) {
        console.log('   → HMAC 签名不匹配，请检查 APIKey/APISecret 是否正确')
      }
    } else {
      console.log(`❌ 意外的响应码: ${res.statusCode}`)
    }
  })
})

req.on('error', (e) => {
  console.log(`❌ 请求错误: ${e.message}`)
})

req.setTimeout(30000, () => {
  console.log('❌ 超时')
  req.destroy()
})
