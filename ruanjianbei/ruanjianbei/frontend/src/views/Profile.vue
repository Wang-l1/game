<template>
  <div class="profile-page">
    <div class="game-header">
      <el-button @click="$router.back()" class="back-btn">← 返回森林</el-button>
      <h2>📜 冒险者档案</h2>
      <div class="header-actions">
        <el-button v-if="!isEditing" type="primary" size="small" @click="isEditing = true">✏️ 编辑</el-button>
        <el-button v-else type="success" size="small" @click="saveProfile">💾 保存</el-button>
      </div>
    </div>

    <div v-loading="loading" class="content-area">
      <!-- 冒险者档案 -->
      <section class="section-card profile-header-section">
        <div class="avatar-area">
          <div class="avatar-ring">
            <span class="avatar-emoji">{{ userAvatar }}</span>
            <span class="level-badge">Lv.{{ userLevel }}</span>
          </div>
          <div class="avatar-edit" v-if="isEditing" @click="changeAvatar">🔄 换装</div>
        </div>
        <div class="profile-info">
          <h3 class="username">{{ displayName }}</h3>
          <p class="user-title">{{ levelTitle }} · {{ jobTitle }}</p>
          <div class="reputation-stars">
            <span v-for="i in reputationStars" :key="i" class="star" :class="{ filled: i <= currentReputation }">⭐</span>
            <span class="reputation-label">冒险者声望</span>
          </div>
          <p class="join-date">📅 加入于 {{ joinDateDisplay }}</p>
        </div>
      </section>

      <!-- 核心属性 HP/MP风格 -->
      <section class="section-card attributes-section">
        <h3 class="section-title">📊 核心属性</h3>
        <div class="attr-grid">
          <div class="attr-item">
            <div class="attr-header">
              <span class="attr-icon">❤️</span>
              <span class="attr-name">生命值</span>
              <span class="attr-value">{{ hpCurrent }}/{{ hpMax }}</span>
            </div>
            <div class="attr-bar hp-bar">
              <div class="attr-fill" :style="{ width: hpPercent + '%' }"></div>
            </div>
            <span class="attr-desc">(学识积累)</span>
          </div>

          <div class="attr-item">
            <div class="attr-header">
              <span class="attr-icon">🔮</span>
              <span class="attr-name">法力值</span>
              <span class="attr-value">{{ mpCurrent }}/{{ mpMax }}</span>
            </div>
            <div class="attr-bar mp-bar">
              <div class="attr-fill" :style="{ width: mpPercent + '%' }"></div>
            </div>
            <span class="attr-desc">(解题能力)</span>
          </div>

          <div class="attr-item">
            <div class="attr-header">
              <span class="attr-icon">🛡️</span>
              <span class="attr-name">防御力</span>
              <span class="attr-value">{{ defCurrent }}/{{ defMax }}</span>
            </div>
            <div class="attr-bar def-bar">
              <div class="attr-fill" :style="{ width: defPercent + '%' }"></div>
            </div>
            <span class="attr-desc">(代码调试)</span>
          </div>
        </div>
      </section>

      <!-- 冒险数据一览 -->
      <section class="section-card stats-section">
        <h3 class="section-title">🏆 冒险数据一览</h3>
        <div class="data-cards">
          <div class="data-card" v-for="(stat, idx) in mainStats" :key="idx">
            <span class="data-value">{{ stat.value }}</span>
            <span class="data-label">{{ stat.label }}</span>
          </div>
        </div>
      </section>

      <!-- 已征服的世界 -->
      <section class="section-card worlds-section">
        <h3 class="section-title">📜 已征服的世界</h3>
        <div class="world-list">
          <div
            v-for="world in worldProgress"
            :key="world.id"
            class="world-row"
            :class="{ locked: !world.unlocked, active: world.active }"
          >
            <span class="world-status">{{ world.unlocked ? '✅' : '🔒' }}</span>
            <span class="world-name">{{ world.name }}</span>
            <span class="world-level">Lv.{{ world.reqLevel }}</span>
            <div class="world-progress-bar">
              <div class="world-progress-fill" :style="{ width: world.progress + '%' }"></div>
            </div>
            <span class="world-percent">{{ world.progress }}%</span>
            <span class="world-rank" :class="world.rankClass">{{ world.rankLabel }}</span>
          </div>
        </div>
      </section>

      <!-- 成就勋章墙 -->
      <section class="section-card achievements-section">
        <h3 class="section-title">🎖️ 成就勋章墙</h3>
        <div class="achievement-wall">
          <div
            v-for="ach in achievements"
            :key="ach.id"
            class="achievement-badge"
            :class="{ unlocked: ach.unlocked, locked: !ach.unlocked }"
            :title="ach.desc"
          >
            <span class="badge-icon">{{ ach.icon }}</span>
            <span class="badge-name">{{ ach.name }}</span>
          </div>
        </div>
      </section>

      <!-- 学习热力图 -->
      <section class="section-card heatmap-section">
        <h3 class="section-title">📈 学习热力图</h3>
        <p class="heatmap-subtitle">过去 {{ heatmapDays }} 天的学习活跃度</p>
        <div class="heatmap-grid">
          <div
            v-for="(day, idx) in heatmapData"
            :key="idx"
            class="heatmap-cell"
            :class="'level-' + day.level"
            :title="`${day.date}: ${day.count} 次学习`"
          ></div>
        </div>
        <div class="heatmap-legend">
          <span>少</span>
          <div class="legend-cell level-0"></div>
          <div class="legend-cell level-1"></div>
          <div class="legend-cell level-2"></div>
          <div class="legend-cell level-3"></div>
          <div class="legend-cell level-4"></div>
          <span>多</span>
        </div>
      </section>

      <!-- 营地设置 -->
      <section class="section-card settings-section">
        <h3 class="section-title">⚙️ 营地设置</h3>
        <div class="settings-list">
          <div class="setting-item" v-for="setting in settings" :key="setting.key">
            <span class="setting-icon">{{ setting.icon }}</span>
            <span class="setting-label">{{ setting.label }}</span>
            <label class="switch-toggle">
              <input type="checkbox" v-model="setting.value" />
              <span class="switch-slider"></span>
            </label>
          </div>
          <div class="setting-item danger-zone" @click="handleLogout">
            <span class="setting-icon">🔗</span>
            <span class="setting-label">解除封印（退出登录）</span>
            <span class="logout-arrow">→</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const isEditing = ref(false)
