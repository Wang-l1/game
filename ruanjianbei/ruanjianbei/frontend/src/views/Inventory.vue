<template>
  <div class="inventory-page">
    <div class="game-header">
      <el-button @click="$router.push('/map')">← 返回</el-button>
      <h2>🎒 背包</h2>
      <div class="gold-display">💰 {{ gold }} 金币</div>
    </div>

    <div class="inventory-container">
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
          @click="selectItem(item)"
        >
          <div class="item-icon">{{ item.icon }}</div>
          <div class="item-name">{{ item.name }}</div>
          <div v-if="item.quantity > 1" class="item-quantity">×{{ item.quantity }}</div>
        </div>

        <div v-if="currentItems.length === 0" class="empty-state">
          <span class="empty-icon">📦</span>
          <p>暂无物品</p>
        </div>
      </div>

      <div v-if="selectedItem" class="item-detail">
        <div class="detail-header">
          <span class="detail-icon">{{ selectedItem.icon }}</span>
          <div class="detail-info">
            <h3>{{ selectedItem.name }}</h3>
            <span class="item-type">{{ getItemTypeName(selectedItem.type) }}</span>
          </div>
        </div>
        
        <p class="item-description">{{ selectedItem.description }}</p>
        
        <div v-if="selectedItem.stats" class="item-stats">
          <h4>属性</h4>
          <div v-for="(value, key) in selectedItem.stats" :key="key" class="stat-item">
            <span>{{ getStatName(key) }}:</span>
            <span :class="value > 0 ? 'positive' : 'negative'">{{ value > 0 ? '+' : '' }}{{ value }}</span>
          </div>
        </div>

        <div class="item-actions">
          <el-button 
            v-if="selectedItem.type === 'equipment' && !selectedItem.equipped" 
            type="primary" 
            @click="equipItem(selectedItem)"
          >
            🎒 装备
          </el-button>
          <el-button 
            v-if="selectedItem.type === 'equipment' && selectedItem.equipped" 
            @click="unequipItem(selectedItem)"
          >
            📤 卸下
          </el-button>
          <el-button 
            v-if="selectedItem.type === 'consumable'" 
            type="success" 
            @click="useItem(selectedItem)"
          >
            💊 使用
          </el-button>
          <el-button 
            v-if="selectedItem.sellable" 
            type="danger" 
            @click="sellItem(selectedItem)"
          >
            💰 出售 ({{ selectedItem.sellPrice }}金币)
          </el-button>
        </div>
      </div>

      <div v-if="equippedItems.length > 0" class="equipment-section">
        <h3>🛡️ 当前装备</h3>
        <div class="equipment-grid">
          <div
            v-for="slot in equipmentSlots"
            :key="slot.id"
            class="equipment-slot"
          >
            <div class="slot-label">{{ slot.name }}</div>
            <div v-if="getEquippedItem(slot.id)" class="equipped-item">
              <span>{{ getEquippedItem(slot.id).icon }}</span>
              <span class="equipped-name">{{ getEquippedItem(slot.id).name }}</span>
            </div>
            <div v-else class="empty-slot">空</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const gold = ref(150)
const activeTab = ref('all')
const selectedItem = ref(null)

const tabs = [
  { id: 'all', name: '全部', icon: '📦' },
  { id: 'equipment', name: '装备', icon: '⚔️' },
  { id: 'consumable', name: '消耗品', icon: '💊' },
  { id: 'material', name: '材料', icon: '🔩' },
  { id: 'fragment', name: '碎片', icon: '💎' }
]

const equipmentSlots = [
  { id: 'weapon', name: '武器' },
  { id: 'armor', name: '护甲' },
  { id: 'accessory', name: '饰品' }
]

const items = ref([
  {
    id: 'var_staff',
    name: '变量法杖',
    icon: '🪄',
    type: 'equipment',
    slot: 'weapon',
    description: '蕴含变量力量的法杖，提升学习效率。',
    stats: { expBonus: 10 },
    equipped: false,
    sellable: true,
    sellPrice: 80,
    quantity: 1
  },
  {
    id: 'loop_amulet',
    name: '循环护符',
    icon: '📿',
    type: 'equipment',
    slot: 'accessory',
    description: '永恒循环的力量护符。',
    stats: { goldBonus: 15 },
    equipped: true,
    sellable: true,
    sellPrice: 120,
    quantity: 1
  },
  {
    id: 'func_cloak',
    name: '函数披风',
    icon: '🧥',
    type: 'equipment',
    slot: 'armor',
    description: '神秘的编程披风，提供知识防护。',
    stats: { hpBonus: 20 },
    equipped: false,
    sellable: true,
    sellPrice: 150,
    quantity: 1
  },
  {
    id: 'exp_potion',
    name: '经验药水',
    icon: '🧪',
    type: 'consumable',
    description: '使用后获得50点经验值。',
    effect: { exp: 50 },
    sellable: true,
    sellPrice: 30,
    quantity: 3
  },
  {
    id: 'gold_coin',
    name: '金币袋',
    icon: '💰',
    type: 'consumable',
    description: '打开获得100金币。',
    effect: { gold: 100 },
    sellable: false,
    quantity: 2
  },
  {
    id: 'var_fragment',
    name: '变量碎片',
    icon: '💠',
    type: 'fragment',
    description: '构成变量之力的神秘碎片。',
    sellable: true,
    sellPrice: 10,
    quantity: 5
  },
  {
    id: 'loop_fragment',
    name: '循环碎片',
    icon: '🔄',
    type: 'fragment',
    description: '蕴含循环能量的碎片。',
    sellable: true,
    sellPrice: 15,
    quantity: 3
  },
  {
    id: 'func_fragment',
    name: '函数碎片',
    icon: '⚙️',
    type: 'fragment',
    description: '程序之魂的碎片。',
    sellable: true,
    sellPrice: 15,
    quantity: 2
  },
  {
    id: 'python_crystal',
    name: 'Python水晶',
    icon: '💎',
    type: 'material',
    description: '稀有的编程能量水晶。',
    sellable: true,
    sellPrice: 50,
    quantity: 1
  },
  {
    id: 'code_scroll',
    name: '代码卷轴',
    icon: '📜',
    type: 'consumable',
    description: '使用后随机获得一个技能提示。',
    sellable: true,
    sellPrice: 25,
    quantity: 4
  }
])

