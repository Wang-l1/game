<template>
  <div class="map-page">
    <!-- 顶部导航栏 -->
    <div class="game-header">
      <el-button @click="$router.push('/')">← 返回主页</el-button>
      <h2>{{ worldName }}</h2>
      <div class="player-info">
        <span>Lv.{{ playerLevel }}</span>
        <span>EXP: {{ experience }}</span>
        <span>{{ gold }} 金币</span>
      </div>
    </div>

    <!-- 地图主体区域：背景图 + 可点击节点 -->
    <div class="map-container">
      <img src="/picture/森林.png" alt="Python森林" class="map-bg-img" />

      <!-- 10个固定点位节点 -->
      <div
        v-for="node in mapNodes"
        :key="node.id"
        class="map-node"
        :class="{
          'unlocked': node.unlocked && !node.completed,
          'current': node.current,
          'locked': !node.unlocked,
          'completed': node.completed,
          'boss': node.isBoss
        }"
        :style="{ left: node.position.x, top: node.position.y }"
        @click="handleNodeClick(node)"
        @mouseenter="hoveredNode = node.id"
        @mouseleave="hoveredNode = null"
      >
        <!-- 节点发光效果层 -->
        <div class="node-glow"></div>

        <!-- 节点内容：图标、名称、状态 -->
        <div class="node-inner">
          <div class="node-icon">{{ node.icon }}</div>
          <div class="node-name">{{ node.name }}</div>

          <!-- 未解锁状态 -->
          <template v-if="!node.unlocked">
            <div class="node-status locked-status">
              <span class="lock-icon">🔒</span><span>未解锁</span>
            </div>
            <div class="require-level">需要 Lv.{{ getRequireLevel(node) }}</div>
          </template>

          <!-- 已解锁未完成状态（含当前节点） -->
          <template v-else-if="!node.completed">
            <div class="node-status progress-status">
              <span class="progress-text" v-if="!node.isBoss">可进入</span>
              <span class="boss-text" v-else>⚔️ Boss</span>
            </div>
          </template>

          <!-- 已完成状态 -->
          <template v-else>
            <div class="node-status completed-status">
              <span class="check-icon">✅</span><span>已完成</span>
            </div>
          </template>
        </div>

        <!-- 悬浮提示tooltip -->
        <div class="tooltip" v-if="hoveredNode === node.id">
          <h4>{{ node.icon }} {{ node.name }}</h4>
          <p>{{ node.description }}</p>
          <div class="tooltip-info">
            <span>难度: {{ '★'.repeat(node.difficulty || 1) }}</span>
            <span>经验: +{{ node.expReward || getExpByNode(node) }}</span>
            <span>金币: +{{ node.goldReward || getGoldByNode(node) }}</span>
          </div>
          <div class="tooltip-action" v-if="node.unlocked">
            点击查看详情 →
          </div>
          <div class="tooltip-locked" v-else>
            🔒 尚未解锁
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧/下方详情面板 -->
    <transition name="panel-slide">
      <div class="location-panel" v-if="selectedNode && selectedNode.unlocked">
        <div class="panel-header">
          <h4>{{ selectedNode.icon }} {{ selectedNode.name }}</h4>
          <button class="close-panel-btn" @click="selectedNode = null">✕</button>
        </div>
        <p class="panel-desc">{{ selectedNode.description }}</p>

        <div class="panel-stats">
          <span class="stat-badge diff-badge">难度 {{ '★'.repeat(selectedNode.difficulty || 1) }}</span>
          <span class="stat-badge exp-badge">EXP +{{ selectedNode.expReward || getExpByNode(selectedNode) }}</span>
          <span class="stat-badge gold-badge">💰 +{{ selectedNode.goldReward || getGoldByNode(selectedNode) }}</span>
        </div>

        <div v-if="selectedNode.tasks && selectedNode.tasks.length > 0" class="task-list">
          <h5>📜 可接任务</h5>
          <div
            v-for="task in selectedNode.tasks"
            :key="task.id"
            class="task-item"
            :class="{ 'completed': task.completed }"
          >
            <div class="task-header">
              <span class="task-name">{{ task.name }}</span>
              <span v-if="task.completed" class="task-status">已完成</span>
            </div>
            <p class="task-desc">{{ task.description }}</p>
            <div class="task-reward">
              <span>奖励: EXP +{{ task.expReward }}</span>
              <span>金币 +{{ task.goldReward }}</span>
            </div>
            <div v-if="task.codeExample" class="code-example">
              <h6>任务要求:</h6>
              <pre>{{ task.codeExample }}</pre>
            </div>
            <el-button
              v-if="!task.completed"
              :type="task.accepted ? 'success' : 'primary'"
              @click="startTask(task)"
            >
              {{ task.accepted ? '开始/继续任务' : '接取任务' }}
            </el-button>
            <div v-else-if="task.completed" class="completed-text">✅ 已完成</div>
          </div>
        </div>

        <div v-if="selectedNode.npc" class="npc-section">
          <h5>🧑‍🤝‍🧑 {{ selectedNode.npc.name }}</h5>
          <el-button type="primary" @click="talkToNpc(selectedNode.npc)">💬 对话</el-button>
        </div>

        <div v-if="selectedNode.isBoss" class="boss-section">
          <el-button type="danger" size="large" @click="startBossBattle">
            ⚔️ 挑战Boss
          </el-button>
        </div>

        <div class="panel-actions">
          <el-button type="primary" size="large" @click="goToTaskDetail(selectedNode)">
            🚀 开始任务
          </el-button>
        </div>
      </div>
    </transition>

    <!-- NPC对话弹窗 -->
    <div v-if="showDialog" class="dialog-overlay" @click="closeDialog">
      <div class="dialog-box" @click.stop>
        <div class="npc-avatar">{{ currentNpc.avatar }}</div>
        <div class="dialog-content">
          <h3>{{ currentNpc.name }}</h3>
          <p>{{ currentDialogue }}</p>
          <div v-if="dialogueOptions.length > 0" class="dialogue-options">
            <el-button
              v-for="(option, index) in dialogueOptions"
              :key="index"
              @click="selectDialogue(index)"
            >
              {{ option.text }}
            </el-button>
          </div>
          <el-button v-else @click="closeDialog" class="continue-btn">继续</el-button>
        </div>
      </div>
    </div>

    <!-- 任务完成弹窗 -->
    <div v-if="showTaskComplete" class="task-complete-overlay" @click="showTaskComplete = false">
      <div class="task-complete-modal" @click.stop>
        <div class="complete-icon">🎉</div>
        <h2>任务完成!</h2>
        <h3>{{ completedTaskName }}</h3>
        <div class="complete-rewards">
          <p>+{{ completedTaskExp }} 经验值</p>
          <p>+{{ completedTaskGold }} 金币</p>
        </div>
        <el-button type="primary" @click="showTaskComplete = false">太棒了!</el-button>
      </div>
    </div>

    
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

