<template>
  <div class="forest-battle" :class="'theme-' + gameMode">
    <!-- 顶部 HP 栏 -->
    <div class="battle-header">
      <el-button @click="$router.push('/map')" class="back-btn">← 撤退</el-button>
      <div class="hp-bars">
        <div class="hp-section player-hp">
          <span class="hp-label">{{ playerName }}</span>
          <div class="hp-bar-bg"><div class="hp-fill player-fill" :style="{width: playerHPPercent+'%'}" :class="{low: playerHPPercent<30}"></div></div>
          <span class="hp-num">{{ playerHP }}/{{ maxPlayerHP }}</span>
        </div>
        <div class="vs-badge">VS</div>
        <div class="hp-section enemy-hp">
          <span class="hp-label">{{ enemyData.name }}</span>
          <div class="hp-bar-bg"><div class="hp-fill enemy-fill" :style="{width: enemyHPPercent+'%'}" :class="{low: enemyHPPercent<30}"></div></div>
          <span class="hp-num">{{ enemyHP }}/{{ enemyData.maxHP }}</span>
        </div>
      </div>
      <div class="node-badge">{{ nodeName }}</div>
    </div>

    <!-- 战斗场景 -->
    <div class="battle-scene" ref="sceneRef">
      <!-- 动态背景 -->
      <div class="scene-bg" :class="'bg-' + gameMode">
        <div class="bg-layer layer-1"></div>
        <div class="bg-layer layer-2"></div>
        <div class="bg-layer layer-3"></div>
      </div>

      <!-- 代码粒子飞行层 -->
      <transition-group name="code-particle" tag="div" class="particle-layer">
        <span v-for="p in particles" :key="p.id" class="code-particle" :style="p.style">{{ p.text }}</span>
      </transition-group>

      <!-- 玩家精灵 -->
      <div class="player-sprite" ref="playerRef">
        <img :src="playerImage" :class="['sprite-img', playerAnim]" />
        <div class="sprite-name">{{ playerName }}</div>
        <!-- 攻击特效 -->
        <div v-if="playerAnim === 'attack'" class="attack-effect"></div>
      </div>

      <!-- 战斗信息气泡 -->
      <div class="battle-bubble" v-if="lastMessage">
        <span>{{ lastMessage }}</span>
      </div>

      <!-- 敌人精灵 -->
      <div class="enemy-sprite" :class="{shake: isEnemyHit, enraged: enemyHPPercent<30}" ref="enemyRef">
        <img :src="enemyImage" class="sprite-img enemy-img" />
        <div class="sprite-name enemy-name">{{ enemyData.name }}</div>
        <!-- 敌人特效 -->
        <div class="enemy-effect" :class="{hit: isEnemyHit}"></div>
      </div>

      <!-- AI剧情显示 -->
      <transition name="fade">
        <div v-if="aiStoryText && storyVisible" class="ai-story-overlay" @click="dismissStory">
          <div class="ai-story-content">
            <div class="story-avatar">🤖</div>
            <p>{{ aiStoryText }}</p>
            <span class="story-hint">点击继续</span>
          </div>
        </div>
      </transition>
    </div>

    <!-- 题目区 -->
    <div class="question-zone" v-if="currentQ && !battleEnded">
      <div class="question-header">
        <span class="q-progress">{{ qIndex+1 }}/{{ questions.length }}</span>
        <span class="q-topic">{{ nodeName }} · {{ getChapterTheme() }}</span>
        <el-button size="small" class="mentor-btn" @click="askMentor" :loading="mentorLoading">
          🧙 求助导师
        </el-button>
      </div>

      <div class="question-card">
        <!-- 题目含代码块 -->
        <div class="q-text" v-html="formatQuestion(currentQ.question)"></div>

        <!-- 选项 -->
        <div class="options-grid" v-if="currentQ.options">
          <div v-for="(opt, i) in currentQ.options" :key="i"
            class="opt-item"
            :class="{selected: selected===i, correct: showResult && currentQ.answer===i, wrong: showResult && selected===i && currentQ.answer!==i}"
            @click="selectOpt(i)">
            <span class="opt-letter">{{ 'ABCD'[i] }}</span>
            <span class="opt-code" v-html="formatOption(opt)"></span>
          </div>
        </div>

        <!-- 结果反馈 -->
        <div v-if="showResult" class="result-feedback" :class="lastCorrect ? 'success' : 'error'">
          <span>{{ lastCorrect ? getAttackMessage() : getErrorMessage() }}</span>
          <p class="explanation" v-if="currentQ.explanation">{{ currentQ.explanation }}</p>
        </div>

        <div class="q-actions">
          <el-button v-if="!showResult" type="primary" :disabled="selected===null" @click="submitAnswer" class="attack-btn">
            ⚔️ 发动代码攻击
          </el-button>
          <el-button v-else type="primary" @click="nextQuestion" class="next-btn">
            {{ qIndex < questions.length-1 ? '下一题 →' : '查看结果' }}
          </el-button>
        </div>
      </div>

      <!-- 导师提示面板 -->
      <transition name="slide-up">
        <div class="mentor-panel" v-if="mentorTip">
          <div class="mentor-header">
            <span>🧙 {{ getMentorName() }} 导师</span>
            <el-button size="small" text @click="mentorTip=''">✕</el-button>
          </div>
          <p>{{ mentorTip }}</p>
        </div>
      </transition>
    </div>

    <!-- 结果弹窗 -->
    <div class="result-overlay" v-if="battleEnded">
      <div class="result-modal" :class="playerWon ? 'victory' : 'defeat'">
        <div class="result-icon">{{ playerWon ? '🏆' : '💀' }}</div>
        <h2>{{ playerWon ? getVictoryTitle() : '挑战失败...' }}</h2>
        <p class="result-subtitle" v-if="playerWon">{{ getVictorySubtitle() }}</p>
        <div v-if="playerWon" class="rewards">
          <p>经验值 +{{ rewardExp }}</p>
          <p>金币 +{{ rewardGold }}</p>
        </div>
        <div class="result-actions">
          <el-button type="primary" size="large" @click="$router.push('/map')">返回地图</el-button>
          <el-button size="large" @click="restart">再次挑战</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'

