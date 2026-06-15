<template>
  <div class="task-detail">
    <div class="game-header">
      <el-button @click="$router.back()">← 返回</el-button>
      <h2>{{ nodeName }}</h2>
      <div class="header-info">
        <span>Lv.{{ userLevel }}</span>
        <span>EXP: {{ experience }}</span>
        <span>{{ gold }} 金币</span>
      </div>
    </div>

    <div v-loading="loading" class="detail-content">
      <!-- 关卡信息卡片 -->
      <section class="info-card">
        <div class="card-title-row">
          <span class="card-icon">{{ nodeIcon }}</span>
          <h3 class="card-title">{{ nodeName }}</h3>
        </div>
        <p class="card-desc">{{ nodeDescription }}</p>

        <!-- 可接任务 -->
        <div v-if="nodeData.tasks && nodeData.tasks.length > 0" class="task-section">
          <h4 class="section-label">可接任务</h4>
          <div
            v-for="(task, idx) in nodeData.tasks"
            :key="idx"
            class="task-item"
          >
            <h5 class="task-name">{{ task.name }}</h5>
            <p class="task-desc">{{ task.description }}</p>
            <div class="task-rewards">
              <span class="reward">奖励: EXP +{{ task.expReward || 50 }}</span>
              <span class="reward">金币 +{{ task.goldReward || 20 }}</span>
            </div>
            <div v-if="task.codeExample" class="code-preview">
              <span class="code-label">任务要求:</span>
              <pre class="code-block"><code>{{ task.codeExample }}</code></pre>
            </div>
            <el-button
              type="primary"
              size="small"
              class="accept-btn"
              @click="acceptTask(task)"
            >
              {{ task.accepted ? '进行中' : '接取任务' }}
            </el-button>
          </div>
        </div>

        <!-- NPC 对话 -->
        <div v-if="nodeData.npc" class="npc-section">
          <h4 class="section-label">{{ nodeData.npc.name || 'NPC导师' }}</h4>
          <div class="npc-dialogue">
            <p v-if="npcDialogueText">{{ npcDialogueText }}</p>
            <p v-else class="placeholder-text">点击下方按钮与{{ nodeData.npc.name }}对话...</p>
          </div>
          <el-button @click="talkToNpc" :disabled="isNpcTalking">
            {{ isNpcTalking ? '对话中...' : '对话' }}
          </el-button>
        </div>

        <!-- Boss 信息 -->
        <div v-if="nodeData.isBoss" class="boss-section">
          <h4 class="section-label boss-label">⚠️ 最终挑战</h4>
          <p class="boss-desc">{{ nodeData.description }}</p>
          <p class="boss-hint">击败 Boss 需要完成前面所有关卡！</p>
          <el-button type="danger" disabled class="boss-btn">
            Boss挑战（未解锁）
          </el-button>
        </div>
      </section>

      <!-- 开始挑战按钮 -->
      <div class="action-bar">
        <el-button
          type="primary"
          size="large"
          class="start-challenge-btn"
          @click="startChallenge"
          :loading="starting"
        >
          ⚔️ 开始挑战
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const starting = ref(false)
const isNpcTalking = ref(false)
const npcDialogueText = ref('')
const nodeData = ref({})

const nodeName = computed(() => route.query.node_name || '未知关卡')
const nodeId = computed(() => route.query.node_id || '')
const worldId = computed(() => route.query.world_id || 1)
const levelCode = computed(() => route.query.level_code || '')

const userLevel = computed(() => userStore.user?.level || 1)
const experience = computed(() => userStore.user?.experience || 0)
const gold = computed(() => userStore.user?.coins || 0)

const nodeIcons = {
  'village': '🏘️', 'VILLAGE': '🏘️',
  'variable': '📦', 'VARIABLE': '📦',
  'datatype': '💎', 'DATATYPE': '💎',
  'condition': '🔀', 'CONDITION': '🔀',
  'loop': '🌀', 'LOOP': '🌀',
  'function': '⚒️', 'FUNCTION': '⚒️',
  'list': '🗂️', 'LIST': '🗂️',
  'dict': '🏛️', 'DICT': '🏛️',
  'oop': '🏰', 'OOP': '🏰',
  'boss': '🐉', 'BOSS': '🐉'
}

