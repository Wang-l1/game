<template>
  <div class="boss-battle-page">
    <div class="game-header">
      <el-button @click="$router.push('/map')">← 逃跑</el-button>
      <h2>⚔️ Boss战</h2>
      <div class="player-stats">
        <span>HP: {{ playerHP }}/{{ maxPlayerHP }}</span>
      </div>
    </div>

    <div class="battle-scene">
      <div class="boss-area">
        <div class="boss-avatar" :class="{ 'shake': isBossHit, 'enraged': bossHP <= bossMaxHP * 0.3 }">
          <img 
            :src="bossImage" 
            :alt="bossData.name"
            class="boss-img"
          />
        </div>
        <div class="boss-info">
          <h3>{{ bossData.name }}</h3>
          <div class="boss-hp-bar">
            <div class="hp-bar-bg">
              <div 
                class="hp-bar-fill" 
                :style="{ width: bossHPPercent + '%' }"
                :class="{ 'low': bossHPPercent < 30 }"
              ></div>
            </div>
            <span class="hp-text">{{ bossHP }} / {{ bossMaxHP }}</span>
          </div>
          <div class="boss-stats">
            <span>攻击: {{ bossData.attack }}</span>
            <span>等级: Lv.{{ bossData.level }}</span>
          </div>
        </div>
      </div>

      <div class="battle-dialogue">
        <div v-if="battleMessages.length > 0" class="dialogue-box">
          <p>{{ battleMessages[battleMessages.length - 1] }}</p>
        </div>
      </div>

      <div class="player-area">
        <div class="player-avatar">
          <img :src="playerImage" alt="玩家" class="player-img" />
        </div>
        <div class="player-hp-bar">
          <div class="hp-bar-bg">
            <div 
              class="hp-bar-fill player" 
              :style="{ width: playerHPPercent + '%' }"
              :class="{ 'low': playerHPPercent < 30 }"
            ></div>
          </div>
          <span class="hp-text">{{ playerHP }} / {{ maxPlayerHP }}</span>
        </div>
      </div>
    </div>

    <div class="question-area" v-if="currentQuestion">
      <div class="question-card">
        <h4>❓ {{ currentQuestion.question }}</h4>
        
        <div v-if="currentQuestion.type === 'choice'" class="options-list">
          <div
            v-for="(option, index) in currentQuestion.options"
            :key="'opt-' + index"
            class="option-item"
            :class="{
              'selected': selectedAnswer === index,
              'correct': showResult && currentQuestion.answer === index,
              'wrong': showResult && selectedAnswer === index && currentQuestion.answer !== index
            }"
            @click="selectOption(index)"
          >
            <span class="option-letter">{{ ['A', 'B', 'C', 'D'][index] }}</span>
            <span>{{ option }}</span>
          </div>
        </div>

        <div v-else class="text-answer">
          <el-input
            v-model="textAnswer"
            type="textarea"
            :rows="3"
            placeholder="输入你的答案..."
          />
        </div>

        <div v-if="showResult" class="result-section">
          <div class="result-box" :class="isCorrect ? 'success' : 'error'">
            <span class="result-icon">{{ isCorrect ? '💥' : '💔' }}</span>
            <span class="result-text">{{ isCorrect ? '攻击成功！' : '攻击失败！' }}</span>
            <span v-if="isCorrect" class="damage-text">-{{ damage }} HP</span>
          </div>
          
          <div v-if="!isCorrect" class="correct-answer">
            <p>正确答案：{{ currentQuestion.answer }}</p>
          </div>
        </div>

        <div class="action-buttons">
          <el-button
            v-if="!showResult"
            type="primary"
            size="large"
            @click="attack"
            :disabled="selectedAnswer === null && !textAnswer"
          >
            ⚔️ 攻击
          </el-button>
          
          <el-button
            v-if="showResult"
            type="primary"
            size="large"
            @click="nextRound"
          >
            {{ battleEnded ? '查看结果' : '继续战斗' }}
          </el-button>
        </div>
      </div>
    </div>

    <div class="battle-result" v-if="battleEnded">
      <div class="result-card" :class="playerWon ? 'victory' : 'defeat'">
        <div class="result-icon">{{ playerWon ? '🏆' : '💀' }}</div>
        <h2>{{ playerWon ? '胜利！' : '战败...' }}</h2>
        
        <div v-if="playerWon" class="rewards">
          <h3>🎁 获得奖励</h3>
          <p>经验值 +{{ bossData.expReward }}</p>
          <p>金币 +{{ bossData.goldReward }}</p>
          <p>解锁：算法山脉</p>
        </div>
        
        <div class="result-actions">
          <el-button 
            v-if="playerWon" 
            type="primary" 
            size="large" 
            @click="$router.push('/map')"
          >
            返回森林
          </el-button>
          <el-button 
            v-else 
            type="danger" 
            size="large" 
            @click="restartBattle"
          >
            🔄 再次挑战
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'

