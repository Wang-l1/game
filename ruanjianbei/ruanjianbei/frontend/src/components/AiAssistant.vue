<template>
  <div class="ai-assistant-wrapper">
    <!-- 悬浮按钮 -->
    <div
      v-if="!isExpanded"
      class="ai-fab"
      :class="{ 'dragging': isDragging, 'pulse': !isDragging }"
      :style="{ left: fabPosition.x + 'px', top: fabPosition.y + 'px' }"
      @mousedown="startDrag"
      @click.stop="toggleExpand"
      title="AI冒险导师 - 点击展开对话"
    >
      <span class="fab-icon">🧙</span>
      <span class="fab-hint">?</span>
    </div>

    <!-- 对话框 -->
    <Transition name="dialog-slide">
      <div
        v-if="isExpanded"
        class="ai-dialog"
        :style="{ 
          left: dialogPosition.x + 'px', 
          top: dialogPosition.y + 'px',
          width: dialogWidth + 'px'
        }"
      >
        <!-- 对话框头部 -->
        <div class="dialog-header" @mousedown="startDialogDrag">
          <div class="header-left">
            <span class="avatar">🧙‍♂️</span>
            <div class="title-group">
              <h4>PyMaster · 冒险导师</h4>
              <span class="status-dot" :class="{ active: isTyping }"></span>
            </div>
          </div>
          <div class="header-actions">
            <button class="action-btn minimize-btn" @click.stop="minimize" title="最小化">−</button>
            <button class="action-btn close-btn" @click.stop="closeDialog" title="关闭">×</button>
          </div>
        </div>

        <!-- 消息区域 -->
        <div ref="messageContainer" class="messages-area">
          <!-- 欢迎消息 -->
          <div v-if="messages.length === 0" class="welcome-message">
            <div class="welcome-avatar">🧙‍♂️</div>
            <div class="welcome-text">
              <p>年轻的冒险者，我是<strong>PyMaster</strong>，你的Python魔法导师。</p>
              <p>你可以问我任何关于编程的问题，或者对着麦克风说话~ ✨</p>
              <div class="quick-questions">
                <button v-for="(q, i) in quickQuestions" :key="i" @click="sendQuickQuestion(q)">
                  {{ q }}
                </button>
              </div>
            </div>
          </div>

          <!-- 消息列表 -->
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="message-item"
            :class="[msg.role]"
          >
            <div v-if="msg.role === 'assistant'" class="msg-avatar">🧙</div>
            <div class="msg-bubble">
              <div v-if="msg.role === 'assistant'" class="typing-content" v-html="isTyping && idx === messages.length - 1 ? currentTypingText : (msg.displayContent || msg.content)"></div>
              <div v-else class="user-content">{{ msg.content }}</div>
              <span v-if="msg.role === 'assistant' && msg.source && !isTyping || msg.role === 'assistant' && msg.source && idx !== messages.length - 1" class="source-tag">{{ msg.source }}</span>
            </div>
            <div v-if="msg.role === 'user'" class="msg-avatar user">🗡️</div>
          </div>

          <!-- 加载中 -->
          <div v-if="isLoading && !isTyping" class="message-item assistant">
            <div class="msg-avatar">🧙</div>
            <div class="msg-bubble loading-bubble">
              <span class="dots"><span></span><span></span><span></span></span>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <!-- 语音输入按钮 -->
          <button
            class="voice-btn"
            :class="{ recording: isRecording, supported: speechSupported }"
            @click="toggleVoice"
            :title="isRecording ? '停止录音' : '开始语音输入'"
          >
            <span v-if="!isRecording">🎤</span>
            <span v-else class="recording-icon">⏹️</span>
          </button>

          <!-- 文本输入框 -->
          <input
            ref="inputRef"
            v-model="inputText"
            type="text"
            class="chat-input"
            placeholder="向导师提问... (或按Enter发送)"
            @keydown.enter.prevent="sendMessage"
            :disabled="isLoading"
          />

          <!-- 发送按钮 -->
          <button
            class="send-btn"
            :disabled="!inputText.trim() || isLoading"
            @click="sendMessage"
            title="发送消息"
          >
            ➤
          </button>
        </div>

        <!-- 语音状态提示 -->
        <Transition name="fade">
          <div v-if="isRecording" class="voice-status">
            <div class="voice-wave">
              <span></span><span></span><span></span><span></span><span></span>
            </div>
            <span>{{ voiceHint }}</span>
          </div>
        </Transition>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { marked } from 'marked'
import axios from 'axios'

