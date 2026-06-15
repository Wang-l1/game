<template>
  <div class="exploration-map" ref="containerRef" tabindex="0" @keydown="handleKeyDown" @keyup="handleKeyUp">
    <!-- 顶部信息栏 -->
    <div class="top-bar">
      <div class="zone-name">🏘️ 新手村庄 - 获得Python之剑</div>
      <div class="top-info">
        <span class="info-item">⚔️ {{ currentWeapon.name }}</span>
        <span class="info-item">💰 {{ gold }}</span>
        <span class="info-item">⭐ {{ exp }}</span>
        <button class="help-btn" @click="showHelp = true">❓ 帮助</button>
      </div>
    </div>

    <!-- Canvas 游戏区域 -->
    <canvas ref="gameCanvas" :width="canvasWidth" :height="canvasHeight"></canvas>

    <!-- 小地图 -->
    <div class="minimap-container">
      <canvas ref="minimapCanvas" width="160" height="120"></canvas>
      <div class="minimap-label">小地图</div>
    </div>

    <!-- 底部UI -->
    <div class="bottom-ui">
      <div class="hp-section">
        <span class="hp-label">❤️ HP</span>
        <div class="hp-bar-outer">
          <div class="hp-bar-inner" :style="{ width: (player.hp / player.maxHp * 100) + '%' }"></div>
          <span class="hp-text">{{ player.hp }} / {{ player.maxHp }}</span>
        </div>
      </div>
      <div class="weapon-section">
        <div class="weapon-icon">{{ currentWeapon.icon }} {{ currentWeapon.name }}</div>
        <div class="weapon-dmg">攻击力: {{ currentWeapon.damage }}</div>
      </div>
      <div class="kill-section">
        <span>📚 击败: {{ killCount }} / {{ totalMonsters }} 只小羊</span>
      </div>
      <div class="controls-hint">
        <span>WASD/方向键移动 | 碰撞小羊自动开始答题</span>
      </div>
    </div>

    <!-- 胜利弹窗 -->
    <div v-if="showVictory" class="victory-overlay">
      <div class="victory-panel">
        <h2>🎉 恭喜获得宝剑！</h2>
        <p class="victory-subtitle">你通过了新手村庄的考验，老村长将 Python之剑 赠予了你！</p>
        <div class="sword-reward-display">
          <div class="sword-icon-big">⚔️</div>
          <div class="sword-name">Python之剑</div>
          <div class="sword-desc">新手村长的传世之剑，蕴含Python基础之力</div>
        </div>
        <div class="reward-list">
          <div class="reward-item">⭐ 经验值 +{{ victoryExp }}</div>
          <div class="reward-item">💰 金币 +{{ victoryGold }}</div>
          <div class="reward-item highlight">📌 变量平原 已解锁！</div>
        </div>
        <div class="victory-actions">
          <router-link to="/map" class="btn btn-shop">🗺️ 返回地图（继续冒险）</router-link>
        </div>
      </div>
    </div>

    <!-- 游戏说明弹窗 -->
    <div v-if="showHelp" class="help-overlay" @click.self="showHelp = false">
      <div class="help-panel">
        <h3>📖 游戏说明</h3>
        <div class="help-content">
          <p><strong>目标：</strong>击败村庄中的小羊守卫，获得 Python之剑！</p>
          <p><strong>移动：</strong>WASD 或 方向键</p>
          <p><strong>挑战：</strong>走到小羊身边即可自动触发答题</p>
          <p><strong>提示：</strong></p>
          <ul>
            <li>靠近并接触小羊守卫自动开始答题挑战</li>
            <li>回答正确即可击败该小羊</li>
            <li>回答错误会扣除5点HP，可再次尝试</li>
            <li>击败全部3只小羊即可获得宝剑，解锁下一关</li>
          </ul>
        </div>
        <button class="btn btn-close" @click="showHelp = false">知道了</button>
      </div>
    </div>

    <!-- 游戏结束弹窗 -->
    <div v-if="showGameOver" class="victory-overlay">
      <div class="victory-panel gameover-panel">
        <h2>💀 挑战失败</h2>
        <p>小羊守卫太强了...再试一次吧！</p>
        <div class="victory-actions">
          <button class="btn btn-restart" @click="restartGame">🔄 重新开始</button>
          <router-link to="/map" class="btn btn-map">🗺️ 返回地图</router-link>
        </div>
      </div>
    </div>

    <!-- 答题挑战弹窗 -->
    <div v-if="showQuiz" class="quiz-overlay">
      <div class="quiz-panel">
        <div class="quiz-monster-header">
          <span class="quiz-monster-emoji">{{ currentQuizMonster?.emoji }}</span>
          <div class="quiz-monster-info">
            <h3>⚔️ 挑战: {{ currentQuizMonster?.name }}</h3>
            <p class="quiz-topic">{{ currentQuizMonster?.topicDesc }}</p>
          </div>
        </div>

        <div class="quiz-question-box">
          <p class="quiz-question">{{ currentQuestion?.question }}</p>
          <div v-if="currentQuestion?.codeHint" class="quiz-code-hint">
            <pre>{{ currentQuestion.codeHint }}</pre>
          </div>
        </div>

        <div class="quiz-options">
          <button
            v-for="(opt, idx) in currentQuestion?.options"
            :key="idx"
            class="quiz-option-btn"
            :class="{
              'correct': quizResult === 'correct' && idx === currentQuestion?.answer,
              'wrong': quizResult === 'wrong' && idx === selectedOptionIndex
            }"
            :disabled="quizResult !== null"
            @click="selectAnswer(idx)"
          >
            {{ String.fromCharCode(65 + idx) }}. {{ opt }}
          </button>
        </div>

        <div v-if="quizResult" class="quiz-result-msg" :class="quizResult">
          <p v-if="quizResult === 'correct'">✅ 回答正确！{{ currentQuizMonster?.name }} 被击败了！</p>
          <p v-else>❌ 回答错误！再想想...</p>
        </div>

        <div class="quiz-actions">
          <button v-if="!quizResult" class="btn btn-close" @click="showQuiz = false">暂时离开</button>
          <button v-else-if="quizResult === 'correct'" class="btn btn-shop" @click="closeQuizSuccess">继续探索</button>
          <button v-else class="btn btn-restart" @click="retryQuiz">再试一次</button>
        </div>
      </div>
    </div>

    <!-- 音效元素 -->
    <audio ref="hitSoundAudio" preload="auto">
      <source src="/voice/怪物受击.wav" type="audio/wav">
    </audio>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// ========== 常量配置 ==========
const TILE_WIDTH = 64
const TILE_HEIGHT = 48
const MAP_COLS = 20
const MAP_ROWS = 15
const MAP_WIDTH = MAP_COLS * TILE_WIDTH
const MAP_HEIGHT = MAP_ROWS * TILE_HEIGHT

// 地形类型
const TERRAIN = {
  GRASS: 0,
  GRASS_DARK: 1,
  TREE: 2,
  ROCK: 3,
  PATH: 4,
  WATER: 5,
  FLOWER: 6
}

// 地图数据 (20x15)
const mapData = [
  [2,2,1,1,1,1,1,1,1,4,4,1,1,1,1,1,1,1,2,2],
  [2,0,0,0,6,0,0,0,1,4,4,1,0,0,0,6,0,0,0,2],
  [1,0,3,0,0,0,3,0,0,4,4,0,0,3,0,0,0,3,0,1],
  [1,0,0,0,0,0,0,0,0,4,4,0,0,0,0,0,0,0,0,1],
  [1,0,0,2,0,0,0,2,0,4,4,0,2,0,0,0,2,0,0,1],
  [1,0,0,0,0,0,0,0,0,4,4,0,0,0,0,0,0,0,0,1],
  [1,0,3,0,0,6,0,0,0,4,4,0,0,0,6,0,0,3,0,1],
  [1,0,0,0,0,0,0,0,0,4,4,0,0,0,0,0,0,0,0,1],
  [1,0,0,2,0,0,0,2,0,4,4,0,2,0,0,0,2,0,0,1],
  [1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1],
  [1,0,3,0,0,0,3,0,0,0,0,0,0,3,0,0,0,3,0,1],
  [1,0,0,0,6,0,0,0,0,0,0,0,0,0,0,6,0,0,0,1],
  [1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1],
  [1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1],
  [2,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2]
]