const route = useRoute()
const router = useRouter()

const nodeId = route.query.node_id || 'chapter1'
const nodeName = route.query.node_name || '第一关·迷雾森林'
const levelCode = route.query.level_code || 'CHAPTER1'
const gameMode = route.query.game_mode || 'data_crystal'

// 游戏模式配置
const gameModeConfig = {
  data_crystal: {
    theme: '神秘学园',
    mentor: '先知·Byte',
    attackMessages: ['数据能量精准命中！', '水晶之力击穿防线！', '代码碎片刺穿敌人！'],
    errorMessages: ['混沌反噬！符文失控！', '数据崩溃！遭受反击！', '代码错乱！被敌人反击！'],
    victoryTitle: '水晶解封！',
    victorySubtitle: '你成功解开数据水晶的封印，获得古老的力量！'
  },
  gear_puzzle: {
    theme: '机械遗迹',
    mentor: '铸镜师·Mirror',
    attackMessages: ['齿轮加速旋转！', '机关完美破解！', '机械核心被击穿！'],
    errorMessages: ['齿轮倒转！陷阱触发！', '机械故障！遭受反噬！', '机关错乱！齿轮反击！'],
    victoryTitle: '机关解锁！',
    victorySubtitle: '你破解了机械遗迹的所有机关！'
  },
  tower_climb: {
    theme: '奥术塔楼',
    mentor: '大法师·Lambda',
    attackMessages: ['咒语封印解除！', '魔法塔层被攻破！', '奥术能量轰击！'],
    errorMessages: ['咒语反噬！坠向下一层！', '魔法失控！遭到诅咒！', '塔层震动！坠落危险！'],
    victoryTitle: '塔顶征服！',
    victorySubtitle: '你攀登至奥术塔楼之巅！'
  },
  treasure_hunt: {
    theme: '深渊宝库',
    mentor: '占星师·Data',
    attackMessages: ['宝石阵列被激活！', '宝库大门打开！', '数据结构被解锁！'],
    errorMessages: ['触发宝库守卫！', '迷宫走错！被守卫攻击！', '宝藏陷阱触发！'],
    victoryTitle: '宝库开启！',
    victorySubtitle: '你成功获取深渊宝库的无尽宝藏！'
  },
  final_trial: {
    theme: '代码神殿',
    mentor: '神官·Class',
    attackMessages: ['奥义之力贯穿！', '神殿审判被击败！', '代码真理觉醒！'],
    errorMessages: ['神殿力量反噬！', '试炼失败！遭受惩罚！', '审判之力回击！'],
    victoryTitle: '奥义达成！',
    victorySubtitle: '你已证明自己是真正的Python大师！'
  }
}

const config = computed(() => gameModeConfig[gameMode] || gameModeConfig.data_crystal)

// 节点对应的敌人配置（更新为新关卡）
const enemyMap = {
  chapter1: { name: '混沌守卫·Null', sprite: '2 Hyena', spriteName: 'Hyena', maxHP: 100, attack: 18, expReward: 150, goldReward: 60 },
  chapter2: { name: '齿轮守卫·Loop', sprite: '3 Scorpio', spriteName: 'Scorpio', maxHP: 120, attack: 22, expReward: 200, goldReward: 80 },
  chapter3: { name: '咒印傀儡·Func', sprite: '4 Vulture', spriteName: 'Vulture', maxHP: 140, attack: 25, expReward: 250, goldReward: 100 },
  chapter4: { name: '深渊领主·Struct', sprite: '5 Mummy', spriteName: 'Mummy', maxHP: 160, attack: 28, expReward: 300, goldReward: 120 },
  chapter5: { name: '审判者·Class', sprite: '6 Deceased', spriteName: 'Deceased', maxHP: 200, attack: 32, expReward: 400, goldReward: 160 },
}
const enemyData = ref(enemyMap[nodeId] || enemyMap.chapter1)

