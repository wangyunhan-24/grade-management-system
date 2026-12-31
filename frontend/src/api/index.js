import request from './request'

/* ---------- 登录与账号 ---------- */
export const login = (data) => request.post('/auth/login', data)
export const logout = () => request.post('/auth/logout')
export const getCurrentUser = () => request.get('/auth/info')
export const changePassword = (data) => request.put('/auth/password', data)

/* ---------- 基础数据 ---------- */
export const getDepartments = () => request.get('/basic/departments')
export const saveDepartment = (data) =>
  data.id ? request.put('/basic/departments', data) : request.post('/basic/departments', data)
export const deleteDepartment = (id) => request.delete(`/basic/departments/${id}`)

export const getMajors = () => request.get('/basic/majors')
export const saveMajor = (data) =>
  data.id ? request.put('/basic/majors', data) : request.post('/basic/majors', data)
export const deleteMajor = (id) => request.delete(`/basic/majors/${id}`)

export const getClasses = (params) => request.get('/basic/classes', { params })
export const saveClazz = (data) =>
  data.id ? request.put('/basic/classes', data) : request.post('/basic/classes', data)
export const deleteClazz = (id) => request.delete(`/basic/classes/${id}`)

/* ---------- 学生 ---------- */
export const getStudents = (params) => request.get('/students', { params })
export const saveStudent = (data) =>
  data.id ? request.put('/students', data) : request.post('/students', data)
export const deleteStudent = (id) => request.delete(`/students/${id}`)
export const getStudentsByClazz = (clazzId) => request.get(`/students/clazz/${clazzId}`)

/* ---------- 教师 ---------- */
export const getTeachers = (params) => request.get('/teachers', { params })
export const getAllTeachers = () => request.get('/teachers/all')
export const saveTeacher = (data) =>
  data.id ? request.put('/teachers', data) : request.post('/teachers', data)
export const deleteTeacher = (id) => request.delete(`/teachers/${id}`)

/* ---------- 课程 ---------- */
export const getCourses = (params) => request.get('/courses', { params })
export const getAllCourses = () => request.get('/courses/all')
export const saveCourse = (data) =>
  data.id ? request.put('/courses', data) : request.post('/courses', data)
export const deleteCourse = (id) => request.delete(`/courses/${id}`)

/* ---------- 开课 ---------- */
export const getOfferings = (params) => request.get('/offerings', { params })
export const getOffering = (id) => request.get(`/offerings/${id}`)
export const createOffering = (data) => request.post('/offerings', data)
export const deleteOffering = (id) => request.delete(`/offerings/${id}`)
export const reopenOffering = (id) => request.post(`/offerings/${id}/reopen`)
export const getSemesters = () => request.get('/offerings/semesters')

/* ---------- 成绩 ---------- */
export const getScoresByOffering = (offeringId) => request.get(`/scores/offering/${offeringId}`)
export const saveScores = (data) => request.post('/scores/batch', data)
export const submitScores = (offeringId) => request.post(`/scores/offering/${offeringId}/submit`)
export const getMyScores = (params) => request.get('/scores/my', { params })
export const getMyStat = () => request.get('/scores/my/stat')

/* ---------- 统计 ---------- */
export const getOverview = () => request.get('/stat/overview')
export const getOfferingStat = (offeringId) => request.get(`/stat/offering/${offeringId}`)
export const getClassRank = (params) => request.get('/stat/class-rank', { params })
export const getMajorRank = (params) => request.get('/stat/major-rank', { params })