const api = axios.create({
  baseURL: '',
  timeout: 60000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 状态
const isExpanded = ref(false)
const isDragging = ref(false)
const isDialogDragging = ref(false)
const isLoading = ref(false)
const isTyping = ref(false)
const isRecording = ref(false)
const inputText = ref('')
const messages = ref([])
const currentTypingText = ref('')
const voiceHint = ref('正在聆听...')

// DOM引用
const messageContainer = ref(null)
const inputRef = ref(null)

// 位置状态（右下角）
const fabPosition = ref({ x: window.innerWidth - 80, y: window.innerHeight - 120 })
const dialogPosition = ref({ x: window.innerWidth - 420, y: window.innerHeight - 580 })
const dialogWidth = ref(400)

// 拖拽相关
let dragStartPos = { x: 0, y: 0 }
let dragElementStartPos = { x: 0, y: 0 }

// 快捷问题
const quickQuestions = [
  "什么是变量？",
  "for循环怎么用？",
  "函数是什么？",
  "如何定义类？"
]

// ========== 讯飞语音识别配置 ==========
const XUNFEI_CONFIG = {
  appId: '5441d1e2',
  apiKey: 'd34cd513e6af5ba77121e13a98468bfe',
  apiSecret: 'OWI5Y2EyMTdkNjAyNWMwNDMxZWFjYzIz',
  host: 'iat-api.xfyun.cn',
  path: '/v2/iat'
}

// 语音识别状态
const speechSupported = ref(true)
let mediaStream = null
let audioContext = null
let scriptProcessor = null
let ws = null
let audioBufferQueue = []
let frameSent = false
let sendTimer = null

// 音效上下文（复用）
let audioContextSfx = null

onMounted(() => {
  initAudioContext()

  // 监听窗口大小变化，防止按钮超出屏幕
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  stopRecording()
})

function handleResize() {
  const maxX = window.innerWidth - 60
  const maxY = window.innerHeight - 60
  
  fabPosition.value.x = Math.min(fabPosition.value.x, maxX)
  fabPosition.value.y = Math.min(fabPosition.value.y, maxY)
  dialogPosition.value.x = Math.min(dialogPosition.value.x, window.innerWidth - dialogWidth.value - 20)
  dialogPosition.value.y = Math.min(dialogPosition.value.y, window.innerHeight - 100)
}

// ========== 拖拽功能 ==========
function startDrag(e) {
  if (e.target.closest('.ai-fab')) {
    isDragging.value = true
    dragStartPos = { x: e.clientX, y: e.clientY }
    dragElementStartPos = { ...fabPosition.value }
    
    document.addEventListener('mousemove', onDrag)
    document.addEventListener('mouseup', stopDrag)
    e.preventDefault()
  }
}

function onDrag(e) {
  if (!isDragging.value) return
  
  const dx = e.clientX - dragStartPos.x
  const dy = e.clientY - dragStartPos.y
  
  fabPosition.value = {
    x: Math.max(0, Math.min(window.innerWidth - 60, dragElementStartPos.x + dx)),
    y: Math.max(0, Math.min(window.innerHeight - 60, dragElementStartPos.y + dy))
  }
}

function stopDrag() {
  isDragging.value = false
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
}

function startDialogDrag(e) {
  if (e.target.closest('.dialog-header') && !e.target.closest('.action-btn')) {
    isDialogDragging.value = true
    dragStartPos = { x: e.clientX, y: e.clientY }
    dragElementStartPos = { ...dialogPosition.value }
    
    document.addEventListener('mousemove', onDialogDrag)
    document.addEventListener('mouseup', stopDialogDrag)
    e.preventDefault()
  }
}

function onDialogDrag(e) {
  if (!isDialogDragging.value) return
  
  const dx = e.clientX - dragStartPos.x
  const dy = e.clientY - dragStartPos.y
  
  dialogPosition.value = {
    x: Math.max(0, Math.min(window.innerWidth - dialogWidth.value - 20, dragElementStartPos.x + dx)),
    y: Math.max(0, Math.min(window.innerHeight - 100, dragElementStartPos.y + dy))
  }
}

function stopDialogDrag() {
  isDialogDragging.value = false
  document.removeEventListener('mousemove', onDialogDrag)
  document.removeEventListener('mouseup', stopDialogDrag)
}

// ========== 展开/收起 ==========
function toggleExpand() {
  if (isDragging.value) return
  
  isExpanded.value = !isExpanded.value
  
  if (isExpanded.value) {
    // 根据FAB位置调整对话框位置
    dialogPosition.value = {
      x: Math.min(fabPosition.value.x - dialogWidth.value / 2 + 30, window.innerWidth - dialogWidth.value - 20),
      y: Math.min(fabPosition.value.y - 450, window.innerHeight - 520)
    }
    dialogPosition.value.x = Math.max(10, dialogPosition.value.x)
    dialogPosition.value.y = Math.max(10, dialogPosition.value.y)
    
    nextTick(() => inputRef.value?.focus())
  }
}

function minimize() {
  isExpanded.value = false
  // 将FAB移到对话框附近的位置
  fabPosition.value = {
    x: dialogPosition.value.x + dialogWidth.value - 40,
    y: dialogPosition.value.y
  }
}

function closeDialog() {
  isExpanded.value = false
  messages.value = []
}

// ========== 发送消息 ==========
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || isLoading.value) return
  
  messages.value.push({
    role: 'user',
    content: text,
    timestamp: Date.now()
  })
  inputText.value = ''
  
  await scrollToBottom()
  
  await processQuestion(text)
}

