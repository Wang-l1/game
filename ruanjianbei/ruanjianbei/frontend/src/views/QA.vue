<template>
  <div class="qa-page">
    <div class="game-header">
      <el-button @click="$router.push('/')">← 返回</el-button>
      <h2>🤖 智能答疑助手</h2>
      <div></div>
    </div>

    <div class="content-area">
      <div class="qa-container">
        <div class="chat-area" ref="chatArea">
          <div v-if="messages.length === 0" class="welcome-message">
            <div class="ai-avatar">🤖</div>
            <p>你好！我是EduQuest AI智能答疑助手</p>
            <p>你可以问我任何关于学习的问题，我会尽力为你解答！</p>
            <div class="quick-questions">
              <el-button
                v-for="q in quickQuestions"
                :key="q.text"
                size="small"
                @click="askQuickQuestion(q)"
              >
                {{ q.text }}
              </el-button>
            </div>
          </div>

          <div
            v-for="(msg, index) in messages"
            :key="index"
            class="message"
            :class="msg.type"
          >
            <div class="avatar">{{ msg.type === 'user' ? '👤' : '🤖' }}</div>
            <div class="message-content">
              <div v-if="msg.type === 'ai'" class="markdown-body" v-html="marked(msg.content)"></div>
              <p v-else>{{ msg.content }}</p>
              
              <div v-if="msg.data && msg.type === 'ai'" class="answer-meta">
                <el-tag size="small" type="info">置信度: {{ (msg.data.confidence || 0).toFixed(2) }}</el-tag>
                <el-tag size="small" type="success">{{ msg.data.source === 'knowledge_base' ? '知识库' : 'AI生成' }}</el-tag>
                
                <div v-if="msg.data.related_topics && msg.data.related_topics.length > 0" class="related-topics">
                  <span>相关话题：</span>
                  <el-tag
                    v-for="topic in msg.data.related_topics.slice(0, 3)"
                    :key="topic.topic"
                    size="small"
                    style="margin-left: 5px; margin-bottom: 3px;"
                  >
                    {{ topic.topic }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>

          <div v-if="loading" class="message ai typing">
            <div class="avatar">🤖</div>
            <div class="message-content">
              <div class="typing-indicator">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
        </div>

        <div class="input-area">
          <el-select v-model="selectedWorld" placeholder="选择学习世界" style="width: 180px; margin-right: 10px;">
            <el-option label="Python编程森林" :value="1" />
            <el-option label="算法逻辑山脉" :value="2" />
            <el-option label="数据库知识王国" :value="3" />
            <el-option label="机器学习探索峡谷" :value="4" />
            <el-option label="大模型应用领域" :value="5" />
            <el-option label="全栈开发实战城" :value="6" />
          </el-select>
          
          <el-input
            v-model="questionInput"
            placeholder="输入你的问题..."
            @keyup.enter="sendQuestion"
            :disabled="loading"
          />
          
          <el-button
            type="primary"
            @click="sendQuestion"
            :loading="loading"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { marked } from 'marked'
import request from '../api/request'

const chatArea = ref(null)
const loading = ref(false)
const questionInput = ref('')
const selectedWorld = ref(1)
const messages = ref([])

const quickQuestions = [
  { text: '什么是Python变量？', world: 1, level: 'BASIC' },
  { text: '如何理解递归算法？', world: 2, level: 'INTERMEDIATE' },
  { text: 'SQL的JOIN有哪些类型？', world: 3, level: 'INTERMEDIATE' },
  { text: '什么是过拟合？', world: 4, level: 'BASIC' }
]

async function sendQuestion() {
  if (!questionInput.value.trim() || loading.value) return
  
  const question = questionInput.value.trim()
  
  messages.value.push({
    type: 'user',
    content: question
  })
  
  questionInput.value = ''
  scrollToBottom()
  
  loading.value = true
  
  try {
    const res = await request.post('/api/v1/qa/ask', {
      question: question,
      world_id: selectedWorld.value,
      level_code: 'BASIC'
    })
    
    if (res.data.code === 200) {
      const answerData = res.data.data
      
      messages.value.push({
        type: 'ai',
        content: answerData.answer,
        data: answerData
      })
    }
  } catch (error) {
    console.error('提问失败:', error)
    
    messages.value.push({
      type: 'ai',
      content: '抱歉，我暂时无法回答这个问题。请稍后再试，或者尝试重新表述你的问题。',
      data: null
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function askQuickQuestion(q) {
  selectedWorld.value = q.world
  questionInput.value = q.text
  sendQuestion()
}

function scrollToBottom() {
  nextTick(() => {
    if (chatArea.value) {
      chatArea.value.scrollTop = chatArea.value.scrollHeight
    }
  })
}
</script>

<style scoped>
.qa-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  padding: 20px;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  margin-bottom: 25px;
  backdrop-filter: blur(10px);
}

.game-header h2 {
  color: #fff;
  font-size: 24px;
}

.content-area {
  max-width: 1100px;
  margin: 0 auto;
}

.qa-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 160px);
  background: rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  overflow: hidden;
}

.chat-area {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  scroll-behavior: smooth;
}

.welcome-message {
  text-align: center;
  color: #fff;
  padding: 40px 20px;
}

.ai-avatar {
  font-size: 60px;
  margin-bottom: 16px;
}

.welcome-message p {
  font-size: 17px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.quick-questions {
  margin-top: 22px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.message {
  display: flex;
  gap: 14px;
  margin-bottom: 20px;
}

.message.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
  padding: 16px 20px;
  border-radius: 16px;
  line-height: 1.7;
}

.message.user .message-content {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border-top-right-radius: 4px;
}

.message.ai .message-content {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
  border-top-left-radius: 4px;
  border: 1px solid rgba(255, 255, 255, 0.12);
}

.answer-meta {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.markdown-body {
  color: #fff;
  line-height: 1.7;
}
.markdown-body :deep(h3),
.markdown-body :deep(h4) {
  color: #a78bfa;
  margin: 12px 0 6px;
}
.markdown-body :deep(p) {
  margin: 6px 0;
}
.markdown-body :deep(pre) {
  background: rgba(0,0,0,0.4);
  border-radius: 6px;
  padding: 12px;
  overflow-x: auto;
  margin: 8px 0;
}
.markdown-body :deep(code) {
  font-family: monospace;
  font-size: 13px;
  color: #7dd3fc;
}
.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  padding-left: 20px;
  margin: 6px 0;
}
.markdown-body :deep(li) {
  margin: 4px 0;
}

  width: 100%;
  margin-top: 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
}

.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 8px 0;
}

.typing-indicator span {
  width: 10px;
  height: 10px;
  background: rgba(102, 126, 234, 0.6);
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator span:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.input-area {
  display: flex;
  gap: 10px;
  padding: 18px;
  background: rgba(0, 0, 0, 0.2);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.input-area .el-input {
  flex: 1;
}

.input-area :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.08);
  box-shadow: none;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.input-area :deep(.el-input__inner) {
  color: #fff;
}

.input-area :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.45);
}
</style>
