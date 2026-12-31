<template>
  <div>
    <div class="cards">
      <div class="stat-card" style="background: linear-gradient(135deg, #3a7bd5, #5f9df7)">
        <span class="label">平均绩点</span>
        <span class="value">{{ stat.summary?.gpa ?? '--' }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #1f9d8b, #43c6ac)">
        <span class="label">已修课程数</span>
        <span class="value">{{ stat.summary?.courseCount ?? 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #d97706, #f6ad55)">
        <span class="label">已获学分</span>
        <span class="value">{{ stat.summary?.earnedCredit ?? 0 }} / {{ stat.summary?.totalCredit ?? 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #7b4bd8, #a78bfa)">
        <span class="label">班级排名</span>
        <span class="value">{{ stat.rank }} / {{ stat.classSize }}</span>
      </div>
    </div>

    <div class="page-card">
      <div class="page-toolbar">
        <span class="page-title">我的成绩单</span>
        <el-select v-model="semester" placeholder="全部学期" clearable style="width: 170px" @change="loadScores">
          <el-option v-for="s in semesters" :key="s" :label="s" :value="s" />
        </el-select>
        <el-button :icon="Printer" @click="printPage">打印成绩单</el-button>
      </div>

      <el-table :data="scores" border stripe empty-text="暂无成绩记录">
        <el-table-column prop="semester" label="学期" width="130" />
        <el-table-column prop="courseNo" label="课程编号" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="usualScore" label="平时" width="80" />
        <el-table-column prop="examScore" label="期末" width="80" />
        <el-table-column prop="totalScore" label="总评" width="90">
          <template #default="{ row }">
            <span :style="{ color: row.totalScore >= 60 ? '#303133' : '#f56c6c', fontWeight: 600 }">
              {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="80" />
        <el-table-column prop="remark" label="备注" min-width="120" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Printer } from '@element-plus/icons-vue'
import { getMyScores, getMyStat, getSemesters } from '@/api'

const scores = ref([])
const stat = ref({ summary: {} })
const semesters = ref([])
const semester = ref(null)

async function loadScores() {
  scores.value = await getMyScores({ semester: semester.value || undefined })
}

function printPage() {
  window.print()
}

onMounted(async () => {
  semesters.value = await getSemesters()
  stat.value = await getMyStat()
  await loadScores()
})
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}
</style>