async function sendQuickQuestion(question) {
  inputText.value = question
  await sendMessage()
}

async function processQuestion(question) {
  isLoading.value = true
  
  try {
    const res = await api.post('/api/v1/qa/ask', {
      question: question,
      world_id: 1,
      level_code: 'VARIABLE',
      user_id: null,
      use_rag: true
    })
    
    if (res.data.code === 200) {
      const data = res.data.data
      await typewriterEffect(data.answer, data)
    } else {
        await typewriterEffect("抱歉，我暂时无法回答这个问题。请稍后再试。", {})
    }
  } catch (error) {
    console.error('问答失败:', error)
    await typewriterEffect("网络似乎出了点问题...让我用魔法修复一下！", {})
  } finally {
    isLoading.value = false
  }
}

// ========== 打字机效果 ==========
async function typewriterEffect(text, metadata = {}) {
  isTyping.value = true
  currentTypingText.value = ''
  
  const msgObj = {
    role: 'assistant',
    content: text,
    displayContent: '',
    source: metadata.source || 'PyMaster',
    timestamp: Date.now()
  }
  
  messages.value.push(msgObj)
  await scrollToBottom()
  
  const chars = text.split('')
  let index = 0
  
  // 打字速度：中文快，标点慢
  function getDelay(char) {
    if (/[\u4e00-\u9fff]/.test(char)) return 50
    if (/[，。！？、；：""''（）【】]/.test(char)) return 150
    if (/\s/.test(char)) return 30
    if (char === '\n') return 200
    return 25
  }
  
  while (index < chars.length) {
    const char = chars[index]
    const delay = getDelay(char)
    
    currentTypingText.value += char + '<span class="cursor">|</span>'
    
    // 每10个字符滚动一次
    if (index % 8 === 0) {
      await scrollToBottom()
    }
    
    // 随机播放打字音效
    if (Math.random() > 0.7) {
      playTypeSound()
    }
    
    await new Promise(resolve => setTimeout(resolve, delay))
    
    // 移除上一个光标再添加新的（避免堆积）
    if (currentTypingText.value.endsWith('<span class="cursor">|</span>')) {
      currentTypingText.value = currentTypingText.value.replace(/<span class="cursor">\|<\/span>$/, '')
    }
    index++
  }
  
  // 完成
  msgObj.displayContent = formatMessage(text)
  currentTypingText.value = ''
  isTyping.value = false
  
  // 完成音效
  playCompleteSound()
  await scrollToBottom()
}

function formatMessage(text) {
  return marked(text)
}

// ========== 语音输入（讯飞WebSocket实时语音转写） ==========

/**
 * UTF-8 字符串 → Base64
 */
function utf8ToBase64(str) {
  return btoa(unescape(encodeURIComponent(str)))
}

/**
 * ArrayBuffer → Base64
 */
function bufferToBase64(buffer) {
  let binary = ''
  const bytes = new Uint8Array(buffer)
  const chunkSize = 0x8000
  for (let i = 0; i < bytes.length; i += chunkSize) {
    binary += String.fromCharCode.apply(null, bytes.subarray(i, i + chunkSize))
  }
  return btoa(binary)
}

/**
 * Float32 [-1, 1] 音频 → Int16 PCM 二进制数据
 */
function floatTo16BitPCM(input) {
  const output = new ArrayBuffer(input.length * 2)
  const view = new DataView(output)
  for (let i = 0; i < input.length; i++) {
    const s = Math.max(-1, Math.min(1, input[i]))
    const val = s < 0 ? s * 0x8000 : s * 0x7FFF
    view.setInt16(i * 2, val, true) // little-endian 讯飞要求
  }
  return output
}

/**
 * 生成讯飞 WebSocket 鉴权 URL
 * 按照官方文档：host + date + signature (HMAC-SHA256 of request-line)
 */
async function generateAuthUrl() {
  const { apiKey, apiSecret, host, path } = XUNFEI_CONFIG
  const date = new Date().toUTCString()
  const signatureOrigin = `host: ${host}\ndate: ${date}\nGET ${path} HTTP/1.1`

  console.log('%c[讯飞语音] ========== 开始生成鉴权 URL ==========', 'color: #1677ff; font-weight: bold;')
  console.log('[讯飞语音] date =', date)
  console.log('[讯飞语音] signature_origin =', JSON.stringify(signatureOrigin))

  // 检查 crypto.subtle 可用性
  if (!crypto || !crypto.subtle) {
    throw new Error('crypto.subtle 不可用（需在 HTTPS 或 localhost 环境下运行）')
  }

  // HMAC-SHA256 签名
  const encoder = new TextEncoder()
  const keyData = await crypto.subtle.importKey(
    'raw',
    encoder.encode(apiSecret),
    { name: 'HMAC', hash: 'SHA-256' },
    false,
    ['sign']
  )
  const signatureBytes = await crypto.subtle.sign(
    'HMAC',
    keyData,
    encoder.encode(signatureOrigin)
  )
  const signature = bufferToBase64(signatureBytes)
  console.log('[讯飞语音] signature (base64) =', signature)

  // 构造 authorization_origin （注意逗号后有空格）
  const authorizationOrigin = `api_key="${apiKey}", algorithm="hmac-sha256", headers="host date request-line", signature="${signature}"`
  console.log('[讯飞语音] authorization_origin =', authorizationOrigin)

  const authorization = utf8ToBase64(authorizationOrigin)
  console.log('[讯飞语音] authorization (base64) =', authorization)

  // 拼接最终 URL
  const params = new URLSearchParams({
    authorization: authorization,
    date: date,
    host: host
  })
  const url = `wss://${host}${path}?${params.toString()}`
  console.log('%c[讯飞语音] 最终 WebSocket URL:', 'color: #52c41a; font-weight: bold;', url)
  console.log('%c[讯飞语音] 请在浏览器 Network 标签中检查 WebSocket 握手状态', 'color: #faad14;')
  console.log('%c[讯飞语音] ========== 生成完毕 ==========', 'color: #1677ff; font-weight: bold;')

  return url
}

