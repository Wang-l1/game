<template>
  <div class="arena-battle" :class="'theme-' + battleTheme">
    <!-- 动态战斗背景 -->
    <div class="battle-bg">
      <div class="bg-layer bg-gradient"></div>
      <div class="bg-layer bg-main"></div>
      <div class="bg-layer bg-grid"></div>
      <div class="floating-particles">
        <span v-for="i in 30" :key="i" class="code-particle" :style="getParticleStyle(i)">{{ getRandomCode() }}</span>
      </div>
      <div class="magic-particles">
        <div v-for="i in 15" :key="'magic-' + i" class="magic-particle" :style="getMagicParticleStyle(i)"></div>
      </div>
    </div>

    <!-- 顶部状态栏 -->
    <div class="status-bar">
      <div class="player-status">
        <div class="avatar-small">
          <img :src="heroPortrait" />
        </div>
        <div class="status-info">
          <div class="player-name">{{ heroName }}</div>
          <div class="hp-bar">
            <div class="hp-fill player" :style="{ width: playerHPPercent + '%' }"></div>
            <span class="hp-text">{{ playerHP }} / {{ maxPlayerHP }}</span>
          </div>
          <div class="player-stats">
            <span class="stat">⚔️ {{ heroAttack }}</span>
            <span class="stat">🛡️ {{ heroDefense }}</span>
            <span class="stat">⚡ {{ heroCritRate }}%</span>
          </div>
        </div>
      </div>

      <div class="battle-round">
        <div class="round-label">第 {{ currentRound }} 回合</div>
        <div class="combo-display" v-if="comboCount > 1">
          <span class="combo-num">{{ comboCount }}</span>
          <span class="combo-text">连击!</span>
        </div>
      </div>

      <div class="enemy-status">
        <div class="status-info right">
          <div class="enemy-name">{{ enemyName }}</div>
          <div class="hp-bar">
            <div class="hp-fill enemy" :style="{ width: enemyHPPercent + '%' }"></div>
            <span class="hp-text">{{ enemyHP }} / {{ maxEnemyHP }}</span>
          </div>
          <div class="enemy-stats">
            <span class="stat">等级 {{ enemyLevel }}</span>
            <span class="stat danger">攻击 {{ enemyAttack }}</span>
          </div>
        </div>
        <div class="avatar-small enemy">
          <img :src="enemyPortrait" />
        </div>
      </div>
    </div>

    <!-- 战斗动画区 -->
    <div class="battle-arena">
      <div class="character player-char" :class="playerAnimClass">
        <img :src="heroPortrait" class="char-sprite" />
        <transition name="damage">
          <span v-if="playerDamageText" class="damage-text player">{{ playerDamageText }}</span>
        </transition>
      </div>

      <div class="battle-center">
        <transition name="battle-effect">
          <div v-if="battleEffect" class="battle-effect" :class="battleEffect.type">
            <span>{{ battleEffect.text }}</span>
          </div>
        </transition>
        <transition name="dialogue">
          <div v-if="battleDialogue" class="battle-dialogue">
            <span>{{ battleDialogue }}</span>
          </div>
        </transition>
      </div>

      <div class="character enemy-char" :class="enemyAnimClass">
        <img :src="enemyPortrait" class="char-sprite" />
        <transition name="damage">
          <span v-if="enemyDamageText" class="damage-text enemy">{{ enemyDamageText }}</span>
        </transition>
      </div>
    </div>

    <!-- AI 导师对话区 -->
    <div class="ai-companion-panel">
      <div class="ai-avatar">🤖</div>
      <div class="ai-dialogue">
        <div class="ai-header">
          <span class="ai-name">PyMaster AI 导师</span>
          <button class="ask-btn" @click="askAIQuestion">💬 请教</button>
        </div>
        <p class="ai-text">{{ currentAIHint }}</p>
        <div class="ai-actions">
          <button class="mini-btn" @click="getHint">💡 提示</button>
          <button class="mini-btn" @click="getStrategy">🎯 策略</button>
          <button class="mini-btn" @click="getExplanation">📖 讲解</button>
        </div>
      </div>
    </div>

    <!-- 题目战斗区 -->
    <div class="question-panel" v-if="currentQuestion && !battleEnded">
      <div class="question-header">
        <div class="question-type">
          <span class="type-icon">📝</span>
          <span>{{ getQuestionTypeText() }}</span>
        </div>
        <div class="time-limit" v-if="timeLimit > 0">
          <span class="timer">⏱️ {{ timeRemaining }}s</span>
        </div>
      </div>

      <div class="question-content">
        <p class="question-text">{{ currentQuestion.text }}</p>
        <div v-if="currentQuestion.code" class="code-block">
          <pre>{{ currentQuestion.code }}</pre>
        </div>
      </div>

      <div class="options-area" v-if="currentQuestion.type === 'choice'">
        <button
          v-for="(option, index) in currentQuestion.options"
          :key="index"
          class="option-btn"
          :class="{
            selected: selectedOption === index,
            correct: showResult && index === currentQuestion.answer,
            wrong: showResult && selectedOption === index && index !== currentQuestion.answer,
            disabled: showResult
          }"
          :disabled="showResult"
          @click="selectOption(index)"
        >
          <span class="option-letter">{{ 'ABCD'[index] }}</span>
          <span class="option-text">{{ option }}</span>
        </button>
      </div>

      <div class="fill-answer" v-if="currentQuestion.type === 'fill'">
        <input
          v-model="fillAnswer"
          class="fill-input"
          placeholder="输入答案..."
          :disabled="showResult"
          @keyup.enter="submitAnswer"
        />
      </div>

      <div class="result-panel" v-if="showResult">
        <div class="result-display" :class="lastAnswerCorrect ? 'success' : 'error'">
          <div class="result-icon">{{ lastAnswerCorrect ? '✅' : '❌' }}</div>
          <div class="result-text">{{ lastAnswerCorrect ? '攻击成功!' : '攻击失败!' }}</div>
          <div class="result-damage">{{ lastAnswerCorrect ? `造成 ${lastDamage} 点伤害` : `受到 ${lastDamage} 点伤害` }}</div>
        </div>
        <div class="explanation-panel" v-if="currentQuestion.explanation">
          <div class="explanation-title">📚 解析</div>
          <p class="explanation-text">{{ currentQuestion.explanation }}</p>
        </div>
        <button class="next-btn" @click="nextRound">
          {{ battleEnded ? '查看战斗结果' : '下一回合 →' }}
        </button>
      </div>

      <div class="battle-actions" v-if="!showResult">
        <button class="action-btn attack-btn" @click="submitAnswer">
          <span class="btn-icon">⚔️</span>
          <span>发动代码攻击</span>
        </button>
      </div>
    </div>

    <!-- 战斗结束界面 -->
    <transition name="result">
      <div v-if="battleEnded" class="result-overlay">
        <div class="result-modal" :class="battleWon ? 'victory' : 'defeat'">
          <div class="result-content">
            <div class="result-icon">{{ battleWon ? '🏆' : '💀' }}</div>
            <h2 class="result-title">{{ battleWon ? '胜利!' : '战败...' }}</h2>
            <p class="result-subtitle">{{ battleWon ? '你击败了 ' + enemyName : enemyName + ' 击败了你' }}</p>

            <div class="battle-stats">
              <div class="stat-row"><span>⚔️ 总伤害</span><span>{{ totalDamage }}</span></div>
              <div class="stat-row"><span>🔥 最高连击</span><span>{{ maxCombo }}</span></div>
              <div class="stat-row"><span>⏱️ 用时</span><span>{{ battleTime }}回合</span></div>
            </div>

            <div v-if="battleWon" class="rewards-section">
              <h3>🎁 战斗奖励</h3>
              <div class="rewards">
                <div class="reward-item"><span>经验值</span><span class="reward-value">+{{ expReward }}</span></div>
                <div class="reward-item"><span>金币</span><span class="reward-value">+{{ goldReward }}</span></div>
              </div>
            </div>

            <div class="ai-feedback">
              <h3>🤖 AI 导师评价</h3>
              <p>{{ aiFeedback }}</p>
            </div>

            <div class="result-actions">
              <button class="result-btn primary" @click="backToMap">返回森林</button>
              <button class="result-btn secondary" @click="restartBattle">再次挑战</button>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- AI 对话弹窗 -->
    <transition name="modal">
      <div v-if="showAIModal" class="ai-modal" @click.self="closeAIModal">
        <div class="ai-modal-content">
          <div class="modal-header">
            <h3>🤖 {{ aiModalTitle }}</h3>
            <button class="close-btn" @click="closeAIModal">×</button>
          </div>
          <div class="modal-body">
            <p>{{ aiModalContent }}</p>
          </div>
          <div class="modal-footer">
            <button class="modal-btn" @click="closeAIModal">明白了</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { audioManager } from '../utils/audioManager'