const router = useRouter()

const bossData = {
  name: '循环巨兽',
  avatar: 'Mummy',
  level: 10,
  attack: 20,
  expReward: 100,
  goldReward: 200
}

const bossMaxHP = ref(100)
const bossHP = ref(100)
const maxPlayerHP = ref(100)
const playerHP = ref(100)

const selectedAnswer = ref(null)
const textAnswer = ref('')
const showResult = ref(false)
const isCorrect = ref(false)
const damage = ref(0)
const isBossHit = ref(false)
const battleMessages = ref([])
const battleEnded = ref(false)
const playerWon = ref(false)
const bossAnimation = ref('idle')
const loadingQuestions = ref(false)

// 用户角色
const playerCharacter = ref('1 Snake')
const characterNames = {
  '1 Snake': 'Snake', '2 Hyena': 'Hyena', '3 Scorpio': 'Scorpio',
  '4 Vulture': 'Vulture', '5 Mummy': 'Mummy', '6 Deceased': 'Deceased'
}

const playerImage = computed(() => {
  const folder = playerCharacter.value
  const name = characterNames[folder] || 'Snake'
  return `/assets/characters/${folder}/${name}_idle.png`
})

const bossHPPercent = computed(() => (bossHP.value / bossMaxHP.value) * 100)
const playerHPPercent = computed(() => (playerHP.value / maxPlayerHP.value) * 100)
const bossImage = computed(() => `/assets/characters/5 Mummy/Mummy_${bossAnimation.value}.png`)

const questions = ref([])
const currentQuestionIndex = ref(0)
const currentQuestion = computed(() => questions.value[currentQuestionIndex.value] || null)

watch(bossHP, (newHP) => {
  if (newHP <= 0) bossAnimation.value = 'death'
})

onMounted(async () => {
  // 获取用户角色
  try {
    const res = await request.get('/api/v1/auth/me')
    if (res.data?.data?.selectedCharacter) {
      playerCharacter.value = res.data.data.selectedCharacter
    }
  } catch {}

  // 加载AI动态题目
  await loadBossQuestions()
  battleMessages.value.push('循环巨兽：哈哈哈！你以为学了个for循环就能打败我？')
})

async function loadBossQuestions() {
  loadingQuestions.value = true
  try {
    const res = await request.post('/api/v1/ai/task/advanced', {
      topic: '循环、函数、列表推导式、异常处理',
      playerLevel: 5,
      completedTopics: '变量,条件判断,基础语法'
    })
    if (res.data?.data) {
      const raw = res.data.data
      const parsed = typeof raw === 'string' ? JSON.parse(raw.match(/\[[\s\S]*\]/)?.[0] || '[]') : raw
      if (Array.isArray(parsed) && parsed.length > 0) {
        questions.value = parsed
        return
      }
    }
  } catch {}
  // 降级到默认题目
  questions.value = defaultQuestions
}

