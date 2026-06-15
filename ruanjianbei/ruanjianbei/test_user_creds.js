const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

console.log('用用户提供的凭证测试:\n')
console.log('apiSecret:', apiSecret)
console.log('  字节:', Buffer.from(apiSecret).toString('hex'))
console.log()

const signatureOrigin = `host: ${host}\ndate: ${date}\nGET ${path} HTTP/1.1`
console.log('signature_origin:', JSON.stringify(signatureOrigin))

const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')
console.log('signature:', signature)

const authOrigin = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${signature}"`
const authorization = Buffer.from(authOrigin, 'utf-8').toString('base64')
console.log('authorization:', authorization)
console.log()

const url = `wss://${host}${path}?authorization=${encodeURIComponent(authorization)}&date=${encodeURIComponent(date)}&host=${host}`
console.log('WebSocket URL:')
console.log(url)
console.log()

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
  let body = ''
  res.on('data', chunk => body += chunk)
  res.on('end', () => {
    console.log('========== 服务器响应 ==========')
    console.log('HTTP 状态码:', res.statusCode)
    console.log('响应体:', body)
    if (res.statusCode === 101) {
      console.log('\n✅ 成功！WebSocket 握手通过！')
    } else if (res.statusCode === 401) {
      console.log('\n❌ 401 仍然失败。让我尝试更多变体...')
      tryAlternativeSignatures()
    }
  })
})

req.on('error', (e) => { console.log('请求错误:', e.message) })
req.end()

function tryAlternativeSignatures() {
  // 尝试更多可能的 apiSecret 变体（OCR 易混淆字符）
  const variants = [
    'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzIz',  // 用户输入
    'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz',  // 原始代码
    '0WI5Y2EyMTdkNjAyNWMwNDMxZWFjYzIz',  // 0 代替 O
    'OW15Y2EyMTdkNjAyNWMwNDMxZWFjYzIz',  // 1 代替 I
    'OWI5Y2EyMTdkNjAyNWMwNDMxzWFjYzIz',  // z 代替 Z
    'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzlz',  // 9 代替 I
    'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzlz',  // 9 代替 I
  ]
  
  variants.forEach((secret, idx) => {
    const sig = crypto.createHmac('sha256', secret).update(signatureOrigin).digest('base64')
    const ao = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${sig}"`
    const auth = Buffer.from(ao, 'utf-8').toString('base64')
    const fullPath = `${path}?authorization=${encodeURIComponent(auth)}&date=${encodeURIComponent(date)}&host=${host}`
    
    https.get({
      hostname: host,
      port: 443,
      path: fullPath,
      headers: {
        'Upgrade': 'websocket',
        'Connection': 'Upgrade',
        'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
        'Sec-WebSocket-Version': '13'
      }
    }, (res) => {
      let b = ''
      res.on('data', c => b += c)
      res.on('end', () => {
        const icon = res.statusCode === 101 ? '✅' : '❌'
        console.log(`${icon} [${res.statusCode}] 变体 ${idx + 1}: ${secret.substring(0, 8)}... → ${b.substring(0, 50)}`)
      })
    }).on('error', (e) => {
      console.log(`❌ [ERR] 变体 ${idx + 1}: ${e.message}`)
    })
  })
}
