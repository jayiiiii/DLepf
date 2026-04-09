<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="时间">
        <el-date-picker
          v-model="daterangeTime"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        ></el-date-picker>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>

      </el-form-item>
    </el-form>


    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:trueload:add']"
        >新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:trueload:edit']"
        >修改
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple" r
          @click="handleDelete"
          v-hasPermi="['system:trueload:remove']"
        >删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:trueload:export']"
        >导出
        </el-button>
      </el-col>

      <el-dropdown trigger="click" @visible-change="handleDropdownVisibleChange">
        <el-button size="mini">
          列设置<i class="el-icon-arrow-down el-icon--right"></i>
        </el-button>
        <el-dropdown-menu slot="dropdown" style=" padding: 10px;">
          <div v-for="item in columnOptions" :key="item.prop" style="padding: 4px 8px;">
            <el-checkbox v-model="item.visible">{{ item.label }}</el-checkbox>
          </div>
        </el-dropdown-menu>
      </el-dropdown>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="trueloadList"
      @selection-change="handleSelectionChange"
      ref="filterTable"
    >
      <el-table-column type="selection" width="55" align="center"/>

      <el-table-column label="编号" align="center" prop="id"/>
      <el-table-column label="时间" align="center" prop="time"
                       column-key="time"
                       :formatter="formatDetailTime"
                       :filters="[
    { text: '第一季度 (1-3月)', value: 1 },
    { text: '第二季度 (4-6月)', value: 2 },
    { text: '第三季度 (7-9月)', value: 3 },
    { text: '第四季度 (10-12月)', value: 4 }
  ]"
                       :filter-method="filterByQuarter"

      />
      <el-table-column label="日负荷数据(kW)" align="center" prop="trueLoad"/>
      <el-table-column
        v-if="getColumnVisible('maxtem')"
        label="最高温(℃)"
        align="center"
        prop="maxtem"
      />
      <el-table-column
        v-if="getColumnVisible('mintem')"
        label="最低温(℃)"
        align="center"
        prop="mintem"
      />
      <el-table-column
        v-if="getColumnVisible('avgtem')"
        label="平均温(℃)"
        align="center"
        prop="avgtem"
      />
      <el-table-column
        v-if="getColumnVisible('humidity')"
        label="湿度"
        align="center"
        prop="humidity"
        :formatter="formatUnit"
      />
      <el-table-column
        v-if="getColumnVisible('rain')"
        label="降雨量(mm)"
        align="center"
        prop="rain"
      />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:trueload:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:trueload:remove']"
          >删除
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-s-data"
            @click="handleShowDetail(scope.row)"
            v-hasPermi="['system:trueload:list']"
          >日负荷明细
          </el-button>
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

    <!-- 添加或修改实际数据对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="时间" prop="time">
          <el-date-picker
            v-model="form.time"
            style="width: 360px"
            value-format="yyyy-MM-dd"
            format="yyyy-MM-dd"
            type="date"
          ></el-date-picker>

        </el-form-item>
      </el-form>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="负荷数据" prop="trueLoad">
          <el-input v-model="form.trueLoad" placeholder="请输入负荷数据"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 具体数据对话框 -->
    <el-dialog
      title="负荷明细"
      :visible.sync="detailDialogVisible"
      width="600px"
      append-to-body
    >
      <!-- 折线图容器 -->
      <div id="loadChart" style="height: 300px; width: 100%; margin-bottom: 20px;"></div>

      <el-table :data="detailLoadList" border stripe>
        <el-table-column label="编号" type="index" width="60"/>
        <el-table-column label="时间" prop="time" :formatter="formatDialogTime"/>
        <el-table-column label="负荷值(kW)" prop="trueLoad" sortable>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
    <el-button @click="detailDialogVisible = false">关闭</el-button>
  </span>
    </el-dialog>

  </div>
</template>

<script>
import {
  listTrueloadDetail,
  listTrueload,
  getTrueload,
  delTrueload,
  addTrueload,
  updateTrueload
} from "@/api/system/trueload";
import dayjs from "dayjs";
import {listLoad} from "@/api/system/load";
import * as echarts from 'echarts';

