<template>
  <div class="learning-page">
    <div class="game-header">
      <el-button @click="$router.back()">← 返回</el-button>
      <h2>{{ levelData?.name || '学习挑战' }}</h2>
      <div class="timer" v-if="isQuizActive">
        ⏱️ {{ formatTime(elapsedTime) }}
      </div>
    </div>

    <div v-loading="loading" class="content-area">
      <div v-if="!quizStarted && !quizCompleted" class="start-section">
        <div class="level-intro">
          <h3>📖 等级介绍</h3>
          <div v-if="storyContent" class="npc-dialogue-box">
            <p><strong>{{ storyContent.npc }}：</strong></p>
            <p>{{ storyContent.content }}</p>
          </div>
          
          <div class="knowledge-points" v-if="knowledgePoints.length > 0">
            <h4>📚 本等级知识点</h4>
            <el-tag
              v-for="(kp, kpIndex) in knowledgePoints"
              :key="'kp-' + kp.id + '-' + kpIndex"
              type="primary"
              effect="dark"
              style="margin: 5px"
            >
              {{ kp.name }}
            </el-tag>
          </div>
          
          <div class="challenge-info">
            <p>🎯 通过分数: {{ levelData?.pass_score || 60 }}分</p>
            <p>✅ 正确率要求: {{ (levelData?.pass_correct_rate || 0.6) * 100 }}%</p>
          </div>
          
          <el-button
            type="primary"
            size="large"
            class="start-btn"
            @click="startChallenge"
          >
            🚀 开始挑战
          </el-button>
        </div>
      </div>

      <div v-if="quizStarted && !quizCompleted" class="quiz-section">
        <div class="question-container">
          <div class="progress-bar">
            <span>题目 {{ currentQuestionIndex + 1 }} / {{ questions.length }}</span>
            <el-progress
              :percentage="(currentQuestionIndex / questions.length) * 100"
              :stroke-width="10"
              color="#667eea"
            />
          </div>

          <div v-if="currentQuestion" class="question-card">
            <h3>{{ currentQuestion.question }}</h3>
            
            <div v-if="currentQuestion.type === 'choice'" class="options-list">
              <div
                v-for="(option, optIndex) in currentQuestion.options"
                :key="'opt-' + optIndex"
                class="option-item"
                :class="{
                  'selected': selectedAnswer === optIndex,
                  'correct': showResult && currentQuestion.answer === optIndex,
                  'wrong': showResult && selectedAnswer === optIndex && currentQuestion.answer !== optIndex
                }"
                @click="selectOption(optIndex)"
              >
                <span class="option-letter">{{ ['A', 'B', 'C', 'D'][optIndex] }}</span>
                <span>{{ option }}</span>
              </div>
            </div>
            
            <div v-else-if="currentQuestion.type === 'judge'" class="options-list">
              <div
                class="option-item"
                :class="{ 'selected': selectedAnswer === true, 'correct': showResult && currentQuestion.answer === true, 'wrong': showResult && selectedAnswer === true && currentQuestion.answer !== true }"
                @click="selectOption(true)"
              >
                ✅ 正确
              </div>
              <div
                class="option-item"
                :class="{ 'selected': selectedAnswer === false, 'correct': showResult && currentQuestion.answer === false, 'wrong': showResult && selectedAnswer === false && currentQuestion.answer !== false }"
                @click="selectOption(false)"
              >
                ❌ 错误
              </div>
            </div>
            
            <div v-else class="text-answer">
              <el-input
                v-model="textAnswer"
                type="textarea"
                :rows="4"
                placeholder="请输入你的答案..."
              />
            </div>

            <div v-if="showResult" class="result-section">
              <el-alert
                :title="answerResult?.feedback || ''"
                :type="answerResult?.is_correct ? 'success' : 'error'"
                show-icon
                :closable="false"
              />
              
              <p v-if="!answerResult?.is_correct" class="correct-answer">
                正确答案：{{ currentQuestion.answer }}
              </p>
            </div>

            <div class="action-buttons">
              <el-button
                v-if="!showResult"
                type="primary"
                size="large"
                @click="submitAnswer"
                :disabled="selectedAnswer === null && !textAnswer"
              >
                提交答案
              </el-button>
              
              <el-button
                v-if="showResult"
                type="primary"
                size="large"
                @click="nextQuestion"
              >
                {{ currentQuestionIndex < questions.length - 1 ? '下一题 →' : '查看结果' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="quizCompleted" class="result-section">
        <div class="result-card">
          <div class="celebration-icon">🎉</div>
          <h2>� 恭喜通关！🎊</h2>
          <p class="congratulation-text">你成功完成了 {{ levelData?.name }} 的挑战！</p>
          
          <div class="score-display">
            <div class="final-score">{{ totalScore }}</div>
            <div class="max-score">/ {{ maxPossibleScore }} 分</div>
          </div>
          
          <div class="stats-grid">
            <div class="stat-item">
              <span class="stat-value">{{ correctCount }}</span>
              <span class="stat-label">正确数</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ questions.length - correctCount }}</span>
              <span class="stat-label">错误数</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ correctRate }}%</span>
              <span class="stat-label">正确率</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ formatTime(elapsedTime) }}</span>
              <span class="stat-label">用时</span>
            </div>
          </div>
          
          <div class="reward-info" v-if="rewards">
            <h3>🎁 获得奖励</h3>
            <div class="reward-grid">
              <div class="reward-item">
                <span class="reward-icon">⭐</span>
                <span class="reward-value">+{{ rewards.exp_gained }}</span>
                <span class="reward-label">经验值</span>
              </div>
              <div class="reward-item">
                <span class="reward-icon">💰</span>
                <span class="reward-value">+{{ rewards.points_gained }}</span>
                <span class="reward-label">金币</span>
              </div>
            </div>
            
            <div v-if="rewards.items && rewards.items.length > 0" class="items-section">
              <h4>✨ 获取道具</h4>
              <div class="items-grid">
                <div v-for="(item, index) in rewards.items" :key="index" class="item-card">
                  <span class="item-icon">{{ item.icon }}</span>
                  <div class="item-info">
                    <span class="item-name">{{ item.name }}</span>
                    <span class="item-desc">{{ item.description }}</span>
                  </div>
                </div>
              </div>
            </div>
            
            <div v-if="rewards.messages" class="messages">
              <p v-for="(msg, msgIndex) in rewards.messages" :key="'msg-' + msgIndex" class="message">✨ {{ msg }}</p>
            </div>
          </div>
          
          <div class="result-actions">
            <el-button type="primary" size="large" @click="$router.push('/map')">
              🗺️ 返回森林地图
            </el-button>
            <el-button size="large" @click="retryChallenge">
              🔄 再次挑战
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'