// 玩家状态
const maxPlayerHP = ref(150)
const playerHP = ref(150)
const playerName = ref('冒险者')
const playerCharacter = ref('1 Snake')
const characterNames = { '1 Snake': 'Snake', '2 Hyena': 'Hyena', '3 Scorpio': 'Scorpio', '4 Vulture': 'Vulture', '5 Mummy': 'Mummy', '6 Deceased': 'Deceased' }

// 敌人状态
const enemyHP = ref(enemyData.value.maxHP)
const isEnemyHit = ref(false)
const enemyAnim = ref('idle')

// 计算属性
const playerHPPercent = computed(() => Math.max(0, (playerHP.value / maxPlayerHP.value) * 100))
const enemyHPPercent = computed(() => Math.max(0, (enemyHP.value / enemyData.value.maxHP) * 100))
const playerImage = computed(() => {
  const folder = playerCharacter.value
  const name = characterNames[folder] || 'Snake'
  return `/assets/characters/${folder}/${name}_${playerAnim.value}.png`
})
const enemyImage = computed(() => {
  const d = enemyData.value
  return `/assets/characters/${d.sprite}/${d.spriteName}_${enemyAnim.value}.png`
})

// 题目状态
const questions = ref([])
const qIndex = ref(0)
const selected = ref(null)
const showResult = ref(false)
const lastCorrect = ref(false)
const lastMessage = ref('')
const battleEnded = ref(false)
const playerWon = ref(false)
const playerAnim = ref('idle')
const rewardExp = ref(0)
const rewardGold = ref(0)

const currentQ = computed(() => questions.value[qIndex.value] || null)

// 代码粒子
const particles = ref([])
let particleId = 0

// 导师
const mentorTip = ref('')
const mentorLoading = ref(false)

// AI剧情
const aiStoryText = ref('')
const storyVisible = ref(true)

// 代码片段库（根据关卡主题）
const codeSnippetsByMode = {
  data_crystal: ['int(x)', 'str()', 'float()', 'bool()', 'type()', 'isinstance()'],
  gear_puzzle: ['if x:', 'else:', 'for i in', 'while True:', 'break', 'continue'],
  tower_climb: ['def f():', 'return x', '*args', '**kwargs', 'lambda x:', '@decorator'],
  treasure_hunt: ['list.append()', 'dict.keys()', 'set()', '[x for x in]', '.pop()', '.get()'],
  final_trial: ['class A:', 'self.x =', '__init__', 'super()', '@property', 'class B(A):']
}

const errorSnippets = ['SyntaxError', 'TypeError', 'None', 'IndentationError', 'NameError', 'undefined', 'null']

onMounted(async () => {
  // 获取用户信息
  try {
    const res = await request.get('/api/v1/auth/me')
    if (res.data?.data) {
      const u = res.data.data
      if (u.selectedCharacter) playerCharacter.value = u.selectedCharacter
      if (u.nickname) playerName.value = u.nickname
    }
  } catch {}

  // 获取AI生成的关卡剧情
  await loadAIStory()

  // 加载关卡题目
  await loadQuestions()
})

async function loadAIStory() {
  try {
    const res = await request.post('/api/v1/ai/story/node', {
      nodeId,
      nodeName,
      playerName: playerName.value,
      completedCount: 0
    })
    if (res.data?.data) {
      aiStoryText.value = res.data.data
      storyVisible.value = true
    }
  } catch {
    aiStoryText.value = getDefaultStory()
    storyVisible.value = true
  }
}

function getDefaultStory() {
  const stories = {
    chapter1: '你踏入迷雾森林的神秘学园，古老的数据水晶在虚空中漂浮。然而，混沌守卫·Null出现，试图阻止你获取水晶的力量...',
    chapter2: '机械遗迹的大门在你面前打开，无数齿轮在永恒转动。齿轮守卫·Loop启动，你要破解机关密码才能通过...',
    chapter3: '奥术塔楼矗立在你面前，每一层都由咒语守护。咒印傀儡·Func阻挡了你的去路，只有解开咒语奥秘才能攀登...',
    chapter4: '深渊宝库的大门缓缓打开，宝石阵列闪烁着神秘的光芒。深渊领主·Struct守卫着无尽的数据结构宝藏...',
    chapter5: '代码神殿的最终试炼开始。审判者·Class等待着真正的Python大师出现，只有掌握所有奥义的人才能通过...'
  }
  return stories[nodeId] || '战斗开始！'
}

function dismissStory() {
  storyVisible.value = false
}

