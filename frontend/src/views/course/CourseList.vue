<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-input v-model="query.keyword" placeholder="课程编号或名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.courseType" placeholder="全部性质" clearable style="width: 150px" @change="search">
        <el-option label="必修" value="必修" />
        <el-option label="选修" value="选修" />
        <el-option label="实践" value="实践" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
      <el-button v-if="isAdmin" type="success" :icon="Plus" @click="openForm()">新增课程</el-button>
    </div>

    <el-table v-loading="loading" :data="records" border stripe>
      <el-table-column prop="courseNo" label="课程编号" width="110" />
      <el-table-column prop="name" label="课程名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="credit" label="学分" width="80" />
      <el-table-column prop="hours" label="学时" width="80" />
      <el-table-column prop="courseType" label="课程性质" width="100" />
      <el-table-column prop="departmentName" label="开课院系" min-width="160" show-overflow-tooltip />
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="visible" :title="form.id ? '编辑课程' : '新增课程'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程编号" required>
          <el-input v-model="form.courseNo" placeholder="例如 C016" />
        </el-form-item>
        <el-form-item label="课程名称" required>
          <el-input v-model="form.name" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="学分" required>
          <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" :precision="1" />
        </el-form-item>
        <el-form-item label="学时">
          <el-input-number v-model="form.hours" :min="8" :max="200" :step="8" />
        </el-form-item>
        <el-form-item label="课程性质">
          <el-select v-model="form.courseType" style="width: 100%">
            <el-option label="必修" value="必修" />
            <el-option label="选修" value="选修" />
            <el-option label="实践" value="实践" />
          </el-select>
        </el-form-item>
        <el-form-item label="开课院系">
          <el-select v-model="form.departmentId" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getCourses, saveCourse, deleteCourse, getDepartments } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')

const loading = ref(false)
const records = ref([])
const total = ref(0)
const departments = ref([])
const query = reactive({ keyword: '', courseType: null, page: 1, size: 10 })

const visible = ref(false)
const form = reactive({
  id: null, courseNo: '', name: '', credit: 3, hours: 48, courseType: '必修', departmentId: null
})

async function load() {
  loading.value = true
  try {
    const data = await getCourses({ ...query })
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
  Object.assign(query, { keyword: '', courseType: null, page: 1 })
  load()
}

function openForm(row) {
  Object.assign(form, {
    id: null, courseNo: '', name: '', credit: 3, hours: 48, courseType: '必修', departmentId: null
  }, row || {})
  visible.value = true
}

async function submit() {
  await saveCourse({ ...form })
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除课程「${row.name}」吗`, '提示', { type: 'warning' })
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  departments.value = await getDepartments()
  load()
})
</script>
