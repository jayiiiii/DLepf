<template>
  <div class="app-container">
    <!-- 控制栏 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="80px">
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="daterangeTime"
          style="width: 400px"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="datetimerange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
        ></el-date-picker>
      </el-form-item>



      <el-form-item label="时间粒度">
        <el-radio-group v-model="timeGranularity" @change="handleTimeChange">
          <el-radio-button label="15min">15分钟</el-radio-button>
          <el-radio-button label="1h">1小时</el-radio-button>
        <el-radio-button label="24h">24小时</el-radio-button>
        </el-radio-group>
      </el-form-item>

<!--      <el-form-item label="单位">-->
<!--        <el-radio-group v-model="unit" @change="updateChart">-->
<!--          <el-radio label="kW">kW</el-radio>-->
<!--          <el-radio label="MW">MW</el-radio>-->
<!--        </el-radio-group>-->
<!--      </el-form-item>-->

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="fetchData">查询</el-button>
      </el-form-item>
      <el-button
       type="warning" icon="el-icon-eye" @click="goToTablePage"
       size="small"
      >负荷预测列表</el-button>
    </el-form>

    <!-- ECharts 容器 -->
    <div ref="chart" style="width: 100%; height: 550px; margin-top: 20px;"></div>

<!--    多条曲线-->
    <!-- 新增对比曲线区域 -->
    <el-divider content-position="left">负荷日对比</el-divider>
    <div style="display: flex; flex-wrap: wrap; align-items: center; gap: 10px; margin-bottom: 10px;">
      <div
        v-for="(item, index) in compareDates"
        :key="item.date"
        style="display: flex; align-items: center;"
      >
        <el-date-picker
          v-model="item.date"
          type="date"
          placeholder="选择日期"
          :disabled="true"
          style="width: 180px;margin: 10px"
        />
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          @click="removeCompareDate(index)"
        >删除</el-button>
      </div>
    </div>
<!--      第二行-->
      <div style="display: flex; align-items: center; gap: 10px;">
      <el-date-picker
        v-model="tempCompareDate"
        type="date"
        placeholder="选择日期"
        style="width: 200px; margin-top: 10px;"
      />
      <el-button
        type="primary"
        icon="el-icon-plus"
        size="small"
        style="margin-top: 10px"
        @click="addCompareDate"
      >添加日期曲线</el-button>
      </div>
      <!-- 对比图表 -->
      <div ref="compareChart" style="width: 100%; height: 550px; margin-top: 20px;"></div>
    </div>

</template>

<script>
import { listLoad } from "@/api/system/load";
import * as echarts from 'echarts';
import dayjs from 'dayjs';
import router from "@/router";