const route = useRoute()
const router = useRouter()

// 从路由参数获取数据
const heroId = ref(parseInt(route.query.hero_id) || 1)
const heroName = ref(route.query.hero_name || '火花')
const heroElement = ref(route.query.hero_element || 'fire')
const enemyName = ref(route.query.boss_name || '混沌守卫·Null')
const enemyElement = ref(route.query.boss_element || 'dark')
const chapterName = ref(route.query.chapter || '迷雾森林')
const difficulty = ref(parseInt(route.query.difficulty) || 2)

// 英雄属性（从路由参数获取）
const heroAttack = ref(parseInt(route.query.hero_attack) || 40)
const heroDefense = ref(parseInt(route.query.hero_defense) || 20)
const heroCritRate = ref(25)
const maxPlayerHP = ref(parseInt(route.query.hero_hp) || 150)
const playerHP = ref(parseInt(route.query.hero_hp) || 150)

// 敌人属性
const enemyLevel = ref(3 + difficulty.value * 2)
const enemyAttack = ref(Math.round(20 * (1 + difficulty.value * 0.2)))
const maxEnemyHP = ref(Math.round(150 * (1 + difficulty.value * 0.3)))
const enemyHP = ref(maxEnemyHP.value)

// 战斗状态
const currentRound = ref(1)
const comboCount = ref(0)
const maxCombo = ref(0)
const totalDamage = ref(0)
const battleTime = ref(0)
const showResult = ref(false)
const lastAnswerCorrect = ref(false)
const lastDamage = ref(0)
const battleEnded = ref(false)
const battleWon = ref(false)
const expReward = ref(80 + difficulty.value * 50)
const goldReward = ref(30 + difficulty.value * 30)

// 属性相克加成
const elementBonus = computed(() => {
  const advantages = {
    fire: ['grass', 'ice'],
    water: ['fire', 'earth'],
    grass: ['water', 'earth'],
    electric: ['water', 'flying'],
    dark: ['psychic', 'ghost'],
    light: ['dark', 'evil']
  }
  if (advantages[heroElement.value]?.includes(enemyElement.value)) {
    return 1.25
  }
  if (advantages[enemyElement.value]?.includes(heroElement.value)) {
    return 0.75
  }
  return 1
})

// 题目状态
const questions = ref([])
const currentQuestionIndex = ref(0)
const selectedOption = ref(null)
const fillAnswer = ref('')

// AI 状态
const currentAIHint = ref('')
const aiFeedback = ref('')
const showAIModal = ref(false)
const aiModalTitle = ref('')
const aiModalContent = ref('')

// 动画状态
const playerAnimClass = ref('')
const enemyAnimClass = ref('')
const playerDamageText = ref('')
const enemyDamageText = ref('')
const battleEffect = ref(null)
const battleDialogue = ref('')

// 限时系统
const timeLimit = ref(25)
const timeRemaining = ref(25)
let timeInterval = null

// 战斗主题
const battleTheme = computed(() => {
  const themes = ['forest', 'ruins', 'tower', 'abyss', 'temple']
  const chapterIndex = parseInt(chapterName.value.replace(/[^0-9]/g, '')) || 1
  return themes[chapterIndex - 1] || 'forest'
})

// 英雄头像
const heroPortrait = computed(() => {
  const portraits = {
    1: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cute%20fire%20pet%20spark%20character%20from%20pokemon%20style%20game%202D%20pixel%20art%20flame%20effects&image_size=square',
    2: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cute%20water%20pet%20blue%20character%20from%20pokemon%20style%20game%202D%20pixel%20art%20water%20effects&image_size=square',
    3: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cute%20grass%20pet%20cat%20character%20from%20pokemon%20style%20game%202D%20pixel%20art%20green%20leaves&image_size=square',
    4: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cute%20electric%20sheep%20pet%20character%20from%20pokemon%20style%20game%202D%20pixel%20art%20lightning%20effects&image_size=square',
    5: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cute%20dark%20shadow%20pet%20character%20from%20pokemon%20style%20game%202D%20pixel%20art%20purple%20shadow%20effects&image_size=square',
    6: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=cute%20holy%20light%20angel%20pet%20character%20from%20pokemon%20style%20game%202D%20pixel%20art%20golden%20light%20effects&image_size=square'
  }
  return portraits[heroId.value] || portraits[1]
})

