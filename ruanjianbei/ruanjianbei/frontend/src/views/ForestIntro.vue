<template>
  <div class="forest-intro">
    <!-- 背景动画层 -->
    <div class="intro-bg">
      <div class="bg-particles">
        <div v-for="i in 20" :key="i" class="particle" :style="getParticleStyle(i)"></div>
      </div>
      <div class="bg-gradient"></div>
    </div>

    <!-- 主内容区 -->
    <div class="intro-content">
      <!-- 返回按钮 -->
      <el-button class="back-btn" @click="$router.push('/map')">
        <span class="back-icon">←</span> 返回地图
      </el-button>

      <!-- 关卡标题区 -->
      <div class="chapter-header">
        <div class="chapter-badge">{{ chapterLabel }}</div>
        <h1 class="chapter-title">{{ nodeName }}</h1>
        <div class="chapter-theme">{{ themeName }}</div>
      </div>

      <!-- 剧情叙述区 -->
      <div class="story-section">
        <div class="section-label">剧情背景</div>
        <div class="story-card">
          <div class="story-icon">📜</div>
          <p class="story-text">{{ storyline || '正在加载剧情...' }}</p>
          <div v-if="aiStoryLoading" class="ai-loading">
            <span class="loading-dot"></span>
            <span class="loading-dot"></span>
            <span class="loading-dot"></span>
            AI剧情生成中
          </div>
        </div>
        <el-button class="ai-story-btn" @click="generateAIStory" :loading="aiStoryLoading">
          <span class="ai-icon">✨</span>
          让AI续写剧情
        </el-button>
      </div>

      <!-- 游戏玩法说明 -->
      <div class="gameplay-section">
        <div class="section-label">游戏规则</div>
        <div class="gameplay-grid">
          <div class="gameplay-card">
            <div class="card-icon">⚔️</div>
            <h3>战斗模式</h3>
            <p>{{ gameplayDesc.attack }}</p>
          </div>
          <div class="gameplay-card">
            <div class="card-icon">🛡️</div>
            <h3>防御机制</h3>
            <p>{{ gameplayDesc.defense }}</p>
          </div>
          <div class="gameplay-card">
            <div class="card-icon">🏆</div>
            <h3>胜利条件</h3>
            <p>{{ gameplayDesc.victory }}</p>
          </div>
          <div class="gameplay-card">
            <div class="card-icon">💡</div>
            <h3>导师提示</h3>
            <p>{{ gameplayDesc.hint }}</p>
          </div>
        </div>
      </div>

      <!-- 敌人信息 -->
      <div class="enemy-section">
        <div class="section-label">敌人信息</div>
        <div class="enemy-card">
          <div class="enemy-visual">
            <img :src="enemyImage" class="enemy-sprite" :class="{ enraged: true }" />
            <div class="enemy-aura"></div>
          </div>
          <div class="enemy-info">
            <h3>{{ enemy || '未知敌人' }}</h3>
            <div class="enemy-stats">
              <span class="stat">等级 {{ difficulty }}</span>
              <span class="stat-divider">|</span>
              <span class="stat">HP {{ enemyHP }}</span>
              <span class="stat-divider">|</span>
              <span class="stat">攻击 {{ enemyAttack }}</span>
            </div>
            <p class="enemy-desc">{{ enemyDesc }}</p>
          </div>
        </div>
      </div>

      <!-- 技能要求 -->
      <div class="skills-section">
        <div class="section-label">本关技能</div>
        <div class="skills-grid">
          <div v-for="skill in skills" :key="skill" class="skill-tag">
            <span class="skill-icon">⚡</span>
            {{ skill }}
          </div>
        </div>
      </div>

      <!-- AI导师建议 -->
      <div class="mentor-section">
        <div class="section-label">AI导师建议</div>
        <div class="mentor-card">
          <div class="mentor-avatar">🤖</div>
          <div class="mentor-content">
            <div v-if="mentorTip" class="mentor-text">{{ mentorTip }}</div>
            <div v-else-if="mentorLoading" class="ai-loading">
              <span class="loading-dot"></span>
              <span class="loading-dot"></span>
              <span class="loading-dot"></span>
              AI分析中...
            </div>
            <div v-else class="mentor-placeholder">
              点击按钮获取个性化学习建议
            </div>
          </div>
          <el-button class="mentor-btn" @click="getMentorAdvice" :loading="mentorLoading">
            获取建议
          </el-button>
        </div>
      </div>

      <!-- 开始按钮 -->
      <div class="start-section">
        <div class="reward-preview">
          <span class="reward-item">经验 +{{ expReward }}</span>
          <span class="reward-item">金币 +{{ goldReward }}</span>
        </div>
        <el-button class="start-btn" type="primary" size="large" @click="startChallenge">
          <span class="btn-icon">🚀</span>
          开始挑战
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'