const currentItems = computed(() => {
  if (activeTab.value === 'all') return items.value
  return items.value.filter(item => item.type === activeTab.value)
})

const equippedItems = computed(() => {
  return items.value.filter(item => item.equipped)
})

function getItemTypeName(type) {
  const types = {
    equipment: '装备',
    consumable: '消耗品',
    material: '材料',
    fragment: '碎片'
  }
  return types[type] || type
}

function getStatName(key) {
  const names = {
    expBonus: '经验加成',
    goldBonus: '金币加成',
    hpBonus: '生命值',
    attack: '攻击力',
    defense: '防御力'
  }
  return names[key] || key
}

function getEquippedItem(slotId) {
  return items.value.find(item => item.equipped && item.slot === slotId)
}

function selectItem(item) {
  selectedItem.value = item
}

function equipItem(item) {
  const currentlyEquipped = items.value.find(i => i.slot === item.slot && i.equipped)
  if (currentlyEquipped) {
    currentlyEquipped.equipped = false
  }
  item.equipped = true
  ElNotification.success(`已装备 ${item.name}`)
}

function unequipItem(item) {
  item.equipped = false
  ElNotification.info(`已卸下 ${item.name}`)
}

function useItem(item) {
  if (item.effect) {
    if (item.effect.exp) {
      ElNotification.success(`获得 ${item.effect.exp} 经验值！`)
    }
    if (item.effect.gold) {
      gold.value += item.effect.gold
      ElNotification.success(`获得 ${item.effect.gold} 金币！`)
    }
  }
  
  item.quantity--
  if (item.quantity <= 0) {
    const index = items.value.findIndex(i => i.id === item.id)
    if (index > -1) {
      items.value.splice(index, 1)
    }
  }
  
  if (selectedItem.value.id === item.id) {
    selectedItem.value = null
  }
}

function sellItem(item) {
  ElMessageBox.confirm(`确定要出售 ${item.name} 吗？售价: ${item.sellPrice} 金币`, '确认出售', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    gold.value += item.sellPrice
    item.quantity--
    if (item.quantity <= 0) {
      const index = items.value.findIndex(i => i.id === item.id)
      if (index > -1) {
        items.value.splice(index, 1)
      }
    }
    selectedItem.value = null
    ElNotification.success(`出售成功！获得 ${item.sellPrice} 金币`)
  }).catch(() => {})
}
</script>

<style scoped>
.inventory-page {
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

.inventory-container {
  max-width: 1200px;
  margin: 0 auto;
}

.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.tabs .el-button {
  padding: 10px 20px;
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
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 15px;
  margin-bottom: 30px;
}

.item-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 15px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  position: relative;
}

.item-card:hover {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
  transform: translateY(-3px);
}

.item-icon {
  font-size: 36px;
  margin-bottom: 8px;
}

.item-name {
  color: #fff;
  font-size: 13px;
  font-weight: bold;
}

.item-quantity {
  position: absolute;
  top: 5px;
  right: 5px;
  background: rgba(245, 108, 108, 0.8);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  color: #fff;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 40px;
}

.empty-icon {
  font-size: 60px;
  display: block;
  margin-bottom: 15px;
}

.empty-state p {
  color: rgba(255, 255, 255, 0.5);
}

.item-detail {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 25px;
  margin-bottom: 30px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 15px;
}

.detail-icon {
  font-size: 50px;
}

.detail-info h3 {
  color: #fff;
  font-size: 20px;
  margin-bottom: 5px;
}

.item-type {
  background: rgba(102, 126, 234, 0.2);
  padding: 3px 12px;
  border-radius: 10px;
  font-size: 12px;
  color: #667eea;
}

.item-description {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin-bottom: 20px;
}

.item-stats {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 10px;
  padding: 15px;
  margin-bottom: 20px;
}

.item-stats h4 {
  color: #fff;
  margin-bottom: 10px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-item .positive {
  color: #67c23a;
}

.stat-item .negative {
  color: #f56c6c;
}

.item-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.equipment-section {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 25px;
}

.equipment-section h3 {
  color: #fff;
  margin-bottom: 20px;
}

.equipment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.equipment-slot {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.slot-label {
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
  margin-bottom: 15px;
}

.equipped-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.equipped-item span:first-child {
  font-size: 40px;
}

.equipped-name {
  color: #67c23a;
  font-weight: bold;
  font-size: 14px;
}

.empty-slot {
  color: rgba(255, 255, 255, 0.3);
  font-size: 14px;
  padding: 20px;
}
</style>