<template>
  <div class="dashboard">
    <div class="game-header">
      <div class="header-left">
        <h1>⚔️ EduQuest AI</h1>
      </div>

      <div class="header-center">
        <div class="user-stats">
          <span class="stat-item">👤 {{ userStore.user?.username }}</span>
          <span class="stat-item">⭐ Lv.{{ userStore.user?.level || 1 }}</span>
          <span class="stat-item">💰 {{ userStore.user?.coins || 0 }}金币</span>
          <span class="stat-item">📊 {{ userStore.user?.total_progress || 0 }}%</span>
        </div>
      </div>

      <div class="header-right">
        <el-button type="primary" @click="openAssistant">🤖 智能答疑</el-button>
        <el-button @click="$router.push('/profile')">👤 个人中心</el-button>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <div class="main-content">
      <div class="welcome-section">
        <h2>🌟 欢迎回来，{{ userStore.user?.username || '冒险者' }}！</h2>
        <p>选择一个学习世界，开始你的知识冒险之旅吧！</p>
      </div>

      <!-- 艾达大陆 · 世界地图 -->
      <section class="world-map-area">
        <div class="map-container" v-loading="loading">
          <img src="/picture/1.jpg" alt="艾达大陆" class="map-bg-img" />

          <div
            v-for="world in mapWorlds"
            :key="world.id"
            class="world-node"
            :class="{
              locked: !isUnlocked(world),
              unlocked: isUnlocked(world) && !isCompleted(world),
              completed: isCompleted(world)
            }"
            :style="{ left: world.pos.x, top: world.pos.y }"
            @click="enterWorld(world)"
          >
            <div class="node-glow"></div>
            <div class="node-inner">
              <span class="node-icon">{{ world.icon }}</span>
              <span class="node-name">{{ world.name }}</span>
              <template v-if="!isUnlocked(world)">
                <span class="node-status lock-tag">🔒 Lv.{{ world.reqLevel }}</span>
              </template>
              <template v-else-if="!isCompleted(world)">
                <span class="node-status progress-tag">{{ getProgress(world) }}%</span>
              </template>
              <template v-else>
                <span class="node-status done-tag">✅ 完成</span>
              </template>
            </div>
          </div>
        </div>
      </section>
    </div>

    
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const worlds = ref([])

const mapWorlds = [
  { id: 1, name: 'Python森林', icon: '🌲', pos: { x: '14%', y: '72%' }, reqLevel: 1 },
  { id: 2, name: '数据山脉', icon: '⛰️', pos: { x: '11%', y: '22%' }, reqLevel: 10 },
  { id: 3, name: 'SQL王国', icon: '🏰', pos: { x: '54%', y: '15%' }, reqLevel: 20 },
  { id: 4, name: '机器学习谷', icon: '🧠', pos: { x: '81%', y: '20%' }, reqLevel: 30 },
  { id: 5, name: '深度领域', icon: '🤖', pos: { x: '84%', y: '54%' }, reqLevel: 40 },
  { id: 6, name: '项目实战城', icon: '🏗️', pos: { x: '50%', y: '85%' }, reqLevel: 50 }
]

function isUnlocked(world) {
  const uid = userStore.user?.current_world_id || 1
  return world.id <= uid || (userStore.user?.level || 1) >= world.reqLevel
}

function isCompleted(world) {
  const w = worlds.value.find(w => w.id === world.id)
  if (!w) return false
  return w.cleared_levels >= w.total_levels
}

function getProgress(world) {
  const w = worlds.value.find(w => w.id === world.id)
  if (!w || !w.total_levels) return 0
  return Math.round((w.cleared_levels / w.total_levels) * 100)
}

function enterWorld(world) {
  if (!isUnlocked(world)) {
    ElMessage.warning(`🔒 ${world.name} 需要达到 Lv.${world.reqLevel} 才能解锁！`)
    return
  }
  router.push({ path: '/map', query: { world_id: world.id } })
}

async function fetchWorlds() {
  loading.value = true
  try {
    const res = await request.get('/api/v1/worlds')
    if (res.data.code === 200) {
      worlds.value = res.data.data
    }
  } catch (error) {
    if (error.response?.status !== 401) {
      console.error('获取学习世界失败:', error)
    }
    worlds.value = []
  } finally {
    loading.value = false
  }
}

function openAssistant() {
  if (aiAssistantRef.value) {
    aiAssistantRef.value.openDialog()
  }
}

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
  }).catch(() => {})
}

