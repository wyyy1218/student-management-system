import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'enrollment',
        name: 'Enrollment',
        component: () => import('@/views/Enrollment.vue'),
        meta: { title: '选课管理', roles: ['student'] }
      },
      {
        path: 'student-grades',
        name: 'StudentGrades',
        component: () => import('@/views/StudentGrades.vue'),
        meta: { title: '我的成绩', roles: ['student'] }
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('@/views/Students.vue'),
        meta: { title: '学生管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'courses',
        name: 'Courses',
        component: () => import('@/views/Courses.vue'),
        meta: { title: '课程管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'classes',
        name: 'Classes',
        component: () => import('@/views/Classes.vue'),
        meta: { title: '班级管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'grades',
        name: 'Grades',
        component: () => import('@/views/Grades.vue'),
        meta: { title: '成绩管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'grade-statistics',
        name: 'GradeStatistics',
        component: () => import('@/views/GradeStatistics.vue'),
        meta: { title: '成绩统计', roles: ['admin', 'teacher'] }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('@/views/Attendance.vue'),
        meta: { title: '考勤管理' }
      },
      {
        path: 'attendance-statistics',
        name: 'AttendanceStatistics',
        component: () => import('@/views/AttendanceStatistics.vue'),
        meta: { title: '考勤统计', roles: ['admin', 'teacher'] }
      },
      {
        path: 'leave',
        name: 'Leave',
        component: () => import('@/views/LeaveApplications.vue'),
        meta: { title: '请假管理' }
      },
      {
        path: 'reward',
        name: 'Reward',
        component: () => import('@/views/RewardPunishments.vue'),
        meta: { title: '奖励处分管理' }
      },
      {
        path: 'parents',
        name: 'Parents',
        component: () => import('@/views/Parents.vue'),
        meta: { title: '家长管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'parent-relation',
        name: 'ParentRelation',
        component: () => import('@/views/ParentRelation.vue'),
        meta: { title: '学生-家长关联管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: { title: '用户管理', roles: ['admin'] }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/Notifications.vue'),
        meta: { title: '通知管理', roles: ['admin', 'teacher'] }
      },
      {
        path: 'parent-dashboard',
        name: 'ParentDashboard',
        component: () => import('@/views/ParentDashboard.vue'),
        meta: { title: '仪表盘', roles: ['parent'] }
      },
      {
        path: 'parent-student',
        name: 'ParentStudentInfo',
        component: () => import('@/views/ParentStudentInfo.vue'),
        meta: { title: '学生信息', roles: ['parent'] }
      },
      {
        path: 'parent-grades',
        name: 'ParentGrades',
        component: () => import('@/views/ParentGrades.vue'),
        meta: { title: '成绩查询', roles: ['parent'] }
      },
      {
        path: 'parent-attendance',
        name: 'ParentAttendance',
        component: () => import('@/views/ParentAttendance.vue'),
        meta: { title: '考勤记录', roles: ['parent'] }
      },
      {
        path: 'parent-rewards',
        name: 'ParentRewards',
        component: () => import('@/views/ParentRewards.vue'),
        meta: { title: '奖励处分', roles: ['parent'] }
      },
      {
        path: 'parent-notifications',
        name: 'ParentNotifications',
        component: () => import('@/views/ParentNotifications.vue'),
        meta: { title: '我的通知', roles: ['parent'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
  } else if (to.path === '/login' && userStore.token) {
    next('/')
  } else {
    // 检查角色权限
    if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
      next('/dashboard')
    } else {
      next()
    }
  }
})

export default router

