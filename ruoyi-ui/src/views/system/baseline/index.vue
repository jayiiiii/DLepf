<template>
  <div class="app-container">




    <el-row style="display: flex; justify-content: space-between;">
      <!-- 未来24小时 -->
      <el-card style="width: 50%; margin: 20px;">
        <div style="font-size: 18px;font-weight: bold; margin-bottom: 10px;">未来24小时</div>
        <div ref="chart24h" style="width: 100%; height: 400px;"></div>

      </el-card>

      <el-card style="width: 60%; margin: 20px auto;">
<!--        <div style="margin-bottom: 10px; font-weight: bold; font-size: 16px; color: #409EFF;">-->
<!--          未来24小时负荷统计-->
<!--        </div>-->
<!--        <el-table-->
<!--          :data="[-->
<!--      { label: '总预测负荷', value: totalPredictedLoad24h + ' kW', time: '' },-->
<!--      { label: '最高负荷', value: maxLoadPoint24h ? maxLoadPoint24h.value + ' kW' : '', time: maxLoadPoint24h ? maxLoadPoint24h.time : '' },-->
<!--      { label: '最低负荷', value: minLoadPoint24h ? minLoadPoint24h.value + ' kW' : '', time: minLoadPoint24h ? minLoadPoint24h.time : '' }-->
<!--    ]"-->
<!--          :show-header="true"-->
<!--          border-->
<!--          size="small"-->
<!--          style="width: 100%; max-width: 600px; margin: 0 auto;"-->
<!--        >-->
<!--          <el-table-column prop="label" label="指标" width="140" />-->
<!--          <el-table-column prop="value" label="负荷值" width="160" />-->
<!--          <el-table-column prop="time" label="时间点" />-->
<!--        </el-table>-->
        <!-- 替换 el-table 的位置 -->
        <div style="font-weight: bold; margin-bottom: 10px; font-size: 18px; color: #409EFF;">
          未来24小时负荷统计
        </div>

        <div style="display: flex; justify-content: space-around; flex-wrap: wrap; margin-bottom: 20px;">
          <!-- 总预测负荷 -->
          <div style="width: 160px; height: 160px; border-radius: 50%; background: #f1d7fd; display: flex; flex-direction: column; justify-content: center; align-items: center; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); margin: 10px;">
            <div style=" color: #b940ff;">总预测负荷</div>
            <div class="stat-circle">{{ totalPredictedLoad24h }} kW</div>
          </div>

          <!-- 最高负荷 -->
          <div style="width: 160px; height: 160px; border-radius: 50%; background: #FFF7E6; display: flex; flex-direction: column; justify-content: center; align-items: center; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); margin: 10px;">
            <div style=" color: #FA8C16;">最高负荷</div>
            <div class="stat-circle" >{{ maxLoadPoint24h ? maxLoadPoint24h.value : '' }} kW</div>
            <div style="font-size: 13px; margin-top: 4px; color: #999;">{{ maxLoadPoint24h ? maxLoadPoint24h.time : '' }}</div>
          </div>

          <!-- 最低负荷 -->
          <div style="width: 160px; height: 160px; border-radius: 50%; background: #F6FFED; display: flex; flex-direction: column; justify-content: center; align-items: center; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); margin: 10px;">
            <div style=" color: #52C41A;">最低负荷</div>
            <div class="stat-circle">{{ minLoadPoint24h ? minLoadPoint24h.value : '' }} kW</div>
            <div style="font-size: 13px; margin-top: 4px; color: #999;">{{ minLoadPoint24h ? minLoadPoint24h.time : '' }}</div>
          </div>
        </div>


       <div style="font-size: 18px;font-weight: bold; margin-bottom: 10px;color: #409EFF;margin-top: 10px">
          24小时负荷超出阈值警示
        </div>
        <el-table :data="warningList" size="small" style="width: 100%;" border>
          <el-table-column label="编号" prop="index" width="60"></el-table-column>
          <el-table-column label="时间点" prop="time"></el-table-column>
          <el-table-column label="Delta值" prop="delta"></el-table-column>
        </el-table>
      </el-card>




    </el-row>

    <el-row style="display: flex; justify-content: center;">
      <el-card style="width: 100%; margin: 20px;">
        <div style="font-weight: bold; margin-bottom: 10px;">未来一周</div>
        <div ref="chart7d" style="width: 100%; height: 400px;"></div>

      </el-card>
    </el-row>







  </div>