// 敌人头像
const enemyPortrait = computed(() => {
  const portraits = {
    fire: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=fire%20monster%20boss%20character%20game%20enemy%20pixel%20art%20dark%20flames&image_size=square',
    dark: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=dark%20monster%20boss%20null%20void%20character%20game%20enemy%20pixel%20art&image_size=square',
    electric: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=mechanical%20gear%20robot%20boss%20character%20game%20enemy%20pixel%20art%20steampunk&image_size=square',
    light: 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=holy%20judge%20boss%20character%20game%20enemy%20pixel%20art%20golden%20armor&image_size=square'
  }
  return portraits[enemyElement.value] || portraits.dark
})

const playerHPPercent = computed(() => Math.max(0, (playerHP.value / maxPlayerHP.value) * 100))
const enemyHPPercent = computed(() => Math.max(0, (enemyHP.value / maxEnemyHP.value) * 100))

function getRandomCode() {
  const codes = ['def', 'for', 'if', 'return', 'while', 'class', 'import', 'print', 'list', 'dict']
  return codes[Math.floor(Math.random() * codes.length)]
}

function getParticleStyle(i) {
  return {
    left: Math.random() * 100 + '%',
    animationDelay: Math.random() * 3 + 's',
    animationDuration: (3 + Math.random() * 4) + 's',
    fontSize: (10 + Math.random() * 10) + 'px',
    color: getRandomParticleColor()
  }
}

function getMagicParticleStyle(i) {
  const colors = ['#ff6b35', '#4ecdc4', '#67c23a', '#ffd93d', '#6c5ce7', '#fff3cd', '#f56c6c', '#a78bfa']
  return {
    left: Math.random() * 100 + '%',
    top: Math.random() * 100 + '%',
    background: colors[i % colors.length],
    animationDelay: Math.random() * 5 + 's',
    animationDuration: (4 + Math.random() * 4) + 's',
    width: (8 + Math.random() * 12) + 'px',
    height: (8 + Math.random() * 12) + 'px'
  }
}

function getRandomParticleColor() {
  const colors = ['#67c23a', '#4ecdc4', '#ffd93d', '#a78bfa', '#ff6b35']
  return colors[Math.floor(Math.random() * colors.length)]
}

function getQuestionTypeText() {
  if (!currentQuestion.value) return '编程题'
  const types = { choice: '选择题', fill: '填空题', judge: '判断题' }
  return types[currentQuestion.value.type] || '编程题'
}

const currentQuestion = computed(() => questions.value[currentQuestionIndex.value])

onMounted(async () => {
  await loadQuestions()
  loadAIHint()
  startTimer()
  
  // 播放开场音效
  audioManager.playSwitch()
  
  setTimeout(() => {
    battleDialogue.value = `${enemyName.value}: 来挑战我吗，训练师？`
    setTimeout(() => battleDialogue.value = '', 3000)
  }, 500)
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
})

async function loadQuestions() {
  // 根据难度和章节生成不同难度的题目
  const questionPool = [
    {
      type: 'choice',
      text: '以下哪种方式可以正确创建一个包含1到5的列表？',
      options: ['list(1, 2, 3, 4, 5)', '[1, 2, 3, 4, 5]', '{1, 2, 3, 4, 5}', 'range(1-5)'],
      answer: 1,
      explanation: '在Python中，列表使用方括号[]创建，元素之间用逗号分隔。'
    },
    {
      type: 'choice',
      text: '执行 x = [1, 2, 3]; x.append(4) 后，x的值是？',
      options: ['[1, 2, 3]', '[1, 2, 3, 4]', '4', 'None'],
      answer: 1,
      explanation: 'append()方法将元素添加到列表末尾，直接修改原列表。'
    },
    {
      type: 'choice',
      text: '以下哪个是Python中正确的条件语句？',
      options: ['if x > 5 then:', 'if x > 5:', 'if (x > 5) {', 'if x > 5 {'],
      answer: 1,
      explanation: 'Python使用冒号:标记代码块的开始，而不是then或花括号。'
    },
    {
      type: 'choice',
      text: '字典 d = {"name": "小明", "age": 20}，d["name"]的值是？',
      options: ['"小明"', '"age"', '20', '报错'],
      answer: 0,
      explanation: '字典通过键访问值，d["name"]返回"小明"。'
    },
    {
      type: 'choice',
      text: 'for循环遍历range(3)会迭代多少次？',
      options: ['2次', '3次', '4次', '1次'],
      answer: 1,
      explanation: 'range(3)生成0, 1, 2三个数，循环3次。'
    },
    {
      type: 'choice',
      text: '定义函数的正确关键字是？',
      options: ['function', 'def', 'func', 'define'],
      answer: 1,
      explanation: 'Python使用def关键字定义函数。'
    },
    {
      type: 'fill',
      text: '在Python中，用于定义类的关键字是______',
      answer: 'class',
      explanation: 'class关键字用于定义Python类。'
    },
    {
      type: 'choice',
      text: '表达式 len("Hello World") 的结果是？',
      options: ['10', '11', '12', '5'],
      answer: 1,
      explanation: '"Hello World"包含11个字符（包括空格）。'
    },
    {
      type: 'choice',
      text: '以下哪个方法可以从列表末尾移除并返回元素？',
      options: ['remove()', 'pop()', 'delete()', 'clear()'],
      answer: 1,
      explanation: 'pop()方法默认从列表末尾移除并返回元素。'
    },
    {
      type: 'choice',
      text: 'Python中，以下哪个是正确的注释方式？',
      options: ['// 注释', '/* 注释 */', '# 注释', '-- 注释'],
      answer: 2,
      explanation: 'Python使用#进行单行注释。'
    }
  ]
  
  // 根据难度选择题目
  const count = Math.min(6 + difficulty.value * 2, 10)
  questions.value = questionPool.slice(0, count)
}

function loadAIHint() {
  const bonusText = elementBonus.value > 1 ? '（属性克制！伤害+25%）' : elementBonus.value < 1 ? '（属性被克！伤害-25%）' : ''
  currentAIHint.value = `【AI导师】${heroName.value} VS ${enemyName.value}${bonusText}！仔细阅读题目，运用你的Python知识击败敌人！有困难随时向我求助！`
}

function startTimer() {
  timeRemaining.value = timeLimit.value
  timeInterval = setInterval(() => {
    timeRemaining.value--
    if (timeRemaining.value <= 0) {
      clearInterval(timeInterval)
      handleTimeout()
    }
  }, 1000)
}

function handleTimeout() {
  showResult.value = true
  lastAnswerCorrect.value = false
  lastDamage.value = enemyAttack.value
  enemyAnimClass.value = 'attack'
  playerAnimClass.value = 'hurt'
  playerHP.value = Math.max(0, playerHP.value - lastDamage.value)
  playerDamageText.value = '-' + lastDamage.value
  
  audioManager.playDamage()
  
  setTimeout(() => {
    playerAnimClass.value = ''
    enemyAnimClass.value = ''
    playerDamageText.value = ''
  }, 800)
  
  checkBattleEnd()
}

