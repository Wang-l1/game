const https = require('https')
const crypto = require('crypto')
const WebSocket = require('ws')

const apiKey = 'd34cd513e6af5ba77121e13a98468bfe'
const apiSecret = 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFlYzIz'

function buildUrl(hostVal, pathVal, newlineChar, dateVal) {
  const signatureOrigin = 'host: ' + hostVal + newlineChar + 'date: ' + dateVal + newlineChar + 'GET ' + pathVal + ' HTTP/1.1'
  const signature = crypto.createHmac('sha256', apiSecret).update(signatureOrigin).digest('base64')
  const authorizationOrigin = 'api_key="' + apiKey + '", algorithm="hmac-sha256", headers="host date request-line", signature="' + signature + '"'
  const authorization = Buffer.from(authorizationOrigin, 'utf-8').toString('base64')
  const url = 'wss://' + hostVal + pathVal +
    '?authorization=' + encodeURIComponent(authorization) +
    '&date=' + encodeURIComponent(dateVal) +
    '&host=' + hostVal
  return { url, signatureOrigin, signature, authorizationOrigin, authorization }
}

async function testOne(label, hostVal, pathVal, newlineChar) {
  return new Promise((resolve) => {
    const date = new Date().toUTCString()
    const info = buildUrl(hostVal, pathVal, newlineChar, date)
    
    console.log('\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━')
    console.log('测试:', label)
    console.log('host:', hostVal, ' path:', pathVal, ' newline:', JSON.stringify(newlineChar))
    console.log('signature_origin:', JSON.stringify(info.signatureOrigin))
    console.log('signature:', info.signature)
    console.log('authorization_orig:', info.authorizationOrigin)

    const req = https.request({
      hostname: hostVal,
      port: 443,
      path: pathVal + '?authorization=' + encodeURIComponent(info.authorization) +
             '&date=' + encodeURIComponent(date) + '&host=' + hostVal,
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
        console.log('HTTP状态码:', res.statusCode)
        console.log('响应头:', JSON.stringify(res.headers, null, 2))
        console.log('响应体:', body)
        resolve(res.statusCode)
      })
    })

    req.on('error', (e) => {
      console.log('请求错误:', e.message)
      resolve(0)
    })

    req.end()
  })
}

async function main() {
  const results = []

  results.push(await testOne(
    '官方推荐: iat-api.xfyun.cn + /v2/iat + \\n',
    'iat-api.xfyun.cn', '/v2/iat', '\n'
  ))

  results.push(await testOne(
    '尝试: iat-api.xfyun.cn + /v2/iat + \\r\\n (CRLF)',
    'iat-api.xfyun.cn', '/v2/iat', '\r\n'
  ))

  results.push(await testOne(
    '尝试: ws-api.xfyun.cn + /v2/iat + \\n',
    'ws-api.xfyun.cn', '/v2/iat', '\n'
  ))

  results.push(await testOne(
    '尝试: openspeech-recognition.xfyun.cn + /v1/iat + \\n',
    'openspeech-recognition.xfyun.cn', '/v1/iat', '\n'
  ))

  console.log('\n\n========== 汇总 ==========')
  console.log('状态码 200/101=成功, 401=鉴权失败, 404=路径错误, 其他=需要分析')
}

main()
