import request from '@/utils/request'

/** 登录 */
export function login(data) {
  return request.post('/api/auth/login', data)
}
/** 注册 */
export function register(data) {
  return request.post('/api/auth/register', data)
}

// ========= 用户管理 =========
export function getUserList(params) {
  return request.get('/api/user/list', { params })
}
export function addUser(data) {
  return request.post('/api/user', data)
}
export function updateUser(data) {
  return request.put('/api/user', data)
}
export function deleteUser(id) {
  return request.delete(`/api/user/${id}`)
}
export function getUserProfile() {
  return request.get('/api/user/info')
}
export function updateProfile(data) {
  return request.put('/api/user/profile', data)
}
export function updatePassword(data) {
  return request.put('/api/user/password', data)
}

// ========= 角色管理 =========
export function getRoleList(params) {
  return request.get('/api/role/list', { params })
}
export function getAllRoles() {
  return request.get('/api/role/all')
}
export function addRole(data) {
  return request.post('/api/role', data)
}
export function updateRole(data) {
  return request.put('/api/role', data)
}
export function deleteRole(id) {
  return request.delete(`/api/role/${id}`)
}
export function assignMenus(roleId, menuIds) {
  return request.post(`/api/role/${roleId}/menus`, { menuIds })
}
export function getRoleMenuIds(roleId) {
  return request.get(`/api/role/${roleId}/menus`)
}

// ========= 菜单管理 =========
export function getMenuTree() {
  return request.get('/api/menu/list')
}
export function getMenuNav() {
  return request.get('/api/menu/nav')
}
export function addMenu(data) {
  return request.post('/api/menu', data)
}
export function updateMenu(data) {
  return request.put('/api/menu', data)
}
export function deleteMenu(id) {
  return request.delete(`/api/menu/${id}`)
}

// ========= 分类管理 =========
export function getCategoryList(params) {
  return request.get('/api/category/list', { params })
}
export function getAllCategories() {
  return request.get('/api/category/all')
}
export function addCategory(data) {
  return request.post('/api/category', data)
}
export function updateCategory(data) {
  return request.put('/api/category', data)
}
export function deleteCategory(id) {
  return request.delete(`/api/category/${id}`)
}

// ========= 课程管理 =========
export function getCourseList(params) {
  return request.get('/api/course/list', { params })
}
export function getCourseById(id) {
  return request.get(`/api/course/${id}`)
}
export function addCourse(data) {
  return request.post('/api/course', data)
}
export function updateCourse(data) {
  return request.put('/api/course', data)
}
export function deleteCourse(id) {
  return request.delete(`/api/course/${id}`)
}

// ========= 章节管理 =========
export function getChapterList(params) {
  return request.get('/api/chapter/list', { params })
}
export function getChaptersByCourse(courseId) {
  return request.get(`/api/chapter/course/${courseId}`)
}
export function addChapter(data) {
  return request.post('/api/chapter', data)
}
export function updateChapter(data) {
  return request.put('/api/chapter', data)
}
export function deleteChapter(id) {
  return request.delete(`/api/chapter/${id}`)
}

// ========= 视频管理 =========
export function getVideoList(params) {
  return request.get('/api/video/list', { params })
}
export function getVideoById(id) {
  return request.get(`/api/video/${id}`)
}
export function getVideosByChapter(chapterId) {
  return request.get(`/api/video/chapter/${chapterId}`)
}
export function getAllVideos() {
  return request.get('/api/video/all')
}
export function addVideo(data) {
  return request.post('/api/video', data)
}
export function updateVideo(data) {
  return request.put('/api/video', data)
}
export function deleteVideo(id) {
  return request.delete(`/api/video/${id}`)
}

// ========= 弹幕管理 =========
export function getDanmakuList(params) {
  return request.get('/api/danmaku/list', { params })
}
export function getDanmakuByVideo(videoId) {
  return request.get(`/api/danmaku/video/${videoId}`)
}
export function addDanmaku(data) {
  return request.post('/api/danmaku', data)
}
export function deleteDanmaku(id) {
  return request.delete(`/api/danmaku/${id}`)
}
export function batchDeleteDanmaku(ids) {
  return request.delete('/api/danmaku/batch', { data: ids })
}

// ========= 视频测试题 =========
export function getVideoQuizList(params) {
  return request.get('/api/videoQuiz/list', { params })
}
export function getVideoQuizByVideo(videoId) {
  return request.get(`/api/videoQuiz/video/${videoId}`)
}
export function addVideoQuiz(data) {
  return request.post('/api/videoQuiz', data)
}
export function updateVideoQuiz(data) {
  return request.put('/api/videoQuiz', data)
}
export function deleteVideoQuiz(id) {
  return request.delete(`/api/videoQuiz/${id}`)
}
export function submitQuizAnswer(data) {
  return request.post('/api/videoQuiz/answer', data)
}
export function getQuizAnswerLogList(params) {
  return request.get('/api/videoQuiz/answerLog/list', { params })
}

// ========= 练习管理 =========
export function getExerciseList(params) {
  return request.get('/api/exercise/list', { params })
}
export function getExercisesByChapter(chapterId) {
  return request.get(`/api/exercise/chapter/${chapterId}`)
}
export function addExercise(data) {
  return request.post('/api/exercise', data)
}
export function updateExercise(data) {
  return request.put('/api/exercise', data)
}
export function deleteExercise(id) {
  return request.delete(`/api/exercise/${id}`)
}
export function submitExercise(data) {
  return request.post('/api/exercise/submit', data)
}
export function getExerciseRecordList(params) {
  return request.get('/api/exercise/record/list', { params })
}