/**
 * 启动录音并连接讯飞 WebSocket
 * 流程：getUserMedia → AudioContext(16kHz) → ScriptProcessor → PCM → WebSocket
 */
async function startRecording() {
  try {
    voiceHint.value = '正在连接语音服务...'

    // 1) 获取麦克风权限
    mediaStream = await navigator.mediaDevices.getUserMedia({
      audio: {
        channelCount: 1,
        echoCancellation: true,
        noiseSuppression: true,
        autoGainControl: true
      }
    })

    // 2) 创建 16kHz 音频上下文
    audioContext = new (window.AudioContext || window.webkitAudioContext)({
      sampleRate: 16000
    })
    const source = audioContext.createMediaStreamSource(mediaStream)

    // 3) ScriptProcessor 采集原始 PCM
    // 4096 samples / 16000Hz ≈ 256ms；我们在缓冲中累积数据后每 40ms 发送一帧
    scriptProcessor = audioContext.createScriptProcessor(4096, 1, 1)
    source.connect(scriptProcessor)
    // 必须连接到 destination 否则 onaudioprocess 不会触发（某些浏览器）
    scriptProcessor.connect(audioContext.destination)
    // 但我们静音 destination，避免回声
    const muteGain = audioContext.createGain()
    muteGain.gain.value = 0
    scriptProcessor.connect(muteGain)
    muteGain.connect(audioContext.destination)

    audioBufferQueue = []
    frameSent = false

    // 4) 建立 WebSocket 连接
    const authUrl = await generateAuthUrl()
    console.log('[讯飞语音] 鉴权URL已生成，开始连接...')

    await connectXunfeiWebSocket(authUrl)

    // 5) 设置音频处理回调
    scriptProcessor.onaudioprocess = (e) => {
      if (!isRecording.value) return
      const inputData = e.inputBuffer.getChannelData(0)
      // Float32 → Int16 PCM
      const pcm = floatTo16BitPCM(inputData)
      audioBufferQueue.push(pcm)
    }

    // 6) 启动定时发送：每 40ms 发送一帧（符合讯飞推荐的 1280 bytes/帧）
    sendTimer = setInterval(() => {
      if (!isRecording.value || !ws || ws.readyState !== WebSocket.OPEN) return
      if (audioBufferQueue.length === 0) return

      // 将队列中的所有 buffer 合并
      const totalBytes = audioBufferQueue.reduce((sum, b) => sum + b.byteLength, 0)
      if (totalBytes < 1280) return // 不够一帧，等待

      const merged = new Uint8Array(totalBytes)
      let offset = 0
      for (const buf of audioBufferQueue) {
        merged.set(new Uint8Array(buf), offset)
        offset += buf.byteLength
      }
      audioBufferQueue = []

      // 分片发送，每片 1280 bytes (40ms @ 16kHz/16bit/mono)
      const frameSize = 1280
      for (let i = 0; i < merged.length; i += frameSize) {
        if (!isRecording.value || !ws || ws.readyState !== WebSocket.OPEN) break
        const chunk = merged.subarray(i, i + frameSize)
        const base64Audio = btoa(String.fromCharCode.apply(null, chunk))
        sendAudioFrame(base64Audio)
      }
    }, 40)

    isRecording.value = true
    voiceHint.value = '正在聆听...'

  } catch (error) {
    console.error('[讯飞语音] 启动录音失败:', error)
    cleanupRecording()
    voiceHint.value = '无法访问麦克风或连接语音服务失败'
    setTimeout(() => { if (!isRecording.value) voiceHint.value = '' }, 3000)
  }
}

/**
 * 发送音频数据帧到讯飞 WebSocket
 * 第一帧 status=0（含 business 配置），中间帧 status=1，最后一帧 status=2
 */