const worldNames = { 1: 'Python森林', 2: '数据山脉', 3: 'SQL王国', 4: '机器学习谷', 5: '深度领域', 6: '项目实战城' }
const currentWorldId = ref(parseInt(route.query.world_id) || 1)
const worldName = computed(() => worldNames[currentWorldId.value] || '未知世界')

const playerLevel = ref(1)
const experience = ref(20)
const gold = ref(150)
const selectedNode = ref(null)
const showDialog = ref(false)
const currentNpc = reactive({ name: '', avatar: '' })
const currentDialogue = ref('')
const dialogueOptions = ref([])
const showTaskComplete = ref(false)
const completedTaskName = ref('')
const completedTaskExp = ref(0)
const completedTaskGold = ref(0)
const loading = ref(false)

// 新增：当前悬浮的节点ID
const hoveredNode = ref(null)

const api = axios.create({
  baseURL: '',
  timeout: 5000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

onMounted(async () => {
  const query = route.query
  if (query.completeTask === 'true' && query.taskId) {
    completeTask(
      query.taskId,
      query.nodeId,
      parseInt(query.expReward),
      parseInt(query.goldReward)
    )
    router.replace('/map')
  }

  await fetchMapNodes()
})

async function fetchMapNodes() {
  try {
    const res = await api.post('/api/v1/map/nodes', {
      world_id: currentWorldId.value,
      user_level: playerLevel.value
    })

    if (res.data.code === 200 && res.data.data.nodes && res.data.data.nodes.length > 0) {
      mapNodes.value = res.data.data.nodes
    }
  } catch (error) {
    console.log('使用默认地图配置（后端未响应）')
  }
}

// Python森林5个关卡的剧情主题配置
const forestLevels = {
  // 第一关：迷雾森林 - 基础语法与数据类型
  chapter1: {
    theme: '神秘学园',
    storyline: '你踏入被遗忘的「迷雾森林·神秘学园」，这是Python文明的起源之地。学园中漂浮着古老的数据水晶，它们是宇宙源代码的碎片。然而水晶被混沌符文封印，你需要解开符文之谜，释放数据的力量。',
    mentor: '先知·Byte',
    mentorQuote: '数据是宇宙的语言，变量是承载语言的容器。',
    enemy: '混沌守卫·Null',
    enemyEmoji: '👹',
    skills: ['变量命名', '数据类型', '类型转换', '运算符'],
    difficulty: 2,
    gameMode: 'arena_pk',
    gameType: 'pk',
    characters: [
      { id: 1, name: '火花', element: 'fire', avatar: '🔥', hp: 100, attack: 25, defense: 8 },
      { id: 2, name: '水蓝蓝', element: 'water', avatar: '💧', hp: 120, attack: 20, defense: 12 },
      { id: 3, name: '喵喵', element: 'grass', avatar: '🌿', hp: 90, attack: 28, defense: 6 }
    ]
  },
  // 第二关：机关迷廊 - 条件与循环（熊出没主题）
  chapter2: {
    theme: '熊熊乐园',
    storyline: '你来到了「熊熊乐园」，熊大、熊二和光头强正在进行一场编程冒险！但可恶的光头强设置了许多循环陷阱，你需要帮助熊熊们突破机关迷廊，收集足够的蜂蜜才能通关！',
    mentor: '熊大',
    mentorQuote: '只要我们同心协力，就没有克服不了的困难！',
    enemy: '光头强·伐木机',
    enemyEmoji: '⛏️',
    skills: ['条件判断', '循环语句', 'break/continue', '推导式'],
    difficulty: 3,
    gameMode: 'honey_collect',
    gameType: 'collect',
    characters: [
      { id: 1, name: '熊大', element: 'power', avatar: '🐻', hp: 130, attack: 22, defense: 15 },
      { id: 2, name: '熊二', element: 'defense', avatar: '🐻', hp: 150, attack: 18, defense: 18 },
      { id: 3, name: '吉吉', element: 'speed', avatar: '🐒', hp: 95, attack: 26, defense: 7 },
      { id: 4, name: '毛毛', element: 'support', avatar: '🐒', hp: 85, attack: 24, defense: 9 }
    ]
  },
  // 第三关：函数圣所 - 函数与模块（果宝特攻主题）
  chapter3: {
    theme: '果宝特攻基地',
    storyline: '菠萝吹雪、橙留香和陆小果正在果宝特攻基地训练！邪恶的东方求败派出了忍者机甲军团，你需要驾驶果宝机甲，用函数技能击败敌人，守护果宝基地！',
    mentor: '菠萝吹雪',
    mentorQuote: '我菠萝吹雪，吹的不是雪，是血！',
    enemy: '东方求败·魔霸天王',
    enemyEmoji: '🤖',
    skills: ['函数定义', '参数传递', '装饰器', '模块导入'],
    difficulty: 3,
    gameMode: 'mech_battle',
    gameType: 'tower',
    characters: [
      { id: 1, name: '菠萝吹雪', element: 'wind', avatar: '🍍', hp: 110, attack: 30, defense: 10 },
      { id: 2, name: '橙留香', element: 'fire', avatar: '🍊', hp: 100, attack: 32, defense: 8 },
      { id: 3, name: '陆小果', element: 'earth', avatar: '🍎', hp: 140, attack: 20, defense: 16 },
      { id: 4, name: '梨花诗', element: 'water', avatar: '🌸', hp: 95, attack: 28, defense: 11 }
    ]
  },
  // 第四关：数据深渊 - 数据结构（喜羊羊与灰太狼主题）
  chapter4: {
    theme: '羊村大逃亡',
    storyline: '灰太狼又来抓羊了！你需要帮助喜羊羊和小伙伴们逃离狼堡！通过正确回答问题来获取逃跑能量，在灰太狼抓到你之前安全到达羊村！',
    mentor: '喜羊羊',
    mentorQuote: '别看我只是一只羊，智慧却超乎你的想象！',
    enemy: '灰太狼·狼堡',
    enemyEmoji: '🐺',
    skills: ['列表操作', '字典操作', '元组集合', '列表推导式'],
    difficulty: 4,
    gameMode: 'escape_run',
    gameType: 'escape',
    characters: [
      { id: 1, name: '喜羊羊', element: 'speed', avatar: '🐑', hp: 90, attack: 24, defense: 8 },
      { id: 2, name: '美羊羊', element: 'charm', avatar: '🐑', hp: 85, attack: 22, defense: 9 },
      { id: 3, name: '懒羊羊', element: 'lucky', avatar: '🐑', hp: 100, attack: 18, defense: 12 },
      { id: 4, name: '沸羊羊', element: 'power', avatar: '🐑', hp: 120, attack: 28, defense: 14 },
      { id: 5, name: '暖羊羊', element: 'heal', avatar: '🐑', hp: 130, attack: 16, defense: 16 }
    ]
  },
  // 第五关：奥义圣殿 - 面向对象与进阶（猫和老鼠主题）
  chapter5: {
    theme: '奶酪工厂',
    storyline: '汤姆猫和杰瑞鼠在奶酪工厂展开了终极对决！杰瑞需要收集足够的奶酪来升级自己，同时躲避汤姆的追捕。这是一场智商与速度的终极较量！',
    mentor: '杰瑞',
    mentorQuote: '小老鼠也能有大梦想！',
    enemy: '汤姆猫·终极形态',
    enemyEmoji: '🐱',
    skills: ['类与对象', '继承多态', '魔术方法', '设计模式'],
    difficulty: 5,
    gameMode: 'cheese_rush',
    gameType: 'steal',
    characters: [
      { id: 1, name: '杰瑞', element: 'agility', avatar: '🐭', hp: 80, attack: 26, defense: 6 },
      { id: 2, name: '汤姆', element: 'hunter', avatar: '🐱', hp: 110, attack: 24, defense: 12 },
      { id: 3, name: '斯派克', element: 'power', avatar: '🐕', hp: 150, attack: 30, defense: 15 },
      { id: 4, name: '泰菲', element: 'stealth', avatar: '🐭', hp: 70, attack: 22, defense: 5 }
    ]
  }
}

const mapNodes = ref([
  {
    id: 'chapter1',
    name: '第一关·神秘学园',
    icon: '🏰',
    description: forestLevels.chapter1.storyline,
    unlocked: true,
    current: true,
    completed: false,
    isBoss: false,
    difficulty: forestLevels.chapter1.difficulty,
    expReward: 150,
    goldReward: 60,
    position: { x: '85%', y: '85%' },
    npc: { name: forestLevels.chapter1.mentor, avatar: '🔮', role: 'mentor_chapter1' },
    tasks: [{ 
      id: 'chapter1_task', 
      name: '数据水晶挑战', 
      description: forestLevels.chapter1.storyline, 
      expReward: 150, 
      goldReward: 60, 
      accepted: false, 
      completed: false, 
      levelCode: 'CHAPTER1',
      gameMode: forestLevels.chapter1.gameMode,
      gameType: forestLevels.chapter1.gameType,
      skills: forestLevels.chapter1.skills,
      enemy: forestLevels.chapter1.enemy,
      enemyEmoji: forestLevels.chapter1.enemyEmoji,
      characters: forestLevels.chapter1.characters
    }]
  },
  {
    id: 'chapter2',
    name: '第二关·熊熊乐园',
    icon: '🐻',
    description: forestLevels.chapter2.storyline,
    unlocked: true,
    current: false,
    completed: false,
    isBoss: false,
    difficulty: forestLevels.chapter2.difficulty,
    expReward: 200,
    goldReward: 80,
    position: { x: '60%', y: '70%' },
    npc: { name: forestLevels.chapter2.mentor, avatar: '🐻', role: 'mentor_chapter2' },
    tasks: [{ 
      id: 'chapter2_task', 
      name: '蜂蜜收集挑战', 
      description: forestLevels.chapter2.storyline, 
      expReward: 200, 
      goldReward: 80, 
      accepted: false, 
      completed: false, 
      levelCode: 'CHAPTER2',
      gameMode: forestLevels.chapter2.gameMode,
      gameType: forestLevels.chapter2.gameType,
      skills: forestLevels.chapter2.skills,
      enemy: forestLevels.chapter2.enemy,
      enemyEmoji: forestLevels.chapter2.enemyEmoji,
      characters: forestLevels.chapter2.characters
    }]
  },
  {
    id: 'chapter3',
    name: '第三关·果宝特攻基地',
    icon: '🍍',
    description: forestLevels.chapter3.storyline,
    unlocked: true,
    current: false,
    completed: false,
    isBoss: false,
    difficulty: forestLevels.chapter3.difficulty,
    expReward: 250,
    goldReward: 100,
    position: { x: '35%', y: '55%' },
    npc: { name: forestLevels.chapter3.mentor, avatar: '🍍', role: 'mentor_chapter3' },
    tasks: [{ 
      id: 'chapter3_task', 
      name: '机甲塔防挑战', 
      description: forestLevels.chapter3.storyline, 
      expReward: 250, 
      goldReward: 100, 
      accepted: false, 
      completed: false, 
      levelCode: 'CHAPTER3',
      gameMode: forestLevels.chapter3.gameMode,
      gameType: forestLevels.chapter3.gameType,
      skills: forestLevels.chapter3.skills,
      enemy: forestLevels.chapter3.enemy,
      enemyEmoji: forestLevels.chapter3.enemyEmoji,
      characters: forestLevels.chapter3.characters
    }]
  },
  {
    id: 'chapter4',
    name: '第四关·羊村大逃亡',
    icon: '🐑',
    description: forestLevels.chapter4.storyline,
    unlocked: true,
    current: false,
    completed: false,
    isBoss: false,
    difficulty: forestLevels.chapter4.difficulty,
    expReward: 300,
    goldReward: 120,
    position: { x: '20%', y: '35%' },
    npc: { name: forestLevels.chapter4.mentor, avatar: '🐑', role: 'mentor_chapter4' },
    tasks: [{ 
      id: 'chapter4_task', 
      name: '逃亡跑酷挑战', 
      description: forestLevels.chapter4.storyline, 
      expReward: 300, 
      goldReward: 120, 
      accepted: false, 
      completed: false, 
      levelCode: 'CHAPTER4',
      gameMode: forestLevels.chapter4.gameMode,
      gameType: forestLevels.chapter4.gameType,
      skills: forestLevels.chapter4.skills,
      enemy: forestLevels.chapter4.enemy,
      enemyEmoji: forestLevels.chapter4.enemyEmoji,
      characters: forestLevels.chapter4.characters
    }]
  },
  {
    id: 'chapter5',
    name: '第五关·奶酪工厂',
    icon: '🧀',
    description: forestLevels.chapter5.storyline,
    unlocked: true,
    current: false,
    completed: false,
    isBoss: true,
    difficulty: forestLevels.chapter5.difficulty,
    expReward: 400,
    goldReward: 160,
    position: { x: '50%', y: '15%' },
    npc: { name: forestLevels.chapter5.mentor, avatar: '🐭', role: 'mentor_chapter5' },
    tasks: [{ 
      id: 'chapter5_task', 
      name: '奶酪抢夺挑战', 
      description: forestLevels.chapter5.storyline, 
      expReward: 400, 
      goldReward: 160, 
      accepted: false, 
      completed: false, 
      levelCode: 'CHAPTER5',
      gameMode: forestLevels.chapter5.gameMode,
      gameType: forestLevels.chapter5.gameType,
      skills: forestLevels.chapter5.skills,
      enemy: forestLevels.chapter5.enemy,
      enemyEmoji: forestLevels.chapter5.enemyEmoji,
      characters: forestLevels.chapter5.characters
    }]
  }
])

const worldStory = {
  title: "Python森林 · 世界背景",
  story: `在遥远的代码大陆，有一片被Python能量滋养的古老森林——Python森林。

很久以前，第一位程序员"Guido大法师"在这片森林中种下了Python之树，它的根深深扎入大地，枝叶连接着虚拟与现实。

然而，邪恶的"Bug军团"入侵了森林，它们释放出混乱的代码病毒，让程序崩溃、让逻辑扭曲。最可怕的是，Bug军团的领袖——**循环巨兽**偷走了森林的核心：**Python水晶**！

没有水晶，森林的能量正在枯萎。现在，年轻的冒险者，你需要：
1. 学习Python的基础力量（变量、数据类型、条件、循环）
2. 掌握进阶技能（函数、列表、字典、面向对象）
3. 收集散落在各地的技能碎片
4. 最终前往Boss巢穴，击败循环巨兽，夺回Python水晶！

森林中住着许多友善的NPC：
- **老村长·Py**：退休的Python大师，会指引你的方向
- **导师们**：各个领域的专家，传授你不同的技能
- **商人**：可以用金币购买道具和提示

冒险者，Python森林的命运就掌握在你手中！`
}

const skillTree = {
  name: "Python技能树",
  branches: [
    {
      name: "基础之路",
      icon: "🌱",
      skills: [
        { name: "变量掌控", level: "variable", maxLevel: 3, desc: "熟练使用变量存储数据" },
        { name: "类型大师", level: "datatype", maxLevel: 3, desc: "精通所有数据类型转换" },
        { name: "运算专家", level: "operator", maxLevel: 3, desc: "灵活运用各类运算符" }
      ]
    },
    {
      name: "控制之路",
      icon: "🎯",
      skills: [
        { name: "条件判断", level: "condition", maxLevel: 3, desc: "让程序做出智能选择" },
        { name: "循环精通", level: "loop", maxLevel: 3, desc: "驾驭for与while循环" },
        { name: "异常处理", level: "exception", maxLevel: 2, desc: "优雅地处理错误" }
      ]
    },
    {
      name: "结构之路",
      icon: "🏗️",
      skills: [
        { name: "函数工匠", level: "function", maxLevel: 3, desc: "打造可复用的代码模块" },
        { name: "列表行者", level: "list", maxLevel: 3, desc: "精通序列数据处理" },
        { name: "字典守护者", level: "dict", maxLevel: 3, desc: "管理键值对数据" }
      ]
    },
    {
      name: "进阶之路",
      icon: "⭐",
      skills: [
        { name: "面向对象", level: "oop", maxLevel: 3, desc: "掌握类的封装与继承" },
        { name: "文件大师", level: "file", maxLevel: 2, desc: "读写各类文件格式" },
        { name: "模块导入", level: "module", maxLevel: 2, desc: "使用第三方库扩展能力" }
      ]
    }
  ]
}

const bossInfo = {
  name: "循环巨兽 · Loopzilla",
  type: "最终Boss",
  level: 50,
  hp: 99999,
  description: `【Boss档案】

名称：Loopzilla（循环巨兽）
种族：Bug军团首领
栖息地：Python森林深处·Boss巢穴

【起源】
Loopzilla诞生于第一个死循环之中。当一个初学者的while循环忘记写break时，它便获得了生命。它以无限的迭代为食，每一次循环都让它更加强大。

【能力】
- 无限循环：将受害者困在永远执行不完的代码中
- 递归深渊：用深度递归调用耗尽目标的内存
- 边界越界：制造IndexError让对手迷失方向
- 类型混乱：强制类型转换引发TypeError

【弱点】
1. 正确的终止条件（break语句）
2. 高效的算法优化（减少时间复杂度）
3. 类型检查（isinstance防御）

【掉落物】
- ★★★ Python水晶（主线任务物品）
- 🏆 循环征服者称号
- 💎 传说装备：无尽迭代之戒

【挑战要求】
- 完成所有9个学习区域
- 等级达到 Lv.10+
- 掌握至少15个技能点`,
  phases: [
    { name: "第一阶段：for之墙", desc: "巨兽召唤出无数个分身（for循环），你必须用正确的range和break突破包围！" },
    { name: "第二阶段：while深渊", desc: "地面变成流动的while泥潭，必须设置正确的退出条件才能逃脱！" },
    { name: "第三阶段：递归塔", desc: "巨兽进入递归形态，每一层都比上一层更强。找到基准情况才能破解！" },
    { name: "终极阶段：核心决战", desc: "直面Loopzilla本体！综合运用所有Python知识，写出最优代码击败它！" }
  ],
  rewards: {
    exp: 5000,
    gold: 1000,
    items: ["Python水晶", "循环征服者称号", "无尽迭代之戒"],
    title: "Python森林守护者"
  }
}

const npcData = {
  "village_chief": {
    name: "老村长·Py",
    avatar: "👴",
    role: "引导者",
    backstory: "曾是Python森林最强的冒险者，如今隐退村中等待有缘人。",
    dialogues: [
      { text: "年轻人，欢迎来到Python森林！我是老村长Py，这片森林曾是我年轻时冒险的地方...", next: [] },
      { text: "Bug军团偷走了Python水晶，森林正在枯萎。你是我们最后的希望！", next: [] },
      { text: "先去各个区域学习Python力量吧，当你足够强大时，就去挑战循环巨兽！", next: [] }
    ]
  },
  "mentor_varia": {
    name: "导师·Varia",
    avatar: "🧙‍♀️",
    role: "变量导师",
    backstory: "专门研究变量魔法的女巫，能将任何信息封存在变量盒子里。",
    dialogues: [
      { text: "变量就像是一个贴着标签的魔法盒子，你可以随时往里面放东西或取出东西。", next: [] },
      { text: "记住：变量名要有意义！name比x好，player_hp比n好。好的命名是优秀代码的开始。", next: [] }
    ]
  },
  "miner_type": {
    name: "矿工·Type",
    avatar: "⛏️",
    role: "类型专家",
    backstory: "在类型洞穴挖掘了30年，认识每一种数据宝石的特性。",
    dialogues: [
      { text: "每一种数据都有自己的类型，就像宝石有不同的颜色和硬度。", next: [] },
      { text: "int是整数的宝石，float是小数宝石，str是文字宝石...用type()函数就能看清它们的本质！", next: [] }
    ]
  },
  "guard_ifus": {
    name: "守卫·Ifus",
    avatar: "🛡️",
    role: "条件守卫",
    backstory: "守护抉择岔路千年的骑士，能瞬间判断出正确的道路。",
    dialogues: [
      { text: "人生充满了选择，程序也是如此。if...elif...else就是你的决策指南针。", next: [] },
      { text: "记住：先处理最特殊的情况，最后用else兜底。这叫'卫语句'模式！", next: [] }
    ]
  },
  "guide_loop": {
    name: "向导·Loop",
    avatar: "🧭",
    role: "循环向导",
    backstory: "曾被困在死循环中7天7夜，最终靠break逃脱，从此成为循环专家。",
    dialogues: [
      { text: "我曾被困在一个没有break的while循环里整整一周...那是我人生中最漫长的168小时。", next: [] },
      { text: "记住我的教训：永远给循环一个出口！for适合已知次数，while适合未知次数。", next: [] }
    ]
  },
  "craftsman_func": {
    name: "工匠·Func",
    avatar: "🔨",
    role: "函数工匠",
    backstory: "能将任何重复的代码锻造成可复用的工具函数。",
    dialogues: [
      { text: "如果你发现自己在复制粘贴同样的代码，那就该把它做成函数了！", next: [] },
      { text: "一个好的函数只做一件事，但要把这件事做好。这就是'单一职责原则'。", next: [] }
    ]
  },
  "explorer_list": {
    name: "探险家·List",
    avatar: "🗺️",
    role: "列表专家",
    backstory: "走遍了列表迷宫的每一个角落，绘制出了完整的索引地图。",
    dialogues: [
      { text: "列表就像一个有序的背包，每个位置都有编号（索引），从0开始！", next: [] },
      { text: "元组和列表很像，但元组一旦创建就不能修改。就像刻在石头上的契约。", next: [] }
    ]
  },
  "keeper_dict": {
    name: "保管员·Dict",
    avatar: "🔐",
    role: "字典保管员",
    backstory: "管理着成千上万把钥匙（键）和宝箱（值）的对应关系。",
    dialogues: [
      { text: "字典就像一个真实的字典：你想查什么（键），就能直接找到它（值），不用一页页翻！", next: [] },
      { text: "键必须是不可变的（通常是字符串），但值可以是任何东西——甚至是另一个字典！", next: [] }
    ]
  },
  "archmage_class": {
    name: "大法师·Class",
    avatar: "🧙‍♂️",
    role: "OOP导师",
    backstory: "面向对象圣殿的守护者，精通封装、继承、多态三大奥义。",
    dialogues: [
      { text: "面向对象是编程的至高境界。它让你能用代码模拟现实世界的一切事物。", next: [] },
      { text: "类是蓝图，对象是根据蓝图建造的房子。__init__是装修，方法是房屋功能，继承是扩建！", next: [] }
    ]
  }
}

const rewardSystem = {
  levels: [
    { level: 1, title: "见习冒险者", expNeeded: 0, unlocks: ["新手村庄"] },
    { level: 2, title: "初级学徒", expNeeded: 150, unlocks: ["变量平原"] },
    { level: 3, title: "数据采集者", expNeeded: 400, unlocks: ["类型洞穴"] },
    { level: 4, title: "抉择者", expNeeded: 800, unlocks: ["抉择岔路"] },
    { level: 5, title: "循环行者", expNeeded: 1300, unlocks: ["循环沼泽"] },
    { level: 6, title: "工具匠", expNeeded: 1900, unlocks: ["工匠工坊"] },
    { level: 7, title: "收藏家", expNeeded: 2600, unlocks: ["列表迷宫"] },
    { level: 8, title: "宝库管理员", expNeeded: 3400, unlocks: ["字典宝库"] },
    { level: 9, title: "OOP学徒", expNeeded: 4300, unlocks: ["面向对象圣殿"] },
    { level: 10, title: "Python勇士", expNeeded: 5500, unlocks: ["Boss巢穴"] }
  ],
  achievements: [
    { id: "first_blood", name: "初次编码", desc: "运行第一行Python代码", icon: "🎉", reward: { exp: 50, gold: 20 } },
    { id: "var_master", name: "变量大师", desc: "正确使用10个以上变量", icon: "📦", reward: { exp: 100, gold: 40 } },
    { id: "loop_breaker", name: "循环终结者", desc: "成功跳出复杂循环", icon: "💥", reward: { exp: 150, gold: 60 } },
    { id: "func_creator", name: "函数创造者", desc: "创建并调用5个自定义函数", icon: "⚡", reward: { exp: 200, gold: 80 } },
    { id: "boss_slayer", name: "屠龙勇者", desc: "击败循环巨兽", icon: "🐉", reward: { exp: 1000, gold: 500, special: "Python水晶" } }
  ],
  shopItems: [
    { name: "经验药水(小)", price: 50, effect: "+50 EXP", icon: "🧪" },
    { name: "经验药水(中)", price: 100, effect: "+150 EXP", icon: "🧪" },
    { name: "提示卷轴", price: 30, effect: "获取当前任务的代码提示", icon: "📜" },
    { name: "NPC好感礼物", price: 80, effect: "解锁NPC隐藏对话", icon: "🎁" },
    { name: "技能重置石", price: 200, effect: "重置已分配的技能点", icon: "💎" }
  ]
}

const npcDialogues = {
  village_chief: npcData["village_chief"].dialogues,
  mentor_varia: npcData["mentor_varia"].dialogues,
  miner_type: npcData["miner_type"].dialogues,
  guard_ifus: npcData["guard_ifus"].dialogues,
  guide_loop: npcData["guide_loop"].dialogues,
  craftsman_func: npcData["craftsman_func"].dialogues,
  explorer_list: npcData["explorer_list"].dialogues,
  keeper_dict: npcData["keeper_dict"].dialogues,
  archmage_class: npcData["archmage_class"].dialogues
}

function getPathProgress(index) {
  const currentNode = mapNodes.value[index]
  const nextNode = mapNodes.value[index + 1]
  if (currentNode.completed && nextNode && !nextNode.completed) {
    return 100
  }
  return currentNode.completed ? 100 : 0
}

function getDifficultyByIndex(index) {
  const difficulties = [1, 1, 2, 2, 3, 3, 3, 2, 4, 5]
  return difficulties[index] || 1
}

function getExpByNode(node) {
  return node.expReward || 100
}

function getGoldByNode(node) {
  return node.goldReward || 50
}

function getRequireLevel(node) {
  const idx = mapNodes.value.findIndex(n => n.id === node.id)
  const levels = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
  return levels[idx] || 1
}

function handleNodeClick(node) {
  console.log('点击了节点:', node.name, 'unlocked:', node.unlocked)
  if (!node.unlocked) {
    ElMessage.warning('该关卡尚未解锁')
    return
  }
  // 打开关卡详情面板
  selectedNode.value = node
}

function goToTaskDetail(node) {
  if (!node.unlocked) {
    ElMessage.warning('该关卡尚未解锁')
    return
  }
  if (node.tasks && node.tasks[0]) {
    const task = node.tasks[0]
    router.push({
      path: '/forest-intro',
      query: { 
        node_id: node.id, 
        node_name: node.name, 
        world_id: currentWorldId.value, 
        level_code: task.levelCode,
        game_mode: task.gameMode,
        game_type: task.gameType,
        skills: JSON.stringify(task.skills || []),
        enemy: task.enemy,
        enemy_emoji: task.enemyEmoji,
        storyline: node.description,
        difficulty: node.difficulty,
        exp_reward: node.expReward,
        gold_reward: node.goldReward,
        characters: JSON.stringify(task.characters || [])
      }
    })
    return
  }
  router.push({
    path: '/forest-intro',
    query: { 
      node_id: node.id, 
      node_name: node.name, 
      world_id: currentWorldId.value,
      level_code: node.levelCode || '',
      enemy: '审判者·Class',
      difficulty: node.difficulty || 5,
      exp_reward: node.expReward || 500,
      gold_reward: node.goldReward || 200
    }
  })
}

async function talkToNpc(npc) {
  currentNpc.name = npc.name
  currentNpc.avatar = npc.avatar

  try {
    const res = await api.post('/api/v1/map/npc/dialogue', {
      npc_role: npc.role,
      situation: '用户进入该节点',
      user_progress: {
        level: playerLevel.value,
        experience: experience.value,
        completed_tasks: mapNodes.value.filter(n => n.completed).length
      }
    })

    if (res.data.code === 200 && res.data.data) {
      const dialogueData = res.data.data
      currentDialogue.value = dialogueData.dialogue
      dialogueOptions.value = dialogueData.options || []
      showDialog.value = true
    } else {
      useDefaultDialogue(npc)
    }
  } catch (error) {
    console.error('获取NPC对话失败:', error)
    useDefaultDialogue(npc)
  }
}

function useDefaultDialogue(npc) {
  const dialogues = npcDialogues[npc.role] || []
  if (dialogues.length > 0) {
    showDialogue(dialogues[0])
  }
}

function showDialogue(dialogue) {
  currentDialogue.value = dialogue.text
  if (dialogue.next && dialogue.next.length > 0) {
    dialogueOptions.value = dialogue.next.map(d => {
      return { text: d.text, next: d.next }
    })
  } else {
    dialogueOptions.value = []
  }
  showDialog.value = true
}

function selectDialogue(index) {
  const option = dialogueOptions.value[index]
  if (option.next && option.next.length > 0) {
    showDialogue(option.next[0])
  } else {
    currentDialogue.value = option.text
    dialogueOptions.value = []
  }
}

function closeDialog() {
  showDialog.value = false
  currentDialogue.value = ''
  dialogueOptions.value = []
}

function startTask(task) {
  if (!task.accepted) {
    task.accepted = true
    ElNotification({
      message: '已接取任务: ' + task.name,
      type: 'success'
    })
  }

  router.push({
    path: '/task-practice',
    query: {
      taskId: task.id,
      nodeId: selectedNode.value.id,
      taskName: task.name,
      expReward: task.expReward,
      goldReward: task.goldReward,
      levelCode: task.levelCode,
      codeExample: task.codeExample
    }
  })
}

function completeTask(taskId, nodeId, exp, goldReward) {
  for (let i = 0; i < mapNodes.value.length; i++) {
    const node = mapNodes.value[i]
    if (node.id === nodeId) {
      const task = node.tasks.find(t => t.id === taskId)
      if (task) {
        task.completed = true
        node.completed = true

        if (i < mapNodes.value.length - 1) {
          mapNodes.value[i + 1].unlocked = true
          mapNodes.value[i + 1].current = true
          mapNodes.value[i].current = false
        }

        experience.value += exp
        gold.value += goldReward

        checkLevelUp()

        completedTaskName.value = task.name
        completedTaskExp.value = exp
        completedTaskGold.value = goldReward
        showTaskComplete.value = true
      }
      break
    }
  }
}

function checkLevelUp() {
  const expNeeded = playerLevel.value * 100
  if (experience.value >= expNeeded) {
    playerLevel.value++
    experience.value -= expNeeded
    ElNotification({
      message: '升级了! 等级提升到 Lv.' + playerLevel.value,
      type: 'success'
    })
  }
}

function startBossBattle() {
  router.push('/boss-battle')
}

</script>

<style scoped>
/* ===== 页面整体布局 ===== */
.map-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1f0a 0%, #0d2818 40%, #0f3420 70%, #143d28 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ===== 顶部导航栏 ===== */
.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 28px;
  background: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(15px);
  border-bottom: 1px solid rgba(103, 194, 58, 0.2);
  z-index: 100;
  flex-shrink: 0;
}

.game-header h2 {
  color: #67c23a;
  font-size: 22px;
  margin: 0;
  text-shadow: 0 0 15px rgba(103, 194, 58, 0.5);
  letter-spacing: 2px;
}

.game-header .el-button {
  background: rgba(103, 194, 58, 0.15) !important;
  border-color: rgba(103, 194, 58, 0.35) !important;
  color: #67c23a !important;
}

.player-info {
  display: flex;
  gap: 12px;
}

.player-info span {
  background: rgba(255, 215, 0, 0.1);
  padding: 5px 14px;
  border-radius: 20px;
  color: #ffd700;
  font-size: 13px;
  font-weight: 600;
  border: 1px solid rgba(255, 215, 0, 0.25);
}

/* ===== 地图容器 ===== */
.map-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  cursor: default;
}

