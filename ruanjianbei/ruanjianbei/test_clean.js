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

const fullPath = path + '?authorization=' + encodeURIComponent(authorization) + '&date=' + encodeURIComponent(date) + '&host=' + host

console.log('Testing auth...')
console.log('sig = ' + sig.substring(0, 20) + '...')
console.log('auth = ' + authorization.substring(0, 30) + '...')
console.log('path len = ' + fullPath.length)

const req = https.get({
  hostname: host,
  path: fullPath,
  agent: false,
  headers: {
    'Upgrade': 'websocket',
    'Connection': 'Upgrade',
    'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
    'Sec-WebSocket-Version': '13'
  }
}, (res) => {
  console.log('STATUS: ' + res.statusCode)
  let body = ''
  res.on('data', (chunk) => { body += chunk.toString() })
  res.on('end', () => {
    console.log('BODY: ' + body)
    if (res.statusCode === 101) console.log('SUCCESS - WebSocket upgrade OK')
    else console.log('FAILED with status: ' + res.statusCode)
  })
})

req.on('error', (e) => { console.log('ERROR: ' + e.message) })
req.on('timeout', () => { console.log('TIMEOUT'); req.destroy() })
req.setTimeout(30000)
