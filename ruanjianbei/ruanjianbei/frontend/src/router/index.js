import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/map',
    name: 'MapPage',
    component: () => import('../views/MapPage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/world/:id',
    name: 'WorldDetail',
    component: () => import('../views/WorldDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/learning/:worldId/:levelId',
    name: 'LearningPage',
    component: () => import('../views/LearningPage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/boss-battle',
    name: 'BossBattle',
    component: () => import('../views/BossBattle.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/skill-tree',
    name: 'SkillTree',
    component: () => import('../views/SkillTree.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/task-practice',
    name: 'TaskPractice',
    component: () => import('../views/TaskPractice.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/inventory',
    name: 'Inventory',
    component: () => import('../views/Inventory.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/shop',
    name: 'Shop',
    component: () => import('../views/Shop.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/qa',
    name: 'QA',
    component: () => import('../views/QA.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/world-map',
    name: 'WorldMap',
    component: () => import('../views/WorldMap.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/task-detail',
    name: 'TaskDetail',
    component: () => import('../views/TaskDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/exploration',
    name: 'ExplorationMap',
    component: () => import('../views/ExplorationMap.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/forest-battle',
    name: 'ForestBattle',
    component: () => import('../views/ForestBattle.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/forest-intro',
    name: 'ForestIntro',
    component: () => import('../views/ForestIntro.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/hero-select',
    name: 'HeroSelect',
    component: () => import('../views/HeroSelect.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/arena-battle',
    name: 'ArenaBattle',
    component: () => import('../views/ArenaBattle.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/game-arena',
    name: 'GameArena',
    component: () => import('../views/GameArena.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if ((to.name === 'Login' || to.name === 'Register') && token) {
    next('/')
  } else {
    next()
  }
})

export default router
