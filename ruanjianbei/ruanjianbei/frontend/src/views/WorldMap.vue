<template>
  <div class="world-map">
    <div class="game-header">
      <div class="header-left">
        <el-button @click="$router.push('/')">🏠 返回主页</el-button>
      </div>
      <div class="header-center">
        <h1>🗺️ 艾达大陆 · 世界地图</h1>
      </div>
      <div class="header-right">
        <div class="user-stats">
          <span class="stat-item">⭐ Lv.{{ userLevel }}</span>
          <span class="stat-item">💰 {{ coins }} 金币</span>
        </div>
      </div>
    </div>

    <div class="map-container">
      <img src="/picture/1.jpg" alt="艾达大陆" class="map-bg-img" />

      <div
        v-for="world in worlds"
        :key="world.id"
        class="world-node"
        :class="{
          'locked': !isUnlocked(world.id),
          'unlocked': isUnlocked(world.id) && !isCompleted(world.id),
          'completed': isCompleted(world.id)
        }"
        :style="{ left: world.position.x, top: world.position.y }"
        @click="handleWorldClick(world)"
        @mouseenter="hoveredWorld = world.id"
        @mouseleave="hoveredWorld = null"
      >
        <div class="node-glow"></div>
        <div class="node-inner">
          <div class="node-icon">{{ world.icon }}</div>
          <div class="node-name">{{ world.name }}</div>

          <template v-if="!isUnlocked(world.id)">
            <div class="node-status locked-status">
              <span class="lock-icon">🔒</span><span>未解锁</span>
            </div>
            <div class="require-level">需要 Lv.{{ world.requireLevel }}</div>
          </template>

          <template v-else-if="!isCompleted(world.id)">
            <div class="node-status progress-status">
              <span class="progress-text">{{ getWorldProgress(world.id) }}%</span>
            </div>
          </template>

          <template v-else>
            <div class="node-status completed-status">
              <span class="check-icon">✅</span><span>已完成</span>
            </div>
          </template>
        </div>

        <div class="tooltip" v-if="hoveredWorld === world.id">
          <h4>{{ world.icon }} {{ world.name }}</h4>
          <p>{{ world.description }}</p>
          <div class="tooltip-progress" v-if="isUnlocked(world.id)">
            进度: {{ getWorldProgress(world.id) }}%
          </div>
          <div class="tooltip-action" v-if="isUnlocked(world.id)">
            点击进入 →
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const userLevel = ref(1)
const coins = ref(0)
const currentWorldId = ref(1)
const hoveredWorld = ref(null)

const worlds = ref([
  {
    id: 1,
    name: 'Python森林',
    icon: '🌲',
    description: 'Python基础知识的奇幻森林，适合新手冒险者',
    position: { x: '15%', y: '70%' },
    requireLevel: 1,
    totalLevels: 9,
    clearedLevels: 0
  },
  {
    id: 2,
    name: '数据山脉',
    icon: '⛰️',
    description: '数据处理与分析的高山，攀登数据之巅',
    position: { x: '12%', y: '25%' },
    requireLevel: 10,
    totalLevels: 8,
    clearedLevels: 0
  },
  {
    id: 3,
    name: 'SQL王国',
    icon: '🏰',
    description: '数据库管理的宏伟王国，掌握数据查询的权杖',
    position: { x: '55%', y: '18%' },
    requireLevel: 20,
    totalLevels: 6,
    clearedLevels: 0
  },
  {
    id: 4,
    name: '机器学习谷',
    icon: '🧠',
    description: '人工智能与机器学习的神秘谷地',
    position: { x: '82%', y: '22%' },
    requireLevel: 30,
    totalLevels: 10,
    clearedLevels: 0
  },
  {
    id: 5,
    name: '深度领域',
    icon: '🤖',
    description: '深度学习与神经网络的前沿领域',
    position: { x: '85%', y: '55%' },
    requireLevel: 40,
    totalLevels: 8,
    clearedLevels: 0
  },
  {
    id: 6,
    name: '项目实战城',
    icon: '🏗️',
    description: '综合实战项目的繁华城邦，检验你的所学',
    position: { x: '50%', y: '82%' },
    requireLevel: 50,
    totalLevels: 12,
    clearedLevels: 0
  }
])

function isUnlocked(worldId) {
  return currentWorldId.value >= worldId || userLevel.value >= worlds.value.find(w => w.id === worldId)?.requireLevel
}

function isCompleted(worldId) {
  const world = worlds.value.find(w => w.id === worldId)
  return world && world.clearedLevels >= world.totalLevels
}

function getWorldProgress(worldId) {
  const world = worlds.value.find(w => w.id === worldId)
  if (!world || world.totalLevels === 0) return 0
  return Math.round((world.clearedLevels / world.totalLevels) * 100)
}

function handleWorldClick(world) {
  if (!isUnlocked(world.id)) {
    ElMessage.warning(`🔒 ${world.name} 需要达到 Lv.${world.requireLevel} 才能解锁！`)
    return
  }

  router.push({ path: '/map', query: { world_id: world.id } })
}

