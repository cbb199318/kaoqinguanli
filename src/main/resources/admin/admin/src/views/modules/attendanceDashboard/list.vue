<template>
  <div class="dashboard-page">
    <div class="dashboard-header">
      <div>
        <h1>考勤分析预警大屏</h1>
        <p>展示日期：{{ overview.statDate || today }}</p>
      </div>
      <div class="dashboard-actions">
        <el-button size="mini" type="primary" @click="loadAll">立即刷新</el-button>
      </div>
    </div>

    <div class="dashboard-kpis">
      <div class="kpi-card" v-for="item in summaryCards" :key="item.label">
        <div class="kpi-label">{{ item.label }}</div>
        <div class="kpi-value">{{ item.value }}</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="panel panel-large">
        <div class="panel-title">近7天异常趋势</div>
        <div id="dashboard-trend-chart" class="dashboard-chart large"></div>
      </div>
      <div class="panel panel-large">
        <div class="panel-title">部门异常排名</div>
        <div id="dashboard-rank-chart" class="dashboard-chart large"></div>
      </div>
      <div class="panel focus-profile-panel">
        <div class="panel-title">重点员工画像</div>
        <div v-if="profileCardList.length" class="profile-list">
          <div class="profile-list-item" v-for="item in profileCardList" :key="item.yuangongId">
            <div class="profile-list-head">
              <div>
                <div class="profile-name">{{ item.yuangongName }}</div>
                <div class="profile-meta">{{ item.yuangongUuidNumber }} · {{ item.bumenName }}</div>
              </div>
              <span :class="['profile-level', `profile-level-${item.profileLevel}`]">{{ item.profileLevel }}</span>
            </div>
            <div class="profile-list-tags">
              <span class="profile-tag">{{ item.profileTag }}</span>
              <span class="profile-warning-tag">{{ item.latestWarningType || '无预警' }}</span>
            </div>
            <div class="profile-desc">{{ item.summaryText }}</div>
          </div>
        </div>
        <div v-else class="profile-empty">近 7 天暂无重点风险员工</div>
      </div>
      <div class="panel chart-info-panel distribution-panel">
        <div class="panel-title">预警严重程度占比</div>
        <div class="panel-subtitle">统计近 7 天所有预警事件里，低风险、中风险、高风险各占多少。这里统计的是事件条数，不是员工人数。</div>
        <div id="dashboard-level-chart" class="dashboard-chart ring"></div>
      </div>
      <div class="panel chart-info-panel status-panel">
        <div class="panel-title">员工风险状态占比</div>
        <div class="panel-subtitle">统计近 7 天所有员工里，每个人只算 1 次，最后落到正常、轻度异常、中风险、高风险中的哪一类。</div>
        <div id="dashboard-profile-chart" class="dashboard-chart ring profile-ring"></div>
      </div>
      <div class="panel chart-info-panel type-panel">
        <div class="panel-title">异常问题占比</div>
        <div class="panel-subtitle">统计近 7 天所有预警事件里，分别是因为什么问题触发的。占比越大，说明这类问题越常见。</div>
        <div id="dashboard-type-chart" class="dashboard-chart ring"></div>
      </div>
    </div>

    <div class="panel table-panel">
      <div class="panel-title">重点预警名单</div>
      <el-table :data="dataList" height="280" stripe>
        <el-table-column prop="statDate" label="日期" width="110" />
        <el-table-column prop="yuangongName" label="员工" width="120" />
        <el-table-column prop="bumenName" label="部门" width="130" />
        <el-table-column prop="warningType" label="预警类型" width="150" />
        <el-table-column prop="warningLevel" label="等级" width="80">
          <template slot-scope="scope">
            <span :class="['level-text', `level-${scope.row.warningLevel}`]">{{ scope.row.warningLevel }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="warningDesc" label="说明" min-width="260" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      today: '',
      startDate: '',
      endDate: '',
      overview: {
        statDate: '',
        employeeCount: 0,
        attendanceCount: 0,
        lateCount: 0,
        signOutAbnormalCount: 0,
        absenceCount: 0,
        leaveCount: 0,
        tripCount: 0
      },
      trendList: [],
      rankList: [],
      typeList: [],
      levelList: [],
      profileList: [],
      profileCardList: [],
      dataList: [],
      charts: {},
      refreshTimer: null
    }
  },
  computed: {
    summaryCards() {
      return [
        { label: '员工总数', value: this.overview.employeeCount || 0 },
        { label: '今日出勤', value: this.overview.attendanceCount || 0 },
        { label: '迟到人数', value: this.overview.lateCount || 0 },
        { label: '签退异常', value: this.overview.signOutAbnormalCount || 0 },
        { label: '缺勤人数', value: this.overview.absenceCount || 0 },
        { label: '请假人数', value: this.overview.leaveCount || 0 },
        { label: '出差人数', value: this.overview.tripCount || 0 }
      ]
    },
    typeSummaryList() {
      const total = this.getTotalValue(this.typeList)
      const colorMap = {
        '迟到预警': '#58A6FF',
        '签退异常预警': '#7FD1FF',
        '缺勤预警': '#FF9B71',
        '连续异常预警': '#FF6B6B',
        '请假/出差冲突预警': '#8DE2C2'
      }
      const descMap = {
        '迟到预警': '上班签到异常累计较多',
        '签退异常预警': '下班签退异常累计较多',
        '缺勤预警': '没有签到且无请假/出差覆盖',
        '连续异常预警': '连续两天出现异常行为',
        '请假/出差冲突预警': '请假或出差期间仍有异常考勤'
      }
      return (this.typeList || []).map(item => ({
        name: item.name,
        value: item.value || 0,
        percent: total ? Math.round(((item.value || 0) / total) * 100) : 0,
        color: colorMap[item.name] || '#58A6FF',
        desc: descMap[item.name] || '近 7 天触发的异常类型'
      }))
    },
    levelExplainList() {
      return [
        { name: '低', value: this.getDistributionValue(this.levelList, '低'), desc: '迟到、签退异常类提醒' },
        { name: '中', value: this.getDistributionValue(this.levelList, '中'), desc: '连续 2 天异常，需要重点关注' },
        { name: '高', value: this.getDistributionValue(this.levelList, '高'), desc: '缺勤或请假/出差冲突' }
      ]
    },
    levelSummaryList() {
      const total = this.getTotalValue(this.levelExplainList)
      const colorMap = {
        '低': '#67C23A',
        '中': '#E6A23C',
        '高': '#F56C6C'
      }
      return this.levelExplainList.map(item => ({
        ...item,
        percent: total ? Math.round(((item.value || 0) / total) * 100) : 0,
        color: colorMap[item.name] || '#58A6FF'
      }))
    },
    profileExplainList() {
      return [
        { name: '正常', value: this.getDistributionValue(this.profileList, '正常'), desc: '近 7 天无预警' },
        { name: '轻度异常', value: this.getDistributionValue(this.profileList, '轻度异常'), desc: '只有迟到或签退波动' },
        { name: '中风险', value: this.getDistributionValue(this.profileList, '中风险'), desc: '出现连续异常' },
        { name: '高风险', value: this.getDistributionValue(this.profileList, '高风险'), desc: '缺勤、冲突或多异常叠加' }
      ]
    },
    profileSummaryList() {
      const total = this.getTotalValue(this.profileExplainList)
      const colorMap = {
        '正常': '#6EE7B7',
        '轻度异常': '#FCD34D',
        '中风险': '#FB923C',
        '高风险': '#F87171'
      }
      return this.profileExplainList.map(item => ({
        ...item,
        percent: total ? Math.round(((item.value || 0) / total) * 100) : 0,
        color: colorMap[item.name] || '#58A6FF'
      }))
    }
  },
  created() {
    this.initDateRange()
    this.loadAll()
  },
  mounted() {
    window.addEventListener('resize', this.handleResize)
    this.refreshTimer = setInterval(() => {
      this.loadAll()
    }, 60000)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
    Object.keys(this.charts).forEach(key => {
      if (this.charts[key]) {
        this.charts[key].dispose()
      }
    })
  },
  methods: {
    initDateRange() {
      const end = new Date()
      const start = new Date()
      start.setDate(end.getDate() - 6)
      this.today = this.formatDate(end)
      this.startDate = this.formatDate(start)
      this.endDate = this.formatDate(end)
    },
    loadAll() {
      this.$http({
        url: 'attendanceAnalysis/refreshWarnings',
        method: 'post',
        data: {
          startDate: this.startDate,
          endDate: this.endDate
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.fetchAllData()
        }
      })
    },
    fetchAllData() {
      this.getOverview()
      this.getTrend()
      this.getDepartmentRank()
      this.getWarningDistribution()
      this.getWarningList()
    },
    getOverview() {
      this.$http({
        url: 'attendanceAnalysis/overview',
        method: 'get',
        params: { endDate: this.endDate }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.overview = data.data || this.overview
        }
      })
    },
    getTrend() {
      this.$http({
        url: 'attendanceAnalysis/trend',
        method: 'get',
        params: {
          startDate: this.startDate,
          endDate: this.endDate
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.trendList = data.data || []
          this.$nextTick(() => this.renderTrendChart())
        }
      })
    },
    getDepartmentRank() {
      this.$http({
        url: 'attendanceAnalysis/departmentRank',
        method: 'get',
        params: {
          startDate: this.startDate,
          endDate: this.endDate
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.rankList = data.data || []
          this.$nextTick(() => this.renderRankChart())
        }
      })
    },
    getWarningDistribution() {
      this.$http({
        url: 'attendanceAnalysis/warningDistribution',
        method: 'get',
        params: {
          startDate: this.startDate,
          endDate: this.endDate
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.typeList = data.data.typeList || []
          this.levelList = data.data.levelList || []
          this.profileList = data.data.profileList || []
          this.profileCardList = data.data.profileCardList || []
          this.$nextTick(() => {
            this.renderTypeChart()
            this.renderLevelChart()
            this.renderProfileChart()
          })
        }
      })
    },
    getWarningList() {
      this.$http({
        url: 'attendanceAnalysis/warningList',
        method: 'get',
        params: {
          startDate: this.startDate,
          endDate: this.endDate,
          page: 1,
          limit: 8
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.dataList = data.data.list || []
        }
      })
    },
    formatDate(date) {
      const year = date.getFullYear()
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    getDistributionValue(list, name) {
      const target = (list || []).find(item => item.name === name)
      return target && target.value ? target.value : 0
    },
    getTotalValue(list) {
      return (list || []).reduce((sum, item) => sum + (item.value || 0), 0)
    },
    ensureChart(key, id) {
      if (!this.charts[key]) {
        this.charts[key] = this.$echarts.init(document.getElementById(id))
      }
      return this.charts[key]
    },
    renderTrendChart() {
      const chart = this.ensureChart('trend', 'dashboard-trend-chart')
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['迟到', '缺勤', '请假', '出差'], textStyle: { color: '#DCE7FF' } },
        grid: { left: 35, right: 20, top: 45, bottom: 30 },
        xAxis: {
          type: 'category',
          axisLabel: { color: '#B8C7E0' },
          axisLine: { lineStyle: { color: '#34507A' } },
          data: this.trendList.map(item => item.statDate)
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          axisLabel: { color: '#B8C7E0' },
          splitLine: { lineStyle: { color: 'rgba(255,255,255,0.08)' } }
        },
        series: [
          { name: '迟到', type: 'line', smooth: true, data: this.trendList.map(item => item.lateCount || 0) },
          { name: '缺勤', type: 'line', smooth: true, data: this.trendList.map(item => item.absenceCount || 0) },
          { name: '请假', type: 'line', smooth: true, data: this.trendList.map(item => item.leaveCount || 0) },
          { name: '出差', type: 'line', smooth: true, data: this.trendList.map(item => item.tripCount || 0) }
        ]
      })
    },
    renderRankChart() {
      const chart = this.ensureChart('rank', 'dashboard-rank-chart')
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 35, right: 20, top: 20, bottom: 60 },
        xAxis: {
          type: 'category',
          axisLabel: { color: '#B8C7E0', interval: 0, rotate: 25 },
          axisLine: { lineStyle: { color: '#34507A' } },
          data: this.rankList.map(item => item.name)
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          axisLabel: { color: '#B8C7E0' },
          splitLine: { lineStyle: { color: 'rgba(255,255,255,0.08)' } }
        },
        series: [
          {
            type: 'bar',
            data: this.rankList.map(item => item.value || 0),
            itemStyle: { color: '#58A6FF' }
          }
        ]
      })
    },
    buildPieOption(config) {
      return {
        color: config.list.map(item => item.color),
        tooltip: {
          trigger: 'item',
          formatter: params => `${params.name}<br/>${params.value}${config.unit}，占比 ${params.percent}%`
        },
        graphic: [
          {
            type: 'text',
            left: 'center',
            top: '42%',
            style: {
              text: `${config.total}${config.unit}`,
              fill: '#FFFFFF',
              fontSize: 24,
              fontWeight: 700,
              textAlign: 'center'
            }
          },
          {
            type: 'text',
            left: 'center',
            top: '54%',
            style: {
              text: config.centerText,
              fill: '#8EA5CF',
              fontSize: 12,
              textAlign: 'center'
            }
          }
        ],
        series: [
          {
            type: 'pie',
            radius: ['48%', '68%'],
            center: ['50%', '46%'],
            avoidLabelOverlap: true,
            minAngle: 8,
            label: {
              color: '#DCE7FF',
              formatter: params => `${params.name}\n${params.percent}%`,
              fontSize: 12
            },
            labelLine: {
              lineStyle: {
                color: 'rgba(220, 231, 255, 0.6)'
              }
            },
            data: config.list.map(item => ({
              name: item.name,
              value: item.value || 0,
              itemStyle: { color: item.color }
            }))
          }
        ]
      }
    },
    renderTypeChart() {
      const chart = this.ensureChart('type', 'dashboard-type-chart')
      const total = this.getTotalValue(this.typeSummaryList)
      chart.setOption(this.buildPieOption({
        list: this.typeSummaryList,
        total,
        unit: '次',
        centerText: '异常事件总数'
      }))
    },
    renderLevelChart() {
      const chart = this.ensureChart('level', 'dashboard-level-chart')
      const total = this.getTotalValue(this.levelSummaryList)
      chart.setOption(this.buildPieOption({
        list: this.levelSummaryList,
        total,
        unit: '次',
        centerText: '预警事件总数'
      }))
    },
    renderProfileChart() {
      const chart = this.ensureChart('profile', 'dashboard-profile-chart')
      const total = this.getTotalValue(this.profileSummaryList)
      chart.setOption(this.buildPieOption({
        list: this.profileSummaryList,
        total,
        unit: '人',
        centerText: '员工总人数'
      }))
    },
    handleResize() {
      Object.keys(this.charts).forEach(key => {
        if (this.charts[key]) {
          this.charts[key].resize()
        }
      })
    }
  }
}
</script>