async function loadQuestions() {
  try {
    const res = await request.post('/api/v1/ai/task/advanced', {
      topic: nodeName,
      playerLevel: parseInt(route.query.difficulty) || 2,
      completedTopics: '',
      levelCode: levelCode
    })
    if (res.data?.data) {
      const raw = res.data.data
      const jsonStr = typeof raw === 'string' ? (raw.match(/\[[\s\S]*\]/)?.[0] || '[]') : JSON.stringify(raw)
      const parsed = JSON.parse(jsonStr)
      if (Array.isArray(parsed) && parsed.length > 0) {
        questions.value = parsed
        return
      }
    }
  } catch {}
  questions.value = getFallbackQuestions(nodeId)
}

function selectOpt(i) {
  if (showResult.value) return
  selected.value = i
}

function submitAnswer() {
  if (selected.value === null) return
  showResult.value = true
  lastCorrect.value = selected.value === currentQ.value.answer

  if (lastCorrect.value) {
    fireParticles(true)
    const dmg = Math.floor(25 + Math.random() * 25)
    enemyHP.value = Math.max(0, enemyHP.value - dmg)
    isEnemyHit.value = true
    enemyAnim.value = 'hurt'
    playerAnim.value = 'attack'
    setTimeout(() => { isEnemyHit.value = false; enemyAnim.value = enemyHP.value > 0 ? 'idle' : 'death'; playerAnim.value = 'idle' }, 600)
    lastMessage.value = getAttackMessage() + ` 造成 ${dmg} 点伤害！`
    if (enemyHP.value <= 0) endBattle(true)
  } else {
    fireParticles(false)
    const dmg = enemyData.value.attack + Math.floor(Math.random() * 10)
    playerHP.value = Math.max(0, playerHP.value - dmg)
    enemyAnim.value = 'attack'
    playerAnim.value = 'hurt'
    setTimeout(() => { enemyAnim.value = 'idle'; playerAnim.value = 'idle' }, 600)
    lastMessage.value = getErrorMessage() + ` 受到 ${dmg} 点反伤！`
    if (playerHP.value <= 0) endBattle(false)
  }
}

function getAttackMessage() {
  const msgs = config.value.attackMessages
  return msgs[Math.floor(Math.random() * msgs.length)]
}

function getErrorMessage() {
  const msgs = config.value.errorMessages
  return msgs[Math.floor(Math.random() * msgs.length)]
}

function getVictoryTitle() {
  return config.value.victoryTitle
}

function getVictorySubtitle() {
  return config.value.victorySubtitle
}

function getChapterTheme() {
  return config.value.theme
}

function getMentorName() {
  return config.value.mentor
}

function fireParticles(correct) {
  const snippets = correct ? (codeSnippetsByMode[gameMode] || codeSnippetsByMode.data_crystal) : errorSnippets
  for (let i = 0; i < 5; i++) {
    const id = particleId++
    const text = snippets[Math.floor(Math.random() * snippets.length)]
    const x = 15 + Math.random() * 20
    const tx = correct ? 65 + Math.random() * 20 : x + (Math.random() - 0.5) * 30
    const ty = correct ? -30 + Math.random() * 60 : -50 - Math.random() * 30
    particles.value.push({
      id, text,
      style: {
        left: x + '%', top: '50%',
        '--tx': (tx - x) + 'vw', '--ty': ty + 'px',
        color: correct ? getParticleColor() : '#ff4444',
        animationDelay: (i * 80) + 'ms'
      }
    })
    setTimeout(() => { particles.value = particles.value.filter(p => p.id !== id) }, 900 + i * 80)
  }
}

function getParticleColor() {
  const colors = {
    data_crystal: '#00ffaa',
    gear_puzzle: '#ffd700',
    tower_climb: '#a78bfa',
    treasure_hunt: '#f472b6',
    final_trial: '#60a5fa'
  }
  return colors[gameMode] || '#00ff88'
}

function nextQuestion() {
  if (battleEnded.value) return
  if (qIndex.value < questions.value.length - 1) {
    qIndex.value++
    selected.value = null
    showResult.value = false
    lastMessage.value = ''
  } else {
    endBattle(playerHP.value > 0)
  }
}

function endBattle(won) {
  battleEnded.value = true
  playerWon.value = won
  if (won) {
    rewardExp.value = enemyData.value.expReward
    rewardGold.value = enemyData.value.goldReward
    playerAnim.value = 'idle'
    enemyAnim.value = 'death'
  } else {
    playerAnim.value = 'death'
  }
}

function restart() {
  playerHP.value = maxPlayerHP.value
  enemyHP.value = enemyData.value.maxHP
  qIndex.value = 0
  selected.value = null
  showResult.value = false
  battleEnded.value = false
  playerWon.value = false
  playerAnim.value = 'idle'
  enemyAnim.value = 'idle'
  lastMessage.value = ''
  mentorTip.value = ''
  particles.value = []
  storyVisible.value = true
  loadAIStory()
  loadQuestions()
}