// ========== Refs ==========
const containerRef = ref(null)
const gameCanvas = ref(null)
const minimapCanvas = ref(null)
const canvasWidth = ref(900)
const canvasHeight = ref(600)

// 游戏状态
const showVictory = ref(false)
const showGameOver = ref(false)
const showHelp = ref(true)
const showQuiz = ref(false)
const gold = ref(0)
const exp = ref(0)
const killCount = ref(0)
const totalMonsters = ref(3)
const victoryExp = ref(150)
const victoryGold = ref(80)

// 答题相关状态
const currentQuizMonster = ref(null)
const currentQuestion = ref(null)
const currentQuestionIndex = ref(0)
const quizResult = ref(null)  // null, 'correct', 'wrong'
const selectedOptionIndex = ref(-1)
const hitSoundAudio = ref(null)

// 当前武器
const currentWeapon = ref({
  name: 'Python之剑',
  icon: '⚔️',
  damage: 15,
  range: 80,
  cooldown: 400
})

// 按键状态
const keys = ref({
  w: false, a: false, s: false, d: false,
  ArrowUp: false, ArrowLeft: false, ArrowDown: false, ArrowRight: false,
  j: false, ' ': false
})

// ========== 游戏对象 ==========

// 玩家
const player = ref({
  x: 320,
  y: 340,
  width: 40,
  height: 56,
  speed: 180,
  hp: 100,
  maxHp: 100,
  direction: 'down', // up, down, left, right
  isAttacking: false,
  attackTimer: 0,
  attackCooldown: 0,
  facingRight: true,
  hitFlash: 0,
  invincible: 0
})

// 浮动伤害数字
let floatingTexts = []

// 掉落物品
let dropItems = []

// 攻击效果
let attackEffects = []

// 怪物列表（新手村庄的小羊守卫，每个对应一个Python基础知识点）
let monsters = [
  {
    id: 1,
    x: 600,
    y: 250,
    emoji: '🐑',
    name: '白羊·变量',
    topicDesc: '【变量】学会用变量捕获和存储信息',
    hp: 60,
    maxHp: 60,
    speed: 90,
    damage: 8,
    attackRange: 50,
    detectRange: 200,
    attackCooldown: 0,
    state: 'patrol',
    patrolCenterX: 600,
    patrolCenterY: 250,
    patrolRadius: 80,
    patrolAngle: 0,
    direction: 1,
    hitFlash: 0,
    knockbackX: 0,
    knockbackY: 0,
    deathTimer: 0,
    deathFade: 1,
    size: 36,
    // 答题数据
    quizQuestions: [
      {
        question: '在Python中，以下哪个是正确的变量命名？',
        options: ['2name = "Alice"', 'my_name = "Alice"', 'class = "Alice"', 'my-name = "Alice"'],
        answer: 1,
        codeHint: null
      },
      {
        question: '执行以下代码后，x的值是多少？\nx = 10\nx = x + 5',
        options: ['10', '15', 'x + 5', '报错'],
        answer: 1,
        codeHint: 'x = 10\nx = x + 5  # x被重新赋值为原来的值加5'
      },
      {
        question: 'Python中变量的命名规则，以下说法错误的是？',
        options: ['变量名可以包含字母、数字、下划线', '变量名不能以数字开头', '变量名区分大小写(name 和 Name 不同)', '变量名可以使用Python关键字如 if'],
        answer: 3,
        codeHint: null
      }
    ]
  },
  {
    id: 2,
    x: 900,
    y: 450,
    emoji: '🐏',
    name: '黑羊·类型',
    topicDesc: '【数据类型】识别int、float、str、bool等基本数据类型',
    hp: 90,
    maxHp: 90,
    speed: 70,
    damage: 12,
    attackRange: 55,
    detectRange: 180,
    attackCooldown: 0,
    state: 'patrol',
    patrolCenterX: 900,
    patrolCenterY: 450,
    patrolRadius: 100,
    patrolAngle: Math.PI,
    direction: -1,
    hitFlash: 0,
    knockbackX: 0,
    knockbackY: 0,
    deathTimer: 0,
    deathFade: 1,
    size: 40,
    quizQuestions: [
      {
        question: 'type(3.14) 的返回值是什么？',
        options: ['int', 'float', 'str', 'double'],
        answer: 1,
        codeHint: 'type(3.14)  # 3.14 是浮点数'
      },
      {
        question: '以下哪个表达式的结果是 bool 类型？',
        options: ['5 + 3', '"hello" + "world"', '10 > 5', '[1, 2, 3]'],
        answer: 2,
        codeHint: '10 > 5  # 比较运算符返回布尔值 True 或 False'
      },
      {
        question: 'Python中，"Hello" + "World" 的结果是什么？',
        options: ['HelloWorld', 'Hello World', '报错', '["Hello", "World"]'],
        answer: 0,
        codeHint: '"Hello" + "World"  # 字符串拼接'
      }
    ]
  },
  {
    id: 3,
    x: 450,
    y: 550,
    emoji: '🐐',
    name: '山羊·条件',
    topicDesc: '【条件判断】掌握if/elif/else让程序做出选择',
    hp: 45,
    maxHp: 45,
    speed: 130,
    damage: 6,
    attackRange: 45,
    detectRange: 220,
    attackCooldown: 0,
    state: 'patrol',
    patrolCenterX: 450,
    patrolCenterY: 550,
    patrolRadius: 60,
    patrolAngle: Math.PI / 2,
    direction: 1,
    hitFlash: 0,
    knockbackX: 0,
    knockbackY: 0,
    deathTimer: 0,
    deathFade: 1,
    size: 32,
    quizQuestions: [
      {
        question: '下面代码输出什么？\nif 10 > 5:\n    print("A")\nelse:\n    print("B")',
        options: ['A', 'B', 'AB', '什么都不输出'],
        answer: 0,
        codeHint: 'if 10 > 5:   # 条件为True\n    print("A")  # 执行这个分支\nelse:\n    print("B")  # 不执行'
      },
      {
        question: '要判断x是否在5到10之间，正确的写法是？',
        options: ['if 5 < x < 10:', 'if 5 < x and x < 10:', '以上两种都可以', '以上都不对'],
        answer: 2,
        codeHint: '# Python支持链式比较\nif 5 < x < 10:  # 等价于 5 < x and x < 10'
      },
      {
        question: 'elif 的作用是什么？',
        options: ['结束if语句块', '表示"否则如果"，检查另一个条件', '循环执行代码', '定义函数'],
        answer: 1,
        codeHint: 'if x > 10:\n    print("大")\nelif x > 5:  # 否则如果x>5\n    print("中")\nelse:\n    print("小")'
      }
    ]
  }
]

// 相机
const camera = ref({ x: 0, y: 0 })

// Canvas context
let ctx = null
let minimapCtx = null
let animationId = null
let lastTime = 0

// ========== 工具函数 ==========

function distance(x1, y1, x2, y2) {
  return Math.sqrt((x2 - x1) ** 2 + (y2 - y1) ** 2)
}

function clamp(val, min, max) {
  return Math.max(min, Math.min(max, val))
}

function getTileAt(x, y) {
  const col = Math.floor(x / TILE_WIDTH)
  const row = Math.floor(y / TILE_HEIGHT)
  if (col >= 0 && col < MAP_COLS && row >= 0 && row < MAP_ROWS) {
    return mapData[row][col]
  }
  return -1
}

