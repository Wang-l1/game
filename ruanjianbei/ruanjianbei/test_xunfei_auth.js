const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

const signatureOrigin = 'host: ' + host + '\n' + 'date: ' + date + '\n' + 'GET ' + path + ' HTTP/1.1'

// HMAC-SHA256 + Base64
const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')

const authorizationOrigin =
  'api_key="' + apiKey + '", algorithm="hmac-sha256", headers="host date request-line", signature="' + signature + '"'

const authorization = Buffer.from(authorizationOrigin, 'utf-8').toString('base64')

const url = 'wss://' + host + path +
  '?authorization=' + encodeURIComponent(authorization) +
  '&date=' + encodeURIComponent(date) +
  '&host=' + host

console.log('========== 讯飞鉴权URL生成 ==========\n')
console.log('date               :', date)
console.log('signature_origin   :\n' + signatureOrigin + '\n')
console.log('signature          :', signature)
console.log('authorization_origi:', authorizationOrigin)
console.log('authorization      :', authorization)
console.log('\nWebSocket URL      :', url)
console.log('\n========== 测试方法 ==========')
console.log('1) 复制下方完整 URL，粘贴到 Chrome 的 Network 面板手动测试：')
console.log(url + '\n')
console.log('2) 或在浏览器 Console 中执行：')
console.log('var t = new WebSocket("' + url + '")')
console.log('t.onopen = e => console.log("✅ 连接成功")')
console.log('t.onerror = e => console.log("❌ 连接失败，请查看 Network 面板 WS 握手响应")')
console.log('t.onclose = e => console.log("关闭 code=" + e.code + " reason=" + e.reason)')
console.log('t.onmessage = e => console.log("服务端消息:", e.data)')