function selectOption(index) {
  if (showResult.value) return
  selectedOption.value = index
}

function submitAnswer() {
  if (showResult.value) return
  if (currentQuestion.value.type === 'choice' && selectedOption.value === null) return
  if (currentQuestion.value.type === 'fill' && !fillAnswer.value.trim()) return

  clearInterval(timeInterval)

  let correct = false
  if (currentQuestion.value.type === 'choice') {
    correct = selectedOption.value === currentQuestion.value.answer
  } else if (currentQuestion.value.type === 'fill') {
    correct = fillAnswer.value.trim().toLowerCase() === currentQuestion.value.answer.toLowerCase()
  }

  showResult.value = true
  lastAnswerCorrect.value = correct

  if (correct) {
    // 玩家攻击成功
    audioManager.playAttack()
    
    comboCount.value++
    if (comboCount.value > maxCombo.value) maxCombo.value = comboCount.value
    
    const baseDamage = heroAttack.value
    const comboBonus = comboCount.value > 1 ? comboCount.value * 8 : 0
    const critMultiplier = Math.random() * 100 < heroCritRate.value ? 1.5 : 1
    const elementMultiplier = elementBonus.value
    const finalDamage = Math.round((baseDamage + comboBonus) * critMultiplier * elementMultiplier)

    lastDamage.value = finalDamage
    totalDamage.value += finalDamage
    enemyHP.value = Math.max(0, enemyHP.value - finalDamage)

    playerAnimClass.value = 'attack'
    enemyAnimClass.value = 'hurt'
    enemyDamageText.value = '-' + finalDamage
    
    setTimeout(() => {
      audioManager.playMonsterHit()
    }, 300)
    
    if (critMultiplier > 1) {
      battleEffect.value = { type: 'crit', text: '暴击!' }
    } else if (elementMultiplier > 1) {
      battleEffect.value = { type: 'element', text: '属性克制!' }
    } else {
      battleEffect.value = { type: 'hit', text: '攻击!' }
    }

    setTimeout(() => {
      playerAnimClass.value = ''
      enemyAnimClass.value = ''
      enemyDamageText.value = ''
      battleEffect.value = null
    }, 800)
  } else {
    // 玩家攻击失败，敌人反击
    audioManager.playHit()
    
    comboCount.value = 0
    const damage = enemyAttack.value + Math.floor(Math.random() * 10)
    lastDamage.value = damage
    playerHP.value = Math.max(0, playerHP.value - damage)

    playerAnimClass.value = 'hurt'
    enemyAnimClass.value = 'attack'
    playerDamageText.value = '-' + damage
    battleEffect.value = { type: 'miss', text: '失误!' }

    setTimeout(() => {
      playerAnimClass.value = ''
      enemyAnimClass.value = ''
      playerDamageText.value = ''
      battleEffect.value = null
    }, 800)
  }

  checkBattleEnd()
}

function checkBattleEnd() {
  if (enemyHP.value <= 0) {
    endBattle(true)
  } else if (playerHP.value <= 0) {
    endBattle(false)
  }
}

function nextRound() {
  if (battleEnded.value) return

  showResult.value = false
  selectedOption.value = null
  fillAnswer.value = ''
  currentQuestionIndex.value++
  currentRound.value++
  battleTime.value = currentRound.value

  if (currentQuestionIndex.value >= questions.value.length) {
    if (enemyHP.value > 0) {
      currentQuestionIndex.value = 0
    }
    return
  }

  startTimer()
  
  const dialogues = [
    `${heroName.value}: 继续战斗！`,
    `${enemyName.value}: 不错的攻击...但还不够！`,
    `${heroName.value}: 让你看看真正的力量！`,
    `${enemyName.value}: 你的Python知识...很强大！`
  ]
  battleDialogue.value = dialogues[Math.floor(Math.random() * dialogues.length)]
  setTimeout(() => battleDialogue.value = '', 2500)
}

function endBattle(won) {
  battleEnded.value = true
  battleWon.value = won
  clearInterval(timeInterval)
  
  if (won) {
    audioManager.playVictory()
  } else {
    audioManager.playDefeat()
  }
  
  generateAIFeedback(won)

  if (won) {
    playerAnimClass.value = 'victory'
    enemyAnimClass.value = 'defeated'
  } else {
    playerAnimClass.value = 'defeated'
    enemyAnimClass.value = 'victory'
  }
}

function generateAIFeedback(won) {
  if (won) {
    aiFeedback.value = `🎉 太棒了！你成功击败了 ${enemyName.value}！${heroName.value} 的表现非常出色！${elementBonus.value > 1 ? '属性克制发挥了很大作用！' : ''}建议继续挑战更高难度的关卡！`
  } else {
    aiFeedback.value = `💪 不要气馁！${enemyName.value} 确实很强。${elementBonus.value < 1 ? '这次遇到了属性克制，下次可以换一只宠物试试！' : ''}建议回顾一下Python基础语法，再来一次！`
  }
}

function restartBattle() {
  playerHP.value = maxPlayerHP.value
  enemyHP.value = maxEnemyHP.value
  currentRound.value = 1
  comboCount.value = 0
  maxCombo.value = 0
  totalDamage.value = 0
  currentQuestionIndex.value = 0
  showResult.value = false
  lastAnswerCorrect.value = false
  selectedOption.value = null
  fillAnswer.value = ''
  battleEnded.value = false
  battleWon.value = false
  
  audioManager.playPowerup()
  startTimer()
}

function backToMap() {
  router.push('/map')
}

function askAIQuestion() {
  aiModalTitle.value = 'AI 导师咨询'
  aiModalContent.value = '你好，训练师！我是你的AI导师 PyMaster。我可以帮你：\n\n1. 💡 提供题目提示（不直接给出答案）\n2. 🎯 分析当前战斗策略\n3. 📖 详细讲解知识点\n4. 📊 评估你的学习进度\n\n请选择下方的按钮来开始互动！'
  showAIModal.value = true
}

function getHint() {
  const q = currentQuestion.value
  if (!q) return
  aiModalTitle.value = '💡 题目提示'
  let hint = '仔细观察题目中的关键信息...\n\n'
  if (q.type === 'choice') {
    hint += '让我分析一下选项：\n'
    const wrongIndices = q.options.map((_, i) => i).filter(i => i !== q.answer)
    const randomWrong = wrongIndices[Math.floor(Math.random() * wrongIndices.length)]
    hint += `我可以告诉你，选项 ${'ABCD'[randomWrong]} 是错误的。\n\n`
    hint += '提示：回忆一下相关的Python语法规则。'
  } else {
    hint += '思考这个问题涉及的Python概念...\n'
    hint += `提示：答案是一个英文关键字，长度约 ${q.answer.length} 个字母。`
  }
  aiModalContent.value = hint
  showAIModal.value = true
}