export default {
  name: "LoadVisualization",
  data() {
    return {
      //多条曲线
      compareDates: [], // 对比日期数组，每项包含 {date: 'YYYY-MM-DD', data: [...]}
      tempCompareDate: '', // 暂存选中的待添加日期

      // 图表实例
      chart: null,
      // 时间范围（默认显示24小时数据）
      // daterangeTime: [
      //   '2025-06-17 00:00:00',
      //   '2025-06-18 00:00:00'
      // ],
      // 时间范围（默认显示当日24小时数据）
      daterangeTime: [
        dayjs().startOf('day').format('YYYY-MM-DD HH:mm:ss'),
        dayjs().add(1, 'day').startOf('day').format('YYYY-MM-DD HH:mm:ss')
      ],
      // 时间粒度
      timeGranularity: '15min',
      // 单位
      unit: 'kW',
      // 原始数据
      rawData: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 50000 // 获取足够多的数据点
      }
    };
  },
  mounted() {
    this.initChart();
    this.initCompareChart();  // 初始化对比图为空图
   // this.compareChart = echarts.init(this.$refs.compareChart);
    this.fetchData();
    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
    if (this.chart) {
      this.chart.dispose();
    }
  },
  methods: {
    // 添加对比日期曲线
    initCompareChart() {
      this.compareChart = echarts.init(this.$refs.compareChart);
      const hours = Array.from({ length: 96 }, (_, i) => {
        const h = Math.floor(i * 15 / 60).toString().padStart(2, '0');
        const m = (i * 15 % 60).toString().padStart(2, '0');
        return `${h}:${m}`;
      });

      const option = {
        title: {
          text: '负荷日对比图',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          top: 30
        },
        xAxis: {
          type: 'category',
          data: hours,
          name: '时间',
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '负荷值 (kW)',
          min: 0,
          max: 10000
        },
        series: []
      };
      this.compareChart.setOption(option);
    },
    async addCompareDate() {
      if (!this.tempCompareDate) return;
      const selectedDate = dayjs(this.tempCompareDate).format('YYYY-MM-DD');
      if (this.compareDates.some(item => item.date === selectedDate)) {
        this.$message.warning('该日期已添加');
        return;
      }

      const beginTime = `${selectedDate} 00:00:00`;
      const endTime = `${selectedDate} 23:45:00`; // 每15分钟一条，一天96条
      try {
        const params = {
          pageNum: 1,
          pageSize: 1000,
          params: {
            beginTime,
            endTime,
            granularity: '15min'
          }
        };
        const { rows } = await listLoad(params);
        const data = rows.map(item => ({
          time: dayjs(item.time).format('HH:mm'),
          value: this.unit === 'MW' ? item.predictedLoad / 1000 : item.predictedLoad
        }));
        this.compareDates.push({ date: selectedDate, data });
        this.updateCompareChart();
        this.tempCompareDate = '';
      } catch (err) {
        console.error('对比数据加载失败', err);
        this.$message.error('加载失败');
      }
    },

// 移除曲线
    removeCompareDate(index) {
      this.compareDates.splice(index, 1);
      this.updateCompareChart();
    },

// 更新对比图表
    updateCompareChart() {
      if (!this.compareChart) return;

      // 构建新的横坐标（固定为96个15分钟间隔）
      const times = Array.from({ length: 96 }, (_, i) => {
        return dayjs('2000-01-01 00:00:00').add(i * 15, 'minute').format('HH:mm');
      });

      // 构建 series 和 legend
      const series = this.compareDates.map(item => ({
        name: item.date,
        type: 'line',
        smooth: true,
        symbol: 'none',
        data: times.map(time => {
          const point = item.data.find(d => d.time === time);
          return point ? [time, point.value] : [time, null];
        })
      }));

      const legendData = this.compareDates.map(item => item.date);

      this.compareChart.setOption({
        title: {
          text: '不同日负荷曲线对比',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          top: 30,
          data: legendData
        },
        xAxis: {
          type: 'category',
          data: times,
          axisLabel: { rotate: 45 }
        },
        yAxis: {
          type: 'value',
          name: this.unit === 'MW' ? '负荷值 (MW)' : '负荷值 (kW)'
        },
        series
      }, true); // 使用 true 强制覆盖整个 option
    },
    //双页面跳转
    goToTablePage(){
      router.push({
        path: '/monitor/load',
      })
    },
    // 初始化图表
    initChart() {
      this.chart = echarts.init(this.$refs.chart);
      const option = {
        title: {
          text: '负荷预测趋势',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          formatter: params => {
            const date = dayjs(params[0].axisValue).format('YYYY-MM-DD HH:mm:ss');
            const value = this.unit === 'MW'
              ? (params[0].value[1] / 1000).toFixed(2) + ' MW'
              : params[0].value[1].toFixed(2) + ' kW';
            return `${date}<br/>${value}`;
          }
        },
        xAxis: {
          type: 'time',
          axisLabel: {
            formatter: value => {
              return dayjs(value).format('HH:mm\nMM-DD');
            }
          },
          splitNumber:8
        },
        yAxis: {
          type: 'value',
          name: this.unit === 'MW' ? '负荷值 (MW)' : '负荷值 (kW)'
        },
        dataZoom: [
          {
            type: 'slider',    // 底部滚动条
            show: true,
            xAxisIndex: 0,
            start: 0,
            end: 100    // 默认显示前 50% 数据，用户可拖动
          },
          {
            type: 'inside',    // 鼠标滚轮缩放
            xAxisIndex: 0,
            start: 0,
            end: 50
          }
        ],
        series: [{
          type: 'line',
          smooth: true,
          symbol: 'none',
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.8)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ])
          },
          data: []
        }],

      };
      this.chart.setOption(option);
    },
    // 获取数据
    async fetchData() {
      try {
        const params = {
          ...this.queryParams,
          params: {
            beginTime: this.daterangeTime[0],
            endTime: this.daterangeTime[1],
            granularity: this.timeGranularity
          }
        };

        const { rows } = await listLoad(params);
        this.rawData = rows;
        this.updateChart();
      } catch (error) {
        console.error('数据获取失败:', error);
      }
    },
    // 更新图表数据
    updateChart() {
      const seriesData = this.rawData.map(item => ({
        name: item.time,
        value: [
          new Date(item.time),
          this.unit === 'MW' ? item.predictedLoad / 1000 : item.predictedLoad
        ]
      }));
      const total = seriesData.length;
      const endPercent = total > 0 ? (288 / total) * 100 : 100;

      this.chart.setOption({
        yAxis: {
          name: this.unit === 'MW' ? '负荷值 (MW)' : '负荷值 (kW)'

        },

        series: [{
          data: seriesData
        }],
        dataZoom: [
          { type: 'slider', start: 0, end: endPercent },
          { type: 'inside', start: 0, end: endPercent }
        ]
      });
    },
    // 处理时间粒度变化
    handleTimeChange() {
      this.fetchData();
    },
    // 处理窗口缩放
    handleResize() {
      this.chart && this.chart.resize();
      this.compareChart && this.compareChart.resize();
    }
  }
};
</script>