function isBlocked(x, y, radius = 16) {
  // 检查周围的格子
  const checks = [
    [x - radius, y - radius],
    [x + radius, y - radius],
    [x - radius, y + radius],
    [x + radius, y + radius],
    [x, y]
  ]
  for (const [cx, cy] of checks) {
    const tile = getTileAt(cx, cy)
    if (tile === TERRAIN.TREE || tile === TERRAIN.ROCK || tile === TERRAIN.WATER) {
      return true
    }
  }
  return false
}

function circleCollision(x1, y1, r1, x2, y2, r2) {
  return distance(x1, y1, x2, y2) < r1 + r2
}

// ========== 输入处理 ==========

function handleKeyDown(e) {
  const key = e.key
  if (key in keys.value) {
    keys.value[key] = true
    e.preventDefault()
  }
  // 攻击键（保留但不再用于触发答题，可后续扩展）
  if (key === 'j' || key === 'J' || key === ' ') {
    keys.value[key] = true
    e.preventDefault()
  }
}

function handleKeyUp(e) {
  const key = e.key
  if (key in keys.value) {
    keys.value[key] = false
  }
  if (key === 'j' || key === 'J' || key === ' ') {
    keys.value[key] = false
  }
}

// ========== 碰撞触发答题系统 ==========

// 碰撞触发冷却标志（防止连续触发）
let quizTriggerCooldown = 0

function checkMonsterCollision() {
  if (showQuiz.value || quizTriggerCooldown > 0) return

  const p = player.value
  const collisionRadius = 20 + 18 // 玩家半径 + 怪物半径的大致值

  for (const m of monsters) {
    if (m.state === 'dead') continue
    const dist = distance(p.x, p.y, m.x, m.y)
    // 碰撞判定：两者中心距离小于碰撞半径之和
    if (dist < collisionRadius) {
      // 触发答题！
      // 面向怪物
      if (Math.abs(m.x - p.x) > Math.abs(m.y - p.y)) {
        p.direction = m.x > p.x ? 'right' : 'left'
      } else {
        p.direction = m.y > p.y ? 'down' : 'up'
      }

      // 播放碰撞特效
      p.isAttacking = true
      p.attackTimer = 300
      p.attackCooldown = currentWeapon.value.cooldown

      const dirOffset = getDirectionOffset(p.direction)
      attackEffects.push({
        x: p.x + dirOffset.x * 30,
        y: p.y + dirOffset.y * 20,
        angle: getAttackAngle(p.direction),
        timer: 250,
        maxTimer: 250,
        direction: p.direction
      })

      openQuiz(m)

      // 设置冷却，防止重复触发
      quizTriggerCooldown = 1.5 // 1.5秒内不再触发
      break // 一次只触发一个怪物
    }
  }
}

// ========== 答题系统 ==========

function openQuiz(monster) {
  currentQuizMonster.value = monster
  currentQuestionIndex.value = 0
  quizResult.value = null
  selectedOptionIndex.value = -1
  currentQuestion.value = monster.quizQuestions[0]
  showQuiz.value = true
}

function selectAnswer(optionIndex) {
  if (quizResult.value !== null) return
  selectedOptionIndex.value = optionIndex

  if (optionIndex === currentQuestion.value.answer) {
    // 回答正确
    quizResult.value = 'correct'
    killMonsterByQuiz(currentQuizMonster.value)
  } else {
    // 回答错误
    quizResult.value = 'wrong'
    // 扣除玩家HP作为惩罚
    player.value.hp -= 5
    player.value.hitFlash = 6
    floatingTexts.push({
      x: player.value.x,
      y: player.value.y - 30,
      text: '-5❌',
      color: '#ff6666',
      timer: 800,
      vy: -50
    })
    if (player.value.hp <= 0) {
      player.value.hp = 0
      showQuiz.value = false
      showGameOver.value = true
    }
  }
}

function retryQuiz() {
  // 换一题（如果有更多题目，否则重试当前题）
  const monster = currentQuizMonster.value
  if (currentQuestionIndex.value < monster.quizQuestions.length - 1) {
    currentQuestionIndex.value++
  }
  quizResult.value = null
  selectedOptionIndex.value = -1
  currentQuestion.value = monster.quizQuestions[currentQuestionIndex.value]
}

function closeQuizSuccess() {
  showQuiz.value = false
  currentQuizMonster.value = null
  currentQuestion.value = null
}

function killMonsterByQuiz(monster) {
  // 播放受击音效
  playHitSound()

  monster.hp = 0
  monster.state = 'dead'
  monster.deathTimer = 60
  killCount.value++
  gold.value += Math.floor(20 + Math.random() * 15)
  exp.value += Math.floor(40 + Math.random() * 20)

  // 浮动文字效果
  floatingTexts.push({
    x: monster.x,
    y: monster.y - monster.size,
    text: `咩~ 被击败! ✨`,
    color: '#ffd700',
    timer: 1200,
    vy: -40
  })

  floatingTexts.push({
    x: monster.x,
    y: monster.y - monster.size - 25,
    text: `+${Math.floor(15 + Math.random() * 10)}💰`,
    color: '#ffd700',
    timer: 1200,
    vy: -35
  })
}

function playHitSound() {
  if (hitSoundAudio.value) {
    hitSoundAudio.value.currentTime = 0
    hitSoundAudio.value.volume = 0.8
    hitSoundAudio.value.play().catch(() => {
      // 浏览器可能阻止自动播放，忽略错误
    })
  }
}

function getDirectionOffset(dir) {
  switch (dir) {
    case 'up': return { x: 0, y: -1 }
    case 'down': return { x: 0, y: 1 }
    case 'left': return { x: -1, y: 0 }
    case 'right': return { x: 1, y: 0 }
    default: return { x: 0, y: 1 }
  }
}

function getAttackAngle(dir) {
  switch (dir) {
    case 'up': return -Math.PI / 2
    case 'down': return Math.PI / 2
    case 'left': return Math.PI
    case 'right': return 0
    default: return Math.PI / 2
  }
}

function dealDamageToMonster(monster, damage) {
  // 浮动伤害浮动 ±20%
  const actualDamage = Math.floor(damage * (0.8 + Math.random() * 0.4))
  monster.hp -= actualDamage

  // 闪白效果
  monster.hitFlash = 8

  // 击退
  const angle = Math.atan2(monster.y - player.value.y, monster.x - player.value.x)
  monster.knockbackX = Math.cos(angle) * 30
  monster.knockbackY = Math.sin(angle) * 20

  // 浮动伤害文字
  floatingTexts.push({
    x: monster.x,
    y: monster.y - monster.size,
    text: `-${actualDamage}`,
    color: '#ff4444',
    timer: 1000,
    vy: -60
  })

  // 死亡判断
  if (monster.hp <= 0) {
    monster.hp = 0
    monster.state = 'dead'
    monster.deathTimer = 60
    killCount.value++
    gold.value += Math.floor(20 + Math.random() * 15)
    exp.value += Math.floor(40 + Math.random() * 20)

    // 掉落物品
    floatingTexts.push({
      x: monster.x,
      y: monster.y - monster.size,
      text: `+${Math.floor(15 + Math.random() * 10)}💰`,
      color: '#ffd700',
      timer: 1200,
      vy: -40
    })
  }
}

// ========== 怪物AI ==========