function getStrategy() {
  aiModalTitle.value = '🎯 战斗策略'
  const enemyHPPct = (enemyHP.value / maxEnemyHP.value) * 100
  const playerHPPct = (playerHP.value / maxPlayerHP.value) * 100
  let strategy = `【战斗分析】\n\n敌人剩余HP: ${Math.round(enemyHPPct)}%\n你的剩余HP: ${Math.round(playerHPPct)}%\n\n`
  if (elementBonus.value > 1) {
    strategy += '✨ 属性克制！你的伤害提高25%，继续进攻！\n'
  } else if (elementBonus.value < 1) {
    strategy += '⚠️ 属性被克制！伤害降低25%，小心应对！\n'
  }
  if (enemyHPPct > 50 && playerHPPct > 50) {
    strategy += '你目前占据优势！保持节奏，稳扎稳打。'
  } else if (enemyHPPct < 30) {
    strategy += '敌人即将倒下！全力攻击！'
  } else if (playerHPPct < 30) {
    strategy += '你的HP较低，需要小心！宁可多花时间思考。'
  } else {
    strategy += '战斗进入白热化阶段！'
  }
  aiModalContent.value = strategy
  showAIModal.value = true
}

function getExplanation() {
  aiModalTitle.value = '📖 知识点讲解'
  const topics = {
    'list': '列表是Python中最常用的数据结构之一。它是一个有序的元素集合，使用方括号 [] 创建。\n\n常用方法：\n• append() - 在末尾添加元素\n• pop() - 移除并返回指定位置的元素\n• len() - 获取列表长度',
    'dict': '字典是键值对的集合，使用花括号 {} 创建。\n\n常用操作：\n• d["key"] - 访问值\n• d.get("key") - 安全访问\n• d.keys() - 获取所有键',
    'loop': '循环是编程的基础，Python提供两种主要循环：\n\n• for循环 - 遍历序列或范围\n• while循环 - 条件循环\n• break - 跳出循环\n• continue - 跳过本次迭代'
  }
  const topicKeys = Object.keys(topics)
  const randomTopic = topicKeys[Math.floor(Math.random() * topicKeys.length)]
  aiModalContent.value = topics[randomTopic]
  showAIModal.value = true
}

function closeAIModal() {
  showAIModal.value = false
}

watch([playerHP, enemyHP], () => {
  const pct = (playerHP.value / maxPlayerHP.value) * 100
  if (pct < 30 && !battleEnded.value) {
    currentAIHint.value = '⚠️ 注意！你的HP偏低，答题要更加谨慎！'
  } else if (pct > 70 && !battleEnded.value) {
    currentAIHint.value = '✨ 状态良好！继续保持，建立连击可以造成更高伤害！'
  }
})
</script>

<style scoped>
.arena-battle {
  min-height: 100vh;
  background: #0a0a1a;
  position: relative;
  overflow: hidden;
  color: #fff;
}

