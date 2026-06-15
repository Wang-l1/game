const WebSocket = require('ws')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

const signatureOrigin = 'host: ' + host + '\n' + 'date: ' + date + '\n' + 'GET ' + path + ' HTTP/1.1'
const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')

const authorizationOrigin =
  'api_key="' + apiKey + '", algorithm="hmac-sha256", headers="host date request-line", signature="' + signature + '"'

const authorization = Buffer.from(authorizationOrigin, 'utf-8').toString('base64')

const url = 'wss://' + host + path +
  '?authorization=' + encodeURIComponent(authorization) +
  '&date=' + encodeURIComponent(date) +
  '&host=' + host

console.log('\n========== 正在连接讯飞 ==========\n')
console.log('完整 URL:\n' + url + '\n')

const ws = new WebSocket(url, {
  headers: {
    'User-Agent': 'Mozilla/5.0 TestClient/1.0'
  },
  followRedirects: true
})

ws.on('open', () => {
  console.log('✅ WebSocket 连接成功 (onopen)')
  console.log('  readyState:', ws.readyState)

  // 发送一个首帧（带配置），模拟浏览器端的行为
  const initFrame = {
    data: {
      status: 0,
      format: 'audio/L16;rate=16000',
      encoding: 'raw',
      audio: ''
    }
  }
  console.log('\n📤 发送首帧:', JSON.stringify(initFrame))
  ws.send(JSON.stringify(initFrame))

  // 1 秒后关闭
  setTimeout(() => {
    console.log('\n⏱️ 测试完毕，关闭连接')
    ws.close(1000, 'test-done')
    process.exit(0)
  }, 1000)
})

ws.on('message', (data) => {
  console.log('📥 收到消息:', data.toString())
})

ws.on('error', (error) => {
  console.log('❌ WebSocket error:', error.message)
})

ws.on('close', (code, reason) => {
  console.log(`\n🔌 WebSocket 关闭: code=${code}, reason="${reason.toString()}"`)
  process.exit(1)
})

// 10 秒超时
setTimeout(() => {
  console.log('⏰ 10秒超时，强制退出')
  process.exit(2)
}, 10000)