.map-bg-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  filter: brightness(0.82) contrast(1.05) saturate(1.15);
  position: absolute;
  inset: 0;
}

/* ===== 节点基础样式 ===== */
.map-node {
  position: absolute;
  width: 105px;
  height: 105px;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
  transition: all 0.35s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.map-node:hover {
  transform: translate(-50%, -50%) scale(1.15);
  z-index: 20;
}

/* ===== 发光效果 ===== */
.node-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 130px;
  height: 130px;
  border-radius: 50%;
  z-index: -1;
  transition: all 0.3s ease;
}

/* 已解锁节点发光 - 绿色脉冲 */
.map-node.unlocked .node-glow {
  background: radial-gradient(circle, rgba(103, 194, 58, 0.45) 0%, transparent 70%);
  animation: green-pulse 2.5s ease-in-out infinite;
}

/* 当前节点特殊高亮 */
.map-node.current .node-glow {
  background: radial-gradient(circle, rgba(144, 238, 144, 0.55) 0%, transparent 70%);
  animation: current-pulse 2s ease-in-out infinite;
}

/* 已完成节点发光 - 金色 */
.map-node.completed .node-glow {
  background: radial-gradient(circle, rgba(255, 215, 0, 0.5) 0%, transparent 70%);
  animation: gold-pulse 2s ease-in-out infinite;
}