const route = useRoute()
const router = useRouter()

// 关卡基本信息
const nodeId = route.query.node_id || 'chapter1'
const nodeName = route.query.node_name || '第一关·迷雾森林'
const levelCode = route.query.level_code || 'CHAPTER1'
const gameMode = route.query.game_mode || 'data_crystal'
const skills = computed(() => {
  try {
    return JSON.parse(route.query.skills || '[]')
  } catch {
    return []
  }
})
const enemy = route.query.enemy || '混沌守卫·Null'
const storyline = route.query.storyline || ''

// 游戏配置
const gameModeConfig = {
  arena_pk: {
    name: '竞技场对决',
    theme: '神秘学园',
    chapter: '第一章',
    attack: '答对题目发动攻击，造成伤害',
    defense: '答错会被敌人反击',
    victory: '将敌人HP降为0',
    hint: '利用属性相克获得伤害加成'
  },
  honey_collect: {
    name: '蜂蜜收集',
    theme: '熊熊乐园',
    chapter: '第二章',
    attack: '答对题目收集蜂蜜，获得积分',
    defense: '答错会让蜂蜜掉落',
    victory: '在时间结束前收集足够蜂蜜',
    hint: '点击掉落的蜂蜜可以额外获取'
  },
  mech_battle: {
    name: '机甲塔防',
    theme: '果宝特攻基地',
    chapter: '第三章',
    attack: '答对题目获得金币建造防御塔',
    defense: '敌人会一波波进攻',
    victory: '抵御所有波次的敌人',
    hint: '合理选择不同类型的防御塔'
  },
  escape_run: {
    name: '羊村大逃亡',
    theme: '羊村',
    chapter: '第四章',
    attack: '答对题目向前奔跑',
    defense: '答错会被灰太狼追上',
    victory: '在被抓住前到达终点',
    hint: '速度很重要，别答错太多'
  },
  cheese_rush: {
    name: '奶酪抢夺',
    theme: '奶酪工厂',
    chapter: '第五章',
    attack: '答对题目可以收集奶酪',
    defense: '汤姆猫也在收集奶酪',
    victory: '收集比敌人更多的奶酪',
    hint: '优先收集近处的奶酪'
  }
}

const config = computed(() => gameModeConfig[gameMode] || gameModeConfig.data_crystal)
const themeName = computed(() => config.value.theme)
const chapterLabel = computed(() => config.value.chapter)
const gameplayDesc = computed(() => ({
  attack: config.value.attack,
  defense: config.value.defense,
  victory: config.value.victory,
  hint: config.value.hint
}))

// 敌人配置
const difficulty = ref(parseInt(route.query.difficulty) || 2)
const enemyHP = computed(() => 80 + difficulty.value * 20)
const enemyAttack = computed(() => 15 + difficulty.value * 3)
const enemyImage = computed(() => {
  const spriteMap = {
    '混沌守卫·Null': '/assets/characters/2 Hyena/Hyena_idle.png',
    '齿轮守卫·Loop': '/assets/characters/3 Scorpio/Scorpio_idle.png',
    '咒印傀儡·Func': '/assets/characters/4 Vulture/Vulture_idle.png',
    '深渊领主·Struct': '/assets/characters/5 Mummy/Mummy_idle.png',
    '审判者·Class': '/assets/characters/6 Deceased/Deceased_idle.png'
  }
  return spriteMap[enemy.value] || '/assets/characters/2 Hyena/Hyena_idle.png'
})
const enemyDesc = computed(() => {
  const descMap = {
    '混沌守卫·Null': 'Null是混沌的化身，它试图用混乱的数据吞噬一切秩序。',
    '齿轮守卫·Loop': 'Loop由无数齿轮构成，它代表着永恒的循环与重复。',
    '咒印傀儡·Func': 'Func是古老的咒术傀儡，它掌握着函数与模块的禁忌知识。',
    '深渊领主·Struct': 'Struct是数据深渊的统治者，掌控着宇宙间最强大的数据结构。',
    '审判者·Class': 'Class是代码神殿的最终审判者，只有真正的OOP大师才能通过它的考验。'
  }
  return descMap[enemy.value] || '神秘的敌人，掌握着强大的Python力量。'
})

// 奖励
const expReward = ref(parseInt(route.query.exp_reward) || 150)
const goldReward = ref(parseInt(route.query.gold_reward) || 60)

// AI状态
const aiStoryLoading = ref(false)
const aiStory = ref('')
const mentorTip = ref('')
const mentorLoading = ref(false)