const userInfo = ref(null)
const progressData = ref(null)

const avatarOptions = ['🧙‍♂️', '🧝‍♀️', '⚔️', '🏹', '🧪', '🎭', '🦊', '🐉', '👻', '🤖']
let avatarIndex = 0

function changeAvatar() {
  avatarIndex = (avatarIndex + 1) % avatarOptions.length
}

const userAvatar = computed(() => {
  if (isEditing.value) return avatarOptions[avatarIndex]
  return userInfo.value?.avatar_url || '🧙‍♂️'
})

const userLevel = computed(() => userInfo.value?.level || 1)

const displayName = computed(() => userInfo.value?.nickname || userInfo.value?.username || '冒险者')

const levelTitles = {
  1: "新手冒险者", 2: "见习学徒", 3: "初级探索者", 4: "中级冒险家",
  5: "高级战士", 6: "精英专家", 7: "大师级学者", 8: "传奇导师",
  9: "圣域守护者", 10: "智慧之神", 11: "Python魔法师", 12: "算法大贤者",
  13: "数据领主", 14: "机器学习先知", 15: "全栈架构师"
}
const jobTitles = {
  1: "见习法师", 2: "学徒术士", 3: "初级施法者", 4: "中级咒语师",
  5: "高级战斗法师", 6: "精英魔导士", 7: "大魔法师", 8: "传奇导师",
  9: "圣域守护者", 10: "智慧之神", 11: "Python魔法师", 12: "算法大贤者",
  13: "数据领主", 14: "机器学习先知", 15: "全栈架构师"
}

