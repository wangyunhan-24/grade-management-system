<template>
  <div>
    <div v-if="!isStudent" class="cards">
      <div class="stat-card" style="background: linear-gradient(135deg, #3a7bd5, #5f9df7)">
        <span class="label">学生总数</span>
        <span class="value">{{ overview.studentCount || 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #1f9d8b, #43c6ac)">
        <span class="label">教师总数</span>
        <span class="value">{{ overview.teacherCount || 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #d97706, #f6ad55)">
        <span class="label">课程总数</span>
        <span class="value">{{ overview.courseCount || 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #7b4bd8, #a78bfa)">
        <span class="label">班级总数</span>
        <span class="value">{{ overview.clazzCount || 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #e05c6e, #f58a9a)">
        <span class="label">开课记录</span>
        <span class="value">{{ overview.offeringCount || 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #334155, #64748b)">
        <span class="label">全校平均分</span>
        <span class="value">{{ overview.avgScore || '--' }}</span>
      </div>
    </div>

    <div v-else class="cards">
      <div class="stat-card" style="background: linear-gradient(135deg, #3a7bd5, #5f9df7)">
        <span class="label">平均绩点</span>
        <span class="value">{{ myStat.summary?.gpa ?? '--' }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #1f9d8b, #43c6ac)">
        <span class="label">已修课程</span>
        <span class="value">{{ myStat.summary?.courseCount ?? 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #d97706, #f6ad55)">
        <span class="label">已获学分</span>
        <span class="value">{{ myStat.summary?.earnedCredit ?? 0 }}</span>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #7b4bd8, #a78bfa)">
        <span class="label">班级排名</span>
        <span class="value">{{ myStat.rank }} / {{ myStat.classSize }}</span>
      </div>
    </div>

    <div class="panels">
      <div class="page-card panel">
        <h3 class="panel-title">{{ isStudent ? '成绩概览' : '成绩分布' }}</h3>
        <div ref="chartRef" class="chart"></div>
      </div>

      <div class="page-card panel">
        <h3 class="panel-title">{{ isStudent ? '最近成绩' : '本学期开课概况' }}</h3>
        <el-table v-if="isStudent" :data="recentScores" size="small" height="300" empty-text="暂无数据">
          <el-table-column prop="courseName" label="课程" min-width="140" show-overflow-tooltip />
          <el-table-column prop="semester" label="学期" width="120" />
          <el-table-column prop="totalScore" label="总评" width="70" />
          <el-table-column prop="gradePoint" label="绩点" width="70" />
        </el-table>
        <el-table v-else :data="recentOfferings" size="small" height="300" empty-text="暂无数据">
          <el-table-column prop="courseName" label="课程" min-width="140" show-overflow-tooltip />
          <el-table-column prop="teacherName" label="教师" width="90" />
          <el-table-column prop="clazzName" label="班级" min-width="110" show-overflow-tooltip />
          <el-table-column prop="avgScore" label="平均分" width="80" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getOverview, getMyStat, getMyScores, getOfferings } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isStudent = computed(() => userStore.role === 'STUDENT')

const overview = ref({})
const myStat = ref({ summary: {}, rank: 0, classSize: 0 })
const recentScores = ref([])
const recentOfferings = ref([])
const chartRef = ref()
let chart = null

function renderChart(xData, yData, title) {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption({
    title: { text: title, left: 'center', textStyle: { fontSize: 14, color: '#606266' } },
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 50, bottom: 40 },
    xAxis: { type: 'category', data: xData, axisLabel: { interval: 0 } },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: yData,
        barWidth: '46%',
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#5f9df7' },
            { offset: 1, color: '#3a7bd5' }
          ])
        }
      }
    ]
  })
}

function resize() {
  chart && chart.resize()
}

onMounted(async () => {
  if (isStudent.value) {
    myStat.value = await getMyStat()
    const scores = await getMyScores()
    recentScores.value = scores.slice(0, 6)
    renderChart(
      scores.slice(0, 6).map((s) => s.courseName),
      scores.slice(0, 6).map((s) => s.totalScore),
      '各科总评成绩'
    )
  } else {
    overview.value = await getOverview()
    renderChart(
      ['学生', '教师', '课程', '班级', '开课'],
      [
        overview.value.studentCount,
        overview.value.teacherCount,
        overview.value.courseCount,
        overview.value.clazzCount,
        overview.value.offeringCount
      ],
      '教学规模概览'
    )
    const page = await getOfferings({ page: 1, size: 6 })
    recentOfferings.value = page.records || []
  }
  await nextTick()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart && chart.dispose()
})
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.panels {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 16px;
}

.panel-title {
  margin: 0 0 12px;
  font-size: 15px;
  font-weight: 600;
}

.chart {
  height: 320px;
  width: 100%;
}

@media (max-width: 900px) {
  .panels {
    grid-template-columns: 1fr;
  }
}
</style>