function updateMonsterAI(m, dt) {
  if (m.state === 'dead') {
    m.deathTimer -= dt * 60
    m.deathFade = Math.max(0, m.deathTimer / 60)
    return
  }

  const p = player.value
  const dist = distance(m.x, m.y, p.x, p.y)

  // 冷却减少
  if (m.attackCooldown > 0) m.attackCooldown -= dt * 1000

  // 闪白衰减
  if (m.hitFlash > 0) m.hitFlash -= dt * 30

  // 击退衰减
  if (m.knockbackX !== 0 || m.knockbackY !== 0) {
    m.knockbackX *= 0.85
    m.knockbackY *= 0.85
    if (Math.abs(m.knockbackX) < 0.5) m.knockbackX = 0
    if (Math.abs(m.knockbackY) < 0.5) m.knockbackY = 0
  }

  switch (m.state) {
    case 'patrol':
      m.patrolAngle += m.direction * dt * 0.8
      const targetPx = m.patrolCenterX + Math.cos(m.patrolAngle) * m.patrolRadius
      const targetPy = m.patrolCenterY + Math.sin(m.patrolAngle) * m.patrolRadius * 0.6

      const dx = targetPx - m.x
      const dy = targetPy - m.y
      const moveDist = m.speed * dt
      const d = Math.sqrt(dx * dx + dy * dy)
      if (d > 1) {
        let nx = m.x + (dx / d) * moveDist + m.knockbackX
        let ny = m.y + (dy / d) * moveDist + m.knockbackY
        if (!isBlocked(nx, ny, m.size / 2)) {
          m.x = nx
          m.y = ny
        }
      }

      // 发现玩家
      if (dist < m.detectRange) {
        m.state = 'chase'
      }
      break

    case 'chase':
      // 追击玩家
      const cdx = p.x - m.x
      const cdy = p.y - m.y
      const cdist = Math.sqrt(cdx * cdx + cdy * cdy)
      const chaseSpeed = m.speed * 1.3
      if (cdist > 1) {
        let nx = m.x + (cdx / cdist) * chaseSpeed * dt + m.knockbackX
        let ny = m.y + (cdy / cdist) * chaseSpeed * dt + m.knockbackY
        if (!isBlocked(nx, ny, m.size / 2)) {
          m.x = nx
          m.y = ny
        }
      }

      // 进入攻击范围
      if (dist < m.attackRange) {
        m.state = 'attack'
      }
      // 丢失目标
      if (dist > m.detectRange * 1.5) {
        m.state = 'patrol'
      }
      break

    case 'attack':
      // 攻击玩家
      if (m.attackCooldown <= 0) {
        m.attackCooldown = 1500 + Math.random() * 500
        // 造成伤害
        if (p.invincible <= 0) {
          const dmg = m.damage
          p.hp -= dmg
          p.hitFlash = 6
          p.invincible = 0.5 // 无敌时间

          floatingTexts.push({
            x: p.x,
            y: p.y - 30,
            text: `-${dmg}`,
            color: '#ff6666',
            timer: 800,
            vy: -50
          })

          if (p.hp <= 0) {
            p.hp = 0
            showGameOver.value = true
          }
        }
      }

      // 玩家跑远后追击
      if (dist > m.attackRange + 20) {
        m.state = 'chase'
      }
      break
  }
}

// ========== 更新逻辑 ==========

function update(dt) {
  const p = player.value

  // 玩家死亡则不更新
  if (showGameOver.value || showVictory.value) return

  // 移动玩家
  let dx = 0
  let dy = 0
  if (keys.value.w || keys.value.ArrowUp) { dy -= 1; p.direction = 'up' }
  if (keys.value.s || keys.value.ArrowDown) { dy += 1; p.direction = 'down' }
  if (keys.value.a || keys.value.ArrowLeft) { dx -= 1; p.direction = 'left' }
  if (keys.value.d || keys.value.ArrowRight) { dx += 1; p.direction = 'right' }

  if (dx !== 0 || dy !== 0) {
    const len = Math.sqrt(dx * dx + dy * dy)
    dx /= len
    dy /= len
    const newX = p.x + dx * p.speed * dt
    const newY = p.y + dy * p.speed * dt

    if (!isBlocked(newX, p.y, 18)) p.x = newX
    if (!isBlocked(p.x, newY, 18)) p.y = newY

    // 边界限制
    p.x = clamp(p.x, 30, MAP_WIDTH - 30)
    p.y = clamp(p.y, 30, MAP_HEIGHT - 30)
  }

  // 攻击冷却和动画
  if (p.attackCooldown > 0) p.attackCooldown -= dt * 1000
  if (p.isAttacking) {
    p.attackTimer -= dt * 1000
    if (p.attackTimer <= 0) {
      p.isAttacking = false
    }
  }

  // 闪白衰减
  if (p.hitFlash > 0) p.hitFlash -= dt * 20
  if (p.invincible > 0) p.invincible -= dt

  // 碰撞触发答题冷却衰减
  if (quizTriggerCooldown > 0) quizTriggerCooldown -= dt

  // 更新怪物
  for (const m of monsters) {
    updateMonsterAI(m, dt)
  }

  // 检测玩家与怪物的碰撞 → 触发答题
  checkMonsterCollision()

  // 更新攻击特效
  attackEffects = attackEffects.filter(e => {
    e.timer -= dt * 1000
    return e.timer > 0
  })

  // 更新浮动文字
  floatingTexts = floatingTexts.filter(t => {
    t.y += t.vy * dt
    t.vy *= 0.95
    t.timer -= dt * 1000
    return t.timer > 0
  })

  // 相机跟随
  camera.value.x = p.x - canvasWidth.value / 2
  camera.value.y = p.y - canvasHeight.value / 2
  camera.value.x = clamp(camera.value.x, 0, MAP_WIDTH - canvasWidth.value)
  camera.value.y = clamp(camera.value.y, 0, MAP_HEIGHT - canvasHeight.value)

  // 检查胜利条件
  const aliveMonsters = monsters.filter(m => m.state !== 'dead')
  if (aliveMonsters.length === 0 && !showVictory.value) {
    setTimeout(() => {
      showVictory.value = true
    }, 500)
  }
}

// ========== 渲染 ==========

function render() {
  if (!ctx) return

  ctx.clearRect(0, 0, canvasWidth.value, canvasHeight.value)

  const cam = camera.value

  // ===== 绘制地图 =====
  renderMap(cam)

  // ===== 收集所有渲染实体，按Y排序 =====
  const renderList = []

  // 玩家
  renderList.push({ type: 'player', y: player.value.y, data: player.value })

  // 怪物
  for (const m of monsters) {
    if (m.deathFade > 0) {
      renderList.push({ type: 'monster', y: m.y, data: m })
    }
  }

  // 掉落物品
  for (const item of dropItems) {
    renderList.push({ type: 'drop', y: item.y, data: item })
  }

  // Y轴排序
  renderList.sort((a, b) => a.y - b.y)

  // ===== 绘制实体 =====
  for (const entity of renderList) {
    const screenX = entity.data.x - cam.x
    const screenY = entity.data.y - cam.y

    switch (entity.type) {
      case 'player':
        renderPlayer(screenX, screenY, entity.data)
        break
      case 'monster':
        renderMonster(screenX, screenY, entity.data)
        break
      case 'drop':
        renderDropItem(screenX, screenY, entity.data)
        break
    }
  }

  // ===== 绘制攻击特效（最上层）=====
  for (const effect of attackEffects) {
    renderAttackEffect(effect.x - cam.x, effect.y - cam.y, effect)
  }

  // ===== 绘制浮动文字 =====
  for (const ft of floatingTexts) {
    renderFloatingText(ft.x - cam.x, ft.y - cam.y, ft)
  }

  // ===== 绘制小地图 =====
  renderMinimap()
}

function renderMap(cam) {
  const startCol = Math.max(0, Math.floor(cam.x / TILE_WIDTH))
  const endCol = Math.min(MAP_COLS, Math.ceil((cam.x + canvasWidth.value) / TILE_WIDTH) + 1)
  const startRow = Math.max(0, Math.floor(cam.y / TILE_HEIGHT))
  const endRow = Math.min(MAP_ROWS, Math.ceil((cam.y + canvasHeight.value) / TILE_HEIGHT) + 1)

  for (let row = startRow; row < endRow; row++) {
    for (let col = startCol; col < endCol; col++) {
      const tile = mapData[row][col]
      const sx = col * TILE_WIDTH - cam.x
      const sy = row * TILE_HEIGHT - cam.y

      drawTile(sx, sy, tile, col, row)
    }
  }
}