const levelTitle = computed(() => levelTitles[userLevel.value] || "新手冒险者")
const jobTitle = computed(() => jobTitles[userLevel.value] || "见习法师")

const currentReputation = computed(() => Math.min(Math.floor(userLevel.value / 3), 4))
const reputationStars = computed(() => 4)

const joinDateDisplay = computed(() => {
  const d = userInfo.value?.created_at || userInfo.value?.last_login_at
  if (!d) return '远古时代'
  try {
    return new Date(d).toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' }).replace(/\//g, '.')
  } catch (e) {
    return d.substring(0, 10)
  }
})

const hpMax = 1000
const mpMax = 1000
const defMax = 1000

const hpCurrent = computed(() => Math.min((userInfo.value?.experience || 0) * 0.85 + 50, hpMax))
const mpCurrent = computed(() => Math.min((progressData.value?.accuracy || 0) * 10 + (progressData.value?.correct_answers || 0) * 20 + 200, mpMax))
const defCurrent = computed(() => Math.min(userLevel.value * 60 + 80, defMax))

const hpPercent = computed(() => Math.round(hpCurrent.value / hpMax * 100))
const mpPercent = computed(() => Math.round(mpCurrent.value / mpMax * 100))
const defPercent = computed(() => Math.round(defCurrent.value / defMax * 100))

const mainStats = computed(() => [
  { value: userInfo.value?.experience || 0, label: '总经验' },
  { value: progressData.value?.cleared_levels || 0, label: '通关关卡' },
  { value: Math.min(userInfo.value?.current_world_id || 1, 6), label: '征服世界' },
  { value: achievements.value.filter(a => a.unlocked).length, label: '成就勋章' }
])

const worldData = [
  { id: 1, name: 'Python森林', icon: '🌲', reqLevel: 1, color: '#67c23a' },
  { id: 2, name: '数据山脉', icon: '⛰️', reqLevel: 5, color: '#909399' },
  { id: 3, name: 'SQL王国', icon: '🏰', reqLevel: 8, color: '#e6a23c' },
  { id: 4, name: '机器学习谷', icon: '🧠', reqLevel: 10, color: '#f56c6c' },
  { id: 5, name: '深度领域', icon: '🤖', reqLevel: 15, color: '#b37feb' },
  { id: 6, name: '项目实战城', icon: '🏗️', reqLevel: 18, color: '#409eff' }
]

const worldProgress = computed(() => {
  const currentWorld = userInfo.value?.current_world_id || 1
  const clearedCount = progressData.value?.cleared_levels || 0

  return worldData.map(w => {
    const unlocked = w.id <= currentWorld
    let progress = 0
    if (unlocked && w.id === currentWorld) {
      progress = Math.min(clearedCount % 10 * 10 + 30, 95)
    } else if (unlocked && w.id < currentWorld) {
      progress = 100
    }

    let rankLabel = '未解锁'
    let rankClass = 'rank-locked'
    if (progress >= 100) { rankLabel = '大师'; rankClass = 'rank-master' }
    else if (progress >= 70) { rankLabel = '精通'; rankClass = 'rank-expert' }
    else if (progress >= 40) { rankLabel = '熟练'; rankClass = 'rank-skilled' }
    else if (progress > 0) { rankLabel = '初学'; rankClass = 'rank-novice' }

    return { ...w, unlocked, progress, active: w.id === currentWorld, rankLabel, rankClass }
  })
})