function sendAudioFrame(base64Audio) {
  if (!ws || ws.readyState !== WebSocket.OPEN) return

  const payload = {
    data: {
      status: frameSent ? 1 : 0,
      format: 'audio/L16;rate=16000',
      encoding: 'raw',
      audio: base64Audio
    }
  }

  // 第一帧必须包含 common 和 business
  if (!frameSent) {
    payload.common = { app_id: XUNFEI_CONFIG.appId }
    payload.business = {
      language: 'zh_cn',
      domain: 'iat',
      accent: 'mandarin',
      vad_eos: 5000,
      dwa: 'wpgs'
    }
    frameSent = true
    console.log('[讯飞语音] 发送首帧 + 配置')
  }

  try {
    ws.send(JSON.stringify(payload))
  } catch (e) {
    console.error('[讯飞语音] 发送帧失败:', e)
  }
}

/**
 * 建立讯飞 WebSocket 连接
 */
function connectXunfeiWebSocket(url) {
  return new Promise((resolve, reject) => {
    console.log('[讯飞语音] 正在创建 WebSocket 连接, readyState 期望=0(CONNECTING)')

    ws = new WebSocket(url)

    ws.onopen = () => {
      console.log('%c[讯飞语音] ✅ WebSocket 连接成功！readyState=' + ws.readyState, 'color: #52c41a; font-weight: bold;')
      resolve()
    }

    ws.onmessage = (event) => {
      console.log('[讯飞语音] 收到服务端消息:', event.data?.substring(0, 200))
      try {
        const response = JSON.parse(event.data)

        if (response.code !== 0) {
          console.error(`%c[讯飞语音] ❌ 服务端返回错误 code=${response.code}: ${response.message}`, 'color: #f5222d; font-weight: bold;')
          voiceHint.value = `语音服务错误: ${response.message || response.code}`
          return
        }

        // 解析识别结果
        if (response.data && response.data.result) {
          const result = handleResult(response.data.result)
          if (result.text) {
            inputText.value = result.text
            voiceHint.value = result.text
          }
          if (result.isFinal && !isRecording.value) {
            voiceHint.value = '识别完成，按发送按钮提问'
          }
        }
      } catch (err) {
        console.error('[讯飞语音] 解析消息异常:', err, '原始数据:', event.data)
      }
    }

    ws.onerror = (event) => {
      console.error('%c[讯飞语音] ⚠️ WebSocket 错误事件（注意：WebSocket的onerror事件因安全原因不包含具体错误信息）', 'color: #faad14; font-weight: bold;')
      console.error('[讯飞语音] event.type =', event?.type)
      console.error('[讯飞语音] ws.readyState =', ws?.readyState, '(0=CONNECTING, 1=OPEN, 2=CLOSING, 3=CLOSED)')
      console.error('%c[讯飞语音] 请打开浏览器 Network 标签 → 过滤 "WS" 或 "iat-api" → 查看WebSocket的握手请求/响应', 'color: #faad14; font-weight: bold;')
      console.error('%c[讯飞语音] 如果握手失败（HTTP非101状态码），请把响应截图发给我；如果连接建立后立即断开，请查看 onclose 的 code', 'color: #faad14;')
      voiceHint.value = '语音服务连接异常，请查看控制台'
    }

    ws.onclose = (event) => {
      const codeMap = {
        1000: '正常关闭 (1000)',
        1001: '离开 (1001)',
        1002: '协议错误 (1002)',
        1003: '不支持的数据类型 (1003)',
        1005: '无状态码 (1005)',
        1006: '异常断开 (1006) — 通常是 TLS握手失败、鉴权失败(签名错误/凭证过期)、服务端主动拒绝，或网络问题',
        1007: '数据帧错误 (1007)',
        1008: '策略违规 (1008)',
        1009: '消息过大 (1009)',
        1010: '需要扩展 (1010)',
        1011: '服务端内部错误 (1011)',
        1015: 'TLS握手失败 (1015) — 证书问题'
      }
      const codeDesc = codeMap[event.code] || `未知 code ${event.code}`
      console.log(`%c[讯飞语音] WebSocket 关闭: ${codeDesc}, reason="${event.reason || '(空)'}", wasClean=${event.wasClean}`, 'color: #722ed1; font-weight: bold;')
      if (event.code === 1006) {
        console.error('%c[讯飞语音] code=1006 异常断开的常见原因:', 'color: #f5222d; font-weight: bold;')
        console.error('%c  1) 鉴权签名错误 (APISecret/APIKey 不对，或日期格式错误)', 'color: #f5222d;')
        console.error('%c  2) 应用未在讯飞控制台开通「语音听写（流式版）」服务', 'color: #f5222d;')
        console.error('%c  3) 当前时间与服务器时间偏差超过 5 分钟（讯飞会校验 date 参数）', 'color: #f5222d;')
        console.error('%c  4) 网络/防火墙/代理 阻止了到 iat-api.xfyun.cn:443 的连接', 'color: #f5222d;')
      }
      if (isRecording.value) {
        voiceHint.value = '语音服务已断开，请重试'
        cleanupRecording()
      }
    }

    // 8 秒超时
    const timeoutId = setTimeout(() => {
      if (ws && ws.readyState === 0) {
        console.error('[讯飞语音] WebSocket 连接超时 (8秒内未建立连接)')
        reject(new Error('WebSocket 连接超时，请检查网络或鉴权参数'))
      }
    }, 8000)

    // 清理超时器
    ws.addEventListener('open', () => clearTimeout(timeoutId), { once: true })
  })
}