function drawTile(sx, sy, tile, col, row) {
  switch (tile) {
    case TERRAIN.GRASS:
      ctx.fillStyle = '#3a7d44'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      // 草地纹理细节
      ctx.fillStyle = '#4a9d54'
      for (let i = 0; i < 3; i++) {
        const gx = sx + ((col * 7 + i * 19) % (TILE_WIDTH - 6)) + 3
        const gy = sy + ((row * 11 + i * 13) % (TILE_HEIGHT - 6)) + 3
        ctx.beginPath()
        ctx.arc(gx, gy, 2, 0, Math.PI * 2)
        ctx.fill()
      }
      break

    case TERRAIN.GRASS_DARK:
      ctx.fillStyle = '#2d6b35'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      ctx.fillStyle = '#3a7d44'
      for (let i = 0; i < 2; i++) {
        const gx = sx + ((col * 13 + i * 23) % (TILE_WIDTH - 8)) + 4
        const gy = sy + ((row * 17 + i * 7) % (TILE_HEIGHT - 8)) + 4
        ctx.beginPath()
        ctx.arc(gx, gy, 1.5, 0, Math.PI * 2)
        ctx.fill()
      }
      break

    case TERRAIN.PATH:
      ctx.fillStyle = '#c4a86a'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      // 路径纹理
      ctx.fillStyle = '#b89a5a'
      for (let i = 0; i < 4; i++) {
        const px = sx + ((col * 9 + i * 15) % TILE_WIDTH)
        const py = sy + ((row * 9 + i * 11) % TILE_HEIGHT)
        ctx.beginPath()
        ctx.arc(px, py, 1.5, 0, Math.PI * 2)
        ctx.fill()
      }
      break

    case TERRAIN.TREE:
      // 先画下面的草地
      ctx.fillStyle = '#3a7d44'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      // 树干
      ctx.fillStyle = '#5c3d2e'
      ctx.fillRect(sx + TILE_WIDTH / 2 - 6, sy + TILE_HEIGHT / 2, 12, TILE_HEIGHT / 2 + 4)
      // 树冠
      ctx.fillStyle = '#1a5c28'
      ctx.beginPath()
      ctx.arc(sx + TILE_WIDTH / 2, sy + TILE_HEIGHT / 2 - 4, 22, 0, Math.PI * 2)
      ctx.fill()
      ctx.fillStyle = '#247a34'
      ctx.beginPath()
      ctx.arc(sx + TILE_WIDTH / 2 - 6, sy + TILE_HEIGHT / 2 + 2, 14, 0, Math.PI * 2)
      ctx.fill()
      ctx.beginPath()
      ctx.arc(sx + TILE_WIDTH / 2 + 7, sy + TILE_HEIGHT / 2 + 2, 14, 0, Math.PI * 2)
      ctx.fill()
      break

    case TERRAIN.ROCK:
      ctx.fillStyle = '#3a7d44'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      // 石头
      ctx.fillStyle = '#6b6b6b'
      ctx.beginPath()
      ctx.moveTo(sx + 12, sy + TILE_HEIGHT - 8)
      ctx.lineTo(sx + 22, sy + 12)
      ctx.lineTo(sx + 44, sy + 10)
      ctx.lineTo(sx + 52, sy + TILE_HEIGHT - 10)
      ctx.closePath()
      ctx.fill()
      ctx.fillStyle = '#888'
      ctx.beginPath()
      ctx.moveTo(sx + 20, sy + TILE_HEIGHT - 8)
      ctx.lineTo(sx + 26, sy + 18)
      ctx.lineTo(sx + 38, sy + 16)
      ctx.lineTo(sx + 44, sy + TILE_HEIGHT - 10)
      ctx.closePath()
      ctx.fill()
      break

    case TERRAIN.WATER:
      ctx.fillStyle = '#2a5a6a'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      ctx.fillStyle = '#3a7a8a'
      const waveOffset = Date.now() / 500
      for (let i = 0; i < 3; i++) {
        const wx = sx + 8 + i * 18
        const wy = sy + 20 + Math.sin(waveOffset + i) * 4
        ctx.beginPath()
        ctx.ellipse(wx, wy, 8, 3, 0, 0, Math.PI * 2)
        ctx.fill()
      }
      break

    case TERRAIN.FLOWER:
      ctx.fillStyle = '#3a7d44'
      ctx.fillRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
      // 小花
      const flowerColors = ['#ff6b8a', '#ffe066', '#ff9f43', '#ee5a9e']
      const fc = flowerColors[(col + row) % flowerColors.length]
      ctx.fillStyle = fc
      for (let petal = 0; petal < 5; petal++) {
        const angle = (petal / 5) * Math.PI * 2
        const fx = sx + 20 + Math.cos(angle) * 5
        const fy = sy + 25 + Math.sin(angle) * 5
        ctx.beginPath()
        ctx.arc(fx, fy, 3, 0, Math.PI * 2)
        ctx.fill()
      }
      ctx.fillStyle = '#ffee00'
      ctx.beginPath()
      ctx.arc(sx + 20, sy + 25, 2.5, 0, Math.PI * 2)
      ctx.fill()
      break
  }

  // 格子边框（微弱）
  ctx.strokeStyle = 'rgba(0,0,0,0.08)'
  ctx.lineWidth = 0.5
  ctx.strokeRect(sx, sy, TILE_WIDTH, TILE_HEIGHT)
}

function renderPlayer(x, y, p) {
  ctx.save()

  // 阴影
  ctx.fillStyle = 'rgba(0,0,0,0.25)'
  ctx.beginPath()
  ctx.ellipse(x, y + p.height / 2 - 2, 16, 7, 0, 0, Math.PI * 2)
  ctx.fill()

  // 闪白效果（受伤）
  if (p.hitFlash > 0 && Math.floor(p.hitFlash) % 2 === 0) {
    ctx.globalAlpha = 0.5
    ctx.fillStyle = '#ffffff'
    ctx.fillRect(x - p.width / 2, y - p.height / 2, p.width, p.height)
    ctx.globalAlpha = 1
  }

  // 无敌闪烁
  if (p.invincible > 0 && Math.floor(p.invincible * 10) % 2 === 0) {
    ctx.globalAlpha = 0.5
  }

  // 身体
  ctx.font = `${p.height}px serif`
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'

  // 根据方向选择表情符号朝向
  let emoji = '🧙‍♂️'
  ctx.fillText(emoji, x, y)

  // 方向指示器（小箭头）
  const arrowOffset = getDirectionOffset(p.direction)
  ctx.fillStyle = 'rgba(255,255,255,0.6)'
  ctx.beginPath()
  ctx.moveTo(x + arrowOffset.x * 22, y + arrowOffset.y * 22)
  ctx.lineTo(x + arrowOffset.x * 22 - arrowOffset.y * 6, y + arrowOffset.y * 22 + arrowOffset.x * 6)
  ctx.lineTo(x + arrowOffset.x * 22 + arrowOffset.y * 6, y + arrowOffset.y * 22 - arrowOffset.x * 6)
  ctx.closePath()
  ctx.fill()

  // 攻击动画 - 武器挥动
  if (p.isAttacking) {
    const progress = 1 - p.attackTimer / 250
    const swingAngle = progress * Math.PI * 1.2 - Math.PI * 0.6
    const baseAngle = getAttackAngle(p.direction)
    const totalAngle = baseAngle + swingAngle

    ctx.strokeStyle = '#ddd'
    ctx.lineWidth = 4
    ctx.lineCap = 'round'
    ctx.beginPath()
    ctx.moveTo(x, y - 5)
    const swordLen = 35
    ctx.lineTo(
      x + Math.cos(totalAngle) * swordLen,
      y + Math.sin(totalAngle) * swordLen - 5
    )
    ctx.stroke()

    // 剑刃光效
    ctx.strokeStyle = 'rgba(200,220,255,0.7)'
    ctx.lineWidth = 2
    ctx.stroke()
  }

  ctx.restore()
}

