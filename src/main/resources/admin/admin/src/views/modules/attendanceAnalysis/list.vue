<template>
  <div class="main-content analysis-page">
    <el-card shadow="never" class="filter-card">
      <div class="toolbar">
        <el-date-picker
          v-model="searchForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
        />
        <el-select v-model="searchForm.bumenTypes" clearable placeholder="请选择部门">
          <el-option
            v-for="item in bumenTypesOptions"
            :key="item.codeIndex"
            :label="item.indexName"
            :value="item.codeIndex"
          />
        </el-select>
        <el-select v-model="searchForm.warningType" clearable placeholder="请选择预警类型">
          <el-option
            v-for="item in warningTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button v-if="isAuth('attendanceAnalysis','刷新预警')" type="success" @click="refreshWarnings">刷新预警</el-button>
      </div>
    </el-card>

    <el-row :gutter="16" class="summary-row">
      <el-col :span="4" v-for="item in summaryCards" :key="item.label">
        <el-card shadow="hover" class="summary-card">
          <div class="summary-label">{{ item.label }}</div>
          <div class="summary-value">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="16">
        <el-card shadow="never">
          <div slot="header">最近趋势</div>
          <div id="attendance-trend-chart" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">部门异常排名</div>
          <div id="attendance-rank-chart" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">预警类型分布</div>
          <div id="attendance-type-chart" class="chart-box small"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">预警等级分布</div>
          <div id="attendance-level-chart" class="chart-box small"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">风险画像分布</div>
          <div id="attendance-profile-chart" class="chart-box small"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="table-card">
      <div slot="header">重点预警名单</div>
      <el-table :data="dataList" border v-loading="dataListLoading">
        <el-table-column type="index" width="60" label="#" />
        <el-table-column prop="statDate" label="预警日期" width="120" />
        <el-table-column prop="yuangongUuidNumber" label="工号" width="140" />
        <el-table-column prop="yuangongName" label="员工姓名" width="120" />
        <el-table-column prop="bumenName" label="部门" width="140" />
        <el-table-column prop="warningType" label="预警类型" width="150" />
        <el-table-column prop="warningLevel" label="等级" width="90">
          <template slot-scope="scope">
            <el-tag :type="tagType(scope.row.warningLevel)" size="mini">{{ scope.row.warningLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningDesc" label="预警说明" min-width="240" show-overflow-tooltip />
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          @size-change="sizeChangeHandle"
          @current-change="currentChangeHandle"
          :current-page="pageIndex"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalPage"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { isAuth } from '@/utils/utils'

export default {
  data() {
    return {
      searchForm: {
        dateRange: [],
        bumenTypes: '',
        warningType: ''
      },
      overview: {
        employeeCount: 0,
        attendanceCount: 0,
        lateCount: 0,
        signOutAbnormalCount: 0,
        absenceCount: 0,
        leaveCount: 0,
        tripCount: 0
      },
      bumenTypesOptions: [],
      warningTypeOptions: [
        { label: '迟到预警', value: '迟到预警' },
        { label: '签退异常预警', value: '签退异常预警' },
        { label: '缺勤预警', value: '缺勤预警' },
        { label: '连续异常预警', value: '连续异常预警' },
        { label: '请假/出差冲突预警', value: '请假/出差冲突预警' }
      ],
      trendList: [],
      rankList: [],
      typeList: [],
      levelList: [],
      profileList: [],
      dataList: [],
      dataListLoading: false,
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      charts: {}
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
        { label: '请假/出差', value: (this.overview.leaveCount || 0) + (this.overview.tripCount || 0) }
      ]
    }
  },
  created() {
    this.initDateRange()
    this.getBumenTypesOptions()
    this.loadAll()
  },
  mounted() {
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    Object.keys(this.charts).forEach(key => {
      if (this.charts[key]) {
        this.charts[key].dispose()
      }
    })
  },
  methods: {
    isAuth,
    initDateRange() {
      const end = new Date()
      const start = new Date()
      start.setDate(end.getDate() - 6)
      this.searchForm.dateRange = [this.formatDate(start), this.formatDate(end)]
    },
    buildParams(extra) {
      const params = {
        startDate: this.searchForm.dateRange[0],
        endDate: this.searchForm.dateRange[1],
        bumenTypes: this.searchForm.bumenTypes,
        warningType: this.searchForm.warningType
      }
      return Object.assign(params, extra || {})
    },
    loadAll(showMessage) {
      this.$http({
        url: 'attendanceAnalysis/refreshWarnings',
        method: 'post',
        data: {
          startDate: this.searchForm.dateRange[0],
          endDate: this.searchForm.dateRange[1]
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          if (showMessage) {
            this.$message.success('预警已刷新')
          }
          this.fetchAllData()
        } else {
          this.$message.error(data.msg || '刷新失败')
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
    search() {
      this.pageIndex = 1
      this.loadAll()
    },
    refreshWarnings() {
      this.loadAll(true)
    },
    getOverview() {
      this.$http({
        url: 'attendanceAnalysis/overview',
        method: 'get',
        params: {
          endDate: this.searchForm.dateRange[1]
        }
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.overview = data.data || {}
        }
      })
    },
    getTrend() {
      this.$http({
        url: 'attendanceAnalysis/trend',
        method: 'get',
        params: this.buildParams()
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
        params: this.buildParams()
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
        params: this.buildParams()
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.typeList = data.data.typeList || []
          this.levelList = data.data.levelList || []
          this.profileList = data.data.profileList || []
          this.$nextTick(() => {
            this.renderTypeChart()
            this.renderLevelChart()
            this.renderProfileChart()
          })
        }
      })
    },
    getWarningList() {
      this.dataListLoading = true
      this.$http({
        url: 'attendanceAnalysis/warningList',
        method: 'get',
        params: this.buildParams({
          page: this.pageIndex,
          limit: this.pageSize
        })
      }).then(({ data }) => {
        this.dataListLoading = false
        if (data && data.code === 0) {
          this.dataList = data.data.list || []
          this.totalPage = data.data.total || 0
        }
      }).catch(() => {
        this.dataListLoading = false
      })
    },
    getBumenTypesOptions() {
      this.$http({
        url: 'dictionary/page?dicCode=bumen_types&page=1&limit=100',
        method: 'get'
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.bumenTypesOptions = data.data.list || []
        }
      })
    },
    sizeChangeHandle(val) {
      this.pageSize = val
      this.pageIndex = 1
      this.getWarningList()
    },
    currentChangeHandle(val) {
      this.pageIndex = val
      this.getWarningList()
    },
    tagType(level) {
      if (level === '高') {
        return 'danger'
      }
      if (level === '中') {
        return 'warning'
      }
      return 'success'
    },
    formatDate(date) {
      const year = date.getFullYear()
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    ensureChart(key, id) {
      if (!this.charts[key]) {
        this.charts[key] = this.$echarts.init(document.getElementById(id))
      }
      return this.charts[key]
    },
    renderTrendChart() {
      const chart = this.ensureChart('trend', 'attendance-trend-chart')
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['迟到', '缺勤', '请假', '出差'] },
        grid: { left: 40, right: 20, top: 50, bottom: 30 },
        xAxis: {
          type: 'category',
          data: this.trendList.map(item => item.statDate)
        },
        yAxis: {
          type: 'value',
          minInterval: 1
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
      const chart = this.ensureChart('rank', 'attendance-rank-chart')
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 40, right: 20, top: 20, bottom: 50 },
        xAxis: {
          type: 'category',
          axisLabel: { interval: 0, rotate: 20 },
          data: this.rankList.map(item => item.name)
        },
        yAxis: {
          type: 'value',
          minInterval: 1
        },
        series: [
          {
            name: '异常数',
            type: 'bar',
            itemStyle: { color: '#409EFF' },
            data: this.rankList.map(item => item.value || 0)
          }
        ]
      })
    },
    renderTypeChart() {
      const chart = this.ensureChart('type', 'attendance-type-chart')
      chart.setOption({
        tooltip: { trigger: 'item' },
        series: [
          {
            type: 'pie',
            radius: ['45%', '70%'],
            data: this.typeList
          }
        ]
      })
    },
    renderLevelChart() {
      const chart = this.ensureChart('level', 'attendance-level-chart')
      chart.setOption({
        tooltip: { trigger: 'item' },
        color: ['#67C23A', '#E6A23C', '#F56C6C'],
        series: [
          {
            type: 'pie',
            radius: ['45%', '70%'],
            data: this.levelList
          }
        ]
      })
    },
    renderProfileChart() {
      const chart = this.ensureChart('profile', 'attendance-profile-chart')
      chart.setOption({
        tooltip: { trigger: 'item' },
        color: ['#91CC75', '#FAC858', '#EE6666'],
        series: [
          {
            type: 'pie',
            radius: ['45%', '70%'],
            data: this.profileList
          }
        ]
      })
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
.analysis-page {
  padding-bottom: 24px;
}

.filter-card,
.table-card {
  margin-bottom: 16px;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.summary-row,
.chart-row {
  margin-bottom: 16px;
}

.summary-card {
  border-radius: 12px;
}

.summary-label {
  color: #909399;
  font-size: 14px;
}

.summary-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.chart-box {
  width: 100%;
  height: 340px;
}

.chart-box.small {
  height: 280px;
}

.pagination-wrap {
  margin-top: 16px;
  text-align: right;
}
</style>
