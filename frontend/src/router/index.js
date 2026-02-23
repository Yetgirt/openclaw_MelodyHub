import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/Search.vue')
  },
  {
    path: '/playlist/:id',
    name: 'PlaylistDetail',
    component: () => import('@/views/PlaylistDetail.vue')
  },
  {
    path: '/my/liked',
    name: 'Liked',
    component: () => import('@/views/Liked.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my/playlists',
    name: 'MyPlaylists',
    component: () => import('@/views/MyPlaylists.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my/playlists/:id/edit',
    name: 'EditPlaylist',
    component: () => import('@/views/EditPlaylist.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
