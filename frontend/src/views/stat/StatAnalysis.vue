<template>
  <div class="page-card">
    <el-tabs v-model="tab">
      <el-tab-pane label="课程成绩分析" name="course">
        <div class="page-toolbar">
          <el-select v-model="offeringId" placeholder="请选择开课记录" filterable style="width: 420px" @change="loadOfferingStat">
            <el-option
              v-for="o in offerings"
              :key="o.id"
              :label="`${o.courseName} | ${o.clazzName} | ${o.semester}`"
              :value="o.id"
            />
          </el-select>
        </div>

        <div v-if="summary" class="mini-cards">
          <div class="mini-card"><span>参考人数</span><b>{{ summary.total || 0 }}</b></div>
          <div class="mini-card"><span>平均分</span><b>{{ summary.avgScore ?? '--' }}</b></div>
          <div class="mini-card"><span>最高分</span><b>{{ summary.maxScore ?? '--' }}</b></div>
          <div class="mini-card"><span>最低分</span><b>{{ summary.minScore ?? '--' }}</b></div>
          <div class="mini-card"><span>及格率</span><b>{{ summary.passRate ?? 0 }}%</b></div>
        </div>

        <div ref="chartRef" class="chart"></div>
      </el-tab-pane>

      <el-tab-pane label="班级成绩排名" name="class">
        <div class="page-toolbar">
          <el-select v-model="semester" placeholder="选择学期" clearable style="width: 180px" @change="loadClassRank">
            <el-option v-for="s in semesters" :key="s" :label="s" :value="s" />
          </el-select>
        </div>
        <el-table :data="classRank" border stripe>
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="clazzName" label="班级" min-width="160" />
          <el-table-column prop="studentCount" label="人数" width="90" />
          <el-table-column prop="avgScore" label="平均分" width="110" />
          <el-table-column prop="avgPoint" label="平均绩点" width="120" />
          <el-table-column prop="passRate" label="及格率" width="110">
            <template #default="{ row }">{{ row.passRate }}%</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="专业绩点排名" name="major">
        <div class="page-toolbar">
          <el-select v-model="semester" placeholder="选择学期" clearable style="width: 180px" @change="loadMajorRank">
            <el-option v-for="s in semesters" :key="s" :label="s" :value="s" />
          </el-select>
        </div>
        <el-table :data="majorRank" border stripe>
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="majorName" label="专业" min-width="180" />
          <el-table-column prop="departmentName" label="院系" min-width="160" />
          <el-table-column prop="studentCount" label="人数" width="90" />
          <el-table-column prop="avgScore" label="平均分" width="110" />
          <el-table-column prop="gpa" label="学分绩点" width="120" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { getOfferings, getOfferingStat, getClassRank, getMajorRank, getSemesters } from '@/api'

const route = useRoute()
const tab = ref('course')
const offerings = ref([])
const offeringId = ref(null)
const summary = ref(null)
const classRank = ref([])
const majorRank = ref([])
const semesters = ref([])
const semester = ref(null)
const chartRef = ref()
let chart = null

const labels = ['90-100', '80-89', '70-79', '60-69', '60以下']

function renderChart(distribution) {
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  const data = [
    distribution?.excellent || 0,
    distribution?.good || 0,
    distribution?.middle || 0,
    distribution?.pass || 0,
    distribution?.fail || 0
  ]
  chart.setOption({
    title: { text: '成绩分数段分布', left: 'center', textStyle: { fontSize: 14, color: '#606266' } },
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 30, top: 60, bottom: 40 },
    xAxis: { type: 'category', data: labels },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        type: 'bar',
        data,
        barWidth: '45%',
        label: { show: true, position: 'top' },
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#43c6ac' },
            { offset: 1, color: '#1f9d8b' }
          ])
        }
      }
    ]
  })
}

async function loadOfferingStat() {
  if (!offeringId.value) return
  const data = await getOfferingStat(offeringId.value)
  summary.value = data.summary
  await nextTick()
  renderChart(data.distribution)
}

async function loadClassRank() {
  classRank.value = await getClassRank({ semester: semester.value || undefined })
}

async function loadMajorRank() {
  majorRank.value = await getMajorRank({ semester: semester.value || undefined })
}

function resize() {
  chart && chart.resize()
}

onMounted(async () => {
  const page = await getOfferings({ page: 1, size: 100 })
  offerings.value = page.records
  const fromQuery = Number(route.query.offeringId)
  offeringId.value = fromQuery || (offerings.value[0] && offerings.value[0].id) || null
  semesters.value = await getSemesters()
  semester.value = semesters.value[0] || null
  if (offeringId.value) {
    await loadOfferingStat()
  }
  await loadClassRank()
  await loadMajorRank()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart && chart.dispose()
})
</script>

<style scoped>
.mini-cards {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 10px;
}

.mini-card {
  min-width: 130px;
  padding: 12px 16px;
  background: #f5f8ff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.mini-card span {
  color: #909399;
  font-size: 13px;
}

.mini-card b {
  font-size: 20px;
  color: #3a7bd5;
}

.chart {
  width: 100%;
  height: 380px;
}
</style>
