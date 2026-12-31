<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-input v-model="query.keyword" placeholder="工号或姓名" clearable style="width: 200px" @keyup.enter="search" />
      <el-select v-model="query.departmentId" placeholder="全部院系" clearable style="width: 200px" @change="search">
        <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
      <el-button type="success" :icon="Plus" @click="openForm()">新增教师</el-button>
    </div>

    <el-table v-loading="loading" :data="records" border stripe>
      <el-table-column prop="teacherNo" label="工号" width="130" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column prop="title" label="职称" width="110" />
      <el-table-column prop="departmentName" label="所属院系" min-width="180" show-overflow-tooltip />
      <el-table-column prop="phone" label="联系电话" width="150" />
      <el-table-column label="操作" width="150" fixed="right">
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

    <el-dialog v-model="visible" :title="form.id ? '编辑教师' : '新增教师'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号" required>
          <el-input v-model="form.teacherNo" placeholder="例如 T2011" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" placeholder="请选择" style="width: 100%">
            <el-option label="教授" value="教授" />
            <el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" />
            <el-option label="助教" value="助教" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属院系">
          <el-select v-model="form.departmentId" placeholder="请选择" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getTeachers, saveTeacher, deleteTeacher, getDepartments } from '@/api'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const departments = ref([])
const query = reactive({ keyword: '', departmentId: null, page: 1, size: 10 })

const visible = ref(false)
const form = reactive({ id: null, teacherNo: '', name: '', title: '讲师', departmentId: null, phone: '' })

async function load() {
  loading.value = true
  try {
    const data = await getTeachers({ ...query })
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
  Object.assign(query, { keyword: '', departmentId: null, page: 1 })
  load()
}

function openForm(row) {
  Object.assign(form, { id: null, teacherNo: '', name: '', title: '讲师', departmentId: null, phone: '' }, row || {})
  visible.value = true
}

async function submit() {
  await saveTeacher({ ...form })
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除教师「${row.name}」吗`, '提示', { type: 'warning' })
  await deleteTeacher(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  departments.value = await getDepartments()
  load()
})
</script>