const allAchievements = [
  { id: 1, icon: '🌱', name: '新手村毕业', desc: '完成新手村庄引导任务', unlockAt: 1 },
  { id: 2, icon: '⚔️', name: '初试锋芒', desc: '完成第一个变量任务', unlockAt: 2 },
  { id: 3, icon: '📦', name: '变量大师', desc: '掌握所有变量类型', unlockAt: 3 },
  { id: 4, icon: '🔄', name: '循环行者', desc: '完成循环关卡挑战', unlockAt: 4 },
  { id: 5, icon: '🎓', name: '函数工匠', desc: '定义并调用自定义函数', unlockAt: 5 },
  { id: 6, icon: '🗂️', name: '列表收藏家', desc: '掌握列表操作', unlockAt: 6 },
  { id: 7, icon: '🏛️', name: '字典守护者', desc: '精通字典用法', unlockAt: 7 },
  { id: 8, icon: '🏰', name: 'OOP建筑师', desc: '创建自己的类和对象', unlockAt: 8 },
  { id: 9, icon: '🐉', name: '屠龙勇士', desc: '击败循环巨兽Boss', unlockAt: 10 },
  { id: 10, icon: '🔥', name: '连续学习达人', desc: '连续7天登录学习', unlockAt: 3 },
  { id: 11, icon: '💯', name: '满分学霸', desc: '单次答题全部正确', unlockAt: 5 },
  { id: 12, icon: '🌟', name: '世界探索者', desc: '解锁第二个学习世界', unlockAt: 6 },
]

const achievements = computed(() => {
  const lvl = userLevel.value
  const cleared = progressData.value?.cleared_levels || 0
  return allAchievements.map(a => ({
    ...a,
    unlocked: lvl >= a.unlockAt || cleared >= a.id - 1
  }))
})

const heatmapDays = 28
const heatmapData = ref([])

function generateHeatmap() {
  const data = []
  const today = new Date()
  for (let i = heatmapDays - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    const dateStr = date.toISOString().split('T')[0]
    const rand = Math.random()
    let level = 0
    if (rand > 0.85) level = 4
    else if (rand > 7) level = 3
    else if (rand > 0.45) level = 2
    else if (rand > 0.2) level = 1
    data.push({ date: dateStr, count: level > 0 ? Math.floor(rand * 5 + 1) : 0, level })
  }
  heatmapData.value = data
}

const settings = ref([
  { key: 'bgm', label: '背景音乐', icon: '🎵', value: false },
  { key: 'sfx', label: '音效', icon: '🔊', value: true },
  { key: 'darkMode', label: '夜间模式', icon: '🌙', value: true },
  { key: 'dailyReminder', label: '每日提醒', icon: '🔔', value: true },
])

async function fetchProfileData() {
  loading.value = true
  try {
    const [userRes, progressRes] = await Promise.all([
      request.get('/api/v1/auth/me'),
      request.get('/api/v1/learning/progress')
    ])
    if (userRes.data.code === 200) {
      userInfo.value = userRes.data.data
    }
    if (progressRes.data.code === 200) {
      progressData.value = progressRes.data.data
    }
    generateHeatmap()
  } catch (error) {
    console.error('获取个人数据失败:', error)
    generateHeatmap()
  } finally {
    loading.value = false
  }
}

function saveProfile() {
  isEditing.value = false
  ElMessage.success('档案已更新！')
}

function handleLogout() {
  ElMessageBox.confirm('确定要解除封印，离开这片大陆吗？', '退出确认', {
    confirmButtonText: '确定离开',
    cancelButtonText: '再留一会',
    type: 'warning',
    customClass: 'logout-dialog'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已安全退出，期待你的归来！')
    router.push('/login')
  }).catch(() => {})
}

onMounted(() => {
  fetchProfileData()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f23 0%, #1a1a3e 40%, #16213e 70%, #0f3460 100%);
  padding: 16px;
  max-width: 900px;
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
  color: #ffd700;
  font-size: 20px;
  letter-spacing: 2px;
}

.back-btn {
  background: rgba(255, 255, 255, 0.08) !important;
  border-color: rgba(255, 255, 255, 0.15) !important;
  color: #fff !important;
}

.header-actions .el-button {
  border-radius: 8px;
}

.content-area {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.section-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  position: relative;
  overflow: hidden;
}

.section-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(102, 126, 234, 0.5), transparent);
}