/* Boss节点发光 - 红色 */
.map-node.boss .node-glow {
  background: radial-gradient(circle, rgba(245, 108, 108, 0.5) 0%, transparent 70%);
  animation: boss-pulse 2s ease-in-out infinite;
}

.map-node:hover .node-glow {
  width: 170px;
  height: 170px;
}

@keyframes green-pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.7; }
  50% { transform: translate(-50%, -50%) scale(1.25); opacity: 1; }
}

@keyframes current-pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.8; box-shadow: 0 0 25px rgba(144, 238, 144, 0.5); }
  50% { transform: translate(-50%, -50%) scale(1.3); opacity: 1; box-shadow: 0 0 45px rgba(144, 238, 144, 0.8); }
}

@keyframes gold-pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); box-shadow: 0 0 25px rgba(255, 215, 0, 0.4); }
  50% { transform: translate(-50%, -50%) scale(1.18); box-shadow: 0 0 45px rgba(255, 215, 0, 0.7); }
}

@keyframes boss-pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); box-shadow: 0 0 30px rgba(245, 108, 108, 0.4); }
  50% { transform: translate(-50%, -50%) scale(1.22); box-shadow: 0 0 55px rgba(245, 108, 108, 0.75); }
}

/* ===== 节点内部圆形 ===== */
.node-inner {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: linear-gradient(145deg, rgba(10, 30, 15, 0.92), rgba(18, 42, 26, 0.92));
  border: 2.5px solid rgba(103, 194, 58, 0.55);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4), inset 0 0 15px rgba(103, 194, 58, 0.08);
}

