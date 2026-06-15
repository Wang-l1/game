<template>
  <div class="skill-tree-page">
    <div class="game-header">
      <el-button @click="$router.push('/map')">← 返回</el-button>
      <h2>🌳 技术树</h2>
      <div class="player-level">Lv.{{ playerLevel }}</div>
    </div>

    <div class="skill-container">
      <div class="tree-section">
        <h3>📚 Python技能</h3>
        
        <div class="skill-tree">
          <div class="skill-node" v-for="(skill, index) in skillTree" :key="skill.id">
            <div 
              class="skill-card"
              :class="{
                'locked': !skill.unlocked,
                'completed': skill.completed,
                'current': skill.current
              }"
            >
              <div class="skill-icon">{{ skill.icon }}</div>
              <div class="skill-info">
                <h4>{{ skill.name }}</h4>
                <p class="skill-desc">{{ skill.description }}</p>
                <div class="skill-stats">
                  <span>EXP: +{{ skill.expReward }}</span>
                </div>
                <div v-if="skill.prerequisites && skill.prerequisites.length > 0" class="prerequisites">
                  <span>前置: {{ skill.prerequisites.map(p => getSkillName(p)).join(', ') }}</span>
                </div>
              </div>
              <div v-if="skill.completed" class="completed-badge">✓</div>
              <div v-else-if="!skill.unlocked" class="locked-badge">🔒</div>
            </div>
            
            <div v-if="index < skillTree.length - 1" class="connection-line">
              <div class="line-progress" :style="{ height: getConnectionProgress(skill) + '%' }"></div>
            </div>
          </div>
        </div>
      </div>

      <div class="progress-section">
        <div class="progress-card">
          <h4>📊 学习进度</h4>
          <div class="progress-bar-large">
            <div 
              class="progress-fill" 
              :style="{ width: overallProgress + '%' }"
            ></div>
          </div>
          <span class="progress-text">{{ completedCount }} / {{ skillTree.length }} 技能</span>
        </div>

        <div class="unlock-hint" v-if="nextSkill">
          <h4>🎯 下一个目标</h4>
          <div class="next-skill-card">
            <span class="next-icon">{{ nextSkill.icon }}</span>
            <div class="next-info">
              <span class="next-name">{{ nextSkill.name }}</span>
              <span class="next-hint">完成前置技能以解锁</span>
            </div>
          </div>
        </div>

        <div class="achievements">
          <h4>🏅 成就</h4>
          <div 
            v-for="achievement in achievements" 
            :key="achievement.id"
            class="achievement-item"
            :class="{ 'unlocked': achievement.unlocked }"
          >
            <span class="achievement-icon">{{ achievement.icon }}</span>
            <div class="achievement-info">
              <span class="achievement-name">{{ achievement.name }}</span>
              <span class="achievement-desc">{{ achievement.description }}</span>
            </div>
            <span v-if="achievement.unlocked" class="achievement-status">已解锁</span>
            <span v-else class="achievement-status locked">未解锁</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const playerLevel = ref(5)

const skillTree = ref([
  {
    id: 'variable',
    name: '变量',
    icon: '📦',
    description: '学习变量的定义、赋值和数据类型',
    expReward: 20,
    unlocked: true,
    completed: true,
    current: false,
    prerequisites: []
  },
  {
    id: 'condition',
    name: '条件判断',
    icon: '🔀',
    description: '掌握if-else条件语句和逻辑运算符',
    expReward: 25,
    unlocked: true,
    completed: true,
    current: false,
    prerequisites: ['variable']
  },
  {
    id: 'loop',
    name: '循环',
    icon: '🔄',
    description: '学习for和while循环的使用',
    expReward: 30,
    unlocked: true,
    completed: true,
    current: false,
    prerequisites: ['condition']
  },
  {
    id: 'function',
    name: '函数',
    icon: '⚙️',
    description: '定义和调用函数，传递参数和返回值',
    expReward: 30,
    unlocked: true,
    completed: false,
    current: true,
    prerequisites: ['loop']
  },
  {
    id: 'list',
    name: '列表',
    icon: '📋',
    description: '掌握列表的增删改查操作',
    expReward: 30,
    unlocked: false,
    completed: false,
    current: false,
    prerequisites: ['function']
  },
  {
    id: 'dict',
    name: '字典',
    icon: '📚',
    description: '学习字典的键值对操作',
    expReward: 30,
    unlocked: false,
    completed: false,
    current: false,
    prerequisites: ['list']
  },
  {
    id: 'file',
    name: '文件操作',
    icon: '📁',
    description: '读写文件，处理文件流',
    expReward: 35,
    unlocked: false,
    completed: false,
    current: false,
    prerequisites: ['dict']
  },
  {
    id: 'oop',
    name: '面向对象',
    icon: '🏠',
    description: '类、对象、继承、封装、多态',
    expReward: 40,
    unlocked: false,
    completed: false,
    current: false,
    prerequisites: ['file']
  }
])