const defaultQuestions = [
  { type: 'choice', question: 'for循环与while循环有什么区别？', options: ['没有区别', 'for用于确定次数，while用于条件循环', 'while更快', 'for只能遍历列表'], answer: 1 },
  { type: 'fill', question: 'Python中跳出循环的关键字是______', answer: 'break' },
  { type: 'choice', question: '以下哪个循环会至少执行一次？', options: ['for循环', 'while循环', 'do-while循环', '以上都不是'], answer: 2 },
  { type: 'judge', question: 'range(5)会生成包含5的序列', answer: false },
  { type: 'choice', question: '如何遍历一个字典的所有键值对？', options: ['for k in dict', 'for k, v in dict.items()', 'for v in dict.values()', 'for dict'], answer: 1 }
]

function selectOption(value) {
  if (showResult.value) return
  selectedAnswer.value = value
}

function attack() {
  const userAnswer = textAnswer.value || selectedAnswer.value
  if (userAnswer === null || userAnswer === '') return
  showResult.value = true

  const q = currentQuestion.value
  if (q.type === 'choice') {
    isCorrect.value = userAnswer === q.answer
  } else if (q.type === 'fill') {
    isCorrect.value = String(userAnswer).toLowerCase().trim() === String(q.answer).toLowerCase().trim()
  } else if (q.type === 'judge') {
    const userBool = ['true', '1', '是', '正确', 'yes'].includes(String(userAnswer).toLowerCase())
    isCorrect.value = userBool === q.answer
  }

  if (isCorrect.value) {
    bossAnimation.value = 'hurt'
    damage.value = Math.floor(25 + Math.random() * 20)
    bossHP.value = Math.max(0, bossHP.value - damage.value)
    isBossHit.value = true
    setTimeout(() => { isBossHit.value = false; if (bossHP.value > 0) bossAnimation.value = 'idle' }, 500)
    battleMessages.value.push(`攻击成功，伤害${damage.value}，Boss剩余HP: ${bossHP.value}`)
    if (bossHP.value <= 0) { battleEnded.value = true; playerWon.value = true; battleMessages.value.push('循环巨兽：不可能...我竟然被击败了...') }
  } else {
    bossAnimation.value = 'attack'
    const bossDamage = bossData.attack + Math.floor(Math.random() * 10)
    playerHP.value = Math.max(0, playerHP.value - bossDamage)
    setTimeout(() => { if (bossHP.value > 0) bossAnimation.value = 'idle' }, 500)
    battleMessages.value.push(`攻击失败！Boss反击造成${bossDamage}伤害，你剩余HP: ${playerHP.value}`)
    if (playerHP.value <= 0) { battleEnded.value = true; playerWon.value = false; battleMessages.value.push('你被循环巨兽击败了...') }
  }
}

function nextRound() {
  if (battleEnded.value) {
    if (playerWon.value) router.push('/map')
    return
  }
  selectedAnswer.value = null
  textAnswer.value = ''
  showResult.value = false
  isCorrect.value = false
  damage.value = 0
  currentQuestionIndex.value = (currentQuestionIndex.value + 1) % questions.value.length
  battleMessages.value.push('循环巨兽：再来！')
}

function restartBattle() {
  bossHP.value = bossMaxHP.value
  playerHP.value = maxPlayerHP.value
  battleEnded.value = false
  playerWon.value = false
  currentQuestionIndex.value = 0
  selectedAnswer.value = null
  textAnswer.value = ''
  showResult.value = false
  bossAnimation.value = 'idle'
  battleMessages.value = ['循环巨兽：哈哈哈！你还敢回来？']
}
</script>

<style scoped>
.boss-battle-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a0a2e 0%, #16162e 50%, #0d0d1a 100%);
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
}

.game-header h2 {
  color: #fff;
  font-size: 24px;
}

.player-stats span {
  background: rgba(220, 53, 69, 0.3);
  padding: 5px 15px;
  border-radius: 20px;
  color: #fff;
}

.battle-scene {
  max-width: 800px;
  margin: 0 auto;
}

.boss-area {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px;
  padding: 30px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  margin-bottom: 20px;
}

