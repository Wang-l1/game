const https = require('https')
const crypto = require('crypto')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzIz'
const host = 'iat-api.xfyun.cn'
const path = '/v2/iat'
const date = new Date().toUTCString()

const sigOrig = 'host: ' + host + '\n' + 'date: ' + date + '\n' + 'GET ' + path + ' HTTP/1.1'
const sig = crypto.createHmac('sha256', apiSecret).update(sigOrig).digest('base64')
const authOrig = 'api_key="' + apiKey + '", algorithm="hmac-sha256", headers="host date request-line", signature="' + sig + '"'
const authorization = Buffer.from(authOrig, 'utf-8').toString('base64')

const tests = [
  { name: 'A: 无鉴权 + 无WebSocket头', path: path, headers: {} },
  { name: 'B: 无鉴权 + 有WebSocket头', path: path, headers: { 'Upgrade': 'websocket', 'Connection': 'Upgrade', 'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==', 'Sec-WebSocket-Version': '13' } },
  { name: 'C: 有鉴权 + 无WebSocket头', path: path + '?authorization=' + encodeURIComponent(authorization) + '&date=' + encodeURIComponent(date) + '&host=' + host, headers: {} },
  { name: 'D: 有鉴权 + 有WebSocket头', path: path + '?authorization=' + encodeURIComponent(authorization) + '&date=' + encodeURIComponent(date) + '&host=' + host, headers: { 'Upgrade': 'websocket', 'Connection': 'Upgrade', 'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==', 'Sec-WebSocket-Version': '13' } },
]

let idx = 0
function runNext() {
  if (idx >= tests.length) return
  const t = tests[idx++]
  const startTime = Date.now()
  
  console.log('\n=== ' + t.name + ' ===')
  
  const r = https.request({
    hostname: host,
    path: t.path,
    headers: t.headers
  }, (res) => {
    const elapsed = Date.now() - startTime
    console.log('  HTTP ' + res.statusCode + ' (' + elapsed + 'ms)')
    let body = ''
    res.on('data', (d) => { body += d })
    res.on('end', () => {
      console.log('  Body: ' + body.substring(0, 100))
      setTimeout(runNext, 500)
    })
  })
  
  r.on('error', (e) => { console.log('  ERROR: ' + e.message); setTimeout(runNext, 500) })
  r.setTimeout(5000, () => { console.log('  TIMEOUT (5s)'); r.destroy(); setTimeout(runNext, 500) })
  r.end()
}

runNext()

setTimeout(() => { process.exit(0) }, 30000)