const route = useRoute()
const router = useRouter()

const worldId = parseInt(route.params.worldId)
const levelId = parseInt(route.params.levelId)

const loading = ref(false)
const levelData = ref(null)
const knowledgePoints = ref([])
const storyContent = ref(null)

const quizStarted = ref(false)
const quizCompleted = ref(false)
const questions = ref([])
const currentQuestionIndex = ref(0)
const selectedAnswer = ref(null)
const textAnswer = ref('')
const showResult = ref(false)
const answerResult = ref(null)

const answers = ref([])
const timerInterval = ref(null)
const elapsedTime = ref(0)

const rewards = ref(null)

const currentQuestion = computed(() => questions.value[currentQuestionIndex.value] || null)

const totalScore = computed(() => answers.value.reduce((sum, a) => sum + (a.score || 0), 0))
const maxPossibleScore = computed(() => questions.value.reduce((sum, q) => sum + (q.score || 20), 0))
const correctCount = computed(() => answers.value.filter(a => a.is_correct).length)
const correctRate = computed(() => {
  if (!answers.value.length) return 0
  return Math.round((correctCount.value / answers.value.length) * 100)
})

function formatTime(seconds) {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

async function fetchLevelData() {
  loading.value = true
  
  try {
    const [levelRes, storyRes] = await Promise.all([
      request.get(`/api/v1/worlds/${worldId}/levels/${levelId}`),
      request.post('/api/v1/story/content', {
        world_id: worldId,
        level_code: levelData.value?.level_code || '',
        context: 'level_intro'
      })
    ])
    
    if (levelRes.data.code === 200) {
      levelData.value = levelRes.data.data
      knowledgePoints.value = levelRes.data.data.knowledge_points || []
      
      const storyResponse = await request.post('/api/v1/story/content', {
        world_id: worldId,
        level_code: levelData.value.level_code,
        context: 'level_intro'
      })
      
      if (storyResponse.data.code === 200) {
        storyContent.value = storyResponse.data.data
      }
    }
  } catch (error) {
    console.error('获取等级数据失败:', error)
  } finally {
    loading.value = false
  }
}

async function startChallenge() {
  try {
    await request.post('/api/v1/learning/level/start', {
      world_id: worldId,
      level_id: levelId
    })
    
    const res = await request.post('/api/v1/learning/questions/generate', {
      world_id: worldId,
      level_code: levelData.value?.level_code || 'BASIC',
      count: 5
    })
    
    if (res.data.code === 200) {
      const rawQuestions = res.data.data
      if (!Array.isArray(rawQuestions)) {
        console.error('题目数据格式错误，期望数组:', rawQuestions)
        return
      }
      
      questions.value = rawQuestions.map(q => {
        const options = q.options
        const normalizedOptions = Array.isArray(options) 
          ? options 
          : (typeof options === 'object' && options !== null 
              ? Object.values(options) 
              : [])
        
        return {
          ...q,
          options: normalizedOptions,
          world_id: worldId,
          level_id: levelId
        }
      })
      quizStarted.value = true
      
      startTimer()
    }
  } catch (error) {
    console.error('生成题目失败:', error)
  }
}

function startTimer() {
  elapsedTime.value = 0
  timerInterval.value = setInterval(() => {
    elapsedTime.value++
  }, 1000)
}

function selectOption(value) {
  if (showResult.value) return
  selectedAnswer.value = value
}

async function submitAnswer() {
  const userAnswer = textAnswer.value || selectedAnswer.value
  
  if (userAnswer === null || userAnswer === '') return
  
  try {
    const res = await request.post('/api/v1/learning/questions/submit', {
      question: currentQuestion.value,
      user_answer: userAnswer
    })
    
    if (res.data.code === 200) {
      answerResult.value = res.data.data
      showResult.value = true
      
      answers.value.push({
        ...res.data.data,
        question: currentQuestion.value.question
      })
    }
  } catch (error) {
    console.error('提交答案失败:', error)
  }
}

function nextQuestion() {
  if (currentQuestionIndex.value < questions.value.length - 1) {
    currentQuestionIndex.value++
    selectedAnswer.value = null
    textAnswer.value = ''
    showResult.value = false
    answerResult.value = null
  } else {
    completeChallenge()
  }
}

async function completeChallenge() {
  stopTimer()
  
  try {
    const res = await request.post('/api/v1/learning/level/clear', {
      world_id: worldId,
      level_id: levelId,
      final_score: totalScore.value,
      correct_rate: correctRate.value / 100
    })
    
    if (res.data.code === 200) {
      rewards.value = res.data.data.rewards
      quizCompleted.value = true
    }
  } catch (error) {
    console.error('提交通关结果失败:', error)
    quizCompleted.value = true
  }
}

function stopTimer() {
  if (timerInterval.value) {
    clearInterval(timerInterval.value)
    timerInterval.value = null
  }
}

function retryChallenge() {
  quizStarted.value = false
  quizCompleted.value = false
  questions.value = []
  currentQuestionIndex.value = 0
  selectedAnswer.value = null
  textAnswer.value = ''
  showResult.value = false
  answerResult.value = null
  answers.value = []
  rewards.value = null
  elapsedTime.value = 0
}

onMounted(() => {
  fetchLevelData()
})

onUnmounted(() => {
  stopTimer()
})
</script>

<style scoped>
.learning-page {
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

.timer {
  color: #ffd700;
  font-size: 22px;
  font-weight: bold;
  font-family: monospace;
}

.content-area {
  max-width: 900px;
  margin: 0 auto;
}

.start-section,
.result-section {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 40px;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.level-intro h3 {
  color: #ffd700;
  font-size: 26px;
  margin-bottom: 20px;
}

.npc-dialogue-box {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15), rgba(118, 75, 162, 0.15));
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 25px;
  border-left: 4px solid #667eea;
  color: #fff;
  line-height: 1.8;
}

.knowledge-points {
  margin-bottom: 25px;
}

.knowledge-points h4 {
  color: #fff;
  margin-bottom: 12px;
  font-size: 18px;
}

.challenge-info {
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 30px;
  font-size: 16px;
}

.challenge-info p {
  margin-bottom: 8px;
}

.start-btn {
  width: 300px;
  height: 55px;
  font-size: 20px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  display: block;
  margin: 0 auto;
}

.quiz-section .progress-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  color: #fff;
  flex: 1;
}

