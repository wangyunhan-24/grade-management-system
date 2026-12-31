<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-select v-model="offeringId" placeholder="请选择开课记录" filterable style="width: 420px" @change="loadScores">
        <el-option
          v-for="o in offerings"
          :key="o.id"
          :label="`${o.courseName} | ${o.clazzName} | ${o.teacherName} | ${o.semester}`"
          :value="o.id"
        />
      </el-select>
      <el-button type="primary" :icon="Check" :disabled="!offeringId" @click="save">保存成绩</el-button>
      <el-button type="warning" :icon="Upload" :disabled="!offeringId" @click="submit">提交并锁定</el-button>
    </div>

    <el-alert
      v-if="current"
      :title="`${current.courseName}  ${current.clazzName}  ${current.semester}  任课教师 ${current.teacherName}`"
      :description="current.status === 1 ? '成绩已提交，当前只能查看，如需修改请联系教务管理员退回。' : '总评 = 平时成绩 × 30% + 期末成绩 × 70%，绩点按五级制折算后自动生成。'"
      :type="current.status === 1 ? 'success' : 'info'"
      show-icon
      :closable="false"
      style="margin-bottom: 14px"
    />

    <el-table v-loading="loading" :data="rows" border stripe height="520">
      <el-table-column type="index" label="#" width="55" />
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="100" />
      <el-table-column label="平时成绩" width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.usualScore"
            :min="0"
            :max="100"
            :precision="1"
            :step="1"
            :disabled="readonly"
            style="width: 120px"
          />
        </template>
      </el-table-column>
      <el-table-column label="期末成绩" width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.examScore"
            :min="0"
            :max="100"
            :precision="1"
            :step="1"
            :disabled="readonly"
            style="width: 120px"
          />
        </template>
      </el-table-column>
      <el-table-column label="总评" width="100">
        <template #default="{ row }">
          <span class="score-text">{{ row.totalScore ?? '--' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="绩点" width="90">
        <template #default="{ row }">
          <el-tag :type="row.gradePoint >= 2 ? 'success' : 'danger'" effect="plain">
            {{ row.gradePoint ?? '--' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="180">
        <template #default="{ row }">
          <el-input v-model="row.remark" placeholder="补考、缓考等说明" :disabled="readonly" />
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Upload } from '@element-plus/icons-vue'
import { getOfferings, getScoresByOffering, saveScores, submitScores } from '@/api'

const route = useRoute()
const offerings = ref([])
const offeringId = ref(null)
const rows = ref([])
const current = ref(null)
const loading = ref(false)

const readonly = computed(() => current.value?.status === 1)

async function loadOfferings() {
  const data = await getOfferings({ page: 1, size: 100 })
  offerings.value = data.records
  const fromQuery = Number(route.query.offeringId)
  if (fromQuery) {
    offeringId.value = fromQuery
  } else if (offerings.value.length) {
    offeringId.value = offerings.value[0].id
  }
  if (offeringId.value) {
    await loadScores()
  }
}

async function loadScores() {
  if (!offeringId.value) return
  loading.value = true
  try {
    current.value = offerings.value.find((o) => o.id === offeringId.value) || null
    const list = await getScoresByOffering(offeringId.value)
    rows.value = list.map((item) => ({
      studentId: item.studentId,
      studentNo: item.studentNo,
      studentName: item.studentName,
      usualScore: item.usualScore,
      examScore: item.examScore,
      totalScore: item.totalScore,
      gradePoint: item.gradePoint,
      remark: item.remark || ''
    }))
  } finally {
    loading.value = false
  }
}

async function save() {
  const items = rows.value
    .filter((r) => r.usualScore !== null && r.usualScore !== undefined
      && r.examScore !== null && r.examScore !== undefined)
    .map((r) => ({
      studentId: r.studentId,
      usualScore: r.usualScore,
      examScore: r.examScore,
      remark: r.remark
    }))
  if (!items.length) {
    ElMessage.warning('请至少填写一名学生的成绩')
    return
  }
  await saveScores({ offeringId: offeringId.value, items })
  ElMessage.success('成绩保存成功')
  await loadOfferings()
}

async function submit() {
  await ElMessageBox.confirm('提交后成绩将被锁定，确定提交吗', '提示', { type: 'warning' })
  await submitScores(offeringId.value)
  ElMessage.success('成绩已提交')
  await loadOfferings()
}

onMounted(loadOfferings)
</script>

<style scoped>
.score-text {
  font-weight: 600;
  color: #3a7bd5;
}
</style>