.section-title {
  color: #e0e0e0;
  font-size: 17px;
  margin-bottom: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* ===== 冒险者档案 ===== */
.profile-header-section {
  display: flex;
  gap: 28px;
  align-items: center;
}

.avatar-area {
  position: relative;
  flex-shrink: 0;
}

.avatar-ring {
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: linear-gradient(145deg, rgba(102, 126, 234, 0.25), rgba(118, 75, 162, 0.25));
  border: 3px solid rgba(255, 215, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  box-shadow: 0 0 30px rgba(255, 215, 0, 0.12);
}

.avatar-emoji {
  font-size: 52px;
}

.level-badge {
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  padding: 2px 10px;
  border-radius: 10px;
  white-space: nowrap;
}

.avatar-edit {
  text-align: center;
  margin-top: 8px;
  font-size: 12px;
  color: #667eea;
  cursor: pointer;
  opacity: 0.8;
}

.avatar-edit:hover {
  opacity: 1;
}

.profile-info {
  flex: 1;
}

.username {
  color: #fff;
  font-size: 26px;
  margin: 0 0 4px 0;
  font-weight: 700;
}

.user-title {
  color: #ffd700;
  font-size: 15px;
  margin: 0 0 10px 0;
  letter-spacing: 1px;
}

.reputation-stars {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.star {
  font-size: 16px;
  opacity: 0.25;
  transition: all 0.3s;
}

.star.filled {
  opacity: 1;
  filter: drop-shadow(0 0 4px rgba(255, 215, 0, 0.5));
}

.reputation-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-left: 8px;
}

.join-date {
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
  margin: 0;
}

/* ===== 核心属性 HP/MP ===== */
.attr-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.attr-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 12px;
  padding: 14px 18px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.attr-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.attr-icon {
  font-size: 18px;
}

.attr-name {
  flex: 1;
  color: #ddd;
  font-size: 14px;
  font-weight: 600;
}

.attr-value {
  color: #aaa;
  font-size: 13px;
  font-family: monospace;
}

.attr-bar {
  height: 10px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 5px;
  overflow: hidden;
  margin-bottom: 4px;
}

.attr-fill {
  height: 100%;
  border-radius: 5px;
  transition: width 0.8s ease;
}

.hp-bar .attr-fill { background: linear-gradient(90deg, #e74c3c, #ff6b6b); }
.mp-bar .attr-fill { background: linear-gradient(90deg, #3498db, #74b9ff); }
.def-bar .attr-fill { background: linear-gradient(90deg, #f39c12, #fdcb6e); }

.attr-desc {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.35);
}

/* ===== 冒险数据一览 ===== */
.data-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.data-card {
  background: rgba(102, 126, 234, 0.08);
  border: 1px solid rgba(102, 126, 234, 0.18);
  border-radius: 12px;
  padding: 18px 10px;
  text-align: center;
}

.data-value {
  display: block;
  font-size: 28px;
  font-weight: 800;
  color: #667eea;
  line-height: 1.2;
}

.data-label {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.55);
  margin-top: 4px;
}

/* ===== 已征服的世界 ===== */
.world-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.world-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  background: rgba(0, 0, 0, 0.15);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.04);
  transition: all 0.3s;
}

.world-row.locked {
  opacity: 0.5;
}

.world-row.active {
  border-color: rgba(103, 194, 58, 0.3);
  background: rgba(103, 194, 58, 0.06);
}

.world-status {
  font-size: 16px;
  width: 22px;
  text-align: center;
}

.world-name {
  color: #eee;
  font-size: 14px;
  min-width: 85px;
  font-weight: 500;
}

.world-level {
  color: rgba(255, 255, 255, 0.45);
  font-size: 12px;
  min-width: 42px;
}

.world-progress-bar {
  flex: 1;
  height: 8px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 4px;
  overflow: hidden;
}

.world-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #85ce61);
  border-radius: 4px;
  transition: width 0.6s ease;
}

.world-row.locked .world-progress-fill {
  background: rgba(255, 255, 255, 0.1);
}

.world-percent {
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
  min-width: 32px;
  text-align: right;
  font-family: monospace;
}

.world-rank {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 8px;
  white-space: nowrap;
  font-weight: 600;
}

.rank-master { background: rgba(245, 158, 11, 0.2); color: #f59e0b; }
.rank-expert { background: rgba(103, 194, 58, 0.2); color: #67c23a; }
.rank-skilled { background: rgba(64, 158, 255, 0.2); color: #409eff; }
.rank-novice { background: rgba(144, 147, 153, 0.2); color: #909399; }
.rank-locked { background: rgba(255, 255, 255, 0.05); color: rgba(255, 255, 255, 0.3); }

/* ===== 成就勋章墙 ===== */
.achievement-wall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(105px, 1fr));
  gap: 12px;
}

.achievement-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px 8px 12px;
  border-radius: 12px;
  cursor: default;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.achievement-badge.unlocked {
  background: linear-gradient(180deg, rgba(103, 194, 58, 0.12), rgba(103, 194, 58, 0.04));
  border-color: rgba(103, 194, 58, 0.25);
}

.achievement-badge.locked {
  background: rgba(255, 255, 255, 0.03);
  border-color: rgba(255, 255, 255, 0.06);
  opacity: 0.45;
}

.badge-icon {
  font-size: 32px;
}

.badge-name {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.7);
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 90px;
}

.achievement-badge.unlocked:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(103, 194, 58, 0.2);
}

/* ===== 学习热力图 ===== */
.heatmap-subtitle {
  color: rgba(255, 255, 255, 0.45);
  font-size: 13px;
  margin-bottom: 14px;
}

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(14, 1fr);
  gap: 3px;
  margin-bottom: 12px;
}

.heatmap-cell {
  aspect-ratio: 1;
  border-radius: 3px;
  transition: transform 0.15s;
}

.heatmap-cell:hover {
  transform: scale(1.4);
}

.heatmap-cell.level-0 { background: rgba(255, 255, 255, 0.03); }
.heatmap-cell.level-1 { background: rgba(103, 194, 58, 0.2); }
.heatmap-cell.level-2 { background: rgba(103, 194, 58, 0.4); }
.heatmap-cell.level-3 { background: rgba(103, 194, 58, 0.65); }
.heatmap-cell.level-4 { background: rgba(103, 194, 58, 0.9); }

.heatmap-legend {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 4px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
}

.legend-cell {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.legend-cell.level-0 { background: rgba(255, 255, 255, 0.03); }
.legend-cell.level-1 { background: rgba(103, 194, 58, 0.2); }
.legend-cell.level-2 { background: rgba(103, 194, 58, 0.4); }
.legend-cell.level-3 { background: rgba(103, 194, 58, 0.65); }
.legend-cell.level-4 { background: rgba(103, 194, 58, 0.9); }

/* ===== 营地设置 ===== */
.settings-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.setting-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 10px;
  transition: background 0.2s;
}

.setting-item:hover {
  background: rgba(255, 255, 255, 0.04);
}

.setting-icon {
  font-size: 18px;
  width: 26px;
  text-align: center;
}

.setting-label {
  flex: 1;
  color: #ddd;
  font-size: 14px;
}

.switch-toggle {
  position: relative;
  width: 44px;
  height: 24px;
  cursor: pointer;
}

.switch-toggle input {
  opacity: 0;
  width: 0;
  height: 0;
}

.switch-slider {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  transition: 0.3s;
}

.switch-slider::before {
  content: '';
  position: absolute;
  width: 18px;
  height: 18px;
  left: 3px;
  bottom: 3px;
  background: #fff;
  border-radius: 50%;
  transition: 0.3s;
}

.switch-toggle input:checked + .switch-slider {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.switch-toggle input:checked + .switch-slider::before {
  transform: translateX(20px);
}

.danger-zone {
  cursor: pointer;
  border-top: 1px solid rgba(245, 108, 108, 0.15);
  margin-top: 6px;
}

.danger-zone .setting-label {
  color: #f56c6c;
}

.logout-arrow {
  color: #f56c6c;
  font-size: 16px;
}
</style>