<style scoped>
.app-container {
  padding: 20px;
}
</style>

<!--<template>-->
<!--  <div class="app-container">-->
<!--    &lt;!&ndash; 控制栏 &ndash;&gt;-->
<!--    <el-form :inline="true" size="small">-->
<!--      <div v-for="(item, index) in timeRanges" :key="index" style="margin-bottom: 10px;">-->
<!--        <el-form-item :label="'时间范围' + (index + 1)">-->
<!--          <el-date-picker-->
<!--            v-model="item.range"-->
<!--            style="width: 400px"-->
<!--            value-format="yyyy-MM-dd HH:mm:ss"-->
<!--            type="datetimerange"-->
<!--            range-separator="-"-->
<!--            start-placeholder="开始时间"-->
<!--            end-placeholder="结束时间"-->
<!--          />-->
<!--        </el-form-item>-->
<!--        <el-form-item>-->
<!--          <el-button type="primary" @click="fetchData(index)">查询曲线 {{ index + 1 }}</el-button>-->
<!--        </el-form-item>-->
<!--      </div>-->

<!--      <el-form-item>-->
<!--        <el-button type="success" icon="el-icon-plus" @click="addTimeRange">添加对比曲线</el-button>-->
<!--      </el-form-item>-->





<!--      <el-form-item>-->
<!--        <el-button type="primary" icon="el-icon-search" @click="fetchData">查询</el-button>-->
<!--      </el-form-item>-->

<!--    </el-form>-->

<!--    <el-button-->
<!--      icon="el-icon-eye" size="mini" @click="goToTablePage"-->
<!--    >负荷预测列表</el-button>-->
<!--    &lt;!&ndash; ECharts 容器 &ndash;&gt;-->
<!--    <div ref="chart" style="width: 100%; height: 600px; margin-top: 20px;"></div>-->
<!--  </div>-->
<!--</template>-->

<!--<script>-->
<!--import { listLoad } from "@/api/system/load";-->
<!--import * as echarts from 'echarts';-->
<!--import dayjs from 'dayjs';-->
<!--import router from "@/router";-->