const nodeIcon = computed(() => {
  const code = levelCode.value.toUpperCase()
  return nodeIcons[code] || '📍'
})

const nodeDescription = computed(() => nodeData.value.description || '探索这个神秘的区域，完成挑战获取丰厚奖励！')

async function fetchNodeDetail() {
  nodeData.value = getFallbackNodeData()
  try {
    const res = await request.post('/api/v1/map/nodes', {
      world_id: parseInt(worldId.value),
      user_level: userLevel.value
    })
    if (res.data.code === 200 && res.data.data?.nodes) {
      const nodes = res.data.data.nodes
      const target = nodes.find(n =>
        n.id === nodeId.value ||
        n.levelCode?.toUpperCase() === levelCode.value.toUpperCase() ||
        n.name === nodeName.value
      )
      if (target) {
        nodeData.value = target
      }
    }
  } catch (e) {
    console.log('使用默认节点数据（后端未响应）')
  }
}

function getFallbackNodeData() {
  const code = levelCode.value.toUpperCase()
  const defaults = {
    VILLAGE: {
      id: 'village', name: '新手村庄', icon: '🏘️',
      description: 'Python森林的入口，老村长在此等待新冒险者。完成新手引导，获得第一把Python之剑。',
      tasks: [{
        name: '冒险者登记',
        description: '在村长处注册成为正式冒险者，学习Python安装和环境配置。',
        expReward: 50, goldReward: 20,
        codeExample: '# 第一个Python程序\nprint("Hello, Python World!")'
      }],
      npc: { name: '老村长·Py', avatar: '👴', role: 'village_chief' },
      isBoss: false
    },
    VARIABLE: {
      id: 'variable', name: '变量平原', icon: '📦',
      description: '广阔的平原上漂浮着各种数据盒子。学会用变量捕获和存储信息，是冒险的第一步。',
      tasks: [{
        name: '收集数据碎片',
        description: '学习变量的命名规则、赋值操作，收集5种不同类型的变量碎片。',
        expReward: 100, goldReward: 40,
        codeExample: '# 变量定义\nname = "艾莉丝"\nlevel = 1\nhp = 100\nis_adventurer = True\ninventory = ["剑", "药水"]'
      }],
      npc: { name: '导师·Varia', avatar: '🧙‍♀️', role: 'mentor_varia' },
      isBoss: false
    }
  }
  return defaults[code] || defaults.VILLAGE
}

function acceptTask(task) {
  task.accepted = true
  ElMessage.success(`已接取任务「${task.name}」！`)
}

async function talkToNpc() {
  if (!nodeData.value.npc) return
  isNpcTalking.value = true
  try {
    const res = await request.post('/api/v1/map/npc/dialogue', {
      npc_role: nodeData.value.npc.role,
      situation: `在${nodeName.value}遇到${nodeData.value.npc.name}`
    })
    if (res.data.code === 200) {
      const data = res.data.data
      npcDialogueText.value = data.dialogue || `${nodeData.value.npc.name}: 欢迎来到${nodeName.value}！我是这里的向导。`
    }
  } catch (e) {
    const dialogues = {
      village_chief: '年轻人，欢迎来到Python森林！我是老村长Py。Bug军团偷走了Python水晶，森林正在枯萎...你是我们最后的希望！',
      mentor_varia: '变量就像是一个贴着标签的魔法盒子，你可以随时往里面放东西或取出东西。记住：变量名要有意义！',
      miner_type: '每一种数据都有自己的类型，就像宝石有不同的颜色和硬度。int是整数宝石，float是小数宝石...',
      guard_ifus: '人生充满了选择，程序也是如此。if...elif...else就是你的决策指南针。',
      guide_loop: '我曾被困在一个没有break的while循环里整整一周...永远给循环一个出口！',
      craftsman_func: '如果你发现自己在复制粘贴同样的代码，那就该把它做成函数了！',
      explorer_list: '列表就像一个有序的背包，每个位置都有编号（索引），从0开始！',
      keeper_dict: '字典就像一个真实的字典：你想查什么键，就能直接找到它的值，不用一页页翻！',
      archmage_class: '面向对象是编程的至高境界。类是蓝图，对象是根据蓝图建造的房子。'
    }
    const role = nodeData.value.npc.role || ''
    npcDialogueText.value = dialogues[role] || `${nodeData.value.npc.name}: 欢迎来到${nodeName.value}！`
  } finally {
    isNpcTalking.value = false
  }
}