function renderMonster(x, y, m) {
  ctx.save()

  const alpha = m.deathFade
  ctx.globalAlpha = alpha

  // 阴影
  ctx.fillStyle = `rgba(0,0,0,${0.25 * alpha})`
  ctx.beginPath()
  ctx.ellipse(x, y + m.size / 2 - 2, m.size / 2 + 2, m.size / 4 + 1, 0, 0, Math.PI * 2)
  ctx.fill()

  // 闪白（被击中）
  if (m.hitFlash > 0 && Math.floor(m.hitFlash) % 2 === 0) {
    ctx.fillStyle = '#ffffff'
    ctx.fillRect(x - m.size / 2, y - m.size / 2, m.size, m.size)
  }

  // 怪物Emoji
  ctx.font = `${m.size}px serif`
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'

  // 死亡时缩小+旋转效果
  if (m.state === 'dead') {
    ctx.translate(x, y)
    const scale = alpha
    ctx.scale(scale, scale)
    ctx.rotate((1 - alpha) * Math.PI * 0.5)
    ctx.translate(-x, -y)
  }

  ctx.fillText(m.emoji, x, y)

  ctx.restore()

  // 血条（死亡时不显示或显示空血条）
  if (m.state !== 'dead' || m.deathFade > 0.5) {
    const barWidth = 44
    const barHeight = 5
    const barX = x - barWidth / 2
    const barY = y - m.size / 2 - 12

    // 背景
    ctx.fillStyle = 'rgba(0,0,0,0.6)'
    ctx.fillRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2)

    // 血量
    const hpRatio = m.hp / m.maxHp
    let hpColor = '#44cc44'
    if (hpRatio < 0.3) hpColor = '#cc3333'
    else if (hpRatio < 0.6) hpColor = '#ccaa33'

    ctx.fillStyle = hpColor
    ctx.fillRect(barX, barY, barWidth * hpRatio * alpha, barHeight)

    // 边框
    ctx.strokeStyle = 'rgba(0,0,0,0.8)'
    ctx.lineWidth = 1
    ctx.strokeRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2)
  }

  // 名字标签
  if (m.state !== 'dead') {
    ctx.font = '10px sans-serif'
    ctx.fillStyle = 'rgba(255,255,255,0.85)'
    ctx.textAlign = 'center'
    ctx.fillText(m.name, x, y - m.size / 2 - 20)
  }
}

function renderDropItem(x, y, item) {
  ctx.save()
  ctx.font = '24px serif'
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.shadowColor = 'rgba(255,215,0,0.5)'
  ctx.shadowBlur = 8
  ctx.fillText(item.icon, x, y)
  ctx.restore()
}

function renderAttackEffect(x, y, effect) {
  ctx.save()
  const progress = 1 - effect.timer / effect.maxTimer
  const alpha = 1 - progress

  // 弧线斩击效果
  const baseAngle = getAttackAngle(effect.direction)
  const sweepAngle = Math.PI * 0.8 * (1 - progress * 0.5)
  const radius = 40 + progress * 30

  ctx.strokeStyle = `rgba(255,255,255,${alpha * 0.8})`
  ctx.lineWidth = 4 - progress * 2
  ctx.lineCap = 'round'
  ctx.beginPath()
  ctx.arc(
    x,
    y,
    radius,
    baseAngle - sweepAngle / 2,
    baseAngle + sweepAngle / 2
  )
  ctx.stroke()

  // 内层光效
  ctx.strokeStyle = `rgba(200,230,255,${alpha * 0.5})`
  ctx.lineWidth = 2
  ctx.stroke()

  ctx.restore()
}

function renderFloatingText(x, y, ft) {
  ctx.save()
  const alpha = ft.timer / 1000
  ctx.globalAlpha = alpha
  ctx.font = 'bold 18px sans-serif'
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'

  // 描边
  ctx.strokeStyle = 'rgba(0,0,0,0.7)'
  ctx.lineWidth = 3
  ctx.strokeText(ft.text, x, y)

  // 文字
  ctx.fillStyle = ft.color
  ctx.fillText(ft.text, x, y)

  ctx.restore()
}

function renderMinimap() {
  if (!minimapCtx) return

  const mmW = 160
  const mmH = 120
  const scale = mmW / MAP_WIDTH

  minimapCtx.clearRect(0, 0, mmW, mmH)

  // 背景
  minimapCtx.fillStyle = '#1a3a1a'
  minimapCtx.fillRect(0, 0, mmW, mmH)

  // 地形
  for (let row = 0; row < MAP_ROWS; row++) {
    for (let col = 0; col < MAP_COLS; col++) {
      const tile = mapData[row][col]
      let color = '#3a7d44'
      switch (tile) {
        case TERRAIN.TREE: color = '#1a4a1a'; break
        case TERRAIN.ROCK: color = '#555'; break
        case TERRAIN.PATH: color = '#c4a86a'; break
        case TERRAIN.WATER: color = '#2a5a6a'; break
        case TERRAIN.GRASS_DARK: color = '#2d6b35'; break
      }
      minimapCtx.fillStyle = color
      minimapCtx.fillRect(col * TILE_WIDTH * scale, row * TILE_HEIGHT * scale, TILE_WIDTH * scale + 0.5, TILE_HEIGHT * scale + 0.5)
    }
  }

  // 视野框
  minimapCtx.strokeStyle = 'rgba(255,255,255,0.5)'
  minimapCtx.lineWidth = 1
  minimapCtx.strokeRect(
    camera.value.x * scale,
    camera.value.y * scale,
    canvasWidth.value * scale,
    canvasHeight.value * scale
  )

  // 怪物点
  for (const m of monsters) {
    if (m.state === 'dead') continue
    minimapCtx.fillStyle = '#ff4444'
    minimapCtx.beginPath()
    minimapCtx.arc(m.x * scale, m.y * scale, 3, 0, Math.PI * 2)
    minimapCtx.fill()
  }

  // 玩家点
  minimapCtx.fillStyle = '#44aaff'
  minimapCtx.beginPath()
  minimapCtx.arc(player.value.x * scale, player.value.y * scale, 4, 0, Math.PI * 2)
  minimapCtx.fill()
  minimapCtx.strokeStyle = '#fff'
  minimapCtx.lineWidth = 1
  minimapCtx.stroke()
}

// ========== 游戏循环 ==========

function gameLoop(timestamp) {
  if (!lastTime) lastTime = timestamp
  const dt = Math.min((timestamp - lastTime) / 1000, 0.05) // 最大50ms防止跳帧
  lastTime = timestamp

  update(dt)
  render()

  animationId = requestAnimationFrame(gameLoop)
}

// ========== 重新开始 ==========