<style scoped>
.dashboard-page {
  min-height: 100vh;
  padding: 20px;
  background:
    radial-gradient(circle at top left, rgba(54, 87, 153, 0.35), transparent 32%),
    linear-gradient(135deg, #07111f 0%, #0d1c33 55%, #08111d 100%);
  color: #eef4ff;
}

.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.dashboard-header h1 {
  margin: 0;
  font-size: 28px;
  letter-spacing: 2px;
}

.dashboard-header p {
  margin: 8px 0 0;
  color: #9db0d3;
}

.dashboard-kpis {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 12px;
  margin-bottom: 18px;
}

.kpi-card,
.panel {
  border: 1px solid rgba(96, 132, 198, 0.28);
  background: rgba(7, 18, 38, 0.72);
  box-shadow: inset 0 0 0 1px rgba(255,255,255,0.02);
  border-radius: 14px;
}

.kpi-card {
  padding: 16px;
}

.kpi-label {
  color: #90a6cf;
  font-size: 13px;
}

.kpi-value {
  margin-top: 10px;
  font-size: 30px;
  font-weight: 600;
  color: #ffffff;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 18px;
}

.panel {
  padding: 14px 16px;
}

.panel-large {
  grid-column: span 1;
}

.panel-title {
  margin-bottom: 12px;
  color: #dce7ff;
  font-size: 15px;
  font-weight: 600;
}

.panel-subtitle {
  margin-top: -4px;
  margin-bottom: 14px;
  color: #8ea5cf;
  font-size: 12px;
  line-height: 1.6;
}

.panel-note {
  margin-top: 10px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(96, 132, 198, 0.14);
}

.panel-note-title {
  color: #dce7ff;
  font-size: 13px;
  font-weight: 600;
}

.panel-note-text {
  margin-top: 8px;
  color: #8ea5cf;
  font-size: 12px;
  line-height: 1.7;
}

.panel-note-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.note-tag {
  display: inline-flex;
  align-items: center;
  padding: 5px 10px;
  border-radius: 999px;
  color: #bcd3ff;
  font-size: 12px;
  background: rgba(34, 109, 255, 0.1);
  border: 1px solid rgba(88, 166, 255, 0.24);
}

.dashboard-chart {
  width: 100%;
  height: 260px;
}

.dashboard-chart.large {
  height: 320px;
}

.table-panel {
  margin-top: 18px;
  padding-bottom: 8px;
}

.chart-info-panel {
  display: flex;
  flex-direction: column;
}

.dashboard-chart.ring {
  height: 100%;
  min-height: 280px;
}

.distribution-panel,
.status-panel,
.type-panel {
  height: 438px;
  box-sizing: border-box;
}

.focus-profile-panel {
  height: 438px;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.distribution-panel {
  display: flex;
  flex-direction: column;
}

.profile-ring {
  flex: 1;
  min-height: 0;
}

.profile-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding-right: 4px;
}

.profile-list-item {
  flex-shrink: 0;
  padding: 10px 12px;
  border-radius: 12px;
  background: linear-gradient(180deg, rgba(19, 35, 68, 0.82) 0%, rgba(10, 20, 39, 0.92) 100%);
  border: 1px solid rgba(96, 132, 198, 0.18);
}

.profile-list-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.profile-name {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
}

.profile-meta {
  margin-top: 4px;
  color: #8ea5cf;
  font-size: 12px;
}

.profile-level,
.profile-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  font-size: 12px;
}

