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

console.log('Path: ' + fullPath.substring(0, 80) + '...')
console.log('Sending request...')

const r = https.request({
  hostname: host,
  port: 443,
  path: fullPath,
  method: 'GET',
  headers: {
    'Upgrade': 'websocket',
    'Connection': 'Upgrade',
    'Sec-WebSocket-Key': 'dGhlIHNhbXBsZSBub25jZQ==',
    'Sec-WebSocket-Version': '13'
  }
}, (res) => {
  console.log('HTTP ' + res.statusCode)
  let body = ''
  res.on('data', (d) => { body += d })
  res.on('end', () => {
    console.log('Response body: ' + body)
    process.exit(0)
  })
})

r.on('error', (e) => { console.log('ERROR: ' + e.message); process.exit(1) })
r.end()

setTimeout(() => { console.log('15s timeout - no response'); process.exit(2) }, 15000)
