import { createWebHistory, createRouter } from 'vue-router'

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * meta : {
    noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'                // 设置该路由的图标
    breadcrumb: false               // 如果设置为false，则不会在breadcrumb面包屑中显示
  }
 */

// 公共路由
export const constantRoutes = [
  {
    path: '/redirect',
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue')
      }
    ]
  },
  // 学生端登录页面（独立，不使用布局）
  {
    path: '/student/login',
    component: () => import('@/views/student/login'),
    name: 'StudentLogin',
    meta: { title: '学生登录' },
    hidden: true
  },
  {
    path: '/student/register',
    component: () => import('@/views/student/register'),
    name: 'StudentRegister',
    meta: { title: '学生注册' },
    hidden: true
  },
  {
    path: '/student/forgetPassword',
    component: () => import('@/views/student/forgetPassword'),
    name: 'ForgetPassword',
    meta: { title: '找回密码' },
    hidden: true
  },
  // 学生端路由（需要登录后访问）
  {
    path: '/student',
    component: () => import('@/views/student/layout.vue'),
    hidden: true,
    children: [
      {
        path: 'home',
        component: () => import('@/views/student/home'),
        name: 'StudentHome',
        meta: { title: '座位预约' }
      },
      {
        path: 'myReservations',
        component: () => import('@/views/student/myReservations'),
        name: 'MyReservations',
        meta: { title: '我的预约' }
      },
      {
        path: 'reservation/success',
        component: () => import('@/views/student/reservationSuccess'),
        name: 'ReservationSuccess',
        meta: { title: '预约成功' }
      },
      {
        path: 'attendance',
        component: () => import('@/views/student/attendance'),
        name: 'Attendance',
        meta: { title: '签到与签退' }
      },
      {
        path: 'profile',
        component: () => import('@/views/student/profile'),
        name: 'Profile',
        meta: { title: '个人中心' }
      },
      {
        path: 'notificationCenter',
        component: () => import('@/views/student/notificationCenter.vue'),
        name: 'NotificationCenter',
        meta: { title: '消息中心' }
      }
    ]
  },
  // 管理员端路由
  {
    path: '/admin/login',
    component: () => import('@/views/admin/login'),
    name: 'AdminLogin',
    meta: { title: '管理员登录' },
    hidden: true
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/layout.vue'),
    name: 'AdminLayout',
    meta: { title: '管理后台' },
    hidden: true,
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        name: 'AdminDashboard',
        meta: { title: '管理控制台' }
      },
      {
        path: 'roomManage',
        component: () => import('@/views/admin/roomManage'),
        name: 'RoomManage',
        meta: { title: '自习室管理' }
      },
      {
        path: 'seatManage',
        component: () => import('@/views/admin/seatManage'),
        name: 'SeatManage',
        meta: { title: '座位管理' }
      },
      {
        path: 'userManage',
        component: () => import('@/views/admin/userManage'),
        name: 'AdminUserManage',
        meta: { title: '用户管理' }
      },
      {
        path: 'reservationManage',
        component: () => import('@/views/admin/reservationManage'),
        name: 'AdminReservation',
        meta: { title: '预约管理' }
      },
      {
        path: 'statistics',
        component: () => import('@/views/admin/statistics'),
        name: 'AdminStatistics',
        meta: { title: '统计分析' }
      },
      {
        path: 'ratingManage',
        component: () => import('@/views/admin/ratingManage.vue'),
        name: 'AdminRatingManage',
        meta: { title: '评价管理' }
      },
      {
        path: 'sendNotification',
        component: () => import('@/views/admin/sendNotification.vue'),
        name: 'AdminSendNotification',
        meta: { title: '发送通知' }
      },
      {
        path: 'systemSetting',
        component: () => import('@/views/admin/systemSetting'),
        name: 'AdminSystemSetting',
        meta: { title: '系统设置' }
      }
    ]
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import('@/views/error/404'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401'),
    hidden: true
  },
  {
    path: '',
    redirect: '/student/login'
  }
]

// 动态路由，本项目不使用
export const dynamicRoutes = []

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  },
})

export default router
