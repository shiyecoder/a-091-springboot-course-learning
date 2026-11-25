import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由配置
 * - /s/* 学生端路由 (顶部导航 B站风格)
 * - /* 管理端路由 (侧边栏后台风格)
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { title: '注册' }
  },
  // ============ 学生端 - B站风格顶部导航 ============
  {
    path: '/s',
    name: 'StudentLayout',
    component: () => import('@/views/layout/StudentLayout.vue'),
    redirect: '/s/home',
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('@/views/student/StudentHome.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'courses',
        name: 'StudentCourses',
        component: () => import('@/views/student/StudentCourses.vue'),
        meta: { title: '全部课程' }
      },
      {
        path: 'my-courses',
        name: 'MyCourses',
        component: () => import('@/views/student/MyCourses.vue'),
        meta: { title: '我的学习' }
      },
      {
        path: 'exams',
        name: 'ExamCenter',
        component: () => import('@/views/student/ExamCenter.vue'),
        meta: { title: '考试中心' }
      },
      {
        path: 'progress',
        name: 'StudentProgress',
        component: () => import('@/views/student/StudentProgress.vue'),
        meta: { title: '学习进度' }
      },
      {
        path: 'course/:id',
        name: 'CourseDetail',
        component: () => import('@/views/student/CourseDetail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: 'video/:id',
        name: 'VideoPlayer',
        component: () => import('@/views/student/VideoPlayer.vue'),
        meta: { title: '视频播放' }
      },
      {
        path: 'exercise/:chapterId',
        name: 'StudentExercise',
        component: () => import('@/views/student/StudentExercise.vue'),
        meta: { title: '章节练习' }
      },
      {
        path: 'exam/:id',
        name: 'StudentExam',
        component: () => import('@/views/student/StudentExam.vue'),
        meta: { title: '在线考试' }
      },
      {
        path: 'exam-records',
        name: 'StudentExamRecords',
        component: () => import('@/views/student/StudentExamRecords.vue'),
        meta: { title: '考试记录' }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  // ============ 管理端 - 侧边栏后台布局 ============
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页概览' }
      },
      // ======= 系统管理 =======
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('@/views/system/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('@/views/system/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'MenuManage',
        component: () => import('@/views/system/MenuManage.vue'),
        meta: { title: '菜单管理' }
      },
      // ======= 课程管理 =======
      {
        path: 'course-manage/category',
        name: 'CategoryManage',
        component: () => import('@/views/course/CategoryManage.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'course-manage/list',
        name: 'CourseManage',
        component: () => import('@/views/course/CourseManage.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'course-manage/chapter',
        name: 'ChapterManage',
        component: () => import('@/views/course/ChapterManage.vue'),
        meta: { title: '章节管理' }
      },
      {
        path: 'course-manage/video',
        name: 'VideoManage',
        component: () => import('@/views/course/VideoManage.vue'),
        meta: { title: '视频管理' }
      },
      // ======= 互动管理 =======
      {
        path: 'interaction/danmaku',
        name: 'DanmakuManage',
        component: () => import('@/views/interact/DanmakuManage.vue'),
        meta: { title: '弹幕管理' }
      },
      {
        path: 'interaction/quiz',
        name: 'VideoQuizManage',
        component: () => import('@/views/interact/VideoQuizManage.vue'),
        meta: { title: '视频测试题' }
      },
      // ======= 练习考试 =======
      {
        path: 'exam-manage/exercise',
        name: 'ExerciseManage',
        component: () => import('@/views/exam/ExerciseManage.vue'),
        meta: { title: '练习管理' }
      },
      {
        path: 'exam-manage/exam',
        name: 'ExamManage',
        component: () => import('@/views/exam/ExamManage.vue'),
        meta: { title: '考试管理' }
      },
      {
        path: 'exam-manage/question-bank',
        name: 'QuestionBankManage',
        component: () => import('@/views/exam/QuestionBankManage.vue'),
        meta: { title: '试题库' }
      },
      {
        path: 'exam-manage/grading',
        name: 'ExamGradingManage',
        component: () => import('@/views/exam/ExamGradingManage.vue'),
        meta: { title: '考试批改' }
      },
      // ======= 学习管理 =======
      {
        path: 'learning/progress',
        name: 'ProgressManage',
        component: () => import('@/views/learning/ProgressManage.vue'),
        meta: { title: '学习进度' }
      },
      {
        path: 'resource/lecture',
        name: 'LectureNoteManage',
        component: () => import('@/views/learning/LectureNoteManage.vue'),
        meta: { title: '讲义管理' }
      },
      {
        path: 'resource/experiment',
        name: 'ExperimentManage',
        component: () => import('@/views/learning/ExperimentManage.vue'),
        meta: { title: '实验资源' }
      },
      // ======= 个人中心 =======
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { title: '个人中心' }
      },
      // ======= 轮播图管理 =======
      {
        path: 'system/banner',
        name: 'BannerManage',
        component: () => import('@/views/system/BannerManage.vue'),
        meta: { title: '轮播图管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 登录校验 + 角色跳转
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  // 学生访问管理端根路径时重定向到学生端
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (userInfo.roleId === 3 && (to.path === '/' || to.path === '/dashboard')) {
    next('/s')
    return
  }
  next()
})

export default router
