const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

console.log('========== 讯飞鉴权详细调试 ==========\n')
console.log('【输入参数】')
console.log('  apiKey 长度:', apiKey.length, '值:', apiKey)
console.log('  apiSecret 长度:', apiSecret.length, '值:', apiSecret)
console.log('  apiKey hex:', Buffer.from(apiKey).toString('hex'))
console.log('  apiSecret hex:', Buffer.from(apiSecret).toString('hex'))
console.log('  date:', date)
console.log()

const signatureOrigin = `host: ${host}\ndate: ${date}\nGET ${path} HTTP/1.1`
console.log('【signature_origin】')
console.log('  字符串:', JSON.stringify(signatureOrigin))
console.log('  字节:', Buffer.from(signatureOrigin).toString('hex'))
console.log()

const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')
console.log('【signature】:', signature)
console.log()

const authOrigin = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${signature}"`
console.log('【authorization_origin】')
console.log('  字符串:', authOrigin)
console.log()

const authorization = Buffer.from(authOrigin, 'utf-8').toString('base64')
console.log('【authorization】:', authorization)
console.log()

const url = `wss://${host}${path}?authorization=${encodeURIComponent(authorization)}&date=${encodeURIComponent(date)}&host=${host}`
console.log('【完整 WebSocket URL】:')
console.log(url)
console.log()

// 现在尝试连接
console.log('========== 发起连接测试 ==========\n')

const req = https.request({
  hostname: host,
  port: 443,
  path: `${path}?authorization=${encodeURIComponent(authorization)}&date=${encodeURIComponent(date)}&host=${host}`,
  method: 'GET',
  headers: {
    'Upgrade': 'websocket',
    'Connection': 'Upgrade',
    'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
    'Sec-WebSocket-Version': '13'
  }
}, (res) => {
  console.log('【服务器响应】')
  console.log('  HTTP 状态码:', res.statusCode)
  console.log('  响应头:')
  for (const [key, value] of Object.entries(res.headers)) {
    console.log(`    ${key}: ${value}`)
  }

  let body = ''
  res.on('data', chunk => body += chunk)
  res.on('end', () => {
    console.log('  响应体:', body)
    console.log()

    if (res.statusCode === 101) {
      console.log('✅ 连接成功！（HTTP 101 Switching Protocols）')
    } else if (res.statusCode === 401) {
      console.log('❌ 401 未授权 - 鉴权失败')
      console.log('\n【可能原因】:')
      console.log('  1. APIKey/APISecret 不匹配（请重新复制）')
      console.log('  2. 服务未开通（需在讯飞控制台开通"语音听写（流式版）"）')
      console.log('  3. 服务已过期或欠费')
      console.log('  4. APPID 与凭证不对应（不同应用的密钥不同）')
    } else {
      console.log('❌ 意外状态码:', res.statusCode)
    }
  })
})

req.on('error', (e) => {
  console.log('❌ 请求错误:', e.message)
})

req.end()