/**
 * 解析讯飞识别结果
 * 支持 pgs=apgs（动态修正：替换之前的片段）和 pgs=rpl（最终结果）
 */
let recognizedWords = [] // 累积识别的词条数组 [{w, sn, seg}]
function handleResult(resultObj) {
  if (!resultObj.ws) return { text: '', isFinal: false }

  const segIndex = resultObj.sn || 0
  const pgs = resultObj.pgs || ''

  // 收集当前片段的文字
  let words = ''
  for (const item of resultObj.ws) {
    for (const cw of item.cw) {
      words += cw.w
    }
  }

  // 动态修正：apgs 表示替换掉之前某个片段
  if (pgs === 'apgs' && resultObj.pg && resultObj.pg.sn) {
    const snArray = resultObj.pg.sn
    // 移除旧片段
    recognizedWords = recognizedWords.filter(r => !snArray.includes(r.sn))
    if (words) {
      recognizedWords.push({ w: words, sn: segIndex })
    }
  } else if (words) {
    // 普通累积
    const existing = recognizedWords.find(r => r.sn === segIndex)
    if (existing) {
      existing.w = words
    } else {
      recognizedWords.push({ w: words, sn: segIndex })
    }
  }

  // 按 segIndex 排序，组装成完整句子
  recognizedWords.sort((a, b) => a.sn - b.sn)
  const fullText = recognizedWords.map(r => r.w).join('')

  const isFinal = pgs === 'rpl'
  if (isFinal) {
    console.log('[讯飞语音] 最终识别结果:', fullText)
  }

  return { text: fullText, isFinal }
}

/**
 * 停止录音并发送结束帧
 */
function stopRecording() {
  // 清空定时发送
  if (sendTimer) {
    clearInterval(sendTimer)
    sendTimer = null
  }

  // 发送队列中剩余数据
  if (isRecording.value && ws && ws.readyState === WebSocket.OPEN && audioBufferQueue.length > 0) {
    const totalBytes = audioBufferQueue.reduce((sum, b) => sum + b.byteLength, 0)
    const merged = new Uint8Array(totalBytes)
    let offset = 0
    for (const buf of audioBufferQueue) {
      merged.set(new Uint8Array(buf), offset)
      offset += buf.byteLength
    }
    if (merged.length > 0) {
      const base64Audio = btoa(String.fromCharCode.apply(null, merged))
      sendAudioFrame(base64Audio)
    }
  }
  audioBufferQueue = []

  // 发送结束帧 (status=2)
  if (ws && ws.readyState === WebSocket.OPEN) {
    try {
      const endFrame = {
        data: {
          status: 2,
          format: 'audio/L16;rate=16000',
          encoding: 'raw',
          audio: ''
        }
      }
      ws.send(JSON.stringify(endFrame))
      console.log('[讯飞语音] 已发送结束帧，等待最终结果...')
    } catch (e) {
      console.error('[讯飞语音] 发送结束帧失败:', e)
    }
  }

  cleanupRecording()

  // 重置识别状态（保留已识别文字）
  // recognizedWords 不重置，允许继续说话时拼接
  setTimeout(() => {
    if (!isRecording.value && recognizedWords.length > 0) {
      // 2 秒后清空累积（新一次录音重新开始）
      recognizedWords = []
    }
  }, 2000)
}

/**
 * 清理录音资源
 */
function cleanupRecording() {
  isRecording.value = false

  if (scriptProcessor) {
    try {
      scriptProcessor.onaudioprocess = null
      scriptProcessor.disconnect()
    } catch (e) {}
    scriptProcessor = null
  }

  if (audioContext && audioContext.state !== 'closed') {
    try { audioContext.close() } catch (e) {}
    audioContext = null
  }

  if (mediaStream) {
    mediaStream.getTracks().forEach(track => track.stop())
    mediaStream = null
  }

  frameSent = false
}

/**
 * 切换录音状态
 */
function toggleVoice() {
  if (isRecording.value) {
    stopRecording()
    recognizedWords = []
  } else {
    recognizedWords = []
    inputText.value = ''
    startRecording()
  }
}

// ========== 音效系统 ==========
function initAudioContext() {
  try {
    audioContextSfx = new (window.AudioContext || window.webkitAudioContext)()
  } catch (e) {
    console.log('Web Audio API不可用')
  }
}