.theme-forest .bg-gradient { background: linear-gradient(180deg, #0a1a0a 0%, #0a0a1a 100%); }
.theme-ruins .bg-gradient { background: linear-gradient(180deg, #1a150a 0%, #0a0a1a 100%); }
.theme-tower .bg-gradient { background: linear-gradient(180deg, #100a1a 0%, #0a0a1a 100%); }
.theme-abyss .bg-gradient { background: linear-gradient(180deg, #1a0a10 0%, #0a0a1a 100%); }
.theme-temple .bg-gradient { background: linear-gradient(180deg, #0a101a 0%, #0a0a1a 100%); }

.theme-forest .bg-main { background: radial-gradient(ellipse at 50% 70%, rgba(34, 197, 94, 0.2) 0%, transparent 60%); }
.theme-ruins .bg-main { background: radial-gradient(ellipse at 50% 70%, rgba(234, 179, 8, 0.2) 0%, transparent 60%); }
.theme-tower .bg-main { background: radial-gradient(ellipse at 50% 70%, rgba(139, 92, 246, 0.2) 0%, transparent 60%); }
.theme-abyss .bg-main { background: radial-gradient(ellipse at 50% 70%, rgba(236, 72, 153, 0.2) 0%, transparent 60%); }
.theme-temple .bg-main { background: radial-gradient(ellipse at 50% 70%, rgba(59, 130, 246, 0.2) 0%, transparent 60%); }

.bg-grid {
  background-image: 
    linear-gradient(rgba(102, 126, 234, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(102, 126, 234, 0.05) 1px, transparent 1px);
  background-size: 50px 50px;
  perspective: 500px;
  transform: rotateX(60deg);
  transform-origin: center bottom;
  opacity: 0.5;
}

.battle-bg { position: fixed; inset: 0; z-index: 0; }
.bg-layer { position: absolute; inset: 0; }

.floating-particles { position: absolute; inset: 0; overflow: hidden; }
.code-particle {
  position: absolute;
  font-family: 'Courier New', monospace;
  font-weight: bold;
  animation: float-particle linear infinite;
  pointer-events: none;
  text-shadow: 0 0 10px currentColor;
}
@keyframes float-particle {
  0% { transform: translateY(100vh) rotate(0deg) scale(0.5); opacity: 0; }
  10% { opacity: 0.8; }
  50% { transform: translateY(50vh) rotate(180deg) scale(1); }
  90% { opacity: 0.8; }
  100% { transform: translateY(-100px) rotate(360deg) scale(0.5); opacity: 0; }
}

.magic-particles { position: absolute; inset: 0; overflow: hidden; }
.magic-particle {
  position: absolute;
  border-radius: 50%;
  filter: blur(2px);
  animation: magic-float ease-in-out infinite;
  pointer-events: none;
}
@keyframes magic-float {
  0%, 100% { 
    transform: translateY(0) scale(1); 
    opacity: 0.3; 
  }
  50% { 
    transform: translateY(-30px) scale(1.2); 
    opacity: 0.6; 
  }
}

.status-bar {
  position: relative;
  z-index: 10;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(102, 126, 234, 0.2);
}
.player-status, .enemy-status { display: flex; align-items: center; gap: 12px; flex: 1; max-width: 350px; }
.enemy-status { justify-content: flex-end; }

.avatar-small {
  width: 50px; height: 50px; border-radius: 12px; overflow: hidden;
  border: 2px solid #67c23a; background: rgba(103, 194, 58, 0.2);
}
.avatar-small.enemy { border-color: #f56c6c; background: rgba(245, 108, 108, 0.2); }
.avatar-small img { width: 100%; height: 100%; object-fit: contain; image-rendering: pixelated; }

.status-info { flex: 1; }
.status-info.right { text-align: right; }
.player-name, .enemy-name { font-size: 14px; font-weight: 600; margin-bottom: 4px; }
.enemy-name { color: #f56c6c; }

.hp-bar { position: relative; height: 14px; background: rgba(255, 255, 255, 0.1); border-radius: 7px; overflow: hidden; }
.hp-fill { height: 100%; transition: width 0.5s ease; border-radius: 7px; }
.hp-fill.player { background: linear-gradient(90deg, #67c23a, #85ce61); }
.hp-fill.enemy { background: linear-gradient(90deg, #f56c6c, #f87171); }
.hp-text { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: 600; }

.player-stats, .enemy-stats { display: flex; gap: 10px; margin-top: 4px; font-size: 11px; color: rgba(255, 255, 255, 0.7); }
.stat.danger { color: #f56c6c; }

.battle-round { text-align: center; }
.round-label { font-size: 13px; font-weight: 600; color: #a78bfa; }

.combo-display { display: flex; align-items: baseline; justify-content: center; gap: 4px; margin-top: 4px; }
.combo-num { font-size: 24px; font-weight: 700; color: #f59e0b; }
.combo-text { font-size: 12px; color: #f59e0b; font-weight: 600; }

.battle-arena {
  position: relative; z-index: 5; height: 200px;
  display: flex; align-items: center; justify-content: space-between; padding: 0 40px; margin-top: 20px;
}
.character { position: relative; width: 100px; height: 100px; display: flex; flex-direction: column; align-items: center; transition: transform 0.3s ease; }
.enemy-char { transform: scaleX(-1); }
.char-sprite { width: 80px; height: 80px; object-fit: contain; image-rendering: pixelated; filter: drop-shadow(0 4px 10px rgba(0, 0, 0, 0.5)); z-index: 2; position: relative; }

.player-char.attack { animation: player-attack 0.5s ease-out; }
.enemy-char.attack { animation: enemy-attack 0.5s ease-out; }
.player-char.hurt { animation: hurt 0.5s ease-out; }
.enemy-char.hurt { animation: enemy-hurt 0.5s ease-out; }
.player-char.victory { animation: victory 1s ease-out infinite; }
.enemy-char.defeated { animation: enemy-defeated 1s ease-out forwards; }
.player-char.defeated { animation: defeated 1s ease-out forwards; }
.enemy-char.victory { animation: enemy-victory 1s ease-out infinite; }

@keyframes player-attack {
  0% { transform: translateX(0) scale(1); filter: brightness(1); }
  30% { transform: translateX(-10px) scale(1.1); filter: brightness(1.3) drop-shadow(0 0 15px #67c23a); }
  60% { transform: translateX(80px) scale(1.2); filter: brightness(1.5) drop-shadow(0 0 25px #67c23a); }
  100% { transform: translateX(0) scale(1); filter: brightness(1); }
}
@keyframes enemy-attack {
  0% { transform: scaleX(-1) translateX(0) scale(1); filter: brightness(1); }
  30% { transform: scaleX(-1) translateX(-10px) scale(1.1); filter: brightness(1.3) drop-shadow(0 0 15px #f56c6c); }
  60% { transform: scaleX(-1) translateX(80px) scale(1.2); filter: brightness(1.5) drop-shadow(0 0 25px #f56c6c); }
  100% { transform: scaleX(-1) translateX(0) scale(1); filter: brightness(1); }
}
@keyframes hurt {
  0%, 100% { transform: translateX(0); filter: brightness(1); }
  20%, 60% { transform: translateX(-15px); filter: brightness(1.8) sepia(1) hue-rotate(-50deg) saturate(5); }
  40%, 80% { transform: translateX(15px); filter: brightness(2) sepia(1) hue-rotate(-50deg) saturate(5); }
}
@keyframes enemy-hurt {
  0%, 100% { transform: scaleX(-1) translateX(0); filter: brightness(1); }
  20%, 60% { transform: scaleX(-1) translateX(-15px); filter: brightness(1.8) sepia(1) hue-rotate(-50deg) saturate(5); }
  40%, 80% { transform: scaleX(-1) translateX(15px); filter: brightness(2) sepia(1) hue-rotate(-50deg) saturate(5); }
}
@keyframes victory {
  0%, 100% { transform: translateY(0) scaleX(1); }
  50% { transform: translateY(-15px) scaleX(1); }
}
@keyframes enemy-victory {
  0%, 100% { transform: scaleX(-1) translateY(0); }
  50% { transform: scaleX(-1) translateY(-15px); }
}
@keyframes defeated {
  0% { transform: rotate(0deg) translateY(0); opacity: 1; }
  100% { transform: rotate(90deg) translateY(50px); opacity: 0.5; }
}
@keyframes enemy-defeated {
  0% { transform: scaleX(-1) rotate(0deg) translateY(0); opacity: 1; }
  100% { transform: scaleX(-1) rotate(90deg) translateY(50px); opacity: 0.5; }
}

.damage-text {
  position: absolute; top: -30px; font-size: 36px; font-weight: 800;
  animation: damage-float 1s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  text-shadow: 0 0 10px currentColor, 0 2px 4px rgba(0, 0, 0, 0.8); z-index: 20;
  font-family: 'Arial Black', sans-serif;
}
.damage-text.player { color: #ff4444; }
.damage-text.enemy { color: #44ff44; text-shadow: 0 0 15px #67c23a, 0 2px 4px rgba(0, 0, 0, 0.8); }
@keyframes damage-float {
  0% { transform: translateY(0) scale(0.3) rotate(-10deg); opacity: 0; }
  20% { transform: translateY(-20px) scale(1.5) rotate(5deg); opacity: 1; }
  50% { transform: translateY(-50px) scale(1.3) rotate(-3deg); opacity: 1; }
  100% { transform: translateY(-80px) scale(1) rotate(0deg); opacity: 0; }
}

.battle-center { position: absolute; left: 50%; top: 50%; transform: translate(-50%, -50%); text-align: center; z-index: 1; }
.battle-effect { font-size: 36px; font-weight: 800; animation: effect-pop 0.6s ease-out; text-transform: uppercase; letter-spacing: 2px; }
.battle-effect.hit { 
  color: #67c23a; 
  text-shadow: 0 0 20px rgba(103, 194, 58, 0.8), 0 0 40px rgba(103, 194, 58, 0.4); 
  animation: effect-pop-hit 0.6s ease-out;
}
.battle-effect.crit { 
  color: #ffd93d; 
  text-shadow: 0 0 30px rgba(255, 217, 61, 1), 0 0 60px rgba(255, 165, 0, 0.6); 
  animation: effect-pop-crit 0.6s ease-out;
}
.battle-effect.element { 
  color: #a78bfa; 
  text-shadow: 0 0 30px rgba(167, 139, 250, 1), 0 0 60px rgba(139, 92, 246, 0.6); 
  animation: effect-pop-element 0.6s ease-out;
}
.battle-effect.miss { 
  color: #f56c6c; 
  text-shadow: 0 0 20px rgba(245, 108, 108, 0.8), 0 0 40px rgba(239, 68, 68, 0.4); 
  animation: effect-pop-miss 0.6s ease-out;
}

@keyframes effect-pop {
  0% { transform: scale(0.3) rotate(-10deg); opacity: 0; }
  50% { transform: scale(1.4) rotate(5deg); }
  70% { transform: scale(0.9) rotate(-2deg); }
  100% { transform: scale(1) rotate(0deg); opacity: 1; }
}

@keyframes effect-pop-hit {
  0% { transform: scale(0.3) rotate(-15deg); opacity: 0; }
  40% { transform: scale(1.5) rotate(10deg); }
  60% { transform: scale(0.85) rotate(-3deg); }
  80% { transform: scale(1.05) rotate(1deg); }
  100% { transform: scale(1) rotate(0deg); opacity: 1; }
}

@keyframes effect-pop-crit {
  0% { transform: scale(0.2) rotate(-20deg); opacity: 0; }
  30% { transform: scale(1.8) rotate(15deg); }
  50% { transform: scale(0.8) rotate(-5deg); }
  70% { transform: scale(1.2) rotate(2deg); }
  100% { transform: scale(1) rotate(0deg); opacity: 1; }
}

@keyframes effect-pop-element {
  0% { transform: scale(0.3) translateY(-20px); opacity: 0; }
  50% { transform: scale(1.4) translateY(10px); }
  70% { transform: scale(0.9) translateY(-5px); }
  100% { transform: scale(1) translateY(0); opacity: 1; }
}

@keyframes effect-pop-miss {
  0% { transform: scale(0.5) skewX(-10deg); opacity: 0; }
  50% { transform: scale(1.2) skewX(5deg); }
  100% { transform: scale(1) skewX(0); opacity: 1; }
}
.battle-dialogue { background: rgba(0, 0, 0, 0.7); padding: 10px 20px; border-radius: 12px; font-size: 14px; margin-top: 20px; border: 1px solid rgba(102, 126, 234, 0.3); }

.ai-companion-panel {
  position: relative; z-index: 10; display: flex; align-items: flex-start; gap: 12px;
  max-width: 800px; margin: 20px auto; padding: 15px 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border: 1px solid rgba(102, 126, 234, 0.3); border-radius: 16px; backdrop-filter: blur(10px);
}
.ai-avatar { font-size: 32px; flex-shrink: 0; }
.ai-dialogue { flex: 1; }
.ai-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.ai-name { font-size: 13px; font-weight: 600; color: #a78bfa; }
.ask-btn { padding: 4px 12px; background: rgba(102, 126, 234, 0.2); border: 1px solid rgba(102, 126, 234, 0.4); border-radius: 8px; color: #fff; font-size: 12px; cursor: pointer; }
.ask-btn:hover { background: rgba(102, 126, 234, 0.3); }
.ai-text { font-size: 13px; line-height: 1.6; color: rgba(255, 255, 255, 0.85); margin: 0 0 10px 0; white-space: pre-line; }
.ai-actions { display: flex; gap: 8px; }
.mini-btn { padding: 5px 10px; background: rgba(255, 255, 255, 0.08); border: 1px solid rgba(255, 255, 255, 0.15); border-radius: 8px; color: rgba(255, 255, 255, 0.8); font-size: 12px; cursor: pointer; }
.mini-btn:hover { background: rgba(255, 255, 255, 0.15); }

.question-panel {
  position: relative; z-index: 10; max-width: 800px; margin: 0 auto 30px; padding: 25px;
  background: rgba(0, 0, 0, 0.4); border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 20px; backdrop-filter: blur(10px);
}
.question-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
.question-type { display: flex; align-items: center; gap: 8px; color: #a78bfa; font-size: 14px; }
.type-icon { font-size: 18px; }
.timer { font-size: 16px; font-weight: 600; color: #f59e0b; animation: timer-pulse 1s ease-in-out infinite; }
@keyframes timer-pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.7; } }

.question-content { margin-bottom: 20px; }
.question-text { font-size: 16px; line-height: 1.6; margin: 0 0 15px 0; white-space: pre-line; }
.code-block { background: rgba(0, 0, 0, 0.6); border: 1px solid rgba(103, 194, 58, 0.3); border-radius: 12px; padding: 15px; margin: 15px 0; }
.code-block pre { margin: 0; font-family: monospace; font-size: 14px; color: #67c23a; line-height: 1.6; }

.options-area { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 20px; }
.option-btn {
  display: flex; align-items: flex-start; gap: 12px; padding: 15px 20px;
  background: rgba(255, 255, 255, 0.05); border: 2px solid rgba(255, 255, 255, 0.15);
  border-radius: 12px; color: #fff; font-size: 14px; cursor: pointer; transition: all 0.2s; text-align: left;
}
.option-btn:hover:not(.disabled) { background: rgba(102, 126, 234, 0.1); border-color: rgba(102, 126, 234, 0.4); transform: translateY(-2px); }
.option-btn.selected { background: rgba(102, 126, 234, 0.15); border-color: #667eea; }
.option-btn.correct { background: rgba(103, 194, 58, 0.2); border-color: #67c23a; }
.option-btn.wrong { background: rgba(245, 108, 108, 0.2); border-color: #f56c6c; }
.option-letter {
  width: 28px; height: 28px; background: rgba(255, 255, 255, 0.1); border-radius: 50%;
  display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 14px; flex-shrink: 0;
}
.option-btn.selected .option-letter { background: #667eea; }
.option-btn.correct .option-letter { background: #67c23a; }
.option-btn.wrong .option-letter { background: #f56c6c; }
.option-text { line-height: 1.5; }

.fill-answer { margin-bottom: 20px; }
.fill-input {
  width: 100%; padding: 15px 20px; background: rgba(255, 255, 255, 0.05);
  border: 2px solid rgba(255, 255, 255, 0.15); border-radius: 12px; color: #fff; font-size: 16px; outline: none;
}
.fill-input:focus { border-color: #667eea; }

.result-panel { margin-top: 20px; padding-top: 20px; border-top: 1px solid rgba(255, 255, 255, 0.1); }
.result-display {
  display: flex; align-items: center; justify-content: center; gap: 15px; padding: 20px;
  border-radius: 12px; margin-bottom: 15px; animation: result-pop 0.5s ease-out;
}
.result-display.success { background: rgba(103, 194, 58, 0.15); border: 1px solid #67c23a; }
.result-display.error { background: rgba(245, 108, 108, 0.15); border: 1px solid #f56c6c; }
@keyframes result-pop { 0% { transform: scale(0.8); opacity: 0; } 50% { transform: scale(1.05); } 100% { transform: scale(1); opacity: 1; } }
.result-icon { font-size: 32px; }
.result-text { font-size: 20px; font-weight: 700; }
.result-display.success .result-text { color: #67c23a; }
.result-display.error .result-text { color: #f56c6c; }
.result-damage { font-size: 16px; font-weight: 600; color: #f59e0b; }

.explanation-panel { background: rgba(102, 126, 234, 0.08); border: 1px solid rgba(102, 126, 234, 0.3); border-radius: 12px; padding: 15px; margin-bottom: 15px; }
.explanation-title { font-size: 14px; font-weight: 600; color: #a78bfa; margin-bottom: 8px; }
.explanation-text { font-size: 14px; line-height: 1.6; color: rgba(255, 255, 255, 0.85); margin: 0; white-space: pre-line; }

.next-btn {
  width: 100%; padding: 15px; background: linear-gradient(135deg, #667eea, #764ba2);
  border: none; border-radius: 12px; color: #fff; font-size: 16px; font-weight: 600; cursor: pointer; transition: all 0.3s;
}
.next-btn:hover { transform: translateY(-2px); box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4); }

.battle-actions { display: flex; justify-content: center; }
.action-btn {
  padding: 18px 50px; background: linear-gradient(135deg, #f59e0b, #ef4444);
  border: none; border-radius: 15px; color: #fff; font-size: 18px; font-weight: 700;
  cursor: pointer; transition: all 0.3s; display: flex; align-items: center; gap: 10px;
}
.action-btn:hover { transform: translateY(-3px); box-shadow: 0 10px 40px rgba(245, 158, 11, 0.4); }
.btn-icon { font-size: 24px; }

.result-overlay {
  position: fixed; inset: 0; background: rgba(0, 0, 0, 0.85);
  display: flex; align-items: center; justify-content: center; z-index: 1000; backdrop-filter: blur(10px);
}
.result-modal {
  position: relative; width: 90%; max-width: 500px; padding: 40px;
  border-radius: 25px; overflow: hidden;
}
.result-modal.victory { background: linear-gradient(135deg, rgba(34, 197, 94, 0.2), rgba(21, 128, 61, 0.2)); border: 2px solid #67c23a; }
.result-modal.defeat { background: linear-gradient(135deg, rgba(245, 108, 108, 0.2), rgba(185, 28, 28, 0.2)); border: 2px solid #f56c6c; }
.result-content { position: relative; z-index: 2; text-align: center; }
.result-icon { font-size: 80px; margin-bottom: 15px; animation: icon-bounce 1s ease-out; }
@keyframes icon-bounce { 0% { transform: scale(0) rotate(-180deg); } 50% { transform: scale(1.2); } 100% { transform: scale(1) rotate(0); } }
.result-title { font-size: 36px; font-weight: 700; margin: 0 0 10px 0; }
.result-modal.victory .result-title { color: #67c23a; }
.result-modal.defeat .result-title { color: #f56c6c; }
.result-subtitle { font-size: 16px; color: rgba(255, 255, 255, 0.7); margin: 0 0 25px 0; }

.battle-stats { background: rgba(255, 255, 255, 0.05); border-radius: 12px; padding: 15px; margin-bottom: 20px; }
.stat-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 15px; border-bottom: 1px solid rgba(255, 255, 255, 0.05); }
.stat-row:last-child { border-bottom: none; }
.stat-row span:first-child { color: rgba(255, 255, 255, 0.6); }
.stat-row span:last-child { color: #f59e0b; font-weight: 600; }

.rewards-section { margin-bottom: 20px; }
.rewards-section h3 { font-size: 16px; color: #a78bfa; margin: 0 0 10px 0; }
.rewards { background: rgba(102, 126, 234, 0.1); border-radius: 12px; padding: 15px; }
.reward-item { display: flex; justify-content: space-between; padding: 5px 0; font-size: 15px; color: rgba(255, 255, 255, 0.8); }
.reward-value { color: #ffd700; font-weight: 700; }

.ai-feedback {
  background: rgba(102, 126, 234, 0.1); border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px; padding: 15px; margin-bottom: 20px; text-align: left;
}
.ai-feedback h3 { font-size: 14px; color: #a78bfa; margin: 0 0 8px 0; }
.ai-feedback p { font-size: 14px; line-height: 1.6; color: rgba(255, 255, 255, 0.85); margin: 0; white-space: pre-line; }

.result-actions { display: flex; gap: 12px; justify-content: center; }
.result-btn {
  flex: 1; padding: 15px 20px; border-radius: 12px; font-size: 15px;
  font-weight: 600; cursor: pointer; transition: all 0.3s; border: none;
}
.result-btn.primary { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; }
.result-btn.primary:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4); }
.result-btn.secondary { background: rgba(255, 255, 255, 0.1); color: #fff; border: 1px solid rgba(255, 255, 255, 0.2); }
.result-btn.secondary:hover { background: rgba(255, 255, 255, 0.15); }

.ai-modal {
  position: fixed; inset: 0; background: rgba(0, 0, 0, 0.8);
  display: flex; align-items: center; justify-content: center; z-index: 2000; backdrop-filter: blur(5px);
}
.ai-modal-content {
  width: 90%; max-width: 450px; background: linear-gradient(135deg, #1a1a2e, #16213e);
  border: 1px solid rgba(102, 126, 234, 0.5); border-radius: 20px; overflow: hidden;
}
.modal-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20px 25px; background: rgba(102, 126, 234, 0.15); border-bottom: 1px solid rgba(102, 126, 234, 0.3);
}
.modal-header h3 { font-size: 18px; color: #a78bfa; margin: 0; }
.close-btn {
  background: none; border: none; color: rgba(255, 255, 255, 0.5);
  font-size: 28px; cursor: pointer; line-height: 1;
}
.close-btn:hover { color: #fff; }
.modal-body { padding: 25px; }
.modal-body p { font-size: 15px; line-height: 1.7; color: rgba(255, 255, 255, 0.9); margin: 0; white-space: pre-line; }
.modal-footer { padding: 15px 25px 25px; text-align: center; }
.modal-btn {
  padding: 12px 40px; background: linear-gradient(135deg, #667eea, #764ba2);
  border: none; border-radius: 12px; color: #fff; font-size: 15px; font-weight: 600; cursor: pointer;
}
.modal-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4); }

@media (max-width: 768px) {
  .options-area { grid-template-columns: 1fr; }
  .battle-arena { padding: 0 20px; }
  .char-sprite { width: 60px; height: 60px; }
}
</style>
