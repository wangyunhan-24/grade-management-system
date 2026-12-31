<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-input v-model="query.keyword" placeholder="学号或姓名" clearable style="width: 200px" @keyup.enter="search" />
      <el-select v-model="query.majorId" placeholder="全部专业" clearable style="width: 180px" @change="search">
        <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
      </el-select>
      <el-select v-model="query.clazzId" placeholder="全部班级" clearable style="width: 180px" @change="search">
        <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
      <el-button v-if="isAdmin" type="success" :icon="Plus" @click="openForm()">新增学生</el-button>
    </div>

    <el-table v-loading="loading" :data="records" border stripe>
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="clazzName" label="班级" min-width="140" show-overflow-tooltip />
      <el-table-column prop="majorName" label="专业" min-width="150" show-overflow-tooltip />
      <el-table-column prop="departmentName" label="院系" min-width="150" show-overflow-tooltip />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column prop="enrollYear" label="入学年份" width="100" />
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

    <el-dialog v-model="visible" :title="form.id ? '编辑学生' : '新增学生'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号" required>
          <el-input v-model="form.studentNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="班级" required>
          <el-select v-model="form.clazzId" placeholder="请选择班级" style="width: 100%">
            <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="入学年份">
          <el-input-number v-model="form.enrollYear" :min="2000" :max="2100" />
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
import { getStudents, saveStudent, deleteStudent, getClasses, getMajors } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')

const loading = ref(false)
const records = ref([])
const total = ref(0)
const classes = ref([])
const majors = ref([])
const query = reactive({ keyword: '', majorId: null, clazzId: null, page: 1, size: 10 })

const visible = ref(false)
const form = reactive({
  id: null, studentNo: '', name: '', gender: '男', clazzId: null, phone: '', enrollYear: 2024
})

async function load() {
  loading.value = true
  try {
    const data = await getStudents({ ...query })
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
  Object.assign(query, { keyword: '', majorId: null, clazzId: null, page: 1 })
  load()
}

function openForm(row) {
  Object.assign(form, {
    id: null, studentNo: '', name: '', gender: '男', clazzId: null, phone: '', enrollYear: 2024
  }, row || {})
  visible.value = true
}

async function submit() {
  await saveStudent({ ...form })
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除学生「${row.name}」吗`, '提示', { type: 'warning' })
  await deleteStudent(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  classes.value = await getClasses({})
  majors.value = await getMajors()
  load()
})
</script>
