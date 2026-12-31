<template>
  <div class="page-card">
    <el-tabs v-model="tab" @tab-change="loadAll">
      <el-tab-pane label="院系管理" name="dept">
        <div class="page-toolbar">
          <el-button type="primary" :icon="Plus" @click="openDept()">新增院系</el-button>
        </div>
        <el-table :data="departments" border stripe>
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="name" label="院系名称" />
          <el-table-column prop="code" label="院系编码" width="140" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDept(row)">编辑</el-button>
              <el-button link type="danger" @click="removeDept(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="专业管理" name="major">
        <div class="page-toolbar">
          <el-button type="primary" :icon="Plus" @click="openMajor()">新增专业</el-button>
        </div>
        <el-table :data="majors" border stripe>
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="name" label="专业名称" />
          <el-table-column prop="code" label="专业编码" width="140" />
          <el-table-column prop="departmentName" label="所属院系" width="200" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button link type="primary" @click="openMajor(row)">编辑</el-button>
              <el-button link type="danger" @click="removeMajor(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="班级管理" name="clazz">
        <div class="page-toolbar">
          <el-select v-model="clazzFilter" placeholder="按专业筛选" clearable style="width: 220px" @change="loadClasses">
            <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
          <el-button type="primary" :icon="Plus" @click="openClazz()">新增班级</el-button>
        </div>
        <el-table :data="classes" border stripe>
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="name" label="班级名称" />
          <el-table-column prop="gradeYear" label="年级" width="100" />
          <el-table-column prop="majorName" label="所属专业" width="200" />
          <el-table-column prop="studentCount" label="在班人数" width="110" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button link type="primary" @click="openClazz(row)">编辑</el-button>
              <el-button link type="danger" @click="removeClazz(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="deptVisible" :title="deptForm.id ? '编辑院系' : '新增院系'" width="420px">
      <el-form :model="deptForm" label-width="90px">
        <el-form-item label="院系名称" required>
          <el-input v-model="deptForm.name" placeholder="请输入院系名称" />
        </el-form-item>
        <el-form-item label="院系编码" required>
          <el-input v-model="deptForm.code" placeholder="例如 IS" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deptVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDept">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="majorVisible" :title="majorForm.id ? '编辑专业' : '新增专业'" width="460px">
      <el-form :model="majorForm" label-width="90px">
        <el-form-item label="专业名称" required>
          <el-input v-model="majorForm.name" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="专业编码" required>
          <el-input v-model="majorForm.code" placeholder="例如 SE" />
        </el-form-item>
        <el-form-item label="所属院系" required>
          <el-select v-model="majorForm.departmentId" placeholder="请选择" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="majorVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMajor">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="clazzVisible" :title="clazzForm.id ? '编辑班级' : '新增班级'" width="460px">
      <el-form :model="clazzForm" label-width="90px">
        <el-form-item label="班级名称" required>
          <el-input v-model="clazzForm.name" placeholder="例如 软件工程241班" />
        </el-form-item>
        <el-form-item label="年级" required>
          <el-input-number v-model="clazzForm.gradeYear" :min="2000" :max="2100" />
        </el-form-item>
        <el-form-item label="所属专业" required>
          <el-select v-model="clazzForm.majorId" placeholder="请选择" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="clazzVisible = false">取消</el-button>
        <el-button type="primary" @click="submitClazz">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getDepartments,
  getMajors,
  getClasses,
  saveDepartment,
  deleteDepartment,
  saveMajor,
  deleteMajor,
  saveClazz,
  deleteClazz
} from '@/api'

const tab = ref('dept')
const departments = ref([])
const majors = ref([])
const classes = ref([])
const clazzFilter = ref(null)

const deptVisible = ref(false)
const majorVisible = ref(false)
const clazzVisible = ref(false)

const deptForm = reactive({ id: null, name: '', code: '' })
const majorForm = reactive({ id: null, name: '', code: '', departmentId: null })
const clazzForm = reactive({ id: null, name: '', gradeYear: 2024, majorId: null })

async function loadDepartments() {
  departments.value = await getDepartments()
}
async function loadMajors() {
  majors.value = await getMajors()
}
async function loadClasses() {
  classes.value = await getClasses({ majorId: clazzFilter.value || undefined })
}

function loadAll() {
  loadDepartments()
  loadMajors()
  loadClasses()
}

function openDept(row) {
  Object.assign(deptForm, { id: null, name: '', code: '' }, row || {})
  deptVisible.value = true
}
async function submitDept() {
  await saveDepartment({ ...deptForm })
  ElMessage.success('保存成功')
  deptVisible.value = false
  loadDepartments()
}
async function removeDept(row) {
  await ElMessageBox.confirm(`确定删除院系「${row.name}」吗`, '提示', { type: 'warning' })
  await deleteDepartment(row.id)
  ElMessage.success('删除成功')
  loadAll()
}

function openMajor(row) {
  Object.assign(majorForm, { id: null, name: '', code: '', departmentId: null }, row || {})
  majorVisible.value = true
}
async function submitMajor() {
  await saveMajor({ ...majorForm })
  ElMessage.success('保存成功')
  majorVisible.value = false
  loadMajors()
}
async function removeMajor(row) {
  await ElMessageBox.confirm(`确定删除专业「${row.name}」吗`, '提示', { type: 'warning' })
  await deleteMajor(row.id)
  ElMessage.success('删除成功')
  loadAll()
}

function openClazz(row) {
  Object.assign(clazzForm, { id: null, name: '', gradeYear: 2024, majorId: null }, row || {})
  clazzVisible.value = true
}
async function submitClazz() {
  await saveClazz({ ...clazzForm })
  ElMessage.success('保存成功')
  clazzVisible.value = false
  loadClasses()
}
async function removeClazz(row) {
  await ElMessageBox.confirm(`确定删除班级「${row.name}」吗`, '提示', { type: 'warning' })
  await deleteClazz(row.id)
  ElMessage.success('删除成功')
  loadClasses()
}

onMounted(loadAll)
</script>