// 粒子动画样式
function getParticleStyle(i) {
  const delay = Math.random() * 5
  const duration = 5 + Math.random() * 5
  const size = 2 + Math.random() * 4
  const left = Math.random() * 100
  return {
    left: left + '%',
    width: size + 'px',
    height: size + 'px',
    animationDelay: delay + 's',
    animationDuration: duration + 's'
  }
}

// 生成AI剧情
async function generateAIStory() {
  aiStoryLoading.value = true
  try {
    const res = await request.post('/api/v1/ai/story/node', {
      nodeId,
      nodeName,
      playerName: '冒险者',
      completedCount: 0
    })
    if (res.data?.data) {
      aiStory.value = res.data.data
      storyline.value = aiStory.value
    }
  } catch (err) {
    console.error('AI剧情生成失败:', err)
  }
  aiStoryLoading.value = false
}

// 获取导师建议
async function getMentorAdvice() {
  mentorLoading.value = true
  try {
    const res = await request.post('/api/v1/ai/mentor/hint', {
      weakPoint: nodeName,
      questionContext: '正在准备进入关卡',
      playerLevel: 1
    })
    if (res.data?.data) {
      mentorTip.value = res.data.data
    }
  } catch (err) {
    mentorTip.value = '建议：先复习一下基础知识，做好充分准备再进入挑战！'
  }
  mentorLoading.value = false
}

// 开始挑战
function startChallenge() {
  router.push({
    path: '/hero-select',
    query: {
      node_id: nodeId,
      node_name: nodeName,
      world_id: route.query.world_id || 1,
      level_code: levelCode,
      game_mode: gameMode,
      game_type: route.query.game_type || 'pk',
      enemy: enemy,
      enemy_emoji: route.query.enemy_emoji || '👹',
      difficulty: difficulty.value,
      exp_reward: expReward.value,
      gold_reward: goldReward.value,
      chapter: nodeName,
      skills: route.query.skills || '[]',
      characters: route.query.characters || '[]'
    }
  })
}

onMounted(() => {
  // 自动获取导师建议
  setTimeout(() => {
    if (!mentorTip.value) {
      getMentorAdvice()
    }
  }, 1000)
})
</script>

<style scoped>
.forest-intro {
  min-height: 100vh;
  background: linear-gradient(180deg, #0a0a1a 0%, #0d1525 50%, #0a1520 100%);
  position: relative;
  overflow-x: hidden;
}

/* 背景动画 */
.intro-bg {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 50% 0%, rgba(99, 102, 241, 0.15) 0%, transparent 50%);
}

.bg-particles {
  position: absolute;
  inset: 0;
}

.particle {
  position: absolute;
  bottom: -10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  opacity: 0.6;
  animation: float-up linear infinite;
}

@keyframes float-up {
  0% {
    transform: translateY(0) scale(1);
    opacity: 0;
  }
  10% {
    opacity: 0.6;
  }
  90% {
    opacity: 0.6;
  }
  100% {
    transform: translateY(-100vh) scale(0.5);
    opacity: 0;
  }
}

/* 主内容 */
.intro-content {
  position: relative;
  z-index: 1;
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
  padding-bottom: 60px;
}

.back-btn {
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  color: rgba(255, 255, 255, 0.7) !important;
  transition: all 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #fff !important;
}

.back-icon {
  margin-right: 8px;
}

/* 章节标题 */
.chapter-header {
  text-align: center;
  margin-bottom: 30px;
}

.chapter-badge {
  display: inline-block;
  padding: 4px 16px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3));
  border: 1px solid rgba(102, 126, 234, 0.5);
  border-radius: 20px;
  color: #a78bfa;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 2px;
  margin-bottom: 12px;
}

.chapter-title {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 20px rgba(102, 126, 234, 0.3);
}

.chapter-theme {
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
}

/* 通用区块样式 */
.section-label {
  display: inline-block;
  padding: 4px 12px;
  background: rgba(103, 194, 58, 0.15);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 4px;
  color: #67c23a;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1px;
  margin-bottom: 16px;
}

/* 剧情区 */
.story-section {
  margin-bottom: 30px;
}

.story-card {
  background: linear-gradient(135deg, rgba(20, 20, 40, 0.8), rgba(30, 30, 60, 0.8));
  border: 1px solid rgba(102, 126, 234, 0.2);
  border-radius: 16px;
  padding: 24px;
  position: relative;
  overflow: hidden;
}

.story-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #667eea, #764ba2, #f093fb);
}

.story-icon {
  font-size: 28px;
  margin-bottom: 12px;
}