/* 已解锁节点边框 */
.map-node.unlocked .node-inner {
  border-color: rgba(103, 194, 58, 0.85);
  box-shadow: 0 4px 25px rgba(103, 194, 58, 0.35), inset 0 0 20px rgba(103, 194, 58, 0.1);
}

/* 当前节点特殊高亮边框 */
.map-node.current .node-inner {
  border-color: rgba(144, 238, 144, 1);
  box-shadow: 0 0 30px rgba(144, 238, 144, 0.5), inset 0 0 25px rgba(144, 238, 144, 0.15);
  animation: current-border 2s ease-in-out infinite;
}

@keyframes current-border {
  0%, 100% { border-color: rgba(144, 238, 144, 1); }
  50% { border-color: rgba(200, 255, 200, 1); }
}

/* 已完成节点边框 - 金色 */
.map-node.completed .node-inner {
  border-color: rgba(255, 215, 0, 0.9);
  box-shadow: 0 4px 30px rgba(255, 215, 0, 0.45), inset 0 0 25px rgba(255, 215, 0, 0.12);
  background: linear-gradient(145deg, rgba(30, 28, 10, 0.92), rgba(40, 36, 16, 0.92));
}

/* Boss节点边框 - 红色 */
.map-node.boss .node-inner {
  border-color: rgba(245, 108, 108, 0.9);
  box-shadow: 0 4px 30px rgba(245, 108, 108, 0.45), inset 0 0 20px rgba(245, 108, 108, 0.1);
  background: linear-gradient(145deg, rgba(35, 12, 12, 0.92), rgba(48, 18, 18, 0.92));
}

