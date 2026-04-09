<template>
  <div class="app-container">


    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="时间">
        <el-date-picker

          v-model="daterangeTime"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          format="MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          unlink-panels
          @focus="onDatePickerVisibleChange"
        ></el-date-picker>
      </el-form-item>


      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          plain-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['system:threshold:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:threshold:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:threshold:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:threshold:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="thresholdList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="时间" align="center" prop="time">
        <template slot-scope="scope">
          {{ formatTime(scope.row.time) }}
        </template>
      </el-table-column>

      <el-table-column label="阈值" align="center" prop="threshold"
                       sortable/>
      <el-table-column label="标准差" align="center" prop="dataStandard"
                       sortable/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:threshold:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:threshold:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改负荷阈值基准对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
<!--        <el-form-item label="" prop="time">-->
<!--          <el-date-picker clearable-->
<!--            v-model="form.time"-->
<!--            type="date"-->
<!--            value-format="yyyy-MM-dd"-->
<!--            placeholder="请选择">-->
<!--          </el-date-picker>-->
<!--        </el-form-item>-->
        <el-form-item label="电力负荷阈值" label-width="100px" prop="threshold" >
          <el-input v-model="form.threshold" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="标准差"  label-width="100px" prop="dataStandard">
          <el-input v-model="form.dataStandard" placeholder="请输入" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button class="a" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>




<script>
import { listThreshold, getThreshold, delThreshold, addThreshold, updateThreshold } from "@/api/system/threshold";
import dayjs from "dayjs";
import * as echarts from 'echarts';

export default {
  name: "Threshold",
  data() {
    return {
      chartInstance: null,
      chartData: [],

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
      // 负荷阈值基准表格数据
      thresholdList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 时间范围
      daterangeTime: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 16,
        time: null,
        threshold: null,
        dataStandard: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  created() {
    this.getList();
  },
  mounted() {
    this.$nextTick(() => {
      const headerDivs = document.querySelectorAll('.el-date-range-picker__header > div');
      headerDivs.forEach(div => {
        const fullText = div.innerText;
        const monthText = fullText.split('年')[1]?.trim() || '';
        div.setAttribute('data-month', monthText);
      });
    });
    this.initChart(); // 初始化图表
    this.getList();   // 获取数据

  },

  methods: {
    onDatePickerVisibleChange(visible) {
      if (!visible) return;

      this.$nextTick(() => {
        // 定义处理所有 header 的函数
        const checkAndModify = () => {
          // 找到所有 header 内的 div
          const headerDivs = document.querySelectorAll('.el-date-range-picker__header > div');
          if (!headerDivs.length) return;

          // 定义文本更新函数
          const updateText = (div) => {
            const fullText = div.innerText;
            const match = fullText.match(/年\s*(.*)/);
            if (match && match[1]) {
              div.innerText = match[1].trim(); // 只保留“年”后内容
            }
          };

          // 遍历每个 header div，更新并监听变化
          headerDivs.forEach(div => {
            updateText(div);

            // 创建 MutationObserver 监听文本变化（如切换月份）
            const observer = new MutationObserver(() => updateText(div));
            observer.observe(div, {
              childList: true,
              characterData: true,
              subtree: true,
            });
          });
        };

        // 延迟一点，确保弹窗渲染完成
        setTimeout(checkAndModify, 50);
      });
    },



    // 初始化 ECharts 实例
    initChart() {
      this.chartInstance = echarts.init(this.$refs.chartRef);
    },

    // 更新图表数据
    updateChart() {
      const xData = this.thresholdList.map(item =>
        dayjs(item.time).format('MM-DD HH:mm:ss')
      );
      const yData = this.thresholdList.map(item => item.threshold);

      const option = {
        title: {
          text: '未来24小时负荷阈值变化',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: xData
        },
        yAxis: {
          type: 'value',
          name: '阈值'
        },
        series: [
          {
            name: '阈值',
            type: 'line',
            smooth: true,
            data: yData,
            itemStyle: {
              color: '#409EFF'
            }
          }
        ]
      };

      this.chartInstance.setOption(option);
      },
    //格式化日期时间
    formatTime(time) {
      return dayjs(time).format('MM-DD HH:mm:ss');
    },
    /** 查询负荷阈值基准列表 */
    getList() {
      this.loading = true;
      this.queryParams.params = {};
      if (this.daterangeTime && this.daterangeTime.length === 2) {
        this.queryParams.params["beginTime"] = this.daterangeTime[0];
        this.queryParams.params["endTime"] = dayjs(this.daterangeTime[1]).add(1, 'day').format('YYYY-MM-DD HH:mm:ss');
      }
      listThreshold(this.queryParams).then(response => {
        this.thresholdList = response.rows;
        this.total = response.total;
        this.loading = false;
        this.updateChart(); // 更新图表数据
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        time: null,
        threshold: null,
        dataStandard: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.daterangeTime = [];
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.time)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加负荷阈值基准";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const time = row.time || this.ids
      getThreshold(time).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改负荷阈值基准";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.time != null) {
            updateThreshold(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addThreshold(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const times = row.time || this.ids;
      this.$modal.confirm('是否确认删除该数据项？').then(function() {
        return delThreshold(times);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/threshold/export', {
        ...this.queryParams
      }, `threshold_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>

<style>
/*选择日期，年份的隐藏 */


/* 隐藏年份文本，但保留月份选择器 */

.el-date-range-picker__header {
  span:nth-child(3) { /*第三个标签是span的标签，把它隐藏*/
    display: none;
  }
  button:nth-child(1) {
    display: none;
  }
  button:nth-child(5) {
    display: none;
  }
}

</style>