.boss-avatar {
  transition: all 0.3s ease;
}

.boss-img {
  width: 120px;
  height: 120px;
  object-fit: contain;
  image-rendering: pixelated;
}

.boss-avatar.shake {
  animation: shake 0.5s ease-in-out;
}

.boss-avatar.enraged {
  animation: enrage 0.5s infinite;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}

@keyframes enrage {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.boss-info {
  flex: 1;
}

.boss-info h3 {
  color: #ff6b6b;
  font-size: 28px;
  margin-bottom: 10px;
}

.boss-hp-bar, .player-hp-bar {
  margin-bottom: 10px;
}

.hp-bar-bg {
  height: 25px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  overflow: hidden;
}

.hp-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #85ce61);
  transition: width 0.5s ease;
}

.hp-bar-fill.low {
  background: linear-gradient(90deg, #e6a23c, #f56c6c);
}

.hp-bar-fill.player {
  background: linear-gradient(90deg, #409eff, #667eea);
}

.hp-text {
  display: block;
  text-align: center;
  color: #fff;
  font-size: 14px;
  margin-top: 5px;
}

.boss-stats {
  display: flex;
  gap: 20px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
}

.battle-dialogue {
  text-align: center;
  margin-bottom: 20px;
}

.dialogue-box {
  background: rgba(0, 0, 0, 0.5);
  padding: 15px 30px;
  border-radius: 12px;
  display: inline-block;
}

.dialogue-box p {
  color: #fff;
  font-size: 16px;
  margin: 0;
}

.player-area {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  margin-bottom: 30px;
}

.player-avatar {
  width: 80px;
  height: 80px;
}

.player-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  image-rendering: pixelated;
}

.question-area {
  max-width: 600px;
  margin: 0 auto;
}

.question-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 25px;
  color: #fff;
}

.question-card h4 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #fff;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.option-item:hover {
  background: rgba(102, 126, 234, 0.2);
}

.option-item.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.2);
}

.option-item.correct {
  border-color: #67c23a;
  background: rgba(103, 194, 58, 0.2);
}

.option-item.wrong {
  border-color: #f56c6c;
  background: rgba(245, 108, 108, 0.2);
}

.option-letter {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

.text-answer {
  margin-bottom: 20px;
}

.text-answer :deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: #fff;
}

.result-section {
  margin-bottom: 20px;
}

.result-box {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
  padding: 15px;
  border-radius: 12px;
  margin-bottom: 15px;
}

.result-box.success {
  background: rgba(103, 194, 58, 0.2);
  border: 1px solid #67c23a;
}

.result-box.error {
  background: rgba(245, 108, 108, 0.2);
  border: 1px solid #f56c6c;
}

.result-icon {
  font-size: 28px;
}

.result-text {
  font-weight: bold;
  color: #fff;
}

.damage-text {
  color: #ff6b6b;
  font-weight: bold;
}

.correct-answer {
  background: rgba(255, 255, 255, 0.05);
  padding: 12px;
  border-radius: 8px;
}

.correct-answer p {
  margin: 0;
  color: #67c23a;
}

.action-buttons {
  display: flex;
  justify-content: center;
}

.action-buttons .el-button {
  font-size: 16px;
  padding: 12px 30px;
}

.battle-result {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.result-card {
  background: linear-gradient(135deg, #2d3748 0%, #1a202c 100%);
  border-radius: 20px;
  padding: 40px;
  text-align: center;
  max-width: 400px;
  width: 90%;
  border: 2px solid;
}

.result-card.victory {
  border-color: #67c23a;
}

.result-card.defeat {
  border-color: #f56c6c;
}

.result-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.result-card h2 {
  color: #fff;
  font-size: 32px;
  margin-bottom: 20px;
}

.rewards {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 25px;
}

.rewards h3 {
  color: #67c23a;
  margin-bottom: 15px;
}

.rewards p {
  color: #fff;
  margin: 8px 0;
}

.result-actions .el-button {
  font-size: 18px;
  padding: 12px 40px;
}
</style>