/* 未解锁节点 */
.map-node.locked {
  opacity: 0.5;
  filter: grayscale(0.7) brightness(0.65);
  cursor: not-allowed;
}

.map-node.locked:hover {
  opacity: 0.65;
  transform: translate(-50%, -50%) scale(1.05);
}

.map-node.locked .node-inner {
  border-color: rgba(130, 130, 130, 0.4);
  background: linear-gradient(145deg, rgba(45, 45, 45, 0.8), rgba(60, 60, 60, 0.8));
  box-shadow: none;
}

/* ===== 节点图标 ===== */
.node-icon {
  font-size: 32px;
  margin-bottom: 2px;
  animation: float-icon 3s ease-in-out infinite;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.5));
}

@keyframes float-icon {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

/* ===== 节点名称 ===== */
.node-name {
  font-size: 11px;
  color: #fff;
  font-weight: 700;
  text-align: center;
  line-height: 1.2;
  max-width: 90px;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.7);
}

/* ===== 节点状态标签 ===== */
.node-status {
  margin-top: 4px;
  font-size: 10px;
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 2px 8px;
  border-radius: 10px;
  white-space: nowrap;
}

.locked-status {
  background: rgba(120, 120, 120, 0.3);
  color: rgba(200, 200, 200, 0.85);
  border: 1px solid rgba(120, 120, 120, 0.35);
}