.story-text {
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
  line-height: 1.8;
  margin: 0;
}

.ai-story-btn {
  margin-top: 12px;
  background: rgba(118, 75, 162, 0.2) !important;
  border: 1px solid rgba(118, 75, 162, 0.4) !important;
  color: #a78bfa !important;
  font-size: 13px;
}

.ai-icon {
  margin-right: 6px;
}

/* 游戏规则 */
.gameplay-section {
  margin-bottom: 30px;
}

.gameplay-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.gameplay-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.gameplay-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(103, 194, 58, 0.3);
  transform: translateY(-2px);
}

.card-icon {
  font-size: 24px;
  margin-bottom: 10px;
}

.gameplay-card h3 {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.gameplay-card p {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
  line-height: 1.5;
  margin: 0;
}

/* 敌人区 */
.enemy-section {
  margin-bottom: 30px;
}

.enemy-card {
  display: flex;
  align-items: center;
  gap: 24px;
  background: linear-gradient(135deg, rgba(40, 20, 30, 0.8), rgba(60, 30, 40, 0.8));
  border: 1px solid rgba(245, 108, 108, 0.2);
  border-radius: 16px;
  padding: 24px;
}

.enemy-visual {
  position: relative;
  width: 100px;
  height: 100px;
  flex-shrink: 0;
}

.enemy-sprite {
  width: 100%;
  height: 100%;
  object-fit: contain;
  image-rendering: pixelated;
  transform: scaleX(-1);
  filter: drop-shadow(0 0 10px rgba(245, 108, 108, 0.5));
}

.enemy-sprite.enraged {
  animation: enemy-pulse 1.5s ease-in-out infinite;
}

@keyframes enemy-pulse {
  0%, 100% { transform: scaleX(-1) scale(1); }
  50% { transform: scaleX(-1) scale(1.05); }
}

.enemy-aura {
  position: absolute;
  inset: -10px;
  background: radial-gradient(circle, rgba(245, 108, 108, 0.3) 0%, transparent 70%);
  animation: aura-glow 2s ease-in-out infinite;
}

@keyframes aura-glow {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.1); }
}

.enemy-info {
  flex: 1;
}

.enemy-info h3 {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 8px 0;
}

.enemy-stats {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.stat {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
}

.stat-divider {
  color: rgba(255, 255, 255, 0.2);
}

.enemy-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  line-height: 1.5;
  margin: 0;
}

/* 技能区 */
.skills-section {
  margin-bottom: 30px;
}

.skills-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.skill-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: rgba(103, 194, 58, 0.1);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 20px;
  color: #67c23a;
  font-size: 13px;
}

.skill-icon {
  font-size: 12px;
}

/* 导师区 */
.mentor-section {
  margin-bottom: 30px;
}

.mentor-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, rgba(30, 40, 80, 0.6), rgba(40, 50, 100, 0.6));
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px;
  padding: 16px 20px;
}

.mentor-avatar {
  font-size: 32px;
  flex-shrink: 0;
}

.mentor-content {
  flex: 1;
}

.mentor-text {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  line-height: 1.6;
}

.mentor-placeholder {
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
  font-style: italic;
}

.mentor-btn {
  background: rgba(102, 126, 234, 0.2) !important;
  border: 1px solid rgba(102, 126, 234, 0.4) !important;
  color: #a78bfa !important;
  flex-shrink: 0;
}

/* AI加载动画 */
.ai-loading {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
}

.loading-dot {
  width: 6px;
  height: 6px;
  background: #667eea;
  border-radius: 50%;
  animation: loading-bounce 1.4s ease-in-out infinite;
}

.loading-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.loading-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes loading-bounce {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 开始区 */
.start-section {
  text-align: center;
  padding-top: 10px;
}

.reward-preview {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 16px;
}

.reward-item {
  padding: 6px 16px;
  background: rgba(255, 215, 0, 0.1);
  border: 1px solid rgba(255, 215, 0, 0.3);
  border-radius: 20px;
  color: #ffd700;
  font-size: 13px;
}

.start-btn {
  padding: 14px 60px !important;
  font-size: 18px !important;
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  border: none !important;
  color: #fff !important;
  border-radius: 30px !important;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s;
}

.start-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 30px rgba(102, 126, 234, 0.5);
}

.btn-icon {
  margin-right: 8px;
}

/* 响应式 */
@media (max-width: 768px) {
  .gameplay-grid {
    grid-template-columns: 1fr;
  }

  .enemy-card {
    flex-direction: column;
    text-align: center;
  }

  .enemy-stats {
    justify-content: center;
  }

  .mentor-card {
    flex-direction: column;
    text-align: center;
  }
}
</style>