function startChallenge() {
  starting.value = true
  setTimeout(() => {
    router.push({
      path: '/task-practice',
      query: {
        taskId: nodeId.value,
        nodeId: nodeId.value,
        taskName: nodeName.value,
        levelCode: levelCode.value,
        world_id: worldId.value
      }
    })
  }, 300)
}

onMounted(() => {
  fetchNodeDetail()
})
</script>

<style scoped>
.task-detail {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f23 0%, #1a1a3e 40%, #16213e 70%, #0f3460 100%);
  padding: 16px;
  max-width: 800px;
  margin: 0 auto;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 24px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 14px;
  margin-bottom: 20px;
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.game-header h2 {
  color: #fff;
  font-size: 20px;
  margin: 0;
}

.header-info {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.header-info span {
  background: rgba(255, 255, 255, 0.08);
  padding: 4px 12px;
  border-radius: 12px;
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.info-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 28px;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.card-icon {
  font-size: 28px;
}

.card-title {
  color: #ffd700;
  font-size: 22px;
  margin: 0;
}

.card-desc {
  color: rgba(255, 255, 255, 0.75);
  font-size: 15px;
  line-height: 1.6;
  margin: 0 0 20px 0;
}

.section-label {
  color: #e0e0e0;
  font-size: 16px;
  margin-bottom: 14px;
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.boss-label {
  color: #f56c6c !important;
  border-color: rgba(245, 108, 108, 0.3) !important;
}

/* 任务 */
.task-section {
  margin-top: 8px;
}

.task-item {
  background: rgba(0, 0, 0, 0.25);
  border-radius: 12px;
  padding: 18px;
  margin-bottom: 14px;
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.task-name {
  color: #fff;
  font-size: 16px;
  margin: 0 0 6px 0;
}

.task-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  line-height: 1.5;
  margin: 0 0 10px 0;
}

.task-rewards {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.reward {
  color: #ffd700;
  font-size: 13px;
  font-weight: 600;
}

.code-preview {
  margin-bottom: 12px;
}

.code-label {
  color: rgba(255, 255, 255, 0.55);
  font-size: 12px;
  display: block;
  margin-bottom: 4px;
}

.code-block {
  background: rgba(0, 0, 0, 0.35);
  border-radius: 8px;
  padding: 12px 16px;
  overflow-x: auto;
  margin: 0;
}

.code-block code {
  color: #67c23a;
  font-family: 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
  white-space: pre;
}

.accept-btn {
  margin-top: 4px;
}

/* NPC */
.npc-section {
  margin-top: 8px;
}

.npc-dialogue {
  background: rgba(102, 126, 234, 0.08);
  border-radius: 10px;
  padding: 14px 18px;
  margin-bottom: 10px;
  min-height: 50px;
  border-left: 3px solid #667eea;
}

.npc-dialogue p {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
}

.placeholder-text {
  color: rgba(255, 255, 255, 0.35) !important;
  font-style: italic;
}

/* Boss */
.boss-section {
  margin-top: 8px;
}

.boss-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  margin: 8px 0;
}

.boss-hint {
  color: #f56c6c;
  font-size: 13px;
  margin: 0 0 12px 0;
}

.boss-btn {
  width: 100%;
}

/* 底部操作栏 */
.action-bar {
  display: flex;
  justify-content: center;
  padding: 10px 0;
}

.start-challenge-btn {
  width: 100%;
  max-width: 400px;
  height: 48px;
  font-size: 17px;
  font-weight: bold;
  letter-spacing: 2px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  border: none !important;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
}

.start-challenge-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.5);
}
</style>