async function fetchUserInfo() {
  try {
    if (userStore.isLoggedIn && !userStore.user) {
      await userStore.fetchUserInfo()
    }

    if (userStore.user) {
      userLevel.value = userStore.user.level || 1
      coins.value = userStore.user.coins || 0
      currentWorldId.value = userStore.user.current_world_id || 1
    }

    try {
      const res = await request.get('/api/v1/worlds')
      if (res.data.code === 200 && res.data.data) {
        res.data.data.forEach(apiWorld => {
          const localWorld = worlds.value.find(w => w.id === apiWorld.id)
          if (localWorld) {
            localWorld.clearedLevels = apiWorld.cleared_levels || 0
            localWorld.isUnlocked = apiWorld.is_unlocked
          }
        })
      }
    } catch (e) {}
  } catch (error) {
    console.error('获取世界信息失败:', error)
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.world-map {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f23 0%, #1a1a3e 40%, #16213e 70%, #0f3460 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 28px;
  background: rgba(255, 255, 255, 0.07);
  backdrop-filter: blur(15px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  z-index: 100;
  flex-shrink: 0;
}

.header-center h1 {
  font-size: 22px;
  color: #ffd700;
  margin: 0;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.5);
  letter-spacing: 2px;
}

.header-left .el-button {
  background: rgba(255, 255, 255, 0.08) !important;
  border-color: rgba(255, 255, 255, 0.15) !important;
  color: #fff !important;
}

.user-stats {
  display: flex;
  gap: 12px;
}

.stat-item {
  background: rgba(255, 215, 0, 0.12);
  padding: 6px 16px;
  border-radius: 20px;
  color: #ffd700;
  font-size: 13px;
  font-weight: 600;
  border: 1px solid rgba(255, 215, 0, 0.25);
}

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
  filter: brightness(0.85) contrast(1.05) saturate(1.1);
  position: absolute;
  inset: 0;
}

.world-node {
  position: absolute;
  width: 110px;
  height: 110px;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
  transition: all 0.35s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.world-node:hover {
  transform: translate(-50%, -50%) scale(1.18);
  z-index: 20;
}

.world-node.locked {
  opacity: 0.5;
  filter: grayscale(0.7) brightness(0.7);
  cursor: not-allowed;
}

.world-node.locked:hover {
  opacity: 0.65;
  transform: translate(-50%, -50%) scale(1.05);
}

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

.world-node.unlocked .node-glow {
  background: radial-gradient(circle, rgba(102, 126, 234, 0.45) 0%, transparent 70%);
  animation: pulse-glow 2.5s ease-in-out infinite;
}

.world-node.completed .node-glow {
  background: radial-gradient(circle, rgba(255, 215, 0, 0.5) 0%, transparent 70%);
  animation: gold-pulse 2s ease-in-out infinite;
}

.world-node:hover .node-glow {
  width: 170px;
  height: 170px;
}

@keyframes pulse-glow {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.7; }
  50% { transform: translate(-50%, -50%) scale(1.25); opacity: 1; }
}

@keyframes gold-pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); box-shadow: 0 0 25px rgba(255, 215, 0, 0.4); }
  50% { transform: translate(-50%, -50%) scale(1.18); box-shadow: 0 0 45px rgba(255, 215, 0, 0.7); }
}

.node-inner {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: linear-gradient(145deg, rgba(20, 20, 40, 0.88), rgba(30, 30, 60, 0.88));
  border: 2.5px solid rgba(102, 126, 234, 0.55);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4), inset 0 0 15px rgba(102, 126, 234, 0.08);
}

.world-node.unlocked .node-inner {
  border-color: rgba(102, 126, 234, 0.85);
  box-shadow: 0 4px 25px rgba(102, 126, 234, 0.35), inset 0 0 20px rgba(102, 126, 234, 0.1);
}

.world-node.completed .node-inner {
  border-color: rgba(255, 215, 0, 0.9);
  box-shadow: 0 4px 30px rgba(255, 215, 0, 0.45), inset 0 0 25px rgba(255, 215, 0, 0.12);
  background: linear-gradient(145deg, rgba(35, 30, 15, 0.92), rgba(45, 38, 22, 0.92));
}

.world-node.locked .node-inner {
  border-color: rgba(130, 130, 130, 0.4);
  background: linear-gradient(145deg, rgba(55, 55, 55, 0.8), rgba(75, 75, 75, 0.8));
  box-shadow: none;
}

.node-icon {
  font-size: 34px;
  margin-bottom: 3px;
  animation: float-icon 3s ease-in-out infinite;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.5));
}

@keyframes float-icon {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.node-name {
  font-size: 11px;
  color: #fff;
  font-weight: 700;
  text-align: center;
  line-height: 1.2;
  max-width: 90px;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.7);
}

.node-status {
  margin-top: 5px;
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
  background: rgba(102, 126, 234, 0.3);
  color: #b4c0ff;
  border: 1px solid rgba(102, 126, 234, 0.5);
}

.completed-status {
  background: rgba(255, 215, 0, 0.25);
  color: #ffd700;
  border: 1px solid rgba(255, 215, 0, 0.45);
}

.lock-icon, .check-icon { font-size: 10px; }
.progress-text { font-weight: bold; font-size: 11px; }
.require-level { font-size: 9px; color: rgba(200, 200, 200, 0.6); margin-top: 1px; }

.tooltip {
  position: absolute;
  bottom: calc(100% + 14px);
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(145deg, rgba(15, 15, 35, 0.97), rgba(20, 25, 50, 0.97));
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 12px;
  padding: 14px 18px;
  min-width: 210px;
  max-width: 260px;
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
  border-top-color: rgba(102, 126, 234, 0.4);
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

.tooltip-progress {
  color: #67c23a;
  font-size: 12px;
  font-weight: 600;
  padding-top: 6px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.tooltip-action {
  color: #667eea;
  font-size: 12px;
  font-weight: 600;
  padding-top: 6px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}
</style>
