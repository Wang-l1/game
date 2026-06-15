<template>
  <div class="shop-page">
    <div class="game-header">
      <el-button @click="$router.push('/map')">← 返回</el-button>
      <h2>🏪 商店</h2>
      <div class="gold-display">💰 {{ gold }} 金币</div>
    </div>

    <div class="shop-container">
      <div class="shop-intro">
        <div class="shopkeeper">👨‍💼</div>
        <div class="dialogue">
          <p>"欢迎来到我的商店！用金币可以兑换各种珍贵物品。"</p>
        </div>
      </div>

      <div class="tabs">
        <el-button
          v-for="tab in tabs"
          :key="tab.id"
          :class="{ active: activeTab === tab.id }"
          @click="activeTab = tab.id"
        >
          {{ tab.icon }} {{ tab.name }}
        </el-button>
      </div>

      <div class="items-grid">
        <div
          v-for="item in currentItems"
          :key="item.id"
          class="item-card"
          :class="{ 'purchased': item.purchased, 'can-afford': gold >= item.price }"
        >
          <div class="item-icon">{{ item.icon }}</div>
          <div class="item-info">
            <h4>{{ item.name }}</h4>
            <p class="item-desc">{{ item.description }}</p>
            <div v-if="item.stats" class="item-stats-shop">
              <span v-for="(value, key) in item.stats" :key="key">
                {{ getStatName(key) }} +{{ value }}
              </span>
            </div>
          </div>
          <div class="item-price">
            <span :class="gold >= item.price ? 'affordable' : 'unaffordable'">
              💰 {{ item.price }}
            </span>
          </div>
          <div class="item-action">
            <el-button
              v-if="!item.purchased"
              :disabled="gold < item.price"
              @click="buyItem(item)"
            >
              {{ gold >= item.price ? '购买' : '金币不足' }}
            </el-button>
            <span v-else class="purchased-badge">✓ 已购买</span>
          </div>
        </div>
      </div>

      <div class="purchase-history">
        <h3>📋 购买记录</h3>
        <div v-if="purchaseHistory.length === 0" class="empty-history">
          <p>暂无购买记录</p>
        </div>
        <div v-else class="history-list">
          <div
            v-for="(record, index) in purchaseHistory"
            :key="index"
            class="history-item"
          >
            <span class="history-icon">{{ record.icon }}</span>
            <div class="history-info">
              <span class="history-name">{{ record.name }}</span>
              <span class="history-price">花费 {{ record.price }} 金币</span>
            </div>
            <span class="history-time">{{ record.time }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const gold = ref(150)
const activeTab = ref('equipment')

const tabs = [
  { id: 'equipment', name: '装备', icon: '⚔️' },
  { id: 'consumable', name: '消耗品', icon: '💊' },
  { id: 'material', name: '材料', icon: '🔩' }
]

const shopItems = ref([
  {
    id: 'var_staff',
    name: '变量法杖',
    icon: '🪄',
    category: 'equipment',
    description: '蕴含变量力量的法杖，提升学习效率。',
    stats: { expBonus: 10 },
    price: 100,
    purchased: false
  },
  {
    id: 'loop_amulet',
    name: '循环护符',
    icon: '📿',
    category: 'equipment',
    description: '永恒循环的力量护符。',
    stats: { goldBonus: 15 },
    price: 150,
    purchased: true
  },
  {
    id: 'func_cloak',
    name: '函数披风',
    icon: '🧥',
    category: 'equipment',
    description: '神秘的编程披风，提供知识防护。',
    stats: { hpBonus: 20 },
    price: 200,
    purchased: false
  },
  {
    id: 'cond_shield',
    name: '条件护盾',
    icon: '🛡️',
    category: 'equipment',
    description: '由条件判断之力凝聚的护盾。',
    stats: { defense: 15 },
    price: 180,
    purchased: false
  },
  {
    id: 'list_boots',
    name: '列表之靴',
    icon: '👢',
    category: 'equipment',
    description: '轻盈的魔法靴子，提升移动速度。',
    stats: { speed: 10 },
    price: 120,
    purchased: false
  },
  {
    id: 'exp_potion',
    name: '经验药水',
    icon: '🧪',
    category: 'consumable',
    description: '使用后获得50点经验值。',
    effect: { exp: 50 },
    price: 30,
    purchased: false
  },
  {
    id: 'gold_potion',
    name: '金币袋',
    icon: '💰',
    category: 'consumable',
    description: '打开获得100金币。',
    effect: { gold: 100 },
    price: 80,
    purchased: false
  },
  {
    id: 'code_scroll',
    name: '代码卷轴',
    icon: '📜',
    category: 'consumable',
    description: '使用后随机获得一个技能提示。',
    price: 25,
    purchased: false
  },
  {
    id: 'python_crystal',
    name: 'Python水晶',
    icon: '💎',
    category: 'material',
    description: '稀有的编程能量水晶，用于合成高级装备。',
    price: 50,
    purchased: false
  },
  {
    id: 'fragment_box',
    name: '碎片礼盒',
    icon: '🎁',
    category: 'material',
    description: '打开获得随机技能碎片x3。',
    price: 45,
    purchased: false
  },
  {
    id: 'knowledge_essence',
    name: '知识精华',
    icon: '✨',
    category: 'material',
    description: '浓缩的知识能量，可用于升级技能。',
    price: 60,
    purchased: false
  }
])

const purchaseHistory = ref([
  { name: '循环护符', icon: '📿', price: 150, time: '刚刚' },
  { name: '经验药水', icon: '🧪', price: 30, time: '5分钟前' }
])

const currentItems = computed(() => {
  return shopItems.value.filter(item => item.category === activeTab.value)
})

function getStatName(key) {
  const names = {
    expBonus: '经验',
    goldBonus: '金币',
    hpBonus: '生命',
    attack: '攻击',
    defense: '防御',
    speed: '速度'
  }
  return names[key] || key
}

function buyItem(item) {
  if (gold.value < item.price) {
    ElNotification.warning('金币不足！')
    return
  }

  ElMessageBox.confirm(`确定要购买 ${item.name} 吗？花费 ${item.price} 金币`, '确认购买', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    gold.value -= item.price
    item.purchased = true
    
    purchaseHistory.value.unshift({
      name: item.name,
      icon: item.icon,
      price: item.price,
      time: '刚刚'
    })
    
    ElNotification.success(`购买成功！${item.name}已加入背包`)
  }).catch(() => {})
}
</script>

