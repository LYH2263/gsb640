import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/common/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../views/common/Forbidden.vue'),
    meta: { requiresAuth: false }
  },
  // 学生端路由
  {
    path: '/student',
    component: () => import('../views/student/Layout.vue'),
    meta: { requiresAuth: true, role: 'student' },
    children: [
      {
        path: '',
        redirect: '/student/home'
      },
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('../views/student/Home.vue')
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('../views/common/Profile.vue')
      },
      {
        path: 'practice',
        name: 'StudentPractice',
        component: () => import('../views/student/Practice.vue')
      },
      {
        path: 'wrong-questions',
        name: 'WrongQuestions',
        component: () => import('../views/student/WrongQuestions.vue')
      },
      {
        path: 'exams',
        name: 'StudentExams',
        component: () => import('../views/student/ExamList.vue')
      },
      {
        path: 'exam/:examId/:recordId',
        name: 'TakeExam',
        component: () => import('../views/student/TakeExam.vue')
      },
      {
        path: 'exam-result/:recordId',
        name: 'ExamResult',
        component: () => import('../views/student/ExamResult.vue')
      },
      {
        path: 'exam-records',
        name: 'StudentExamRecords',
        component: () => import('../views/student/ExamRecords.vue')
      },
      {
        path: 'discussions',
        name: 'StudentDiscussions',
        component: () => import('../views/common/DiscussionList.vue')
      },
      {
        path: 'discussion/:id',
        name: 'StudentDiscussionDetail',
        component: () => import('../views/common/DiscussionDetail.vue')
      },
      {
        path: 'resources',
        name: 'StudentResources',
        component: () => import('../views/common/ResourceList.vue')
      }
    ]
  },
  // 教师端路由
  {
    path: '/teacher',
    component: () => import('../views/teacher/Layout.vue'),
    meta: { requiresAuth: true, role: 'teacher' },
    children: [
      {
        path: '',
        redirect: '/teacher/home'
      },
      {
        path: 'home',
        name: 'TeacherHome',
        component: () => import('../views/teacher/Home.vue')
      },
      {
        path: 'profile',
        name: 'TeacherProfile',
        component: () => import('../views/common/Profile.vue')
      },
      {
        path: 'questions',
        name: 'QuestionManage',
        component: () => import('../views/teacher/QuestionManage.vue')
      },
      {
        path: 'exams',
        name: 'ExamManage',
        component: () => import('../views/teacher/ExamManage.vue')
      },
      {
        path: 'exam/:id/statistics',
        name: 'ExamStatistics',
        component: () => import('../views/teacher/ExamStatistics.vue')
      },
      {
        path: 'discussions',
        name: 'TeacherDiscussions',
        component: () => import('../views/common/DiscussionList.vue')
      },
      {
        path: 'discussion/:id',
        name: 'TeacherDiscussionDetail',
        component: () => import('../views/common/DiscussionDetail.vue')
      },
      {
        path: 'resources',
        name: 'ResourceManage',
        component: () => import('../views/teacher/ResourceManage.vue')
      }
    ]
  },
  // 管理员端路由
  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      {
        path: '',
        redirect: '/admin/home'
      },
      {
        path: 'home',
        name: 'AdminHome',
        component: () => import('../views/admin/Home.vue')
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('../views/common/Profile.vue')
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('../views/admin/UserManage.vue')
      },
      {
        path: 'subjects',
        name: 'SubjectManage',
        component: () => import('../views/admin/SubjectManage.vue')
      }
    ]
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0, left: 0 }
  }
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
    return
  }
  
  if (to.path === '/login' && token) {
    const roleCode = userInfo.roleCode
    if (roleCode === 'student') {
      next('/student/home')
    } else if (roleCode === 'teacher') {
      next('/teacher/home')
    } else if (roleCode === 'admin') {
      next('/admin/home')
    } else {
      next()
    }
    return
  }
  
  if (to.meta.role && userInfo.roleCode !== to.meta.role) {
    next('/403')
    return
  }
  
  next()
})

export default router