onMounted(async () => {
  if (userStore.isLoggedIn && !userStore.user) {
    await userStore.fetchUserInfo()
  }
  if (userStore.isLoggedIn) {
    fetchWorlds()
  } else {
    router.push('/login')
  }
})
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.header-left h1 {
  font-size: 24px;
  color: #fff;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.user-stats {
  display: flex;
  gap: 25px;
  color: #fff;
  font-size: 14px;
}

.stat-item {
  background: rgba(255, 255, 255, 0.1);
  padding: 6px 16px;
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.header-right {
  display: flex;
  gap: 10px;
}

.welcome-section {
  text-align: center;
  margin-bottom: 24px;
  color: #fff;
}

.welcome-section h2 {
  font-size: 28px;
  margin-bottom: 10px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.5);
}

.welcome-section p {
  font-size: 16px;
  opacity: 0.9;
}

/* ===== 世界地图区域 ===== */
.world-map-area {
  max-width: 1100px;
  margin: 0 auto;
}

.map-container {
  position: relative;
  width: 100%;
  height: 480px;
  border-radius: 16px;
  overflow: hidden;
  border: 2px solid rgba(102, 126, 234, 0.3);
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.35), inset 0 0 60px rgba(102, 126, 234, 0.05);
}

.map-bg-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  filter: brightness(0.82) contrast(1.08) saturate(1.15);
  position: absolute;
  inset: 0;
}

/* 世界节点 */
.world-node {
  position: absolute;
  width: 100px;
  height: 100px;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
  transition: all 0.35s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.world-node:hover:not(.locked) {
  transform: translate(-50%, -50%) scale(1.22);
  z-index: 20;
}

.world-node.locked {
  opacity: 0.45;
  filter: grayscale(0.7) brightness(0.7);
  cursor: not-allowed;
}

.world-node.locked:hover {
  opacity: 0.55;
  transform: translate(-50%, -50%) scale(1.06);
}

.node-glow {
  position: absolute;
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  width: 120px; height: 120px;
  border-radius: 50%;
  z-index: -1;
  transition: all 0.3s ease;
}

.unlocked .node-glow {
  background: radial-gradient(circle, rgba(102, 126, 234, 0.45) 0%, transparent 70%);
  animation: pulseGlow 2.5s ease-in-out infinite;
}

.completed .node-glow {
  background: radial-gradient(circle, rgba(255, 215, 0, 0.5) 0%, transparent 70%);
  animation: goldPulse 2s ease-in-out infinite;
}

.world-node:hover .node-glow {
  width: 160px; height: 160px;
}

@keyframes pulseGlow {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.7; }
  50% { transform: translate(-50%, -50%) scale(1.25); opacity: 1; }
}
@keyframes goldPulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.18); }
}

.node-inner {
  width: 100%; height: 100%;
  border-radius: 50%;
  background: linear-gradient(145deg, rgba(20, 20, 40, 0.9), rgba(30, 30, 60, 0.9));
  border: 2.5px solid rgba(102, 126, 234, 0.55);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
}

.unlocked .node-inner {
  border-color: rgba(102, 126, 234, 0.85);
  box-shadow: 0 4px 25px rgba(102, 126, 234, 0.35);
}

.completed .node-inner {
  border-color: rgba(255, 215, 0, 0.9);
  box-shadow: 0 4px 30px rgba(255, 215, 0, 0.45);
  background: linear-gradient(145deg, rgba(35, 30, 15, 0.92), rgba(45, 38, 22, 0.92));
}

.locked .node-inner {
  border-color: rgba(130, 130, 130, 0.4);
  background: linear-gradient(145deg, rgba(55, 55, 55, 0.8), rgba(75, 75, 75, 0.8));
  box-shadow: none;
}

.node-icon {
  font-size: 32px;
  animation: floatIcon 3s ease-in-out infinite;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.5));
}

@keyframes floatIcon {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.node-name {
  font-size: 11px;
  color: #fff;
  font-weight: 700;
  text-align: center;
  line-height: 1.2;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.7);
}

.node-status {
  font-size: 9px;
  padding: 2px 8px;
  border-radius: 10px;
  white-space: nowrap;
  margin-top: 3px;
  font-weight: 600;
}

.lock-tag { background: rgba(120, 120, 120, 0.35); color: rgba(200, 200, 200, 0.85); border: 1px solid rgba(120, 120, 120, 0.4); }
.progress-tag { background: rgba(102, 126, 234, 0.35); color: #b4c0ff; border: 1px solid rgba(102, 126, 234, 0.55); }
.done-tag { background: rgba(255, 215, 0, 0.25); color: #ffd700; border: 1px solid rgba(255, 215, 0, 0.45); }
</style>
