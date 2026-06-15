<template>
  <div class="hero-select-container" :class="'theme-' + currentTheme">
    <div class="magic-background">
      <div class="floating-orbs">
        <div v-for="i in 8" :key="i" class="orb" :style="getOrbStyle(i)"></div>
      </div>
      <div class="magic-mist"></div>
      <div class="stars-container">
        <div v-for="i in 60" :key="i" class="star" :style="getStarStyle(i)"></div>
      </div>
      <div v-if="currentTheme === 'bears'" class="bamboo-forest">
        <div v-for="i in 5" :key="'bamboo-'+i" class="bamboo" :style="{ left: (10 + i * 20) + '%' }"></div>
      </div>
      <div v-if="currentTheme === 'fruit'" class="fruit-falling">
        <span v-for="i in 8" :key="'fruit-'+i" class="fruit">{{ getRandomFruit() }}</span>
      </div>
      <div v-if="currentTheme === 'sheep'" class="clouds">
        <div v-for="i in 4" :key="'cloud-'+i" class="cloud" :style="{ left: (15 + i * 22) + '%' }"></div>
      </div>
      <div v-if="currentTheme === 'catmouse'" class="cheese-floating">
        <span v-for="i in 6" :key="'cheese-'+i" class="cheese">🧀</span>
      </div>
    </div>

    <div class="top-bar">
      <button class="back-button" @click="$router.push('/map')">
        <span>←</span>
        <span>返回{{ getBackText() }}</span>
      </button>
      <div class="chapter-info">
        <span class="chapter-icon">{{ getChapterIcon() }}</span>
        <span class="chapter-name">{{ currentChapter }}</span>
        <span class="difficulty-stars">{{ '⭐'.repeat(difficulty) }}</span>
      </div>
    </div>

    <div class="title-section">
      <h1 class="main-title">
        <span class="magic-symbol">{{ getModeIcon() }}</span>
        {{ getModeTitle() }}
        <span class="magic-symbol">{{ getModeIcon() }}</span>
      </h1>
      <p class="subtitle">{{ getModeSubtitle() }}</p>
    </div>

    <div class="game-mode-badge" v-if="gameModeInfo">
      <span class="mode-icon">{{ getGameTypeIcon() }}</span>
      <span class="mode-text">{{ getGameTypeText() }}</span>
    </div>

    <div class="hero-showcase">
      <div class="hero-scroll-container">
        <div class="hero-track">
          <div
            v-for="hero in heroes"
            :key="hero.id"
            class="hero-card-large"
            :class="{ selected: selectedHero?.id === hero.id, locked: hero.locked }"
            @click="selectHero(hero)"
          >
            <div class="card-glow" :style="{ background: hero.glowColor }"></div>
            
            <div class="card-frame">
              <div class="element-crystal" :class="hero.element">
                <span>{{ getElementIcon(hero.element) }}</span>
              </div>
              
              <div class="level-indicator">Lv.{{ hero.level }}</div>
              
              <div class="hero-display">
                <div class="avatar-container">
                  <div class="hero-emoji" v-if="hero.emoji">{{ hero.emoji }}</div>
                  <img :src="hero.portrait" :alt="hero.name" class="hero-image" v-else />
                  <div class="aura-ring" :style="{ borderColor: hero.glowColor }"></div>
                </div>
                
                <div class="hero-info">
                  <div class="hero-name">{{ hero.name }}</div>
                  <div class="hero-title">{{ hero.title }}</div>
                </div>
              </div>
              
              <div class="stats-display">
                <div class="stat-row">
                  <span class="stat-icon">{{ hero.hpIcon || '❤️' }}</span>
                  <div class="stat-bar">
                    <div class="stat-fill hp" :style="{ width: (hero.maxHP / 200 * 100) + '%' }"></div>
                  </div>
                  <span class="stat-value">{{ hero.maxHP }}</span>
                </div>
                <div class="stat-row">
                  <span class="stat-icon">{{ hero.atkIcon || '⚔️' }}</span>
                  <div class="stat-bar">
                    <div class="stat-fill atk" :style="{ width: (hero.attack / 50 * 100) + '%' }"></div>
                  </div>
                  <span class="stat-value">{{ hero.attack }}</span>
                </div>
                <div class="stat-row">
                  <span class="stat-icon">{{ hero.defIcon || '🛡️' }}</span>
                  <div class="stat-bar">
                    <div class="stat-fill def" :style="{ width: (hero.defense / 30 * 100) + '%' }"></div>
                  </div>
                  <span class="stat-value">{{ hero.defense }}</span>
                </div>
              </div>
              
              <div class="skills-preview">
                <span v-for="(skill, i) in hero.skills" :key="i" class="skill-tag">
                  {{ skill }}
                </span>
              </div>
              
              <div v-if="selectedHero?.id === hero.id" class="selection-glow">
                <span class="check-mark">✓</span>
              </div>
              
              <div v-if="hero.locked" class="lock-overlay">
                <span class="lock-icon">🔒</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="scroll-hint" v-if="heroes.length > 3">
        <span>← 滑动查看更多 →</span>
      </div>
    </div>

    <div v-if="selectedHero" class="detail-panel">
      <div class="panel-content">
        <div class="detail-header">
          <h2 class="detail-title">{{ getModeIcon() }} {{ selectedHero.name }}</h2>
          <button class="close-detail" @click="selectedHero = null">×</button>
        </div>
        
        <div class="detail-body">
          <div class="detail-visual">
            <div class="detail-emoji" v-if="selectedHero.emoji">{{ selectedHero.emoji }}</div>
            <img :src="selectedHero.portrait" class="detail-image" v-else />
            <div class="detail-aura" :style="{ background: 'radial-gradient(circle, ' + selectedHero.glowColor + '30, transparent 70%)' }"></div>
          </div>
          
          <div class="detail-info">
            <p class="description">{{ selectedHero.description }}</p>
            
            <div class="full-stats">
              <div class="stat-item">
                <span class="stat-icon">{{ selectedHero.hpIcon || '❤️' }}</span>
                <span class="stat-name">生命</span>
                <span class="stat-num">{{ selectedHero.maxHP }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-icon">{{ selectedHero.atkIcon || '⚔️' }}</span>
                <span class="stat-name">攻击</span>
                <span class="stat-num">{{ selectedHero.attack }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-icon">{{ selectedHero.defIcon || '🛡️' }}</span>
                <span class="stat-name">防御</span>
                <span class="stat-num">{{ selectedHero.defense }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-icon">💫</span>
                <span class="stat-name">暴击</span>
                <span class="stat-num">{{ selectedHero.critRate }}%</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="skills-detail">
          <h3 class="section-label">{{ getModeIcon() }} 专属技能</h3>
          <div class="skills-list">
            <div v-for="(skill, index) in selectedHero.fullSkills" :key="index" class="skill-item">
              <div class="skill-icon">{{ getSkillIcon(index) }}</div>
              <div class="skill-content">
                <div class="skill-name">{{ skill.name }}</div>
                <div class="skill-desc">{{ skill.desc }}</div>
                <div class="skill-effect">✨ {{ skill.effect }}</div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="ai-analysis">
          <h3 class="section-label">🤖 {{ mentorName }}指导</h3>
          <div class="ai-content">
            <p>{{ aiAnalysis }}</p>
          </div>
        </div>
      </div>
      
      <div class="action-buttons">
        <button class="btn-secondary" @click="randomizeBoss">
          🎲 随机对手
        </button>
        <button class="btn-primary" @click="startBattle">
          {{ getStartButtonText() }}
          <span class="arrow-right">→</span>
        </button>
      </div>
    </div>

    <div v-if="matchedBoss" class="boss-preview-panel">
      <div class="boss-info">
        <span class="vs-text">VS</span>
        <div class="boss-visual">
          <div class="boss-emoji" v-if="matchedBoss.emoji">{{ matchedBoss.emoji }}</div>
          <img :src="matchedBoss.portrait" class="boss-image" v-else />
        </div>
        <div class="boss-details">
          <div class="boss-name">{{ matchedBoss.name }}</div>
          <div class="boss-title">{{ matchedBoss.title }}</div>
          <div class="boss-element">{{ getElementIcon(matchedBoss.element) }} {{ getElementName(matchedBoss.element) }}</div>
          <div class="boss-diff">难度 {{ '⭐'.repeat(matchedBoss.difficulty) }}</div>
        </div>
      </div>
    </div>

    <div class="game-tips" v-if="gameModeInfo">
      <span class="tips-icon">💡</span>
      <span class="tips-text">{{ getGameTips() }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { audioManager } from '../utils/audioManager'

const route = useRoute()
const router = useRouter()

const currentChapter = ref(route.query.node_name || '迷雾森林')
const difficulty = ref(parseInt(route.query.difficulty) || 2)
const enemy = ref(route.query.enemy || '混沌守卫·Null')
const gameMode = ref(route.query.game_mode || 'arena_pk')
const chapterId = ref(route.query.node_id || 'chapter1')

const mentorName = ref('AI导师')

const heroes = ref([])
const bosses = ref([])
const selectedHero = ref(null)
const matchedBoss = ref(null)
const aiAnalysis = ref('')

const currentTheme = computed(() => {
  const themes = {
    chapter1: 'magic',
    chapter2: 'bears',
    chapter3: 'fruit',
    chapter4: 'sheep',
    chapter5: 'catmouse'
  }
  return themes[chapterId.value] || 'magic'
})

const gameModeInfo = computed(() => {
  const modes = {
    arena_pk: { type: 'pk', icon: '⚔️', name: '竞技场PK' },
    honey_collect: { type: 'collect', icon: '🍯', name: '蜂蜜收集' },
    mech_battle: { type: 'tower', icon: '🤖', name: '机甲塔防' },
    escape_run: { type: 'escape', icon: '🏃', name: '逃亡模式' },
    cheese_rush: { type: 'steal', icon: '🧀', name: '奶酪抢夺' }
  }
  return modes[gameMode.value]
})

const chapterConfigs = {
  chapter1: {
    title: '选择你的魔法宠物',
    subtitle: '从洛克王国召唤你的伙伴，踏上Python魔法之旅！',
    backText: '魔法森林',
    icon: '🏰',
    mentor: '先知·Byte',
    heroes: [
      {
        id: 1,
        name: '火花',
        title: '火焰魔法师',
        emoji: '🔥',
        description: '洛克王国的初始火系宠物，浑身燃烧着炽热的火焰。它能够操控火焰魔法，用Python的循环技能点燃敌人的代码错误！',
        level: 5,
        attack: 42,
        defense: 18,
        maxHP: 140,
        critRate: 28,
        element: 'fire',
        glowColor: '#ff6b35',
        portrait: '',
        skills: ['循环', '列表', '基础语法'],
        hpIcon: '❤️',
        atkIcon: '🔥',
        defIcon: '🛡️',
        fullSkills: [
          { name: '火焰喷射', desc: '使用for循环连续攻击敌人', effect: '基础伤害 + 持续燃烧' },
          { name: '烈焰风暴', desc: '列表展开形成火焰风暴', effect: '范围伤害 +20%' },
          { name: '爆炎连击', desc: '连续答对触发暴击', effect: '额外50%伤害' }
        ],
        locked: false
      },
      {
        id: 2,
        name: '水蓝蓝',
        title: '水系守护者',
        emoji: '💧',
        description: '温柔可爱的水系宠物，蓝色的身体像水晶般清澈。它能够净化代码中的错误，用水流冲刷敌人的攻击！',
        level: 4,
        attack: 35,
        defense: 25,
        maxHP: 160,
        critRate: 20,
        element: 'water',
        glowColor: '#4ecdc4',
        portrait: '',
        skills: ['变量', '数据类型', '字符串'],
        hpIcon: '💙',
        atkIcon: '💧',
        defIcon: '🛡️',
        fullSkills: [
          { name: '水流喷射', desc: '变量转换穿透攻击', effect: '穿透敌人防御' },
          { name: '海啸冲击', desc: '字符串方法攻击', effect: '持续伤害' },
          { name: '治愈之泉', desc: '答对恢复生命', effect: '回复15%HP' }
        ],
        locked: false
      },
      {
        id: 3,
        name: '喵喵',
        title: '草系精灵',
        emoji: '🌿',
        description: '活泼可爱的草系宠物，绿色的毛发上点缀着叶子。它擅长控制和辅助，能够用藤蔓束缚敌人的代码！',
        level: 4,
        attack: 32,
        defense: 28,
        maxHP: 150,
        critRate: 18,
        element: 'grass',
        glowColor: '#67c23a',
        portrait: '',
        skills: ['条件判断', '逻辑运算', '三元表达式'],
        hpIcon: '💚',
        atkIcon: '🌿',
        defIcon: '🛡️',
        fullSkills: [
          { name: '藤蔓缠绕', desc: '条件判断锁定敌人', effect: '降低敌人攻击20%' },
          { name: '光合作用', desc: '逻辑运算恢复能量', effect: '回复能量' },
          { name: '种子炸弹', desc: '三元表达式攻击', effect: '必中伤害' }
        ],
        locked: false
      },
      {
        id: 4,
        name: '电咩咩',
        title: '雷电使者',
        emoji: '⚡',
        description: '来自雷霆峡谷的电系宠物，毛茸茸的身体散发着微弱电流。速度极快，能够快速执行代码攻击！',
        level: 5,
        attack: 45,
        defense: 15,
        maxHP: 130,
        critRate: 35,
        element: 'electric',
        glowColor: '#ffd93d',
        portrait: '',
        skills: ['函数', '装饰器', '闭包'],
        hpIcon: '💛',
        atkIcon: '⚡',
        defIcon: '🛡️',
        fullSkills: [
          { name: '闪电链', desc: '函数调用快速攻击', effect: '快速连击' },
          { name: '雷霆一击', desc: '装饰器强化攻击', effect: '伤害+30%' },
          { name: '电磁脉冲', desc: '闭包反击', effect: '反弹20%伤害' }
        ],
        locked: false
      },
      {
        id: 5,
        name: '幽影',
        title: '暗影刺客',
        emoji: '🌙',
        description: '神秘的暗影宠物，身体如同黑夜般深邃。擅长隐匿和暗杀，能够在代码中寻找漏洞进行致命攻击！',
        level: 6,
        attack: 48,
        defense: 20,
        maxHP: 145,
        critRate: 40,
        element: 'dark',
        glowColor: '#6c5ce7',
        portrait: '',
        skills: ['列表', '字典', '数据结构'],
        hpIcon: '💜',
        atkIcon: '🌙',
        defIcon: '🛡️',
        fullSkills: [
          { name: '暗影突袭', desc: '列表遍历攻击', effect: '连续3次伤害' },
          { name: '虚空吞噬', desc: '字典键值锁定', effect: '必中伤害' },
          { name: '黑洞爆发', desc: '数据结构坍塌', effect: '范围AOE伤害' }
        ],
        locked: false
      },
      {
        id: 6,
        name: '圣光',
        title: '光明守护者',
        emoji: '☀️',
        description: '神圣的光系宠物，全身散发着金色光芒。拥有净化一切黑暗的力量，是最终Boss的克星！',
        level: 7,
        attack: 50,
        defense: 30,
        maxHP: 180,
        critRate: 30,
        element: 'light',
        glowColor: '#fff3cd',
        portrait: '',
        skills: ['类', '继承', '多态'],
        hpIcon: '⭐',
        atkIcon: '☀️',
        defIcon: '🛡️',
        fullSkills: [
          { name: '神圣之光', desc: '类初始化神圣攻击', effect: '神圣伤害' },
          { name: '天使降临', desc: '继承天使之力', effect: '全属性提升' },
          { name: '圣光审判', desc: '多态奥义', effect: '随机强力效果' }
        ],
        locked: false
      }
    ],
    bosses: [
      { id: 1, name: '混沌守卫·Null', title: '数据混乱之源', element: 'dark', emoji: '💀', difficulty: 2 },
      { id: 2, name: '火花兽', title: '火焰领主', element: 'fire', emoji: '🔥', difficulty: 3 }
    ]
  },
  chapter2: {
    title: '选择你的熊熊伙伴',
    subtitle: '帮助熊大、熊二突破光头强的机关陷阱！',
    backText: '熊熊乐园',
    icon: '🐻',
    mentor: '熊大',
    heroes: [
      {
        id: 1,
        name: '熊大',
        title: '森林守护者',
        emoji: '🐻',
        description: '聪明勇敢的熊大，是森林的守护者。擅长带领大家解决困难，用智慧战胜光头强！',
        level: 6,
        attack: 45,
        defense: 30,
        maxHP: 170,
        critRate: 25,
        element: 'power',
        glowColor: '#8B4513',
        portrait: '',
        skills: ['条件判断', '策略规划', '团队协作'],
        hpIcon: '❤️',
        atkIcon: '💪',
        defIcon: '🛡️',
        fullSkills: [
          { name: '强力熊掌', desc: '用强大的力量攻击敌人', effect: '高伤害攻击' },
          { name: '智慧指挥', desc: '指挥熊二进行协同攻击', effect: '召唤熊二助战' },
          { name: '森林之怒', desc: '愤怒时爆发全部力量', effect: '伤害翻倍' }
        ],
        locked: false
      },
      {
        id: 2,
        name: '熊二',
        title: '憨厚吃货',
        emoji: '🐻',
        description: '憨厚可爱的熊二，最喜欢吃蜂蜜。虽然有时候有点笨，但关键时刻总能发挥作用！',
        level: 5,
        attack: 38,
        defense: 35,
        maxHP: 180,
        critRate: 20,
        element: 'defense',
        glowColor: '#A0522D',
        portrait: '',
        skills: ['循环坚持', '防御姿态', '蜂蜜恢复'],
        hpIcon: '❤️',
        atkIcon: '🍯',
        defIcon: '🛡️',
        fullSkills: [
          { name: '蜂蜜护盾', desc: '用蜂蜜制作防护盾', effect: '减少50%伤害' },
          { name: '滚雪球', desc: '像雪球一样滚动攻击', effect: '连续攻击' },
          { name: '冬眠恢复', desc: '休息恢复体力', effect: '回复30%HP' }
        ],
        locked: false
      },
      {
        id: 3,
        name: '吉吉',
        title: '森林国王',
        emoji: '🐒',
        description: '自称森林之王的猴子吉吉，虽然有点骄傲，但身手敏捷，擅长爬树和投掷！',
        level: 5,
        attack: 42,
        defense: 20,
        maxHP: 140,
        critRate: 32,
        element: 'speed',
        glowColor: '#DAA520',
        portrait: '',
        skills: ['快速移动', '精准投掷', '灵活闪避'],
        hpIcon: '❤️',
        atkIcon: '🥊',
        defIcon: '👟',
        fullSkills: [
          { name: '香蕉飞弹', desc: '投掷香蕉攻击敌人', effect: '远程伤害' },
          { name: '猴子偷桃', desc: '快速偷取敌人道具', effect: '偷取能量' },
          { name: '疾风步', desc: '快速移动躲避攻击', effect: '闪避一次攻击' }
        ],
        locked: false
      },
      {
        id: 4,
        name: '毛毛',
        title: '忠实随从',
        emoji: '🐒',
        description: '吉吉的忠实随从毛毛，总是跟在吉吉身边，擅长辅助和治疗！',
        level: 4,
        attack: 30,
        defense: 25,
        maxHP: 150,
        critRate: 15,
        element: 'support',
        glowColor: '#9ACD32',
        portrait: '',
        skills: ['团队治疗', '增益魔法', '紧急救援'],
        hpIcon: '💚',
        atkIcon: '🌿',
        defIcon: '🛡️',
        fullSkills: [
          { name: '草药治疗', desc: '用草药治疗队友', effect: '回复队友HP' },
          { name: '勇气鼓舞', desc: '鼓舞队友士气', effect: '增加队友攻击' },
          { name: '紧急撤退', desc: '带队友安全撤离', effect: '全员回血' }
        ],
        locked: false
      }
    ],
    bosses: [
      { id: 1, name: '光头强·伐木机', title: '邪恶伐木工', element: 'machine', emoji: '⛏️', difficulty: 3 },
      { id: 2, name: '李老板·遥控', title: '幕后黑手', element: 'dark', emoji: '👤', difficulty: 4 }
    ]
  },
  chapter3: {
    title: '选择你的果宝机甲',
    subtitle: '驾驶果宝机甲，击败东方求败的魔霸天王！',
    backText: '果宝特攻基地',
    icon: '🍍',
    mentor: '菠萝吹雪',
    heroes: [
      {
        id: 1,
        name: '菠萝吹雪',
        title: '智慧军师',
        emoji: '🍍',
        description: '聪明机智的菠萝吹雪，是果宝特攻的军师。擅长使用智慧和策略战胜敌人！',
        level: 7,
        attack: 48,
        defense: 22,
        maxHP: 150,
        critRate: 35,
        element: 'wind',
        glowColor: '#FFD700',
        portrait: '',
        skills: ['函数定义', '策略制定', '参数传递'],
        hpIcon: '❤️',
        atkIcon: '💨',
        defIcon: '🛡️',
        fullSkills: [
          { name: '菠萝蜜多斩', desc: '用剑气斩击敌人', effect: '单体高伤害' },
          { name: '智慧闪光', desc: '释放智慧光芒', effect: '致盲敌人' },
          { name: '果宝战神', desc: '合体技，威力无穷', effect: '超级必杀' }
        ],
        locked: false
      },
      {
        id: 2,
        name: '橙留香',
        title: '正义战士',
        emoji: '🍊',
        description: '正义勇敢的橙留香，是果宝特攻的领袖。手持青龙偃月刀，所向披靡！',
        level: 8,
        attack: 52,
        defense: 28,
        maxHP: 160,
        critRate: 30,
        element: 'fire',
        glowColor: '#FF6347',
        portrait: '',
        skills: ['继承能力', '勇气爆发', '团队领袖'],
        hpIcon: '❤️',
        atkIcon: '🔥',
        defIcon: '🛡️',
        fullSkills: [
          { name: '天外飞仙', desc: '从空中斩下的强力一击', effect: '超高伤害' },
          { name: '烈火燎原', desc: '释放火焰攻击敌人', effect: '范围伤害' },
          { name: '正义之光', desc: '用正义力量净化邪恶', effect: '驱散负面效果' }
        ],
        locked: false
      },
      {
        id: 3,
        name: '陆小果',
        title: '力量担当',
        emoji: '🍎',
        description: '力大无穷的陆小果，虽然有点傻，但力气是最大的！',
        level: 7,
        attack: 55,
        defense: 32,
        maxHP: 170,
        critRate: 25,
        element: 'earth',
        glowColor: '#8B0000',
        portrait: '',
        skills: ['强力攻击', '防御强化', '憨厚朴实'],
        hpIcon: '❤️',
        atkIcon: '💥',
        defIcon: '🛡️',
        fullSkills: [
          { name: '泰山压顶', desc: '用巨大力量砸向敌人', effect: '范围伤害' },
          { name: '金钟罩', desc: '开启无敌防御', effect: '免疫一次攻击' },
          { name: '超级果宝机甲', desc: '机甲终极形态', effect: '全属性提升' }
        ],
        locked: false
      },
      {
        id: 4,
        name: '梨花诗',
        title: '优雅刺客',
        emoji: '🌸',
        description: '美丽优雅的梨花诗，是果宝特攻中唯一的女将。擅长使用双刀进行华丽攻击！',
        level: 6,
        attack: 45,
        defense: 24,
        maxHP: 145,
        critRate: 38,
        element: 'water',
        glowColor: '#00CED1',
        portrait: '',
        skills: ['敏捷身法', '双刀流', '优雅闪避'],
        hpIcon: '💙',
        atkIcon: '⚔️',
        defIcon: '💃',
        fullSkills: [
          { name: '落英缤纷', desc: '花瓣飞舞中的攻击', effect: '多段伤害' },
          { name: '水龙吟', desc: '召唤水流攻击', effect: '冰冻敌人' },
          { name: '幻影分身', desc: '制造分身迷惑敌人', effect: '闪避攻击' }
        ],
        locked: false
      }
    ],
    bosses: [
      { id: 1, name: '东方求败·魔霸天王', title: '邪恶盟主', element: 'dark', emoji: '👿', difficulty: 4 },
      { id: 2, name: '四大恶贼·合体', title: '邪恶组合', element: 'dark', emoji: '👹', difficulty: 3 }
    ]
  },
  chapter4: {
    title: '选择你的羊羊伙伴',
    subtitle: '帮助小羊们逃离灰太狼的追捕，安全回到羊村！',
    backText: '青青草原',
    icon: '🐑',
    mentor: '喜羊羊',
    heroes: [
      {
        id: 1,
        name: '喜羊羊',
        title: '智慧担当',
        emoji: '🐑',
        description: '聪明机智的喜羊羊，总是能想出办法对付灰太狼。是羊村的智多星！',
        level: 7,
        attack: 40,
        defense: 20,
        maxHP: 140,
        critRate: 35,
        element: 'speed',
        glowColor: '#F0E68C',
        portrait: '',
        skills: ['快速思考', '策略制定', '逃跑专家'],
        hpIcon: '❤️',
        atkIcon: '💡',
        defIcon: '👟',
        fullSkills: [
          { name: '闪电冲刺', desc: '以最快速度逃跑', effect: '增加逃跑进度' },
          { name: '智慧陷阱', desc: '设置陷阱困住灰太狼', effect: '减缓敌人' },
          { name: '羊村大门', desc: '直接打开羊村大门', effect: '直接通关' }
        ],
        locked: false
      },
      {
        id: 2,
        name: '美羊羊',
        title: '美丽可爱',
        emoji: '🐑',
        description: '美丽善良的美羊羊，虽然战斗力不强，但有很多可爱的技能！',
        level: 5,
        attack: 32,
        defense: 22,
        maxHP: 130,
        critRate: 25,
        element: 'charm',
        glowColor: '#FFB6C1',
        portrait: '',
        skills: ['可爱攻击', '治愈能力', '团队辅助'],
        hpIcon: '💗',
        atkIcon: '💖',
        defIcon: '🎀',
        fullSkills: [
          { name: '爱心攻击', desc: '用爱心感化敌人', effect: '减缓敌人速度' },
          { name: '治愈光环', desc: '治愈受伤的伙伴', effect: '回复队友HP' },
          { name: '漂亮时装', desc: '换上漂亮衣服', effect: '增加魅力值' }
        ],
        locked: false
      },
      {
        id: 3,
        name: '懒羊羊',
        title: '幸运懒虫',
        emoji: '🐑',
        description: '懒洋洋的懒羊羊，最喜欢睡觉和吃零食。但运气特别好，总能化险为夷！',
        level: 4,
        attack: 28,
        defense: 25,
        maxHP: 150,
        critRate: 20,
        element: 'lucky',
        glowColor: '#DAA520',
        portrait: '',
        skills: ['幸运光环', '食物诱惑', '紧急睡觉'],
        hpIcon: '💤',
        atkIcon: '🍔',
        defIcon: '🛡️',
        fullSkills: [
          { name: '幸运降临', desc: '运气爆棚', effect: '随机获得奖励' },
          { name: '零食诱惑', desc: '用零食吸引灰太狼', effect: '分散敌人注意力' },
          { name: '睡梦无敌', desc: '睡觉时进入无敌状态', effect: '免疫攻击' }
        ],
        locked: false
      },
      {
        id: 4,
        name: '沸羊羊',
        title: '力量健将',
        emoji: '🐑',
        description: '强壮的沸羊羊，是羊村中力气最大的。喜欢健身，充满活力！',
        level: 6,
        attack: 50,
        defense: 30,
        maxHP: 160,
        critRate: 28,
        element: 'power',
        glowColor: '#FF6347',
        portrait: '',
        skills: ['强力攻击', '勇气爆发', '保护队友'],
        hpIcon: '❤️',
        atkIcon: '💪',
        defIcon: '🛡️',
        fullSkills: [
          { name: '超级冲撞', desc: '用身体撞飞敌人', effect: '击退敌人' },
          { name: '健身达人', desc: '展示肌肉', effect: '增加力量' },
          { name: '英雄救美', desc: '保护队友', effect: '替队友承受伤害' }
        ],
        locked: false
      },
      {
        id: 5,
        name: '暖羊羊',
        title: '温柔班长',
        emoji: '🐑',
        description: '温柔善良的暖羊羊，是羊村的班长。总是关心每一个伙伴！',
        level: 5,
        attack: 30,
        defense: 35,
        maxHP: 170,
        critRate: 18,
        element: 'heal',
        glowColor: '#90EE90',
        portrait: '',
        skills: ['团队治疗', '温暖光环', '和平使者'],
        hpIcon: '💚',
        atkIcon: '🌿',
        defIcon: '🛡️',
        fullSkills: [
          { name: '温暖治愈', desc: '用温暖治愈大家', effect: '全体回血' },
          { name: '和平之歌', desc: '唱和平之歌', effect: '暂时停止战斗' },
          { name: '班长激励', desc: '激励全体队友', effect: '全员属性提升' }
        ],
        locked: false
      }
    ],
    bosses: [
      { id: 1, name: '灰太狼·狼堡', title: '邪恶猎手', element: 'dark', emoji: '🐺', difficulty: 4 },
      { id: 2, name: '红太狼·平底锅', title: '暴躁夫人', element: 'fire', emoji: '👩', difficulty: 3 }
    ]
  },
  chapter5: {
    title: '选择你的猫鼠角色',
    subtitle: '在奶酪工厂展开猫鼠大战，收集奶酪获得胜利！',
    backText: '奶酪工厂',
    icon: '🧀',
    mentor: '杰瑞',
    heroes: [
      {
        id: 1,
        name: '杰瑞',
        title: '机智小老鼠',
        emoji: '🐭',
        description: '聪明机智的杰瑞，总是能从汤姆的追捕中逃脱，还能反过来捉弄汤姆！',
        level: 8,
        attack: 42,
        defense: 18,
        maxHP: 130,
        critRate: 40,
        element: 'agility',
        glowColor: '#8B4513',
        portrait: '',
        skills: ['敏捷身手', '机智逃脱', '奶酪收集'],
        hpIcon: '❤️',
        atkIcon: '🐾',
        defIcon: '👟',
        fullSkills: [
          { name: '闪电跑酷', desc: '快速奔跑躲避追捕', effect: '增加移动速度' },
          { name: '奶酪冲刺', desc: '冲向奶酪', effect: '快速收集奶酪' },
          { name: '老鼠洞', desc: '钻回老鼠洞', effect: '安全躲避' }
        ],
        locked: false
      },
      {
        id: 2,
        name: '汤姆',
        title: '笨猫猎手',
        emoji: '🐱',
        description: '虽然总是被杰瑞捉弄，但汤姆其实很聪明。这次他下定决心要抓住杰瑞！',
        level: 7,
        attack: 48,
        defense: 25,
        maxHP: 150,
        critRate: 30,
        element: 'hunter',
        glowColor: '#191970',
        portrait: '',
        skills: ['狩猎技巧', '陷阱布置', '追逐专家'],
        hpIcon: '❤️',
        atkIcon: '🐾',
        defIcon: '🛡️',
        fullSkills: [
          { name: '猫爪攻击', desc: '用锋利的爪子攻击', effect: '高伤害' },
          { name: '捕鼠夹', desc: '布置陷阱', effect: '困住敌人' },
          { name: '愤怒追击', desc: '愤怒地追击', effect: '速度增加' }
        ],
        locked: false
      },
      {
        id: 3,
        name: '斯派克',
        title: '忠诚狗狗',
        emoji: '🐕',
        description: '忠诚的斯派克，是汤姆最怕的角色。但其实他很友好，只要不惹他！',
        level: 7,
        attack: 52,
        defense: 32,
        maxHP: 180,
        critRate: 22,
        element: 'power',
        glowColor: '#808080',
        portrait: '',
        skills: ['强力咆哮', '忠诚守护', '威慑敌人'],
        hpIcon: '❤️',
        atkIcon: '🐕',
        defIcon: '🛡️',
        fullSkills: [
          { name: '狮子吼', desc: '发出巨大的咆哮', effect: '震慑敌人' },
          { name: '忠诚守护', desc: '守护伙伴', effect: '保护队友' },
          { name: '狗爪重击', desc: '用爪子重击', effect: '超高伤害' }
        ],
        locked: false
      },
      {
        id: 4,
        name: '泰菲',
        title: '可爱小不点',
        emoji: '🐭',
        description: '可爱的小老鼠泰菲，是杰瑞的小侄子。虽然小，但很勇敢！',
        level: 5,
        attack: 30,
        defense: 15,
        maxHP: 110,
        critRate: 35,
        element: 'stealth',
        glowColor: '#DEB887',
        portrait: '',
        skills: ['隐形能力', '小巧灵活', '可爱卖萌'],
        hpIcon: '❤️',
        atkIcon: '✨',
        defIcon: '👻',
        fullSkills: [
          { name: '隐形术', desc: '暂时隐形', effect: '躲避攻击' },
          { name: '缩小术', desc: '变小钻过缝隙', effect: '穿越障碍' },
          { name: '萌化攻击', desc: '用可爱萌化敌人', effect: '敌人无法攻击' }
        ],
        locked: false
      }
    ],
    bosses: [
      { id: 1, name: '汤姆猫·终极形态', title: '愤怒的猫', element: 'dark', emoji: '😾', difficulty: 5 },
      { id: 2, name: '捕鼠专家·机器猫', title: '机械猎手', element: 'machine', emoji: '🤖', difficulty: 4 }
    ]
  }
}

onMounted(() => {
  loadChapterData()
})

function loadChapterData() {
  const config = chapterConfigs[chapterId.value] || chapterConfigs.chapter1
  heroes.value = config.heroes
  bosses.value = config.bosses
  mentorName.value = config.mentor
  selectHero(heroes.value[0])
  randomizeBoss()
  getAIAnalysis()
}

watch(chapterId, () => {
  loadChapterData()
})

function selectHero(hero) {
  if (hero.locked) return
  selectedHero.value = hero
  audioManager.playSwitch()
  getAIAnalysis()
}

function randomizeBoss() {
  const randomIndex = Math.floor(Math.random() * bosses.value.length)
  matchedBoss.value = bosses.value[randomIndex]
  audioManager.playSwitch()
}

function getElementIcon(element) {
  const icons = {
    fire: '🔥', water: '💧', grass: '🌿', electric: '⚡', 
    dark: '🌙', light: '☀️', power: '💪', defense: '🛡️',
    speed: '👟', support: '🌿', wind: '💨', earth: '🌍',
    charm: '💖', lucky: '🍀', heal: '💚', agility: '🐾',
    hunter: '🐾', machine: '⚙️'
  }
  return icons[element] || '⭐'
}

function getElementName(element) {
  const names = {
    fire: '火系', water: '水系', grass: '草系', electric: '电系',
    dark: '暗系', light: '光系', power: '力量', defense: '防御',
    speed: '速度', support: '辅助', wind: '风系', earth: '土系',
    charm: '魅力', lucky: '幸运', heal: '治愈', agility: '敏捷',
    hunter: '狩猎', machine: '机械'
  }
  return names[element] || '未知'
}

function getSkillIcon(index) {
  const icons = ['⚔️', '💥', '🌟', '✨', '🌀']
  return icons[index] || '⚡'
}

function getStarStyle(i) {
  return {
    left: Math.random() * 100 + '%',
    top: Math.random() * 100 + '%',
    animationDelay: Math.random() * 3 + 's',
    animationDuration: (2 + Math.random() * 3) + 's',
    width: (2 + Math.random() * 3) + 'px',
    height: (2 + Math.random() * 3) + 'px'
  }
}

function getOrbStyle(i) {
  const colors = ['#ff6b35', '#4ecdc4', '#67c23a', '#ffd93d', '#6c5ce7', '#fff3cd', '#f56c6c', '#a78bfa']
  return {
    left: (10 + (i - 1) * 12) + '%',
    top: (20 + Math.random() * 30) + '%',
    background: colors[i - 1],
    animationDelay: Math.random() * 5 + 's',
    animationDuration: (8 + Math.random() * 4) + 's'
  }
}

function getRandomFruit() {
  const fruits = ['🍍', '🍊', '🍎', '🌸']
  return fruits[Math.floor(Math.random() * fruits.length)]
}

function getBackText() {
  return chapterConfigs[chapterId.value]?.backText || '魔法森林'
}

function getChapterIcon() {
  return chapterConfigs[chapterId.value]?.icon || '🏰'
}

function getModeIcon() {
  return gameModeInfo.value?.icon || '⚡'
}

function getModeTitle() {
  return chapterConfigs[chapterId.value]?.title || '选择角色'
}

function getModeSubtitle() {
  return chapterConfigs[chapterId.value]?.subtitle || '选择你的伙伴！'
}

function getGameTypeIcon() {
  const types = {
    pk: '⚔️',
    collect: '🎯',
    tower: '🏰',
    escape: '🏃',
    steal: '🧀'
  }
  return types[gameModeInfo.value?.type] || '🎮'
}

function getGameTypeText() {
  return gameModeInfo.value?.name || '游戏模式'
}

function getStartButtonText() {
  const texts = {
    pk: '开始战斗',
    collect: '开始收集',
    tower: '开始防御',
    escape: '开始逃亡',
    steal: '开始抢夺'
  }
  return texts[gameModeInfo.value?.type] || '开始游戏'
}

function getGameTips() {
  const tips = {
    pk: '正确回答问题可以攻击敌人，答错会被反击！',
    collect: '正确回答问题收集蜂蜜，达到目标即可通关！',
    tower: '正确回答问题获得金币，建造防御塔抵御敌人！',
    escape: '正确回答问题获取逃跑能量，在时间结束前到达终点！',
    steal: '收集更多奶酪同时躲避追捕，奶酪最多者获胜！'
  }
  return tips[gameModeInfo.value?.type] || '加油！'
}

async function getAIAnalysis() {
  if (!selectedHero.value) return
  aiAnalysis.value = getMockAnalysis(selectedHero.value)
}

function getMockAnalysis(hero) {
  const analyses = {
    chapter1: {
      1: `【${mentorName.value}】${hero.name} 是火系宠物！它精通循环和列表操作，攻击速度快，暴击率高。保持连击可以触发烈焰风暴技能！`,
      2: `【${mentorName.value}】${hero.name} 是水系守护者，防御能力出色。治愈之泉技能可以恢复生命！`,
      3: `【${mentorName.value}】${hero.name} 是草系精灵，擅长控制和辅助。藤蔓缠绕可以降低敌人攻击！`,
      4: `【${mentorName.value}】${hero.name} 是雷电使者，速度极快！电磁脉冲可以反弹伤害！`,
      5: `【${mentorName.value}】${hero.name} 是暗影刺客，暴击率极高！黑洞爆发可以造成范围伤害！`,
      6: `【${mentorName.value}】${hero.name} 是光明守护者，是暗系Boss的克星！`
    },
    chapter2: {
      1: `【${mentorName.value}】${hero.name} 是森林的守护者！用智慧和力量带领大家前进吧！`,
      2: `【${mentorName.value}】${hero.name} 虽然有点笨，但防御很强！蜂蜜护盾可以减少伤害！`,
      3: `【${mentorName.value}】${hero.name} 身手敏捷，擅长爬树和投掷！香蕉飞弹是远程攻击！`,
      4: `【${mentorName.value}】${hero.name} 是吉吉的忠实随从，擅长治疗和辅助队友！`
    },
    chapter3: {
      1: `【${mentorName.value}】${hero.name} 是果宝特攻的军师！智慧闪光可以致盲敌人！`,
      2: `【${mentorName.value}】${hero.name} 是果宝特攻的领袖！天外飞仙威力无穷！`,
      3: `【${mentorName.value}】${hero.name} 力大无穷！泰山压顶可以造成范围伤害！`,
      4: `【${mentorName.value}】${hero.name} 是优雅的刺客！幻影分身可以闪避攻击！`
    },
    chapter4: {
      1: `【${mentorName.value}】${hero.name} 是羊村的智多星！闪电冲刺可以快速逃跑！`,
      2: `【${mentorName.value}】${hero.name} 美丽善良！治愈光环可以治疗队友！`,
      3: `【${mentorName.value}】${hero.name} 运气特别好！幸运降临会随机获得奖励！`,
      4: `【${mentorName.value}】${hero.name} 力大无穷！可以保护队友！`,
      5: `【${mentorName.value}】${hero.name} 是温柔的班长！班长激励可以提升全员属性！`
    },
    chapter5: {
      1: `【${mentorName.value}】${hero.name} 是机智的小老鼠！老鼠洞可以安全躲避！`,
      2: `【${mentorName.value}】${hero.name} 是经验丰富的猎手！捕鼠夹可以困住敌人！`,
      3: `【${mentorName.value}】${hero.name} 是忠诚的狗狗！狮子吼可以震慑敌人！`,
      4: `【${mentorName.value}】${hero.name} 是可爱的小不点！隐形术可以躲避攻击！`
    }
  }
  const chapterAnalysis = analyses[chapterId.value] || analyses.chapter1
  return chapterAnalysis[hero.id] || `【${mentorName.value}】${hero.name} 是一只强大的角色！加油！`
}

function startBattle() {
  if (!selectedHero.value) return
  
  audioManager.playPowerup()
  
  router.push({
    path: '/game-arena',
    query: {
      hero_id: selectedHero.value.id,
      hero_name: selectedHero.value.name,
      hero_element: selectedHero.value.element,
      hero_attack: selectedHero.value.attack,
      hero_defense: selectedHero.value.defense,
      hero_hp: selectedHero.value.maxHP,
      hero_emoji: selectedHero.value.emoji,
      boss_id: matchedBoss.value?.id ?? 1,
      boss_name: matchedBoss.value?.name || enemy.value,
      boss_element: matchedBoss.value?.element || 'dark',
      boss_emoji: matchedBoss.value?.emoji || route.query.enemy_emoji || '👹',
      chapter: currentChapter.value,
      difficulty: difficulty.value,
      node_id: chapterId.value,
      node_name: currentChapter.value,
      world_id: route.query.world_id || 1,
      level_code: route.query.level_code || 'CHAPTER1',
      game_mode: gameMode.value,
      game_type: gameModeInfo.value?.type || 'pk'
    }
  })
}
</script>

<style scoped>
.hero-select-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #0a0a1a 0%, #1a1a3a 50%, #0d1525 100%);
  position: relative;
  overflow: hidden;
  padding: 20px;
  padding-bottom: 200px;
  color: #fff;
}

.theme-bears {
  background: linear-gradient(180deg, #0a1a0a 0%, #1a2a1a 50%, #0d2015 100%);
}

.theme-fruit {
  background: linear-gradient(180deg, #1a0a10 0%, #2a1a1a 50%, #151015 100%);
}

.theme-sheep {
  background: linear-gradient(180deg, #0a101a 0%, #1a202a 50%, #0d1520 100%);
}

.theme-catmouse {
  background: linear-gradient(180deg, #1a150a 0%, #2a2015 50%, #151010 100%);
}

.magic-background {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.stars-container .star {
  position: absolute;
  background: #fff;
  border-radius: 50%;
  animation: twinkle ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.2); }
}

.floating-orbs .orb {
  position: absolute;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  filter: blur(40px);
  opacity: 0.3;
  animation: float-orb ease-in-out infinite;
}

@keyframes float-orb {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

.magic-mist {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 30%;
  background: linear-gradient(0deg, rgba(102, 126, 234, 0.1), transparent);
}

.bamboo-forest .bamboo {
  position: absolute;
  bottom: 0;
  width: 15px;
  height: 150px;
  background: linear-gradient(90deg, #228B22, #32CD32, #228B22);
  border-radius: 8px 8px 0 0;
}

.fruit-falling .fruit {
  position: absolute;
  font-size: 24px;
  animation: fruit-fall linear infinite;
}

@keyframes fruit-fall {
  0% { transform: translateY(-100px) rotate(0deg); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(100vh) rotate(360deg); opacity: 0; }
}

.clouds .cloud {
  position: absolute;
  top: 10%;
  width: 100px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50px;
  animation: cloud-float ease-in-out infinite;
}

@keyframes cloud-float {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(20px); }
}

.cheese-floating .cheese {
  position: absolute;
  font-size: 20px;
  animation: cheese-float ease-in-out infinite;
}

@keyframes cheese-float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}

.top-bar {
  position: relative;
  z-index: 10;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
}

.back-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #fff;
  font-size: 14px;
}

.back-button:hover {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
}

.chapter-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 20px;
}

.chapter-icon { font-size: 20px; }
.chapter-name { font-size: 14px; font-weight: 600; }
.difficulty-stars { color: #f59e0b; }

.title-section {
  position: relative;
  z-index: 10;
  text-align: center;
  margin: 30px 0;
}

.main-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #ffd93d, #ff6b35, #6c5ce7);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
}

.magic-symbol {
  font-size: 28px;
  animation: float-bob 2s ease-in-out infinite;
}

@keyframes float-bob {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.subtitle {
  color: rgba(255, 255, 255, 0.6);
  font-size: 15px;
  margin-top: 10px;
}

.game-mode-badge {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 20px;
  margin: 0 auto 20px;
  max-width: fit-content;
}

.mode-icon { font-size: 18px; }
.mode-text { color: #a78bfa; font-weight: 600; }

.hero-showcase {
  position: relative;
  z-index: 10;
  margin: 40px 0;
}

.hero-scroll-container {
  overflow-x: auto;
  overflow-y: hidden;
  padding: 20px 0;
}

.hero-scroll-container::-webkit-scrollbar {
  height: 8px;
}

.hero-scroll-container::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 4px;
}

.hero-scroll-container::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.5);
  border-radius: 4px;
}

.hero-track {
  display: flex;
  gap: 30px;
  padding: 0 20px;
  min-width: max-content;
}

.hero-card-large {
  position: relative;
  width: 260px;
  flex-shrink: 0;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.hero-card-large:hover:not(.locked) {
  transform: translateY(-15px);
}

.hero-card-large.selected {
  transform: translateY(-10px) scale(1.02);
}

.hero-card-large.locked {
  opacity: 0.5;
  cursor: not-allowed;
}

.card-glow {
  position: absolute;
  top: -30%;
  left: -30%;
  width: 160%;
  height: 160%;
  border-radius: 50%;
  filter: blur(50px);
  opacity: 0.2;
  transition: opacity 0.3s;
  z-index: 0;
}

.hero-card-large:hover:not(.locked) .card-glow,
.hero-card-large.selected .card-glow {
  opacity: 0.4;
}

.card-frame {
  position: relative;
  background: linear-gradient(145deg, rgba(30, 30, 60, 0.9), rgba(20, 20, 40, 0.95));
  border-radius: 25px;
  padding: 25px;
  border: 2px solid transparent;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.theme-bears .card-frame {
  background: linear-gradient(145deg, rgba(20, 40, 20, 0.9), rgba(15, 30, 15, 0.95));
}

.theme-fruit .card-frame {
  background: linear-gradient(145deg, rgba(40, 20, 25, 0.9), rgba(30, 15, 20, 0.95));
}

.theme-sheep .card-frame {
  background: linear-gradient(145deg, rgba(20, 25, 40, 0.9), rgba(15, 20, 30, 0.95));
}

.theme-catmouse .card-frame {
  background: linear-gradient(145deg, rgba(40, 35, 20, 0.9), rgba(30, 25, 15, 0.95));
}

.hero-card-large:hover:not(.locked) .card-frame {
  border-color: rgba(102, 126, 234, 0.5);
  box-shadow: 0 20px 50px rgba(102, 126, 234, 0.2);
}

.hero-card-large.selected .card-frame {
  border-color: #ffd93d;
  box-shadow: 0 0 40px rgba(255, 217, 61, 0.3);
}

.element-crystal {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 50px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.2);
}

.element-crystal.fire { background: linear-gradient(135deg, rgba(255, 107, 53, 0.8), rgba(255, 69, 0, 0.6)); border-color: #ff6b35; }
.element-crystal.water { background: linear-gradient(135deg, rgba(78, 205, 196, 0.8), rgba(0, 191, 255, 0.6)); border-color: #4ecdc4; }
.element-crystal.grass { background: linear-gradient(135deg, rgba(103, 194, 58, 0.8), rgba(34, 197, 94, 0.6)); border-color: #67c23a; }
.element-crystal.electric { background: linear-gradient(135deg, rgba(255, 217, 61, 0.8), rgba(251, 191, 36, 0.6)); border-color: #ffd93d; }
.element-crystal.dark { background: linear-gradient(135deg, rgba(108, 92, 231, 0.8), rgba(99, 102, 241, 0.6)); border-color: #6c5ce7; }
.element-crystal.light { background: linear-gradient(135deg, rgba(255, 243, 205, 0.8), rgba(253, 224, 71, 0.6)); border-color: #fff3cd; }
.element-crystal.power { background: linear-gradient(135deg, rgba(139, 69, 19, 0.8), rgba(160, 82, 45, 0.6)); border-color: #8B4513; }
.element-crystal.defense { background: linear-gradient(135deg, rgba(100, 149, 237, 0.8), rgba(65, 105, 225, 0.6)); border-color: #6495ED; }
.element-crystal.speed { background: linear-gradient(135deg, rgba(255, 215, 0, 0.8), rgba(218, 165, 32, 0.6)); border-color: #FFD700; }
.element-crystal.support { background: linear-gradient(135deg, rgba(144, 238, 144, 0.8), rgba(107, 142, 35, 0.6)); border-color: #90EE90; }
.element-crystal.wind { background: linear-gradient(135deg, rgba(176, 196, 222, 0.8), rgba(119, 136, 153, 0.6)); border-color: #B0C4DE; }
.element-crystal.earth { background: linear-gradient(135deg, rgba(139, 0, 0, 0.8), rgba(101, 67, 33, 0.6)); border-color: #8B0000; }
.element-crystal.charm { background: linear-gradient(135deg, rgba(255, 182, 193, 0.8), rgba(255, 105, 180, 0.6)); border-color: #FFB6C1; }
.element-crystal.lucky { background: linear-gradient(135deg, rgba(102, 205, 0, 0.8), rgba(50, 205, 50, 0.6)); border-color: #66CD00; }
.element-crystal.heal { background: linear-gradient(135deg, rgba(144, 238, 144, 0.8), rgba(32, 178, 170, 0.6)); border-color: #90EE90; }
.element-crystal.agility { background: linear-gradient(135deg, rgba(139, 69, 19, 0.8), rgba(210, 180, 140, 0.6)); border-color: #8B4513; }
.element-crystal.hunter { background: linear-gradient(135deg, rgba(25, 25, 112, 0.8), rgba(100, 100, 150, 0.6)); border-color: #191970; }
.element-crystal.machine { background: linear-gradient(135deg, rgba(128, 128, 128, 0.8), rgba(169, 169, 169, 0.6)); border-color: #808080; }

.level-indicator {
  position: absolute;
  top: 15px;
  right: 15px;
  padding: 5px 12px;
  background: rgba(103, 194, 58, 0.9);
  border-radius: 15px;
  font-size: 12px;
  font-weight: 700;
}

.hero-display {
  text-align: center;
  margin-top: 20px;
}

.avatar-container {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto;
}

.hero-emoji {
  font-size: 80px;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  filter: drop-shadow(0 8px 20px rgba(0, 0, 0, 0.5));
  position: relative;
  z-index: 2;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  image-rendering: pixelated;
  filter: drop-shadow(0 8px 20px rgba(0, 0, 0, 0.5));
  position: relative;
  z-index: 2;
}

.aura-ring {
  position: absolute;
  inset: -15px;
  border: 4px solid;
  border-radius: 50%;
  opacity: 0.4;
  animation: aura-pulse 2s ease-in-out infinite;
}

@keyframes aura-pulse {
  0%, 100% { transform: scale(1); opacity: 0.4; }
  50% { transform: scale(1.1); opacity: 0.6; }
}

.hero-info {
  margin-top: 15px;
}

.hero-name {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.hero-title {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 4px;
}

.stats-display {
  margin-top: 15px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
}

.stat-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.stat-row:last-child {
  margin-bottom: 0;
}

.stat-icon {
  font-size: 14px;
  width: 20px;
}

.stat-bar {
  flex: 1;
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
}

.stat-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.stat-fill.hp { background: linear-gradient(90deg, #f56c6c, #ff7b7b); }
.stat-fill.atk { background: linear-gradient(90deg, #e6a23c, #ffc55c); }
.stat-fill.def { background: linear-gradient(90deg, #409eff, #66a6ff); }

.stat-value {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  width: 35px;
  text-align: right;
}

.skills-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  justify-content: center;
  margin-top: 12px;
}

.skill-tag {
  padding: 4px 10px;
  background: rgba(102, 126, 234, 0.2);
  border-radius: 8px;
  font-size: 11px;
  color: #a78bfa;
}

.selection-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: rgba(103, 194, 58, 0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: selected-pop 0.5s ease-out;
  z-index: 3;
}

@keyframes selected-pop {
  0% { transform: translate(-50%, -50%) scale(0); }
  50% { transform: translate(-50%, -50%) scale(1.3); }
  100% { transform: translate(-50%, -50%) scale(1); }
}

.check-mark {
  font-size: 28px;
  color: #fff;
}

.lock-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  border-radius: 25px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.lock-icon { font-size: 40px; }

.scroll-hint {
  text-align: center;
  margin-top: 12px;
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
}

.detail-panel {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(180deg, rgba(10, 10, 26, 0.98), rgba(10, 10, 26, 1));
  border-top-left-radius: 25px;
  border-top-right-radius: 25px;
  padding: 25px;
  padding-bottom: 110px;
  z-index: 100;
  max-height: 65vh;
  overflow-y: auto;
  box-shadow: 0 -10px 50px rgba(0, 0, 0, 0.5);
}

.panel-content {
  max-width: 900px;
  margin: 0 auto;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-title {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.close-detail {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.08);
  border: none;
  border-radius: 50%;
  color: rgba(255, 255, 255, 0.7);
  font-size: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.close-detail:hover {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.detail-body {
  display: flex;
  gap: 25px;
  margin-bottom: 25px;
}

.detail-visual {
  position: relative;
  width: 150px;
  height: 150px;
  flex-shrink: 0;
}

.detail-emoji {
  font-size: 100px;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  filter: drop-shadow(0 10px 25px rgba(0, 0, 0, 0.5));
}

.detail-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  image-rendering: pixelated;
  filter: drop-shadow(0 10px 25px rgba(0, 0, 0, 0.5));
}

.detail-aura {
  position: absolute;
  inset: -30px;
  animation: detail-pulse 3s ease-in-out infinite;
}

@keyframes detail-pulse {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(1.1); }
}

.detail-info {
  flex: 1;
}

.description {
  font-size: 14px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.8);
  margin: 0 0 15px 0;
}

.full-stats {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  min-width: 70px;
}

.stat-item .stat-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.stat-name {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 4px;
}

.stat-num {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.section-label {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 12px 0;
}

.skills-detail {
  margin-bottom: 25px;
}

.skills-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
}

.skill-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: rgba(102, 126, 234, 0.1);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px;
}

.skill-item .skill-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.skill-content {
  flex: 1;
}

.skill-content .skill-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.skill-content .skill-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 4px;
}

.skill-content .skill-effect {
  font-size: 12px;
  color: #67c23a;
}

.ai-analysis {
  margin-bottom: 25px;
}

.ai-content {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px;
  padding: 16px;
}

.ai-content p {
  font-size: 13px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

.action-buttons {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  gap: 12px;
  padding: 15px 25px;
  background: rgba(10, 10, 26, 0.95);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.btn-secondary, .btn-primary {
  flex: 1;
  padding: 15px 15px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

.btn-primary {
  background: linear-gradient(135deg, #ffd93d, #ff6b35);
  color: #1a1a2e;
  position: relative;
  overflow: hidden;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(255, 217, 61, 0.4);
}

.arrow-right {
  margin-left: 6px;
  transition: transform 0.3s;
}

.btn-primary:hover .arrow-right {
  transform: translateX(5px);
}

.boss-preview-panel {
  position: fixed;
  bottom: 90px;
  right: 25px;
  z-index: 50;
}

.boss-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: linear-gradient(135deg, rgba(245, 108, 108, 0.15), rgba(118, 75, 162, 0.15));
  border: 1px solid rgba(245, 108, 108, 0.4);
  border-radius: 16px;
  animation: boss-appear 0.5s ease-out;
}

@keyframes boss-appear {
  from { transform: translateX(100px); opacity: 0; }
  to { transform: translateX(0); opacity: 1; }
}

.vs-text {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
  animation: vs-pulse 1s ease-in-out infinite;
}

@keyframes vs-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.boss-visual {
  width: 50px;
  height: 50px;
}

.boss-emoji {
  font-size: 40px;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: scaleX(-1);
}

.boss-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  image-rendering: pixelated;
  transform: scaleX(-1);
}

.boss-details {
  text-align: left;
}

.boss-details .boss-name {
  font-size: 14px;
  font-weight: 700;
  color: #fff;
}

.boss-details .boss-title {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
}

.boss-details .boss-element {
  font-size: 11px;
  color: #a78bfa;
  margin-top: 3px;
}

.boss-details .boss-diff {
  font-size: 11px;
  color: #f59e0b;
}

.game-tips {
  position: fixed;
  bottom: 90px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 18px;
  background: rgba(251, 191, 36, 0.15);
  border: 1px solid rgba(251, 191, 36, 0.3);
  border-radius: 20px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  z-index: 40;
}

.tips-icon { color: #f59e0b; font-size: 14px; }
.tips-text { max-width: 250px; }

@media (max-width: 768px) {
  .main-title {
    font-size: 26px;
    flex-direction: column;
    gap: 8px;
  }
  
  .hero-card-large {
    width: 230px;
  }
  
  .avatar-container {
    width: 100px;
    height: 100px;
  }
  
  .hero-emoji { font-size: 65px; }
  
  .detail-body {
    flex-direction: column;
    align-items: center;
  }
  
  .detail-visual {
    width: 130px;
    height: 130px;
  }
  
  .detail-emoji { font-size: 80px; }
  
  .full-stats {
    justify-content: center;
  }
  
  .boss-preview-panel {
    bottom: 90px;
    right: 10px;
    left: 10px;
  }
  
  .boss-info {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .game-tips {
    flex-direction: column;
    gap: 5px;
    padding: 8px 12px;
    bottom: 160px;
  }
}
</style>