.progress-bar span {
  font-size: 16px;
  font-weight: bold;
  margin-right: 20px;
  white-space: nowrap;
}

.progress-bar .el-progress {
  flex: 1;
}

.question-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 35px;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.question-card h3 {
  color: #fff;
  font-size: 21px;
  margin-bottom: 28px;
  line-height: 1.5;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 28px;
}

.option-item {
  padding: 18px 22px;
  background: rgba(255, 255, 255, 0.06);
  border: 2px solid rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #fff;
  font-size: 17px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.option-item:hover:not(.correct):not(.wrong) {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
}

.option-item.selected {
  background: rgba(102, 126, 234, 0.3);
  border-color: #667eea;
}

.option-item.correct {
  background: rgba(103, 194, 58, 0.2);
  border-color: #67c23a;
}

.option-item.wrong {
  background: rgba(245, 108, 108, 0.2);
  border-color: #f56c6c;
}

.option-letter {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  flex-shrink: 0;
}

.text-answer {
  margin-bottom: 28px;
}

.text-answer :deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
  font-size: 16px;
}

.result-section .result-section {
  margin-top: 20px;
}

.correct-answer {
  color: #67c23a;
  font-size: 16px;
  margin-top: 12px;
  padding: 12px;
  background: rgba(103, 194, 58, 0.1);
  border-radius: 8px;
}

