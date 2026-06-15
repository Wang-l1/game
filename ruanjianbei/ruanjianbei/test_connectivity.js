const https = require('https')

console.log('测试连通性...')
console.log()

// 测试1: 简单的 HTTP GET 到 iat-api.xfyun.cn
const req = https.get('https://iat-api.xfyun.cn/', (res) => {
  console.log(`✅ 可以连接 iat-api.xfyun.cn`)
  console.log(`  HTTP 状态码: ${res.statusCode}`)
  console.log(`  Headers:`)
  Object.entries(res.headers).forEach(([k, v]) => {
    if (['server', 'date', 'content-type', 'www-authenticate', 'kong-request-id'].includes(k.toLowerCase())) {
      console.log(`    ${k}: ${v}`)
    }
  })
  
  let body = ''
  res.on('data', c => body += c)
  res.on('end', () => {
    console.log(`  Body (前200字节): ${body.substring(0, 200)}`)
    
    // 测试2: 测试能否访问 /v2/iat 路径
    console.log('\n--- 测试 /v2/iat 路径 ---')
    const req2 = https.get('https://iat-api.xfyun.cn/v2/iat', (res2) => {
      console.log(`HTTP ${res2.statusCode}`)
      let body2 = ''
      res2.on('data', c => body2 += c)
      res2.on('end', () => console.log(`Body: ${body2.substring(0, 200)}`))
    })
    req2.on('error', e => console.log('错误:', e.message))
  })
})

req.on('error', (e) => {
  console.log(`❌ 无法连接: ${e.message}`)
  console.log('\n可能原因: 沙箱环境无法访问外部网络')
  console.log('请在你的本地浏览器或本地终端测试：')
  console.log('  curl -v https://iat-api.xfyun.cn/v2/iat')
})

req.setTimeout(10000, () => {
  console.log('❌ 连接超时 (10秒)')
  req.destroy()
})