<style scoped>
.shop-page {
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

.gold-display {
  background: rgba(255, 193, 7, 0.2);
  padding: 8px 20px;
  border-radius: 20px;
  color: #ffc107;
  font-weight: bold;
}

.shop-container {
  max-width: 1200px;
  margin: 0 auto;
}

.shop-intro {
  display: flex;
  align-items: center;
  gap: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 25px;
  margin-bottom: 25px;
}

.shopkeeper {
  font-size: 60px;
}

.dialogue {
  flex: 1;
}

.dialogue p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 16px;
  line-height: 1.6;
  font-style: italic;
}

.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
}

.tabs .el-button {
  padding: 10px 25px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #fff;
}

.tabs .el-button.active {
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-color: transparent;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.item-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 20px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.item-card:hover {
  background: rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.3);
}

.item-card.purchased {
  opacity: 0.7;
}

.item-card.can-afford:hover {
  border-color: rgba(103, 194, 58, 0.5);
}

.item-icon {
  font-size: 45px;
  margin-bottom: 15px;
}

.item-info h4 {
  color: #fff;
  font-size: 18px;
  margin-bottom: 8px;
}

.item-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  margin-bottom: 10px;
  line-height: 1.5;
}

.item-stats-shop {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 15px;
}

.item-stats-shop span {
  background: rgba(103, 194, 58, 0.2);
  padding: 3px 10px;
  border-radius: 8px;
  font-size: 12px;
  color: #67c23a;
}

.item-price {
  margin-bottom: 15px;
}

.item-price .affordable {
  color: #67c23a;
  font-weight: bold;
  font-size: 18px;
}

.item-price .unaffordable {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}

.item-action {
  text-align: center;
}

.item-action .el-button {
  width: 100%;
  padding: 10px;
  background: linear-gradient(135deg, #67c23a, #85ce61);
  border: none;
  color: #fff;
  font-weight: bold;
}

.item-action .el-button:disabled {
  background: rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.5);
}

.purchased-badge {
  display: inline-block;
  padding: 10px 20px;
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
  border-radius: 8px;
  font-weight: bold;
}

.purchase-history {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 25px;
}

.purchase-history h3 {
  color: #fff;
  margin-bottom: 20px;
}

.empty-history {
  text-align: center;
  padding: 30px;
}

.empty-history p {
  color: rgba(255, 255, 255, 0.5);
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 10px;
}

.history-icon {
  font-size: 28px;
}

.history-info {
  flex: 1;
}

.history-name {
  display: block;
  color: #fff;
  font-weight: bold;
}

.history-price {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

.history-time {
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
}
</style>