</template>

<script>
import { listLoad, getLoad, delLoad, addLoad, updateLoad } from "@/api/system/load";
import { listThreshold, getThreshold, delThreshold, addThreshold, updateThreshold } from "@/api/system/threshold";

import * as echarts from 'echarts';
import dayjs from 'dayjs'

export default {
  name: "Baseline",
  data() {
    return {
      //总负荷计算
      totalPredictedLoad24h: 0,
      //24h内最大最小
      maxLoadPoint24h: null,
      minLoadPoint24h: null,
      //预警表格
      warningList: [],

      //折线图
      chartInstance24h: null,
      chartInstance7d: null,

      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // load_baseline表格数据
      baselineList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 预测的负荷数据时间范围
      daterangeTime: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        time: null,
        predictedLoad: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        time: [
          { required: true, message: "时间不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    //折线图查询
    // 加载未来数据
    loadFutureData(type) {
      const now = new Date();
      let startTime;
      let endTime;

      if (type === '24h') {
        startTime = dayjs(now).format("YYYY-MM-DD HH:00:00"); // 当前小时（不重置分钟秒）
        endTime = dayjs(now).add(24, 'hour').format("YYYY-MM-DD HH:00:00");
      } else if (type === '7d') {
        startTime = dayjs().startOf('day').format("YYYY-MM-DD 00:00:00");
        endTime = dayjs(now).add(7, 'day').endOf('day').format("YYYY-MM-DD HH:mm:ss");
      }

      const params = {
        pageNum: 1,
        pageSize: 1000,
        params: {
          beginTime: startTime,
          endTime: endTime
        }
      };

      // listLoad(params).then(response => {
      //   const data = response.rows || [];
      //   this.renderChart(data,type);
      // });
      // 并发获取预测负荷和基准线
      Promise.all([listLoad(params), listThreshold(params)]).then(([loadRes, thresholdRes]) => {
        const loadData = loadRes.rows || [];
        const thresholdData = thresholdRes.rows || [];
        this.renderChart(loadData, thresholdData, type);
      });
    },

    // 渲染 ECharts 折线图
    renderChart(loadData, thresholdData, type) {
      const xData = loadData.map(item => item.time);
      const yLoad = loadData.map(item => item.predictedLoad);

      // 按照预测时间生成基准线数据（需要确保时间一致）
      // const thresholdMap = new Map(thresholdData.map(item => [item.time, item.threshold]));
      // const yThreshold = xData.map(time => thresholdMap.get(time) ?? null); // 若无数据填null
      // const yThreshold = yLoad.map(v => {
      //   if (v != null) {
      //     const delta = Math.floor(Math.random() * 2001) - 1000; // 每个点的独立偏移
      //     return v + delta;
      //   } else {
      //     return null;
      //   }
      // });
      const maxDelta = 1000;       // 单点最大偏移
      const maxDeltaStep = 200;    // 相邻两点最大偏移差

      let previousDelta = Math.floor(Math.random() * (2 * maxDelta + 1)) - maxDelta;

      const yThreshold = yLoad.map((v, i) => {
        if (v != null) {
          // 生成一个与前一项不差太多的新 delta
          let delta;
          let attempts = 0;
          do {
            delta = Math.floor(Math.random() * (2 * maxDelta + 1)) - maxDelta;
            attempts++;
          } while (Math.abs(delta - previousDelta) > maxDeltaStep && attempts < 18); // 最多尝试10次

          previousDelta = delta;
          return v + delta;
        } else {
          return null;
        }
      });

      const chartRef = type === '24h' ? this.$refs.chart24h : this.$refs.chart7d;
      const chartInstance = echarts.init(chartRef);

      const option = {
        title: {text: '未来负荷预测 vs 基准线', left: 'center'},
        tooltip: {trigger: 'axis'},
        legend: {
          top: 30,
          data: ['预测负荷', '基准线']
        },
        grid: {
          left: '15%',
          right: '10%',
          top: 80,
          bottom: 80  // 增加底部留白，默认大约是 60，改成 100 或更大
        },
        xAxis: {
          type: 'category',
          data: xData,
          name: '时间',
          axisLabel: {
            rotate: 45,

            formatter: function (value, index) {
              if (type === '7d' && (index % 6 === 0 || index % 12 === 0)) {
                return dayjs(value).format('YYYY-MM-DD');
              } else if (type === '24h') {
                return dayjs(value).format('MM-DD hh:mm:ss');
                return value;
              }
              return '';
            }
          }
        },
        yAxis: {
          type: 'value',
          name: '负荷 (kW)'
        },
        series: [
          {
            name: '预测负荷',
            type: 'line',
            data: yLoad,
            smooth: true,
            lineStyle: {color: '#5470C6'}
          },
          {
            name: '基准线',
            type: 'line',
            data: yThreshold,
            smooth: true,
            lineStyle: {color: '#EE6666', type: 'dashed'}
          }
        ]
      };

      chartInstance.setOption(option);

      if (type === '24h') {
        this.chartInstance24h = chartInstance;
        // 计算未来24小时预测总负荷
        const total = yLoad.reduce((sum, val) => sum + (val || 0), 0);
        this.totalPredictedLoad24h = total.toFixed(2);
        //统计min max
        let max = -Infinity, min = Infinity;
        let maxTime = '', minTime = '';
        yLoad.forEach((val, idx) => {
          if (val != null) {
            if (val > max) {
              max = val;
              maxTime = xData[idx];
            }
            if (val < min) {
              min = val;
              minTime = xData[idx];
            }
          }
        });
        this.maxLoadPoint24h = {
          time: dayjs(maxTime).format('MM-DD HH:mm'),
          value: max.toFixed(2)
        };

        this.minLoadPoint24h = {
          time: dayjs(minTime).format('MM-DD HH:mm'),
          value: min.toFixed(2)

        }

      }

      // 预警列表
      if (type === '24h') {
        // 生成 delta 列表
        const deltaList = xData.map((time, index) => {
          const delta = yLoad[index] != null && yThreshold[index] != null
            ? yLoad[index] - yThreshold[index]
            : null;
          return { time, delta };
        });

        // 渲染图表时，提前建立时间 -> threshold 映射
        const thresholdMap = new Map(thresholdData.map(item => [dayjs(item.time).format('YYYY-MM-DD HH:mm:ss'),  item.dataStandard]));

        // 不再发请求，直接在本地查找 thresholdMap
        const warningList = deltaList
          .map(({ time, delta }) => {
            const formattedTime = dayjs(time).format('YYYY-MM-DD HH:mm:ss');
            const dataStandard = thresholdMap.get(formattedTime);
            console.log(dataStandard,delta)
            if (delta != null && dataStandard != null && Math.abs(delta) >Math.abs( dataStandard)) {
              return { time: formattedTime, delta };
            }
            return null;
          })
          .filter(item => item !== null)
          .map((item, index) => ({
            index: index + 1,
            time: item.time,
            delta: item.delta.toFixed(2)
          }));

        this.warningList = warningList;
      }
      if (type === '7d') this.chartInstance7d = chartInstance;




    },


    /** 查询load_baseline列表 */
    getList() {
      this.loading = true;
      this.queryParams.params = {};
      if (null != this.daterangeTime && '' != this.daterangeTime) {
        this.queryParams.params["beginTime"] = this.daterangeTime[0];
        this.queryParams.params["endTime"] = this.daterangeTime[1];
      }
      listLoad(this.queryParams).then(response => {
        this.baselineList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },


  },
  mounted() {
    this.loadFutureData('24h');
    this.loadFutureData('7d');
  }

};
</script>
<style>
/* 原始数字样式 */
.stat-circle {
  font-size:18px;
margin-top: 8px;
  transition: font-size 0.3s ease;
}

/* 鼠标悬浮圆圈时字体缩小为 20px */
.stat-circle:hover {
  font-size: 22px;
}

</style>
