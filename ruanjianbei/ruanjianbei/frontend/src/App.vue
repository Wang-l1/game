<template>
  <div class="game-app">
    <router-view />
    <AiAssistant v-if="showAiAssistant" ref="aiRef" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AiAssistant from './components/AiAssistant.vue'

const route = useRoute()
const showAiAssistant = computed(() => {
  const hideRoutes = ['/login', '/register']
  return !hideRoutes.includes(route.path)
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Microsoft YaHei', sans-serif;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  min-height: 100vh;
}

.game-app {
  min-height: 100vh;
}
</style>