const achievements = ref([
  {
    id: 'first_blood',
    name: '初出茅庐',
    icon: '🌱',
    description: '完成第一个任务',
    unlocked: true
  },
  {
    id: 'variable_master',
    name: '变量大师',
    icon: '💎',
    description: '掌握变量知识',
    unlocked: true
  },
  {
    id: 'loop_master',
    name: '循环达人',
    icon: '🔄',
    description: '掌握循环知识',
    unlocked: true
  },
  {
    id: 'python_hero',
    name: 'Python勇者',
    icon: '⚔️',
    description: '击败循环巨兽',
    unlocked: false
  },
  {
    id: 'full_tree',
    name: '全技能解锁',
    icon: '🏆',
    description: '解锁所有Python技能',
    unlocked: false
  }
])

const completedCount = computed(() => skillTree.value.filter(s => s.completed).length)
const overallProgress = computed(() => (completedCount.value / skillTree.value.length) * 100)

const nextSkill = computed(() => {
  const unlockedButNotCompleted = skillTree.value.find(s => s.unlocked && !s.completed)
  if (unlockedButNotCompleted) return unlockedButNotCompleted
  
  const firstLocked = skillTree.value.find(s => !s.unlocked)
  return firstLocked || null
})

function getSkillName(skillId) {
  const skill = skillTree.value.find(s => s.id === skillId)
  return skill ? skill.name : skillId
}

function getConnectionProgress(skill) {
  if (skill.completed) return 100
  if (!skill.unlocked) return 0
  return 50
}
</script>

<style scoped>
.skill-tree-page {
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
  margin-bottom: 25px;
}

.game-header h2 {
  color: #fff;
  font-size: 24px;
}

.player-level {
  background: rgba(102, 126, 234, 0.3);
  padding: 5px 15px;
  border-radius: 20px;
  color: #fff;
}

.skill-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: 30px;
}

.tree-section h3 {
  color: #fff;
  font-size: 20px;
  margin-bottom: 20px;
}

.skill-tree {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.skill-node {
  position: relative;
}

.skill-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.skill-card:hover {
  background: rgba(102, 126, 234, 0.1);
}

.skill-card.completed {
  border-color: #67c23a;
  background: rgba(103, 194, 58, 0.1);
}

.skill-card.current {
  border-color: #667eea;
  animation: pulse-border 2s infinite;
}

@keyframes pulse-border {
  0%, 100% { box-shadow: 0 0 5px rgba(102, 126, 234, 0.3); }
  50% { box-shadow: 0 0 20px rgba(102, 126, 234, 0.6); }
}

.skill-card.locked {
  opacity: 0.5;
}

.skill-icon {
  font-size: 40px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
}

.skill-info {
  flex: 1;
}

.skill-info h4 {
  color: #fff;
  font-size: 16px;
  margin-bottom: 5px;
}

.skill-desc {
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  margin-bottom: 8px;
}

.skill-stats {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #67c23a;
}

.prerequisites {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 5px;
}

.completed-badge, .locked-badge {
  font-size: 20px;
}

.connection-line {
  height: 20px;
  width: 2px;
  background: rgba(255, 255, 255, 0.2);
  margin: 0 auto;
  position: relative;
}

.line-progress {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  background: linear-gradient(180deg, #667eea, #764ba2);
  transition: height 0.5s ease;
}

.progress-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.progress-card, .unlock-hint, .achievements {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 20px;
}

.progress-card h4, .unlock-hint h4, .achievements h4 {
  color: #fff;
  margin-bottom: 15px;
}

.progress-bar-large {
  height: 20px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 10px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  transition: width 0.5s ease;
}

.progress-text {
  color: #fff;
  font-size: 14px;
  display: block;
  text-align: center;
}

.next-skill-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: rgba(102, 126, 234, 0.2);
  border-radius: 10px;
}

.next-icon {
  font-size: 32px;
}

.next-info {
  flex: 1;
}

.next-name {
  display: block;
  color: #fff;
  font-weight: bold;
  margin-bottom: 5px;
}

.next-hint {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

.achievement-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  margin-bottom: 10px;
  border: 1px solid transparent;
}

.achievement-item.unlocked {
  border-color: #67c23a;
  background: rgba(103, 194, 58, 0.1);
}

.achievement-icon {
  font-size: 28px;
}

.achievement-info {
  flex: 1;
}

.achievement-name {
  display: block;
  color: #fff;
  font-size: 14px;
  margin-bottom: 3px;
}

.achievement-desc {
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
}

.achievement-status {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 10px;
  background: #67c23a;
  color: #fff;
}

.achievement-status.locked {
  background: rgba(255, 255, 255, 0.2);
}

@media (max-width: 900px) {
  .skill-container {
    grid-template-columns: 1fr;
  }
}
</style>