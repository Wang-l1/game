import { defineStore } from 'pinia'

export const useGameStore = defineStore('game', {
  state: () => ({
    playerLevel: 1,
    experience: 0,
    gold: 100,
    completedTasks: [],
    unlockedNodes: ['village', 'variable', 'condition', 'loop'],
    inventory: [
      { id: 'var_staff', name: '变量法杖', type: 'weapon', icon: '🪄', equipped: false },
      { id: 'gold_potion', name: '金币药水', type: 'consumable', icon: '💰', quantity: 3 }
    ],
    // AI伴侣状态
    currentWorldId: null,
    currentWorldName: '',
    playerTier: 'basic',       // 'basic' | 'advanced'（经验>=500升为advanced）
    recentErrors: [],           // 最近5条错题 [{question, answer, topic}]
    storyCache: {},             // {worldId_basic: text, worldId_advanced: text}
    hasNewAiTip: false,         // 红点标记
  }),

  actions: {
    addExp(amount) {
      this.experience += amount
      this.checkLevelUp()
      if (this.experience >= 500) this.playerTier = 'advanced'
    },
    addGold(amount) {
      this.gold += amount
    },
    checkLevelUp() {
      const expNeeded = this.playerLevel * 100
      if (this.experience >= expNeeded) {
        this.playerLevel++
        this.experience -= expNeeded
      }
    },
    completeTask(taskId, nodeId) {
      if (!this.completedTasks.includes(taskId)) {
        this.completedTasks.push(taskId)
        this.unlockNextNode(nodeId)
      }
    },
    unlockNextNode(nodeId) {
      const nodeOrder = ['village', 'variable', 'condition', 'loop', 'function', 'list', 'boss']
      const idx = nodeOrder.indexOf(nodeId)
      if (idx < nodeOrder.length - 1) {
        const next = nodeOrder[idx + 1]
        if (!this.unlockedNodes.includes(next)) this.unlockedNodes.push(next)
      }
    },
    addError(errorInfo) {
      this.recentErrors.unshift(errorInfo)
      if (this.recentErrors.length > 5) this.recentErrors.pop()
      this.hasNewAiTip = true
    },
    setCurrentWorld(id, name) {
      this.currentWorldId = id
      this.currentWorldName = name
      this.hasNewAiTip = true
    },
    setStoryCache(key, text) {
      this.storyCache[key] = text
    },
    clearAiTip() {
      this.hasNewAiTip = false
    },
    isTaskCompleted: (state) => (taskId) => state.completedTasks.includes(taskId),
    isNodeUnlocked: (state) => (nodeId) => state.unlockedNodes.includes(nodeId),
  },

  persist: true,
})

// 兼容旧版 composable 调用方式
export function useGameStore_legacy() {
  return useGameStore()
}

export default useGameStore