function playTypeSound() {
  if (!audioContextSfx) return

  try {
    const oscillator = audioContextSfx.createOscillator()
    const gainNode = audioContextSfx.createGain()

    oscillator.connect(gainNode)
    gainNode.connect(audioContextSfx.destination)

    oscillator.frequency.setValueAtTime(800 + Math.random() * 400, audioContextSfx.currentTime)
    oscillator.type = 'sine'

    gainNode.gain.setValueAtTime(0.03, audioContextSfx.currentTime)
    gainNode.gain.exponentialRampToValueAtTime(0.001, audioContextSfx.currentTime + 0.05)

    oscillator.start(audioContextSfx.currentTime)
    oscillator.stop(audioContextSfx.currentTime + 0.05)
  } catch (e) {}
}

function playCompleteSound() {
  if (!audioContextSfx) return

  try {
    const oscillator = audioContextSfx.createOscillator()
    const gainNode = audioContextSfx.createGain()

    oscillator.connect(gainNode)
    gainNode.connect(audioContextSfx.destination)

    oscillator.frequency.setValueAtTime(523, audioContextSfx.currentTime)
    oscillator.frequency.setValueAtTime(659, audioContextSfx.currentTime + 0.1)
    oscillator.frequency.setValueAtTime(784, audioContextSfx.currentTime + 0.2)
    oscillator.type = 'sine'

    gainNode.gain.setValueAtTime(0.08, audioContextSfx.currentTime)
    gainNode.gain.exponentialRampToValueAtTime(0.001, audioContextSfx.currentTime + 0.35)

    oscillator.start(audioContextSfx.currentTime)
    oscillator.stop(audioContextSfx.currentTime + 0.35)
  } catch (e) {}
}

// ========== 工具方法 ==========
async function scrollToBottom() {
  await nextTick()
  if (messageContainer.value) {
    messageContainer.value.scrollTop = messageContainer.value.scrollHeight
  }
}

function openDialog() {
  if (!isExpanded.value) {
    isExpanded.value = true
    dialogPosition.value = {
      x: Math.min(fabPosition.value.x - dialogWidth.value / 2 + 30, window.innerWidth - dialogWidth.value - 20),
      y: Math.min(fabPosition.value.y - 450, window.innerHeight - 520)
    }
  }
}

defineExpose({ openDialog })
</script>

<style scoped>
.ai-assistant-wrapper {
  position: fixed;
  z-index: 9999;
  pointer-events: none;
}

.ai-assistant-wrapper * {
  pointer-events: auto;
}

/* ======== 悬浮按钮 ======== */
.ai-fab {
  position: fixed;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.5), 0 0 40px rgba(102, 126, 234, 0.2);
  cursor: grab;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  user-select: none;
  z-index: 10000;
}

.ai-fab:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 28px rgba(102, 126, 234, 0.6), 0 0 50px rgba(102, 126, 234, 0.3);
}

.ai-fab.dragging {
  cursor: grabbing;
  transform: scale(1.15);
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.7);
}

.ai-fab.pulse {
  animation: fabPulse 2s infinite;
}

@keyframes fabPulse {
  0%, 100% { box-shadow: 0 4px 20px rgba(102, 126, 234, 0.5), 0 0 0 0 rgba(102, 126, 234, 0.4); }
  50% { box-shadow: 0 4px 20px rgba(102, 126, 234, 0.5), 0 0 0 15px rgba(102, 126, 234, 0); }
}

.fab-icon {
  font-size: 26px;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.2));
}

.fab-hint {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 22px;
  height: 22px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: white;
  font-weight: bold;
  border: 2px solid white;
  animation: hintBounce 1.5s infinite;
}

@keyframes hintBounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

/* ======== 对话框 ======== */
.ai-dialog {
  position: fixed;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  border-radius: 20px;
  border: 2px solid rgba(102, 126, 234, 0.4);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5), 0 0 40px rgba(102, 126, 234, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  z-index: 9999;
  min-height: 500px;
  max-height: 600px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  background: rgba(102, 126, 234, 0.15);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  cursor: grab;
  user-select: none;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  font-size: 28px;
  filter: drop-shadow(0 2px 8px rgba(0,0,0,0.3));
}

.title-group h4 {
  color: #fff;
  margin: 0;
  font-size: 15px;
  letter-spacing: 0.5px;
}

.status-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #67c23a;
  margin-left: 8px;
  opacity: 0.5;
  transition: opacity 0.3s;
}

.status-dot.active {
  opacity: 1;
  animation: statusPulse 1s infinite;
}

@keyframes statusPulse {
  0%, 100% { opacity: 1; box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.4); }
  50% { opacity: 0.6; box-shadow: 0 0 0 4px rgba(103, 194, 58, 0); }
}

.header-actions {
  display: flex;
  gap: 6px;
}

.action-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.7);
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.close-btn:hover {
  background: rgba(245, 108, 108, 0.3);
  color: #f56c6c;
}

/* ======== 消息区域 ======== */
.messages-area {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  scroll-behavior: smooth;

  &::-webkit-scrollbar {
    width: 5px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.15);
    border-radius: 3px;
  }
}

.welcome-message {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: rgba(102, 126, 234, 0.08);
  border-radius: 14px;
  border: 1px solid rgba(102, 126, 234, 0.15);
  margin-bottom: 16px;
}

