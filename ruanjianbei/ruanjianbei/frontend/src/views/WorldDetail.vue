<template>
  <div class="world-detail">


    <div class="game-header">
      
      <el-button @click="$router.push('/world-map')">← 返回世界地图</el-button>
      <h2>{{ worldData?.name || '加载中...' }}</h2>
      <div></div>
    </div>

    <div v-loading="loading" class="content-area">
      <div v-if="worldData" class="world-info-card">
        <div class="story-section" v-if="storyContent">
          <div class="npc-dialogue">
            <div class="npc-avatar">{{ getWorldIcon(worldId) }}</div>
            <div class="dialogue-content">
              <p><strong>{{ storyContent.npc }}：</strong></p>
              <p>{{ storyContent.content }}</p>
            </div>
          </div>
        </div>

        <h3>📚 等级选择</h3>
        <p class="description">{{ worldData.description }}</p>
        
        <div class="levels-grid">
          <div
            v-for="level in worldData.levels"
            :key="level.id"
            class="level-card"
            :class="{
              'available': level.status === 'available',
              'locked': level.status === 'locked',
              'cleared': level.status === 'cleared'
            }"
            @click="enterLevel(level)"
          >
            <div class="level-header">
              <span class="level-icon">{{ getLevelIcon(level.level_code) }}</span>
              <h4>{{ level.name }}</h4>
              <span class="difficulty-badge" :class="level.level_code.toLowerCase()">
                {{ getDifficultyText(level.difficulty) }}
              </span>
            </div>
            
            <div class="level-info">
              <p>通过分数: {{ level.pass_score }}分</p>
              
              <div v-if="level.clear_info" class="clear-info">
                <p>最高分: {{ level.clear_info.final_score }}分</p>
                <p>正确率: {{ level.clear_info.correct_rate }}%</p>
                <p>尝试次数: {{ level.clear_info.attempt_count }}次</p>
              </div>
            </div>
            
            <div v-if="level.status === 'locked'" class="lock-badge">🔒 未解锁</div>
            <div v-else-if="level.status === 'cleared'" class="cleared-badge">✅ 已通关</div>
            <div v-else class="start-btn">开始挑战 →</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'

const route = useRoute()
const router = useRouter()

const worldId = parseInt(route.params.id)
const loading = ref(false)
const worldData = ref(null)
const storyContent = ref(null)

const worldIcons = { 1: '🐍', 2: '⛰️', 3: '🏰', 4: '🧠', 5: '🤖', 6: '🏗️' }
const levelIcons = { 'BASIC': '📖', 'INTERMEDIATE': '⚔️', 'ADVANCED': '👑' }

function getWorldIcon(id) { return worldIcons[id] || '🌍' }
function getLevelIcon(code) { return levelIcons[code] || '📚' }
function getDifficultyText(diff) {
  const texts = { 1: '初级', 2: '中级', 3: '高级' }
  return texts[diff] || '未知'
}

async function fetchWorldDetail() {
  loading.value = true
  
  try {
    const res = await request.get(`/api/v1/worlds/${worldId}`)
    
    if (res.data.code === 200) {
      worldData.value = res.data.data
    }
    
    await fetchStoryContent()
  } catch (error) {
    console.error('获取世界详情失败:', error)
  } finally {
    loading.value = false
  }
}

async function fetchStoryContent() {
  try {
    const res = await request.post('/api/v1/story/content', {
      world_id: worldId,
      level_code: '',
      context: 'intro'
    })
    
    if (res.data.code === 200) {
      storyContent.value = res.data.data
    }
  } catch (error) {
    console.error('获取剧情内容失败:', error)
  }
}

function enterLevel(level) {
  if (level.status === 'locked') return
  
  router.push(`/learning/${worldId}/${level.id}`)
}

onMounted(() => {
  fetchWorldDetail()
})
</script>

<style scoped>
.world-detail {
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

.content-area {
  max-width: 1200px;
  margin: 0 auto;
}

.world-info-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 35px;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.story-section {
  margin-bottom: 30px;
  padding: 25px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15), rgba(118, 75, 162, 0.15));
  border-radius: 12px;
  border-left: 4px solid #667eea;
}

.npc-dialogue {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.npc-avatar {
  font-size: 50px;
  flex-shrink: 0;
}

.dialogue-content {
  color: #fff;
  line-height: 1.8;
}

.dialogue-content p {
  margin-bottom: 8px;
}

.world-info-card h3 {
  color: #ffd700;
  font-size: 26px;
  margin-bottom: 10px;
}

.description {
  color: rgba(255, 255, 255, 0.8);
  font-size: 16px;
  margin-bottom: 30px;
  line-height: 1.6;
}

.levels-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 20px;
}

.level-card {
  position: relative;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15), rgba(118, 75, 162, 0.15));
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 14px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.level-card:hover:not(.locked) {
  transform: translateY(-8px);
  box-shadow: 0 15px 35px rgba(102, 126, 234, 0.35);
  border-color: rgba(102, 126, 234, 0.6);
}

.level-card.locked {
  opacity: 0.55;
  cursor: not-allowed;
}

.level-card.cleared {
  border-color: #67c23a;
}

.level-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.level-icon {
  font-size: 36px;
}

.level-header h4 {
  color: #fff;
  font-size: 19px;
  flex: 1;
}

.difficulty-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 13px;
  color: #fff;
  font-weight: bold;
}

.difficulty-badge.basic { background: #67c23a; }
.difficulty-badge.intermediate { background: #e6a23c; }
.difficulty-badge.advanced { background: #f56c6c; }

.level-info {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  margin-bottom: 15px;
}

.level-info p {
  margin-bottom: 6px;
}

.clear-info {
  padding-top: 10px;
  border-top: 1px dashed rgba(255, 255, 255, 0.2);
  margin-top: 10px;
}

.lock-badge,
.cleared-badge,
.start-btn {
  text-align: center;
  padding: 11px;
  border-radius: 8px;
  font-weight: bold;
  font-size: 15px;
}

.lock-badge {
  background: rgba(144, 147, 153, 0.3);
  color: #909399;
}

.cleared-badge {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.start-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  transition: all 0.3s ease;
}
</style>