// ========= 考试管理 =========
export function getExamList(params) {
  return request.get('/api/exam/list', { params })
}
export function getExamById(id) {
  return request.get(`/api/exam/${id}`)
}
export function getExamsByCourse(courseId) {
  return request.get(`/api/exam/course/${courseId}`)
}
export function addExam(data) {
  return request.post('/api/exam', data)
}
export function updateExam(data) {
  return request.put('/api/exam', data)
}
export function deleteExam(id) {
  return request.delete(`/api/exam/${id}`)
}
// 考试题目
export function getExamQuestionList(params) {
  return request.get('/api/exam/question/list', { params })
}
export function getExamQuestionsByExam(examId) {
  return request.get(`/api/exam/question/exam/${examId}`)
}
export function addExamQuestion(data) {
  return request.post('/api/exam/question', data)
}
export function updateExamQuestion(data) {
  return request.put('/api/exam/question', data)
}
export function deleteExamQuestion(id) {
  return request.delete(`/api/exam/question/${id}`)
}
// 考试记录
export function getExamRecordList(params) {
  return request.get('/api/exam/record/list', { params })
}
export function submitExam(data) {
  return request.post('/api/exam/submit', data)
}
export function getExamRecordById(id) {
  return request.get(`/api/exam/record/${id}`)
}
export function reviewExamRecord(data) {
  return request.post('/api/exam/record/review', data)
}

// ========= 学习进度 =========
export function getProgressList(params) {
  return request.get('/api/progress/list', { params })
}
export function getMyProgress(courseId) {
  return request.get('/api/progress/my', { params: { courseId } })
}
export function updateProgress(data) {
  return request.post('/api/progress/update', data)
}
export function deleteProgress(id) {
  return request.delete(`/api/progress/${id}`)
}
export function getCourseSummary(params) {
  return request.get('/api/progress/course-summary', { params })
}

// ========= 讲义管理 =========
export function getLectureNoteList(params) {
  return request.get('/api/lectureNote/list', { params })
}
export function getLectureNotesByChapter(chapterId) {
  return request.get(`/api/lectureNote/chapter/${chapterId}`)
}
export function addLectureNote(data) {
  return request.post('/api/lectureNote', data)
}
export function updateLectureNote(data) {
  return request.put('/api/lectureNote', data)
}
export function deleteLectureNote(id) {
  return request.delete(`/api/lectureNote/${id}`)
}

// ========= 实验资源 =========
export function getExperimentList(params) {
  return request.get('/api/experiment/list', { params })
}
export function getExperimentsByChapter(chapterId) {
  return request.get(`/api/experiment/chapter/${chapterId}`)
}
export function addExperiment(data) {
  return request.post('/api/experiment', data)
}
export function updateExperiment(data) {
  return request.put('/api/experiment', data)
}
export function deleteExperiment(id) {
  return request.delete(`/api/experiment/${id}`)
}

// ========= 选课 =========
export function enrollCourse(courseId) {
  return request.post(`/api/enrollment/${courseId}`)
}
export function cancelEnrollment(courseId) {
  return request.delete(`/api/enrollment/${courseId}`)
}
export function getMyEnrollments() {
  return request.get('/api/enrollment/my')
}
export function checkEnrollment(courseId) {
  return request.get(`/api/enrollment/check/${courseId}`)
}

// ========= 仪表盘 =========
export function getDashboardOverview() {
  return request.get('/api/dashboard/overview')
}
export function getCourseByCategory() {
  return request.get('/api/dashboard/courseByCategory')
}
export function getUserByRole() {
  return request.get('/api/dashboard/userByRole')
}
export function getLearningTrend() {
  return request.get('/api/dashboard/learningTrend')
}
export function getCourseEnrollmentTop() {
  return request.get('/api/dashboard/courseEnrollmentTop')
}
export function getExamScoreDistribution() {
  return request.get('/api/dashboard/examScoreDistribution')
}
export function getDanmakuHourly() {
  return request.get('/api/dashboard/danmakuHourly')
}
export function getVideoCountByCourse() {
  return request.get('/api/dashboard/videoCountByCourse')
}

// ========= 轮播图管理 =========
export function getBannerList(params) {
  return request.get('/api/banner/list', { params })
}
export function getBannerPublic() {
  return request.get('/api/banner/public')
}
export function addBanner(data) {
  return request.post('/api/banner', data)
}
export function updateBanner(data) {
  return request.put('/api/banner', data)
}
export function deleteBanner(id) {
  return request.delete(`/api/banner/${id}`)
}

// ========= 试题库 =========
export function getQuestionBankList(params) {
  return request.get('/api/questionBank/list', { params })
}
export function addQuestionBank(data) {
  return request.post('/api/questionBank', data)
}
export function updateQuestionBank(data) {
  return request.put('/api/questionBank', data)
}
export function deleteQuestionBank(id) {
  return request.delete(`/api/questionBank/${id}`)
}
export function importQuestionBank(data) {
  return request.post('/api/questionBank/import', data)
}
export function randomPickQuestions(data) {
  return request.post('/api/questionBank/random', data)
}