.action-buttons {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.result-card {
  text-align: center;
}

.celebration-icon {
  font-size: 80px;
  margin-bottom: 20px;
  animation: bounce 1s ease infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

.congratulation-text {
  color: rgba(255, 255, 255, 0.8);
  font-size: 18px;
  margin-bottom: 30px;
}

.result-card h2 {
  color: #ffd700;
  font-size: 36px;
  margin-bottom: 15px;
  text-shadow: 0 0 20px rgba(255, 215, 0, 0.5);
}

.score-display {
  margin-bottom: 35px;
}

.final-score {
  font-size: 72px;
  font-weight: bold;
  color: #667eea;
  text-shadow: 0 4px 15px rgba(102, 126, 234, 0.5);
}

.max-score {
  font-size: 28px;
  color: rgba(255, 255, 255, 0.6);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 35px;
}

.stat-item {
  background: rgba(255, 255, 255, 0.08);
  padding: 20px;
  border-radius: 12px;
}

.stat-value {
  display: block;
  font-size: 32px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 6px;
}

.stat-label {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
}

.reward-info {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(251, 146, 60, 0.15));
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 30px;
  border: 1px solid rgba(245, 158, 11, 0.3);
}

.reward-grid {
  display: flex;
  gap: 30px;
  justify-content: center;
  margin-bottom: 20px;
}

.reward-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.reward-icon {
  font-size: 32px;
}

.reward-value {
  font-size: 28px;
  font-weight: bold;
  color: #f59e0b;
}

.reward-label {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
}

.items-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.items-section h4 {
  color: #f59e0b;
  font-size: 18px;
  margin-bottom: 15px;
}

.items-grid {
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
}

.item-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.1);
  padding: 12px 20px;
  border-radius: 10px;
  border: 1px solid rgba(255, 215, 0, 0.3);
}

.item-icon {
  font-size: 32px;
}

.item-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.item-name {
  color: #ffd700;
  font-weight: bold;
  font-size: 15px;
}

.item-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
}

.reward-info h3 {
  color: #f59e0b;
  margin-bottom: 15px;
  font-size: 20px;
}

.reward-info p {
  color: #fff;
  font-size: 16px;
  margin-bottom: 6px;
}

.messages {
  margin-top: 12px;
}

.message {
  color: #f59e0b;
  font-size: 14px;
  margin-bottom: 5px;
}

.result-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}
</style>