<!--export default {-->
<!--  name: "LoadVisualization",-->
<!--  data() {-->
<!--    return {-->
<!--      chart: null,-->
<!--      unit: 'kW',-->
<!--      timeGranularity: '15min',-->
<!--      timeRanges: [-->
<!--        {-->
<!--          range: [-->
<!--            dayjs().startOf('day').format('YYYY-MM-DD HH:mm:ss'),-->
<!--            dayjs().add(1, 'day').startOf('day').format('YYYY-MM-DD HH:mm:ss')-->
<!--          ],-->
<!--          data: []-->
<!--        }-->
<!--      ],-->
<!--      queryParams: {-->
<!--        pageNum: 1,-->
<!--        pageSize: 1000-->
<!--      },-->
<!--      colorPalette: [-->
<!--        '#409EFF', '#FF8000', '#67C23A', '#E6A23C', '#F56C6C', '#00C0A9', '#C0C0C0'-->
<!--      ]-->
<!--    };-->
<!--  },-->
<!--  mounted() {-->
<!--    this.initChart();-->
<!--    this.fetchData(0);-->
<!--    window.addEventListener('resize', this.handleResize);-->
<!--  },-->
<!--  beforeDestroy() {-->
<!--    window.removeEventListener('resize', this.handleResize);-->
<!--    if (this.chart) {-->
<!--      this.chart.dispose();-->
<!--    }-->
<!--  },-->
<!--  methods: {-->
<!--    addTimeRange() {-->
<!--      this.timeRanges.push({-->
<!--        range: [],-->
<!--        data: []-->
<!--      });-->
<!--    },-->

<!--    //双页面跳转-->
<!--    goToTablePage(){-->
<!--      router.push({-->
<!--        path: '/monitor/load',-->
<!--      })-->
<!--    },-->
<!--    // 初始化图表-->
<!--    initChart() {-->
<!--      this.chart = echarts.init(this.$refs.chart);-->
<!--      this.updateChart();-->
<!--    },-->
<!--    // 获取数据-->
<!--    async fetchData(index) {-->
<!--      const timeRange = this.timeRanges[index];-->
<!--      const [beginTime, endTime] = timeRange.range;-->

<!--      if (!beginTime || !endTime) {-->
<!--        this.$message.warning(`请选择时间范围 ${index + 1}`);-->
<!--        return;-->
<!--      }-->

<!--      const params = {-->
<!--        ...this.queryParams,-->
<!--        params: {-->
<!--          beginTime,-->
<!--          endTime,-->
<!--          granularity: this.timeGranularity-->
<!--        }-->
<!--      };-->

<!--      try {-->
<!--        const { rows } = await listLoad(params);-->
<!--        const data = rows.map(item => ({-->
<!--          name: item.time,-->
<!--          value: [-->
<!--            new Date(item.time),-->
<!--            this.unit === 'MW' ? item.predictedLoad / 1000 : item.predictedLoad-->
<!--          ]-->
<!--        }));-->

<!--        this.timeRanges[index].data = data;-->
<!--        this.updateChart();-->
<!--      } catch (err) {-->
<!--        console.error(`获取第 ${index + 1} 条曲线失败`, err);-->
<!--      }-->
<!--    }-->
<!--,-->
<!--    // 更新图表数据-->
<!--    updateChart() {-->
<!--      const series = this.timeRanges.map((item, i) => ({-->
<!--        name: `曲线${i + 1}`,-->
<!--        type: 'line',-->
<!--        smooth: true,-->
<!--        symbol: 'none',-->
<!--        data: item.data,-->
<!--        lineStyle: { color: this.colorPalette[i % this.colorPalette.length] },-->
<!--        areaStyle: {-->
<!--          color: this.colorPalette[i % this.colorPalette.length] + '33' // 半透明-->
<!--        }-->
<!--      }));-->

<!--      this.chart.setOption({-->
<!--        legend: {-->
<!--          data: series.map(s => s.name),-->
<!--          top: 30-->
<!--        },-->
<!--        yAxis: {-->
<!--          type: 'value',-->
<!--          name: this.unit === 'MW' ? '负荷值 (MW)' : '负荷值 (kW)'-->
<!--        },-->
<!--        xAxis: {-->
<!--          type: 'time',-->
<!--          axisLabel: {-->
<!--            formatter: value => dayjs(value).format('HH:mm\nMM-DD')-->
<!--          },-->
<!--          splitNumber: 8-->
<!--        },-->
<!--        tooltip: {-->
<!--          trigger: 'axis',-->
<!--          formatter: params => {-->
<!--            const time = dayjs(params[0].axisValue).format('YYYY-MM-DD HH:mm:ss');-->
<!--            return params.map(p => {-->
<!--              const val = this.unit === 'MW' ? (p.value[1]).toFixed(2) + ' MW' : p.value[1].toFixed(2) + ' kW';-->
<!--              return `${p.seriesName}: ${val}`;-->
<!--            }).join('<br/>').replace(/^/, time + '<br/>');-->
<!--          }-->
<!--        },-->
<!--        series-->
<!--      });-->
<!--    }-->
<!--,-->
<!--    // 处理时间粒度变化-->
<!--    handleTimeChange() {-->
<!--      this.fetchData();-->
<!--    },-->
<!--    // 处理窗口缩放-->
<!--    handleResize() {-->
<!--      this.chart && this.chart.resize();-->
<!--    }-->
<!--  }-->
<!--};-->
<!--</script>-->

<!--<style scoped>-->
<!--.app-container {-->
<!--  padding: 20px;-->
<!--}-->
<!--</style>-->