async function askMentor() {
  mentorLoading.value = true
  mentorTip.value = ''
  try {
    const res = await request.post('/api/v1/ai/mentor/hint', {
      weakPoint: nodeName,
      questionContext: currentQ.value?.question || '',
      playerLevel: parseInt(route.query.difficulty) || 2
    })
    mentorTip.value = res.data?.data || '导师正在思考中...'
  } catch {
    mentorTip.value = '导师暂时无法响应，自己再想想吧！'
  }
  mentorLoading.value = false
}

// 将题目中的 ```python ... ``` 转换为 <pre> 标签
function formatQuestion(text) {
  if (!text) return ''
  return text.replace(/```python\n?([\s\S]*?)```/g, '<pre class="code-block">$1</pre>')
             .replace(/\n/g, '<br>')
}

function formatOption(text) {
  if (!text) return ''
  return text.replace(/`([^`]+)`/g, '<code class="inline-code">$1</code>')
}

function getFallbackQuestions(id) {
  const bank = {
    chapter1: [
      { question: '以下哪个是Python中正确的变量命名？', options: ['my-var', 'my_var', '2var', 'class'], answer: 1, explanation: 'Python变量命名使用蛇形命名法，不能以数字开头，不能使用关键字' },
      { question: '执行 `x = "10"`, `y = int(x)` 后，y 的类型是？', options: ['str', 'int', 'float', 'bool'], answer: 1, explanation: 'int() 函数将字符串转换为整数类型' },
      { question: '关于数据类型转换：`str(100)` 的结果是？', options: ['100', '"100"', '100.0', 'Error'], answer: 1, explanation: 'str() 函数将数值转换为字符串类型' },
    ],
    chapter2: [
      { question: '以下哪个表达式会返回 True？', options: ['3 > 5', '2 == 2 and 3 < 4', 'not True', '1 != 1'], answer: 1, explanation: 'and 运算符要求两边都为True，2 == 2 and 3 < 4 都成立' },
      { question: '执行 `for i in range(3): print(i)` 会输出？', options: ['1 2 3', '0 1 2', '0 1 2 3', '1 2'], answer: 1, explanation: 'range(3) 生成 0, 1, 2，不包含结束值' },
      { question: '关于列表推导式 `[x*2 for x in range(5)]` 的结果是？', options: ['[0, 2, 4, 6, 8]', '[2, 4, 6, 8, 10]', '[0, 1, 2, 3, 4]', '[1, 2, 3, 4, 5]'], answer: 0, explanation: '列表推导式对range(5)的每个元素乘以2' },
    ],
    chapter3: [
      { question: '关于 `*args` 参数，说法正确的是？', options: ['接收关键字参数', '接收任意数量位置参数', '只能传递一个参数', '用于定义默认值'], answer: 1, explanation: '*args 用星号收集所有额外位置参数为元组' },
      { question: '以下哪个是装饰器的正确使用方式？', options: ['@decorator', '#decorator', '*decorator', 'decorator()'], answer: 0, explanation: '@decorator 是装饰器的语法糖' },
      { question: '执行以下代码后输出是？\ndef outer():\n  x = 1\n  def inner():\n    return x\n  return inner\nprint(outer()())', options: ['1', '0', 'Error', 'None'], answer: 0, explanation: '闭包使得inner函数可以访问outer函数的变量x' },
    ],
    chapter4: [
      { question: '关于列表 `lst = [1, 2, 3]`，执行 `lst.append([4, 5])` 后 lst 是？', options: ['[1,2,3,4,5]', '[1,2,3,[4,5]]', '[4,5,1,2,3]', 'Error'], answer: 1, explanation: 'append() 将整个元素添加到列表末尾，不会展开' },
      { question: '关于字典 `d = {"a": 1, "b": 2}`，`d.get("c", 0)` 的结果是？', options: ['None', '0', '"c"', 'KeyError'], answer: 1, explanation: 'get() 方法在键不存在时返回指定的默认值' },
      { question: '执行 `[x for x in range(10) if x % 2 == 0]` 的结果是？', options: ['[0,2,4,6,8]', '[1,3,5,7,9]', '[0,1,2,3,4,5,6,7,8,9]', '[2,4,6,8,10]'], answer: 0, explanation: '列表推导式筛选出偶数' },
    ],
    chapter5: [
      { question: '关于类的方法，说法正确的是？', options: ['self参数必须省略', '实例方法第一个参数是self', '类方法不能访问实例变量', '静态方法必须定义self'], answer: 1, explanation: '实例方法的第一个参数self代表实例本身' },
      { question: '关于继承，`class Child(Parent)` 表示？', options: ['Child被Parent继承', 'Parent包含Child', 'Child继承Parent', '两者无关'], answer: 2, explanation: '括号内是父类，Child继承自Parent' },
      { question: '关于 `__init__` 方法，说法正确的是？', options: ['类被删除时调用', '对象创建时自动调用', '只能定义一次', '不能有参数'], answer: 1, explanation: '__init__是构造方法，在对象实例化时自动调用' },
    ]
  }
  return bank[id] || bank.chapter1
}
</script>

<style scoped>
.forest-battle {
  min-height: 100vh;
  background: linear-gradient(160deg, #0a1f0a 0%, #0d2818 50%, #0a1a14 100%);
  display: flex;
  flex-direction: column;
  font-family: 'Consolas', 'Monaco', monospace;
  position: relative;
  overflow: hidden;
}

/* 主题背景变化 */
.theme-data_crystal { background: linear-gradient(160deg, #0a1a2a 0%, #1a2a4a 50%, #0a1a2a 100%); }
.theme-gear_puzzle { background: linear-gradient(160deg, #1a1a0a 0%, #2a2a1a 50%, #1a1a0a 100%); }
.theme-tower_climb { background: linear-gradient(160deg, #1a0a2a 0%, #2a1a4a 50%, #1a0a2a 100%); }
.theme-treasure_hunt { background: linear-gradient(160deg, #2a0a1a 0%, #4a1a3a 50%, #2a0a1a 100%); }
.theme-final_trial { background: linear-gradient(160deg, #0a1a3a 0%, #1a2a5a 50%, #0a2a4a 100%); }

/* 顶部 HP 栏 */
.battle-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 20px;
  background: rgba(0,0,0,0.5);
  border-bottom: 1px solid rgba(103,194,58,0.2);
  z-index: 10;
  position: relative;
}
.back-btn { flex-shrink: 0; }
.hp-bars { display: flex; align-items: center; gap: 12px; flex: 1; }
.hp-section { display: flex; align-items: center; gap: 8px; flex: 1; }
.hp-label { color: #fff; font-size: 13px; white-space: nowrap; min-width: 60px; }
.hp-bar-bg { flex: 1; height: 14px; background: rgba(255,255,255,0.15); border-radius: 7px; overflow: hidden; }
.hp-fill { height: 100%; transition: width 0.4s ease; border-radius: 7px; }
.player-fill { background: linear-gradient(90deg, #409eff, #67c23a); }
.enemy-fill { background: linear-gradient(90deg, #f56c6c, #e6a23c); }
.hp-fill.low { background: linear-gradient(90deg, #e6a23c, #f56c6c); }
.hp-num { color: rgba(255,255,255,0.7); font-size: 12px; white-space: nowrap; }
.vs-badge { color: #ffd700; font-weight: bold; font-size: 16px; text-shadow: 0 0 10px rgba(255, 215, 0, 0.5); }
.node-badge { color: #67c23a; font-size: 12px; padding: 4px 10px; border: 1px solid rgba(103,194,58,0.4); border-radius: 12px; white-space: nowrap; }

/* 战斗场景 */
.battle-scene {
  position: relative;
  height: min(40vh, 420px);
  min-height: 260px;
  overflow: hidden;
  flex-shrink: 0;
}

.scene-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

/* 动态背景层 */
.bg-layer {
  position: absolute;
  inset: 0;
  opacity: 0.3;
}

.layer-1 {
  background: radial-gradient(ellipse at 30% 80%, rgba(103, 194, 58, 0.2) 0%, transparent 50%);
  animation: bg-float-1 8s ease-in-out infinite;
}

.layer-2 {
  background: radial-gradient(ellipse at 70% 20%, rgba(102, 126, 234, 0.15) 0%, transparent 40%);
  animation: bg-float-2 10s ease-in-out infinite;
}

.layer-3 {
  background: radial-gradient(ellipse at 50% 50%, rgba(118, 75, 162, 0.1) 0%, transparent 60%);
  animation: bg-float-3 12s ease-in-out infinite;
}

/* 主题特定背景 */
.bg-data_crystal .layer-1 { background: radial-gradient(ellipse at 30% 80%, rgba(0, 255, 170, 0.2) 0%, transparent 50%); }
.bg-data_crystal .layer-2 { background: radial-gradient(ellipse at 70% 20%, rgba(0, 200, 255, 0.15) 0%, transparent 40%); }

.bg-gear_puzzle .layer-1 { background: radial-gradient(ellipse at 30% 80%, rgba(255, 215, 0, 0.2) 0%, transparent 50%); }
.bg-gear_puzzle .layer-2 { background: radial-gradient(ellipse at 70% 20%, rgba(200, 150, 0, 0.15) 0%, transparent 40%); }

.bg-tower_climb .layer-1 { background: radial-gradient(ellipse at 30% 80%, rgba(167, 139, 250, 0.2) 0%, transparent 50%); }
.bg-tower_climb .layer-2 { background: radial-gradient(ellipse at 70% 20%, rgba(139, 92, 246, 0.15) 0%, transparent 40%); }

.bg-treasure_hunt .layer-1 { background: radial-gradient(ellipse at 30% 80%, rgba(244, 114, 182, 0.2) 0%, transparent 50%); }
.bg-treasure_hunt .layer-2 { background: radial-gradient(ellipse at 70% 20%, rgba(236, 72, 153, 0.15) 0%, transparent 40%); }

.bg-final_trial .layer-1 { background: radial-gradient(ellipse at 30% 80%, rgba(96, 165, 250, 0.2) 0%, transparent 50%); }
.bg-final_trial .layer-2 { background: radial-gradient(ellipse at 70% 20%, rgba(59, 130, 246, 0.15) 0%, transparent 40%); }

@keyframes bg-float-1 { 0%, 100% { transform: translateY(0) scale(1); } 50% { transform: translateY(-20px) scale(1.05); } }
@keyframes bg-float-2 { 0%, 100% { transform: translateY(0) scale(1); } 50% { transform: translateY(20px) scale(1.08); } }
@keyframes bg-float-3 { 0%, 100% { transform: rotate(0deg); } 50% { transform: rotate(180deg); } }

.particle-layer { position: absolute; inset: 0; pointer-events: none; }
.code-particle {
  position: absolute;
  font-family: monospace;
  font-size: 13px;
  font-weight: bold;
  pointer-events: none;
  animation: fly-code 0.8s ease-out forwards;
  text-shadow: 0 0 5px currentColor;
}
@keyframes fly-code {
  0%   { transform: translate(0, 0) scale(1); opacity: 1; }
  100% { transform: translate(var(--tx), var(--ty)) scale(0.4); opacity: 0; }
}

.player-sprite {
  position: absolute;
  left: 12%;
  bottom: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  z-index: 5;
}

.enemy-sprite {
  position: absolute;
  right: 10%;
  bottom: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  transition: transform 0.3s;
  z-index: 5;
}
.enemy-sprite.shake { animation: shake 0.4s ease-in-out; }
.enemy-sprite.enraged { animation: enrage 0.5s infinite; }
@keyframes shake { 0%,100%{transform:translateX(0)} 25%{transform:translateX(-8px)} 75%{transform:translateX(8px)} }
@keyframes enrage { 0%,100%{transform:scale(1)} 50%{transform:scale(1.08)} }

.sprite-img { width: clamp(120px, 15vw, 220px); height: clamp(120px, 15vw, 220px); object-fit: contain; image-rendering: pixelated; filter: drop-shadow(0 0 10px rgba(255,255,255,0.3)); }
.enemy-img { transform: scaleX(-1); }
.sprite-name { color: rgba(255,255,255,0.8); font-size: 11px; text-align: center; text-shadow: 0 1px 3px rgba(0,0,0,0.8); }
.enemy-name { color: #f56c6c; }

/* 攻击特效 */
.attack-effect {
  position: absolute;
  top: 50%;
  left: 100%;
  width: 60px;
  height: 60px;
  transform: translateY(-50%);
  background: radial-gradient(circle, rgba(0, 255, 136, 0.6) 0%, transparent 70%);
  animation: attack-flash 0.3s ease-out forwards;
}

.enemy-effect {
  position: absolute;
  inset: -20px;
  background: radial-gradient(circle, transparent 30%, rgba(245, 108, 108, 0.3) 70%);
  opacity: 0;
  transition: opacity 0.2s;
}

.enemy-effect.hit {
  opacity: 1;
  animation: hit-flash 0.3s ease-out;
}

@keyframes attack-flash { 0% { opacity: 1; transform: translateY(-50%) scale(0.5); } 100% { opacity: 0; transform: translateY(-50%) scale(2); } }
@keyframes hit-flash { 0% { opacity: 1; } 100% { opacity: 0; } }

.battle-bubble {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  top: 14px;
  background: rgba(0,0,0,0.8);
  border: 1px solid rgba(103,194,58,0.4);
  border-radius: 10px;
  padding: 6px 16px;
  color: #fff;
  font-size: 13px;
  white-space: nowrap;
  max-width: 80%;
  text-overflow: ellipsis;
  overflow: hidden;
  z-index: 10;
  backdrop-filter: blur(5px);
}

/* AI剧情覆盖层 */
.ai-story-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 50;
  cursor: pointer;
  backdrop-filter: blur(3px);
}

.ai-story-content {
  max-width: 500px;
  padding: 30px;
  background: linear-gradient(135deg, rgba(30, 30, 60, 0.95), rgba(20, 20, 50, 0.95));
  border: 1px solid rgba(102, 126, 234, 0.5);
  border-radius: 16px;
  text-align: center;
  animation: story-appear 0.5s ease-out;
}

@keyframes story-appear {
  from { transform: scale(0.8); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.story-avatar {
  font-size: 48px;
  margin-bottom: 16px;
}

.ai-story-content p {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
  line-height: 1.8;
  margin: 0 0 16px 0;
}

.story-hint {
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* 题目区 */
.question-zone {
  flex: 1;
  padding: 16px clamp(16px, 4vw, 60px);
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-width: 960px;
  width: 100%;
  margin: 0 auto;
}
.question-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
.q-progress { color: #ffd700; font-size: 13px; font-weight: bold; }
.q-topic { flex: 1; color: rgba(255,255,255,0.5); font-size: 12px; }
.mentor-btn { background: rgba(102,126,234,0.2) !important; border-color: rgba(102,126,234,0.5) !important; color: #a78bfa !important; }

.question-card {
  background: rgba(255,255,255,0.05);
  border: 1px solid rgba(103,194,58,0.25);
  border-radius: 14px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  backdrop-filter: blur(5px);
}
.q-text {
  color: #fff;
  font-size: 15px;
  line-height: 1.6;
}
:deep(.code-block) {
  background: rgba(0,0,0,0.6);
  border: 1px solid rgba(103,194,58,0.3);
  border-radius: 8px;
  padding: 10px 14px;
  color: #67c23a;
  font-family: 'Consolas', monospace;
  font-size: 13px;
  white-space: pre-wrap;
  margin: 8px 0;
}
:deep(.inline-code) {
  background: rgba(0,0,0,0.4);
  color: #67c23a;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Consolas', monospace;
  font-size: 13px;
}

.options-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
.opt-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 14px;
  background: rgba(255,255,255,0.05);
  border: 2px solid rgba(255,255,255,0.12);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  color: #fff;
  font-size: 14px;
}
.opt-item:hover:not(.correct):not(.wrong) { border-color: rgba(103,194,58,0.5); background: rgba(103,194,58,0.1); transform: translateY(-2px); }
.opt-item.selected { border-color: #667eea; background: rgba(102,126,234,0.2); }
.opt-item.correct { border-color: #67c23a; background: rgba(103,194,58,0.2); }
.opt-item.wrong   { border-color: #f56c6c; background: rgba(245,108,108,0.2); }
.opt-letter { width: 26px; height: 26px; border-radius: 50%; background: rgba(255,255,255,0.12); display: flex; align-items: center; justify-content: center; font-weight: bold; font-size: 12px; flex-shrink: 0; }
.opt-code { line-height: 1.4; }

.result-feedback {
  padding: 12px 16px;
  border-radius: 10px;
  font-size: 14px;
}
.result-feedback.success { background: rgba(103,194,58,0.15); border: 1px solid #67c23a; color: #67c23a; }
.result-feedback.error   { background: rgba(245,108,108,0.15); border: 1px solid #f56c6c; color: #f56c6c; }
.explanation { color: rgba(255,255,255,0.7); font-size: 13px; margin-top: 6px; }

.q-actions { display: flex; justify-content: center; }
.attack-btn, .next-btn { min-width: 160px; font-size: 15px; }

/* 导师面板 */
.mentor-panel {
  background: linear-gradient(135deg, rgba(102,126,234,0.15), rgba(118,75,162,0.15));
  border: 1px solid rgba(102,126,234,0.4);
  border-radius: 12px;
  padding: 14px 16px;
}
.mentor-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; color: #a78bfa; font-weight: bold; font-size: 14px; }
.mentor-panel p { color: rgba(255,255,255,0.85); font-size: 14px; line-height: 1.6; margin: 0; }
.slide-up-enter-active, .slide-up-leave-active { transition: all 0.3s ease; }
.slide-up-enter-from, .slide-up-leave-to { transform: translateY(10px); opacity: 0; }

/* 结果弹窗 */
.result-overlay {
  position: fixed; inset: 0;
  background: rgba(0,0,0,0.85);
  display: flex; align-items: center; justify-content: center;
  z-index: 100;
  backdrop-filter: blur(5px);
}
.result-modal {
  background: linear-gradient(135deg, #0d2818, #143d28);
  border-radius: 20px;
  padding: 40px;
  text-align: center;
  max-width: 420px;
  width: 90%;
  border: 2px solid;
}
.result-modal.victory { border-color: #67c23a; }
.result-modal.defeat  { border-color: #f56c6c; }
.result-icon { font-size: 72px; margin-bottom: 16px; }
.result-modal h2 { color: #fff; font-size: 28px; margin: 0 0 8px 0; }
.result-subtitle { color: rgba(255,255,255,0.6); font-size: 14px; margin: 0 0 16px 0; }
.rewards { background: rgba(255,255,255,0.07); border-radius: 10px; padding: 14px; margin-bottom: 20px; }
.rewards p { color: #ffd700; font-size: 16px; margin: 6px 0; }
.result-actions { display: flex; gap: 12px; justify-content: center; }

@media (max-width: 600px) {
  .options-grid { grid-template-columns: 1fr; }
  .hp-label { display: none; }
  .battle-scene { height: 160px; }
  .sprite-img { width: 65px; height: 65px; }
}
</style>