export default {
  name: "Trueload",
  data() {
    return {
      //日具体负荷
      //具体负荷数据对话框
      detailDialogVisible: false,
      detailLoadList: [], // 明细数据
      chartInstance: null,
      //隐藏列
      columnOptions: [
        {label: '最高温(℃)', prop: 'maxtem', visible: true},
        {label: '最低温(℃)', prop: 'mintem', visible: true},
        {label: '平均温(℃)', prop: 'avgtem', visible: true},
        {label: '湿度', prop: 'humidity', visible: true},
        {label: '降雨量(mm)', prop: 'rain', visible: true},
      ],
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
      // 实际数据表格数据
      trueloadList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      //时间范围
      daterangeTime: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        time: null,
        trueLoad: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        time: [
          { required: true, message: '请选择日期', trigger: 'change' },
          {
            validator: (rule, value, callback) => {
              if (!value) return callback()

              const selected = new Date(value)
              const today = new Date()
              today.setHours(0, 0, 0, 0)

              selected > today
                ? callback(new Error('不能选择今天之后的日期'))
                : callback()
            },
            trigger: 'change'
          }
        ],
        trueLoad: [
          {required: true, message: "负荷数据不能为空", trigger: "blur"}
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {

    //明细查询
    handleShowDetail(row) {
      let start, end;
      start = dayjs(row.time).startOf('day').format("YYYY-MM-DD");
      end = dayjs(row.time).add(1, 'day').startOf('day').format("YYYY-MM-DD");
      const params = {
        pageNum: 1,
        pageSize: 96, // 保证拉取所有15分钟的数据
        params: {
          beginTime: start,
          endTime: end,
        }
      };
      listTrueloadDetail(params).then(response => {
        this.detailLoadList = response.rows;
        this.detailDialogVisible = true;

        // 等待 DOM 渲染后初始化图表
        this.$nextTick(() => {
          this.renderLoadChart();
        });
      });
    },
    //可视化
    renderLoadChart() {
      const xData = this.detailLoadList.map(item => dayjs(item.time).format('HH:mm'));
      const yData = this.detailLoadList.map(item => item.trueLoad);

      if (!this.chartInstance) {
        this.chartInstance = echarts.init(document.getElementById('loadChart'));
      }

      const option = {
        title: {
          text: '日负荷变化曲线',
          left: 'center',
          top: 10,
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: xData,
          name: '时间',
          axisLabel: {rotate: 45}
        },
        yAxis: {
          type: 'value',
          name: '负荷 (kW)'
        },
        series: [{
          data: yData,
          type: 'line',
          smooth: true,
          name: '负荷值',
          lineStyle: {
            color: '#409EFF'
          }
        }]
      };

      this.chartInstance.setOption(option);
    },
    //具体负荷dialog
    formatDialogTime(row) {
      const raw = row.time;
      return dayjs(row.time).format('YYYY-MM-DD HH:mm');
    },

    //日期筛选器
    resetDateFilter() {
      this.$refs.filterTable.clearFilter('time');
    },
    clearFilter() {
      this.$refs.filterTable.clearFilter();
    },

    filterByQuarter(quarter, row) {
      const month = new Date(row.time).getMonth() + 1;

      if (quarter === 1) return month >= 1 && month <= 3;
      if (quarter === 2) return month >= 4 && month <= 6;
      if (quarter === 3) return month >= 7 && month <= 9;
      if (quarter === 4) return month >= 10 && month <= 12;

      return false;
    },


    //隐藏
    getColumnVisible(prop) {
      const col = this.columnOptions.find(c => c.prop === prop);
      return col ? col.visible : true;
    },
    //数据单位
    formatUnit(row) {
      const raw = row.time;
      return row.humidity + "%";
    },
    //日期格式
    formatDetailTime(row) {
      const raw = row.time;
      return dayjs(row.time).format('YYYY-MM-DD');
    },
    /** 查询实际数据列表 */
    getList() {
      this.loading = true;
      this.queryParams.params = {};
      if (null != this.daterangeTime && '' != this.daterangeTime) {
        this.queryParams.params["beginTime"] = this.daterangeTime[0];
        this.queryParams.params["endTime"] = this.daterangeTime[1];
      }
      listTrueload(this.queryParams).then(response => {
        this.trueloadList = response.rows;
        this.total = response.total;
        this.loading = false;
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
        id: null,
        time: null,
        trueLoad: null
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加实际数据";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getTrueload(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改实际数据";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateTrueload(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addTrueload(this.form).then(response => {
              this.form.id=1107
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
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除实际数据编号为"' + ids + '"的数据项？').then(function () {
        return delTrueload(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/trueload/export', {
        ...this.queryParams
      }, `trueload_${new Date().getTime()}.xlsx`)
    }
  },
  watch: {
    detailDialogVisible(val) {
      if (!val && this.chartInstance) {
        this.chartInstance.dispose();
        this.chartInstance = null;
      }
    }
  }
};
</script>