.welcome-avatar {
  font-size: 32px;
  flex-shrink: 0;
}

.welcome-text p {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  line-height: 1.7;
  margin: 0 0 8px 0;
}

.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 12px;
}

.quick-questions button {
  padding: 5px 12px;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 16px;
  color: #a8b4ff;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-questions button:hover {
  background: rgba(102, 126, 234, 0.35);
  color: #fff;
  border-color: rgba(102, 126, 234, 0.5);
}

.message-item {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  align-items: flex-start;
}

.message-item.user {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.05);
}

.msg-avatar.user {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.msg-bubble {
  max-width: 85%;
  padding: 11px 15px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.65;
  word-break: break-word;
}

.message-item.assistant .msg-bubble {
  background: rgba(102, 126, 234, 0.12);
  border: 1px solid rgba(102, 126, 234, 0.2);
  border-top-left-radius: 4px;
  color: rgba(255, 255, 255, 0.92);
}

.message-item.user .msg-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-top-right-radius: 4px;
  color: #fff;
}

.typing-content {
  white-space: pre-wrap;
}

.typing-content :deep(.code-block) {
  background: rgba(0, 0, 0, 0.35);
  border-radius: 8px;
  padding: 10px 12px;
  margin: 8px 0;
  overflow-x: auto;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  color: #67c23a;
  border: 1px solid rgba(103, 194, 58, 0.2);
}

.typing-content :deep(.inline-code) {
  background: rgba(0, 0, 0, 0.3);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
  font-size: 13px;
  color: #ffd700;
}

.typing-content :deep(strong) {
  color: #ffd700;
  font-weight: 600;
}

.user-content {
  white-space: pre-wrap;
}

.source-tag {
  display: inline-block;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
  margin-top: 6px;
  padding: 2px 8px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 8px;
}

/* 打字动画 */
.typing-bubble {
  position: relative;
  min-height: 24px;
}

.cursor {
  color: #667eea;
  animation: blink 0.7s infinite;
  font-weight: bold;
  margin-right: 2px;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.loading-bubble .dots {
  display: inline-flex;
  gap: 5px;
}

.loading-bubble .dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.6);
  animation: dotBounce 1.4s infinite;
}

.loading-bubble .dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-bullet .dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotBounce {
  0%, 80%, 100% { transform: translateY(0); opacity: 0.4; }
  40% { transform: translateY(-8px); opacity: 1; }
}

/* ======== 输入区域 ======== */
.input-area {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(0, 0, 0, 0.2);
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.voice-btn {
  width: 38px;
  height: 38px;
  border: 2px solid rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.05);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition: all 0.3s;
  flex-shrink: 0;
}

.voice-btn.supported:hover {
  border-color: rgba(102, 126, 234, 0.5);
  background: rgba(102, 126, 234, 0.1);
}

.voice-btn.recording {
  border-color: #f56c6c;
  background: rgba(245, 108, 108, 0.15);
  animation: recordPulse 1.5s infinite;
}

@keyframes recordPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4); }
  50% { box-shadow: 0 0 0 10px rgba(245, 108, 108, 0); }
}

.chat-input {
  flex: 1;
  height: 38px;
  padding: 0 14px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 20px;
  color: #fff;
  font-size: 14px;
  outline: none;
  transition: all 0.3s;
}

.chat-input::placeholder {
  color: rgba(255, 255, 255, 0.35);
}

.chat-input:focus {
  border-color: rgba(102, 126, 234, 0.5);
  background: rgba(255, 255, 255, 0.1);
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.15);
}

.chat-input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.send-btn {
  width: 38px;
  height: 38px;
  border: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.08);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.send-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

/* ======== 语音状态 ======== */
.voice-status {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  background: rgba(245, 108, 108, 0.1);
  border-top: 1px solid rgba(245, 108, 108, 0.2);
  font-size: 13px;
  color: #f56c6c;
}

.voice-wave {
  display: flex;
  gap: 3px;
  align-items: center;
}

.voice-wave span {
  width: 3px;
  height: 12px;
  background: #f56c6c;
  border-radius: 2px;
  animation: wave 0.8s ease-in-out infinite;
}

.voice-wave span:nth-child(1) { animation-delay: 0s; height: 8px; }
.voice-wave span:nth-child(2) { animation-delay: 0.1s; height: 16px; }
.voice-wave span:nth-child(3) { animation-delay: 0.2s; height: 10px; }
.voice-wave span:nth-child(4) { animation-delay: 0.3s; height: 18px; }
.voice-wave span:nth-child(5) { animation-delay: 0.4s; height: 6px; }

@keyframes wave {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(0.4); }
}

/* ======== 过渡动画 ======== */
.dialog-slide-enter-active {
  transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.dialog-slide-leave-active {
  transition: all 0.25s ease-in;
}

.dialog-slide-enter-from {
  opacity: 0;
  transform: scale(0.7) translateY(20px);
}

.dialog-slide-leave-to {
  opacity: 0;
  transform: scale(0.9) translateY(10px);
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
