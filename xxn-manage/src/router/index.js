import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '@/views/login/LoginView.vue'
import UserManagement from '@/views/user/UserManagement.vue'
import CarouselManagement from '@/views/carousel/CarouselManagement.vue'
import WallpaperManagement from '@/views/wallpaper/WallpaperManagement.vue'
import NewsManagement from '@/views/news/NewsManagement.vue'
import WallpaperCategoryManagement from '@/views/wallpaperCategory/WallpaperCategoryManagement.vue'
import DashboardView from '@/views/dashboard/DashboardView.vue'
import App from '@/App.vue'
import AdminLayout from '@/views/AdminLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login' // 默认重定向到登录页
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
   {
      path: '/admin',
      name: 'admin',
      component: AdminLayout, // 将 AdminLayout.vue 作为 /admin 路由的组件
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: DashboardView
        },
        {
          path: 'users',
          name: 'users',
          component: UserManagement
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('@/views/user/ProfileView.vue')
        },
        {
          path: 'carousels',
          name: 'carousels',
          component: CarouselManagement
        },
        {
          path: 'wallpapers',
          name: 'wallpapers',
          component: WallpaperManagement
        },
        {
          path: 'news-management',
          name: 'news-management',
          component: NewsManagement
        },
        {
          path: 'wallpaper-category',
          name: 'wallpaper-category',
          component: WallpaperCategoryManagement
        }
      ]
    }
  ]
})

export default router