function restartGame() {
  // 重置玩家
  player.value = {
    x: 320,
    y: 340,
    width: 40,
    height: 56,
    speed: 180,
    hp: 100,
    maxHp: 100,
    direction: 'down',
    isAttacking: false,
    attackTimer: 0,
    attackCooldown: 0,
    facingRight: true,
    hitFlash: 0,
    invincible: 0
  }

  // 重置答题状态
  showQuiz.value = false
  currentQuizMonster.value = null
  currentQuestion.value = null
  quizResult.value = null
  selectedOptionIndex.value = -1
  quizTriggerCooldown = 0

  // 重置怪物（含完整答题数据）
  monsters = [
    {
      id: 1,
      x: 600, y: 250,
      emoji: '🐑', name: '白羊·变量',
      topicDesc: '【变量】学会用变量捕获和存储信息',
      hp: 60, maxHp: 60, speed: 90, damage: 8,
      attackRange: 50, detectRange: 200, attackCooldown: 0,
      state: 'patrol', patrolCenterX: 600, patrolCenterY: 250,
      patrolRadius: 80, patrolAngle: 0, direction: 1,
      hitFlash: 0, knockbackX: 0, knockbackY: 0,
      deathTimer: 0, deathFade: 1, size: 36,
      quizQuestions: [
        { question: '在Python中，以下哪个是正确的变量命名？', options: ['2name = "Alice"', 'my_name = "Alice"', 'class = "Alice"', 'my-name = "Alice"'], answer: 1, codeHint: null },
        { question: '执行后x的值？x=10\nx=x+5', options: ['10', '15', 'x+5', '报错'], answer: 1, codeHint: 'x = 10\nx = x + 5' },
        { question: '变量命名规则错误的是？', options: ['可含字母数字下划线', '不能以数字开头', '区分大小写', '可用关键字if作变量名'], answer: 3, codeHint: null }
      ]
    },
    {
      id: 2,
      x: 900, y: 450,
      emoji: '🐏', name: '黑羊·类型',
      topicDesc: '【数据类型】识别int、float、str、bool等基本数据类型',
      hp: 90, maxHp: 90, speed: 70, damage: 12,
      attackRange: 55, detectRange: 180, attackCooldown: 0,
      state: 'patrol', patrolCenterX: 900, patrolCenterY: 450,
      patrolRadius: 100, patrolAngle: Math.PI, direction: -1,
      hitFlash: 0, knockbackX: 0, knockbackY: 0,
      deathTimer: 0, deathFade: 1, size: 40,
      quizQuestions: [
        { question: 'type(3.14) 的返回值？', options: ['int', 'float', 'str', 'double'], answer: 1, codeHint: 'type(3.14)' },
        { question: '结果为bool类型？', options: ['5+3', '"hello"+"world"', '10>5', '[1,2,3]'], answer: 2, codeHint: '10 > 5' },
        { question: '"Hello"+"World" 结果？', options: ['HelloWorld', 'Hello World', '报错', '["Hello","World"]'], answer: 0, codeHint: '# 字符串拼接' }
      ]
    },
    {
      id: 3,
      x: 450, y: 550,
      emoji: '🐐', name: '山羊·条件',
      topicDesc: '【条件判断】掌握if/elif/else让程序做出选择',
      hp: 45, maxHp: 45, speed: 130, damage: 6,
      attackRange: 45, detectRange: 220, attackCooldown: 0,
      state: 'patrol', patrolCenterX: 450, patrolCenterY: 550,
      patrolRadius: 60, patrolAngle: Math.PI / 2, direction: 1,
      hitFlash: 0, knockbackX: 0, knockbackY: 0,
      deathTimer: 0, deathFade: 1, size: 32,
      quizQuestions: [
        { question: '输出什么？if 10>5: print("A") else: print("B")', options: ['A', 'B', 'AB', '无输出'], answer: 0, codeHint: '# 10>5 为True' },
        { question: 'x在5到10之间正确写法？', options: ['if 5<x<10:', 'if 5<x and x<10:', '都可以', '都不对'], answer: 2, codeHint: '# Python链式比较' },
        { question: 'elif的作用？', options: ['结束if', '"否则如果"', '循环代码', '定义函数'], answer: 1, codeHint: 'elif = else if' }
      ]
    }
  ]

  floatingTexts = []
  attackEffects = []
  dropItems = []
  killCount.value = 0
  gold.value = 0
  exp.value = 0
  showGameOver.value = false
  showVictory.value = false
  camera.value = { x: 0, y: 0 }
}

// ========== 生命周期 ==========

onMounted(async () => {
  await nextTick()

  if (gameCanvas.value) {
    ctx = gameCanvas.value.getContext('2d')
  }
  if (minimapCanvas.value) {
    minimapCtx = minimapCanvas.value.getContext('2d')
  }
  if (hitSoundAudio.value) {
    // 音效已就绪
  }

  // 聚焦以接收键盘事件
  if (containerRef.value) {
    containerRef.value.focus()
  }

  // 启动游戏循环
  animationId = requestAnimationFrame(gameLoop)
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
})
</script>

<style scoped>
.exploration-map {
  position: relative;
  width: 100%;
  height: 100vh;
  background: #0d1f0d;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  outline: none;
  font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
  user-select: none;
}

/* 顶部信息栏 */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  background: linear-gradient(180deg, rgba(20,50,20,0.95), rgba(15,40,15,0.9));
  border-bottom: 2px solid #2a5a2a;
  z-index: 10;
  flex-shrink: 0;
}

.zone-name {
  font-size: 16px;
  font-weight: bold;
  color: #8fbc8f;
  text-shadow: 0 1px 3px rgba(0,0,0,0.5);
}

.top-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.info-item {
  font-size: 13px;
  color: #c0e0c0;
  background: rgba(0,0,0,0.3);
  padding: 3px 10px;
  border-radius: 12px;
}

.help-btn {
  background: rgba(100,150,100,0.3);
  border: 1px solid #4a8a4a;
  color: #a0d0a0;
  padding: 3px 12px;
  border-radius: 12px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s;
}
.help-btn:hover {
  background: rgba(100,150,100,0.5);
  color: #fff;
}

/* Canvas */
canvas {
  display: block;
  flex: 1;
  image-rendering: pixelated;
}

/* 小地图 */
.minimap-container {
  position: absolute;
  top: 52px;
  right: 12px;
  z-index: 5;
  border: 2px solid #3a6a3a;
  border-radius: 6px;
  overflow: hidden;
  background: rgba(0,0,0,0.5);
  box-shadow: 0 2px 10px rgba(0,0,0,0.5);
}
.minimap-container canvas {
  display: block;
}
.minimap-label {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 9px;
  color: rgba(255,255,255,0.6);
  background: rgba(0,0,0,0.6);
  padding: 1px 0;
}

/* 底部UI */
.bottom-ui {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 16px;
  background: linear-gradient(0deg, rgba(20,50,20,0.95), rgba(15,40,15,0.9));
  border-top: 2px solid #2a5a2a;
  z-index: 10;
  flex-shrink: 0;
}

.hp-section {
  display: flex;
  align-items: center;
  gap: 8px;
}

.hp-label {
  font-size: 14px;
  color: #ff6b6b;
  font-weight: bold;
}

.hp-bar-outer {
  position: relative;
  width: 200px;
  height: 20px;
  background: rgba(0,0,0,0.6);
  border: 2px solid #4a3030;
  border-radius: 10px;
  overflow: hidden;
}

.hp-bar-inner {
  height: 100%;
  background: linear-gradient(90deg, #cc3333, #ee5555);
  transition: width 0.3s ease;
  border-radius: 8px;
}

.hp-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 11px;
  font-weight: bold;
  color: #fff;
  text-shadow: 0 1px 2px rgba(0,0,0,0.8);
  white-space: nowrap;
}

.weapon-section {
  display: flex;
  flex-direction: column;
  gap: 1px;
}
.weapon-icon {
  font-size: 13px;
  color: #ffd700;
  font-weight: bold;
}
.weapon-dmg {
  font-size: 10px;
  color: #aaa;
}

.kill-section {
  font-size: 13px;
  color: #e0e0e0;
  background: rgba(0,0,0,0.3);
  padding: 4px 12px;
  border-radius: 12px;
}

.controls-hint {
  margin-left: auto;
  font-size: 11px;
  color: rgba(180,210,180,0.6);
}

