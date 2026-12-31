<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-select v-model="query.semester" placeholder="全部学期" clearable style="width: 170px" @change="search">
        <el-option v-for="s in semesters" :key="s" :label="s" :value="s" />
      </el-select>
      <el-select v-model="query.clazzId" placeholder="全部班级" clearable filterable style="width: 180px" @change="search">
        <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="课程或教师" clearable style="width: 180px" @keyup.enter="search" />
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
      <el-button v-if="isAdmin" type="success" :icon="Plus" @click="openForm()">安排开课</el-button>
    </div>

    <el-table v-loading="loading" :data="records" border stripe>
      <el-table-column prop="courseName" label="课程" min-width="160" show-overflow-tooltip />
      <el-table-column prop="courseNo" label="课程编号" width="110" />
      <el-table-column prop="teacherName" label="任课教师" width="110" />
      <el-table-column prop="clazzName" label="授课班级" min-width="140" show-overflow-tooltip />
      <el-table-column prop="semester" label="学期" width="130" />
      <el-table-column prop="examType" label="考核方式" width="100" />
      <el-table-column prop="studentCount" label="人数" width="80" />
      <el-table-column prop="avgScore" label="平均分" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'warning'">
            {{ row.status === 1 ? '已提交' : '待录入' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="goEntry(row)">录入成绩</el-button>
          <el-button link type="primary" @click="goStat(row)">分析</el-button>
          <el-button v-if="isAdmin && row.status === 1" link type="warning" @click="reopen(row)">退回重录</el-button>
          <el-button v-if="isAdmin" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="load"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="visible" title="安排开课" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程" required>
          <el-select v-model="form.courseId" filterable placeholder="请选择课程" style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseNo} ${c.name}`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任课教师" required>
          <el-select v-model="form.teacherId" filterable placeholder="请选择教师" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}（${t.teacherNo}）`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课班级" required>
          <el-select v-model="form.clazzId" filterable placeholder="请选择班级" style="width: 100%">
            <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期" required>
          <el-select v-model="form.semester" allow-create filterable default-first-option
                     placeholder="例如 2026-2027-1" style="width: 100%">
            <el-option v-for="s in semesters" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="考核方式">
          <el-radio-group v-model="form.examType">
            <el-radio value="考试">考试</el-radio>
            <el-radio value="考查">考查</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getOfferings, createOffering, deleteOffering, reopenOffering, getSemesters,
  getClasses, getAllCourses, getAllTeachers
} from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')

const loading = ref(false)
const records = ref([])
const total = ref(0)
const semesters = ref([])
const classes = ref([])
const courses = ref([])
const teachers = ref([])

const query = reactive({ semester: null, clazzId: null, keyword: '', page: 1, size: 10 })
const visible = ref(false)
const form = reactive({
  courseId: null, teacherId: null, clazzId: null, semester: '2026-2027-1', examType: '考试'
})

async function load() {
  loading.value = true
  try {
    const data = await getOfferings({ ...query })
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  Object.assign(query, { semester: null, clazzId: null, keyword: '', page: 1 })
  load()
}

function openForm() {
  Object.assign(form, {
    courseId: null, teacherId: null, clazzId: null, semester: '2026-2027-1', examType: '考试'
  })
  visible.value = true
}

async function submit() {
  await createOffering({ ...form })
  ElMessage.success('开课成功')
  visible.value = false
  load()
  semesters.value = await getSemesters()
}

function goEntry(row) {
  router.push({ path: '/score-entry', query: { offeringId: row.id } })
}

function goStat(row) {
  router.push({ path: '/stat', query: { offeringId: row.id } })
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除「${row.courseName}」的开课记录吗`, '提示', { type: 'warning' })
  await deleteOffering(row.id)
  ElMessage.success('删除成功')
  load()
}

async function reopen(row) {
  await ElMessageBox.confirm(
    `退回后「${row.courseName}」变为待录入状态，任课教师可以重新改分，确定退回吗`,
    '提示', { type: 'warning' })
  await reopenOffering(row.id)
  ElMessage.success('已退回，可重新录入成绩')
  load()
}

onMounted(async () => {
  semesters.value = await getSemesters()
  classes.value = await getClasses({})
  if (isAdmin.value) {
    courses.value = await getAllCourses()
    teachers.value = await getAllTeachers()
  }
  load()
})
</script>