.profile-level {
  padding: 4px 10px;
  color: #fff;
  white-space: nowrap;
}

.profile-level-高风险 {
  background: rgba(248, 113, 113, 0.22);
  border: 1px solid rgba(248, 113, 113, 0.48);
}

.profile-level-中风险 {
  background: rgba(251, 146, 60, 0.2);
  border: 1px solid rgba(251, 146, 60, 0.45);
}

.profile-level-轻度异常 {
  background: rgba(252, 211, 77, 0.18);
  border: 1px solid rgba(252, 211, 77, 0.42);
}

.profile-tag {
  margin-top: 0;
  padding: 4px 10px;
  color: #9fd0ff;
  background: rgba(34, 109, 255, 0.12);
  border: 1px solid rgba(88, 166, 255, 0.28);
}

.profile-list-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.profile-warning-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  color: #ffdca8;
  font-size: 12px;
  background: rgba(255, 180, 92, 0.12);
  border: 1px solid rgba(255, 180, 92, 0.22);
}

.profile-desc {
  margin-top: 8px;
  color: #8ea5cf;
  font-size: 12px;
  line-height: 1.5;
}

.profile-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8ea5cf;
  text-align: center;
}

.profile-list::-webkit-scrollbar {
  width: 6px;
}

.profile-list::-webkit-scrollbar-thumb {
  background: rgba(136, 170, 235, 0.35);
  border-radius: 999px;
}

.profile-list::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.04);
  border-radius: 999px;
}

.level-text.level-高 {
  color: #ff7b7b;
}

.level-text.level-中 {
  color: #ffcf70;
}

.level-text.level-低 {
  color: #7ad3b2;
}

::v-deep .el-table,
::v-deep .el-table tr,
::v-deep .el-table th,
::v-deep .el-table td {
  background: transparent !important;
  color: #eef4ff;
  border-color: rgba(96, 132, 198, 0.18);
}

::v-deep .el-table th {
  color: #9db0d3;
}

::v-deep .el-button--primary {
  background: linear-gradient(135deg, #226dff 0%, #4a92ff 100%);
  border: none;
}

@media (max-width: 1400px) {
  .distribution-panel,
  .status-panel,
  .type-panel,
  .focus-profile-panel {
    height: auto;
  }

  .profile-list {
    max-height: 300px;
  }
}

@media (max-width: 1100px) {
  .dashboard-kpis {
    grid-template-columns: repeat(3, 1fr);
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .profile-list {
    max-height: 280px;
  }
}
</style>