.progress-status {
  background: rgba(103, 194, 58, 0.3);
  color: #95e06a;
  border: 1px solid rgba(103, 194, 58, 0.5);
}

.completed-status {
  background: rgba(255, 215, 0, 0.25);
  color: #ffd700;
  border: 1px solid rgba(255, 215, 0, 0.45);
}

.lock-icon, .check-icon { font-size: 10px; }
.progress-text { font-weight: bold; font-size: 10px; }
.boss-text { font-weight: bold; font-size: 10px; color: #f56c6c; }
.require-level { font-size: 9px; color: rgba(180, 180, 180, 0.6); margin-top: 1px; }

/* ===== Tooltip悬浮提示 ===== */
.tooltip {
  position: absolute;
  bottom: calc(100% + 14px);
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(145deg, rgba(8, 20, 12, 0.97), rgba(12, 28, 18, 0.97));
  border: 1px solid rgba(103, 194, 58, 0.4);
  border-radius: 12px;
  padding: 14px 18px;
  min-width: 220px;
  max-width: 280px;
  z-index: 100;
  backdrop-filter: blur(15px);
  box-shadow: 0 8px 35px rgba(0, 0, 0, 0.55);
  animation: tooltip-fade-in 0.2s ease-out;
  pointer-events: none;
}

.tooltip::after {
  content: '';
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  border: 7px solid transparent;
  border-top-color: rgba(103, 194, 58, 0.4);
}

@keyframes tooltip-fade-in {
  from { opacity: 0; transform: translateX(-50%) translateY(8px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
}

.tooltip h4 {
  color: #fff;
  font-size: 15px;
  margin: 0 0 6px 0;
}

.tooltip p {
  color: rgba(255, 255, 255, 0.75);
  font-size: 12px;
  line-height: 1.5;
  margin: 0 0 8px 0;
}

.tooltip-info {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.65);
  padding-top: 6px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.tooltip-action {
  color: #67c23a;
  font-size: 12px;
  font-weight: 600;
  padding-top: 6px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.tooltip-locked {
  color: rgba(180, 180, 180, 0.7);
  font-size: 12px;
  padding-top: 6px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

/* ===== 详情面板 ===== */
.location-panel {
  position: fixed;
  right: 0;
  top: 70px;
  bottom: 0;
  width: 400px;
  max-width: 90vw;
  background: linear-gradient(160deg, rgba(10, 25, 15, 0.96), rgba(15, 35, 22, 0.96));
  border-left: 2px solid rgba(103, 194, 58, 0.3);
  padding: 24px;
  overflow-y: auto;
  z-index: 90;
  backdrop-filter: blur(20px);
  box-shadow: -8px 0 40px rgba(0, 0, 0, 0.5);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.panel-header h4 {
  color: #ffd700;
  font-size: 20px;
  margin: 0;
}

.close-panel-btn {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: rgba(255, 255, 255, 0.7);
  width: 32px;
  height: 32px;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.close-panel-btn:hover {
  background: rgba(245, 108, 108, 0.2);
  border-color: rgba(245, 108, 108, 0.4);
  color: #f56c6c;
}

.panel-desc {
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 16px;
  font-size: 14px;
  line-height: 1.7;
}

.panel-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 20px;
}

.stat-badge {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
}

.diff-badge {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
  border: 1px solid rgba(230, 162, 60, 0.3);
}

.exp-badge {
  background: rgba(103, 194, 58, 0.15);
  color: #67c23a;
  border: 1px solid rgba(103, 194, 58, 0.3);
}

.gold-badge {
  background: rgba(255, 215, 0, 0.15);
  color: #ffd700;
  border: 1px solid rgba(255, 215, 0, 0.3);
}

.panel-actions {
  margin-top: 20px;
  text-align: center;
}

.panel-actions .el-button {
  width: 100%;
  font-size: 16px;
  padding: 14px 0;
  border-radius: 12px;
}

/* 面板滑入动画 */
.panel-slide-enter-active,
.panel-slide-leave-active {
  transition: transform 0.35s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.panel-slide-enter-from,
.panel-slide-leave-to {
  transform: translateX(100%);
}

/* ===== 任务列表 ===== */
.task-list {
  margin-top: 16px;
}

.task-list h5 {
  color: #fff;
  margin-bottom: 12px;
  font-size: 16px;
}

.task-item {
  background: rgba(0, 0, 0, 0.25);
  border-radius: 12px;
  padding: 18px;
  margin-bottom: 14px;
  border-left: 4px solid rgba(103, 194, 58, 0.6);
}

.task-item.completed {
  border-left-color: #67c23a;
  opacity: 0.85;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-name {
  color: #fff;
  font-weight: bold;
  font-size: 15px;
}

.task-status {
  color: #67c23a;
  font-size: 13px;
}

.task-desc {
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 12px;
  font-size: 13px;
}

.task-reward {
  display: flex;
  gap: 16px;
  margin-bottom: 14px;
  font-size: 13px;
}

.task-reward span {
  color: #ffd700;
}

.code-example {
  background: rgba(0, 0, 0, 0.35);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 14px;
}

.code-example h6 {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 8px;
  font-size: 12px;
}

.code-example pre {
  color: #67c23a;
  font-family: monospace;
  font-size: 13px;
  line-height: 1.6;
  margin: 0;
}

.completed-text {
  color: #67c23a;
  font-size: 14px;
  font-weight: bold;
}

/* ===== NPC & Boss 区域 ===== */
.npc-section {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.npc-section h5 {
  color: #fff;
  margin-bottom: 10px;
  font-size: 15px;
}

.boss-section {
  margin-top: 18px;
  text-align: center;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.boss-section .el-button {
  font-size: 16px;
  padding: 12px 36px;
  border-radius: 12px;
}

/* ===== NPC对话弹窗 ===== */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog-box {
  background: linear-gradient(135deg, #0d2818, #143d28);
  border-radius: 20px;
  padding: 40px;
  max-width: 600px;
  width: 90%;
  display: flex;
  gap: 20px;
  border: 2px solid rgba(103, 194, 58, 0.25);
}

.npc-avatar {
  font-size: 60px;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(103, 194, 58, 0.1);
  border-radius: 50%;
  flex-shrink: 0;
}

.dialog-content h3 {
  color: #fff;
  margin-bottom: 15px;
  font-size: 22px;
}

.dialog-content p {
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.8;
  margin-bottom: 20px;
  font-size: 16px;
}

.dialogue-options {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.continue-btn {
  background: linear-gradient(135deg, #67c23a, #4cae4c);
  color: #fff;
  border: none;
}

/* ===== 任务完成弹窗 ===== */
.task-complete-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.task-complete-modal {
  background: linear-gradient(135deg, #0d2818, #143d28);
  border-radius: 20px;
  padding: 50px;
  text-align: center;
  border: 3px solid rgba(255, 215, 0, 0.4);
  max-width: 500px;
  width: 90%;
}

.complete-icon {
  font-size: 60px;
  margin-bottom: 16px;
}

.task-complete-modal h2 {
  color: #ffd700;
  font-size: 32px;
  margin-bottom: 12px;
}

.task-complete-modal h3 {
  color: #fff;
  margin-bottom: 24px;
}

.complete-rewards {
  background: rgba(255, 215, 0, 0.1);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  border: 1px solid rgba(255, 215, 0, 0.2);
}

.complete-rewards p {
  color: #ffd700;
  font-size: 18px;
  margin-bottom: 8px;
}

/* ===== 响应式适配 ===== */
@media (max-width: 768px) {
  .map-node {
    width: 80px;
    height: 80px;
  }

  .node-icon {
    font-size: 24px;
  }

  .node-name {
    font-size: 9px;
    max-width: 68px;
  }

  .location-panel {
    width: 100%;
    right: 0;
    top: auto;
    bottom: 0;
    max-height: 60vh;
    border-left: none;
    border-top: 2px solid rgba(103, 194, 58, 0.3);
  }

  .game-header h2 {
    font-size: 16px;
  }

  .player-info span {
    font-size: 11px;
    padding: 4px 10px;
  }
}
</style>