/* 胜利弹窗 */
.victory-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.75);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.victory-panel {
  background: linear-gradient(135deg, #1a3a1a, #0d2a0d);
  border: 3px solid #4a8a4a;
  border-radius: 16px;
  padding: 32px 40px;
  text-align: center;
  box-shadow: 0 0 40px rgba(74,138,74,0.3), inset 0 0 30px rgba(0,0,0,0.3);
  min-width: 360px;
  animation: popIn 0.4s ease;
}

@keyframes popIn {
  from { transform: scale(0.8); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.victory-panel h2 {
  font-size: 28px;
  color: #7fcc6f;
  margin: 0 0 8px;
  text-shadow: 0 2px 8px rgba(127,204,111,0.4);
}

.victory-subtitle {
  color: #a0c0a0;
  font-size: 14px;
  margin-bottom: 20px;
}

.reward-list {
  margin: 20px 0;
}

.reward-item {
  font-size: 16px;
  color: #d0e8d0;
  padding: 6px 0;
  letter-spacing: 1px;
.victory-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

/* 宝剑奖励展示 */
.sword-reward-display {
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.12), rgba(200, 160, 0, 0.08));
  border: 2px solid rgba(255, 215, 0, 0.35);
  border-radius: 14px;
  padding: 20px;
  margin: 16px 0;
  text-align: center;
}

.sword-icon-big {
  font-size: 56px;
  animation: sword-float 2s ease-in-out infinite;
  filter: drop-shadow(0 0 15px rgba(255, 215, 0, 0.6));
}

@keyframes sword-float {
  0%, 100% { transform: translateY(0) rotate(-5deg); }
  50% { transform: translateY(-8px) rotate(5deg); }
}

.sword-name {
  color: #ffd700;
  font-size: 22px;
  font-weight: bold;
  margin-top: 8px;
  text-shadow: 0 1px 6px rgba(255, 215, 0, 0.4);
}

.sword-desc {
  color: #c0b060;
  font-size: 13px;
  margin-top: 4px;
}

.reward-item.highlight {
  color: #7fcc6f;
  font-weight: bold;
  animation: highlight-pulse 1.5s ease-in-out infinite;
}

@keyframes highlight-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.65; }
}
}

.btn {
  display: inline-block;
  padding: 10px 20px;
  border-radius: 10px;
  text-decoration: none;
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
}

.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.3);
}

.btn-shop {
  background: linear-gradient(135deg, #d4a017, #b8860b);
  color: #fff;
  border-color: #ffd700;
}
.btn-shop:hover {
  background: linear-gradient(135deg, #e4b027, #c8961b);
}

.btn-map {
  background: linear-gradient(135deg, #2a6a2a, #1a5a1a);
  color: #a0d0a0;
  border-color: #4a9a4a;
}
.btn-map:hover {
  background: linear-gradient(135deg, #3a8a3a, #2a7a2a);
  color: #c0f0c0;
}

.btn-restart {
  background: linear-gradient(135deg, #cc3333, #aa2222);
  color: #fff;
  border-color: #ee5555;
}
.btn-restart:hover {
  background: linear-gradient(135deg, #dd4444, #bb3333);
}

.btn-close {
  background: linear-gradient(135deg, #3a6a3a, #2a5a2a);
  color: #a0d0a0;
  border-color: #4a8a4a;
  padding: 8px 24px;
  font-size: 13px;
}
.btn-close:hover {
  background: linear-gradient(135deg, #4a8a4a, #3a7a3a);
}

.gameover-panel h2 {
  color: #cc4444;
  text-shadow: 0 2px 8px rgba(204,68,68,0.4);
}

/* 帮助弹窗 */
.help-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 101;
}

.help-panel {
  background: linear-gradient(135deg, #1a2a1a, #0d1a0d);
  border: 2px solid #3a6a3a;
  border-radius: 12px;
  padding: 24px 32px;
  max-width: 420px;
  color: #c0e0c0;
  box-shadow: 0 0 30px rgba(0,0,0,0.5);
}

.help-panel h3 {
  color: #8fbc8f;
  margin: 0 0 16px;
  font-size: 18px;
}

.help-content {
  font-size: 14px;
  line-height: 1.7;
  margin-bottom: 16px;
}
.help-content p {
  margin: 6px 0;
}
.help-content ul {
  padding-left: 20px;
  margin: 6px 0;
}
.help-content li {
  margin: 3px 0;
  color: #a0c0a0;
}
.help-content strong {
  color: #cfeecf;
}

/* 答题弹窗 */
.quiz-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.75);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 102;
  animation: fadeIn 0.25s ease;
}

.quiz-panel {
  background: linear-gradient(145deg, #1a2e1a, #0f1f0f);
  border: 3px solid #4a8a4a;
  border-radius: 16px;
  padding: 28px 32px;
  width: 520px;
  max-width: 90vw;
  box-shadow: 0 0 50px rgba(74, 138, 74, 0.35), inset 0 0 30px rgba(0, 0, 0, 0.3);
  animation: popIn 0.35s ease;
}

.quiz-monster-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid rgba(74, 138, 74, 0.3);
}

.quiz-monster-emoji {
  font-size: 48px;
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(74, 138, 74, 0.15);
  border-radius: 12px;
  flex-shrink: 0;
}

.quiz-monster-info h3 {
  color: #8fcc6f;
  margin: 0 0 4px;
  font-size: 20px;
  text-shadow: 0 1px 4px rgba(127, 204, 111, 0.3);
}

.quiz-topic {
  color: #a0c0a0;
  font-size: 13px;
  margin: 0;
}

.quiz-question-box {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 10px;
  padding: 18px 20px;
  margin-bottom: 18px;
  border-left: 4px solid #667eea;
}

.quiz-question {
  color: #e8f0e8;
  font-size: 16px;
  line-height: 1.7;
  margin: 0 0 8px;
  white-space: pre-line;
  font-weight: 500;
}

.quiz-code-hint {
  background: rgba(0, 0, 0, 0.45);
  border-radius: 8px;
  padding: 10px 14px;
  margin-top: 10px;
}

.quiz-code-hint pre {
  color: #67c23a;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  line-height: 1.6;
  margin: 0;
  white-space: pre-wrap;
}

.quiz-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.quiz-option-btn {
  display: block;
  width: 100%;
  padding: 12px 18px;
  background: linear-gradient(135deg, rgba(40, 70, 40, 0.6), rgba(30, 55, 30, 0.5));
  border: 2px solid rgba(74, 138, 74, 0.35);
  border-radius: 10px;
  color: #d0e8d0;
  font-size: 15px;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s ease;
  font-family: inherit;
  line-height: 1.5;
}

.quiz-option-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(60, 100, 60, 0.7), rgba(45, 80, 45, 0.6));
  border-color: rgba(102, 180, 102, 0.6);
  transform: translateX(4px);
  color: #fff;
}

.quiz-option-btn.correct {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.35), rgba(56, 142, 60, 0.28));
  border-color: #4caf50;
  color: #a5d6a7;
  font-weight: bold;
}

.quiz-option-btn.wrong {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.3), rgba(198, 40, 40, 0.25));
  border-color: #f44336;
  color: #ef9a9a;
}

.quiz-option-btn:disabled {
  cursor: default;
}

.quiz-result-msg {
  text-align: center;
  padding: 14px;
  border-radius: 10px;
  margin-bottom: 16px;
  animation: fadeIn 0.3s ease;
}

.quiz-result-msg.correct {
  background: rgba(76, 175, 80, 0.15);
  border: 1px solid rgba(76, 175, 80, 0.35);
}

.quiz-result-msg.correct p {
  color: #81c784;
  font-size: 16px;
  font-weight: bold;
  margin: 0;
}

.quiz-result-msg.wrong {
  background: rgba(244, 67, 54, 0.15);
  border: 1px solid rgba(244, 67, 54, 0.35);
}

.quiz-result-msg.wrong p {
  color: #e57373;
  font-size: 16px;
  font-weight: bold;
  margin: 0;
}

.quiz-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
