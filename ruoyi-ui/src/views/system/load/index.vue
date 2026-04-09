<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">

      <el-form-item label="时间">
        <el-date-picker
          v-model="daterangeTime"
          style="width: 360px"
          value-format="yyyy-MM-dd HH:mm:ss"
          format="yyyy-MM-dd HH:mm"
          type="datetimerange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          :picker-options="pickerOptions"
        ></el-date-picker>
      </el-form-item>

      <el-form-item label="时间粒度"
      style="margin-left: 30px">
        <el-radio-group v-model="timeGranularity" @change="handleQuery">
          <el-radio-button label="15min">15分钟</el-radio-button>
          <el-radio-button label="1h">1小时</el-radio-button>
          <el-radio-button label="24h">24小时</el-radio-button>
        </el-radio-group>
      </el-form-item>

      <el-form-item  label="预测负荷值(kW)" prop="predictedLoad" label-width="150px"
      >
<!--        <el-input-->
<!--          v-model="queryParams.predictedLoad"-->
<!--          placeholder="请输入预测负荷值"-->
<!--          clearable-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
        <el-input
          v-model="queryParams.beginPredictedLoad"
          placeholder="最小值"
          clearable
          style="width: 85px; margin-right: 10px"
          @keyup.enter.native="handleQuery"
        />-
        <el-input
          v-model="queryParams.endPredictedLoad"
          placeholder="最大值"
          clearable
          style="width: 85px"
          @keyup.enter.native="handleQuery"
        />

      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery" style="margin-left: 30px">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">

      <el-col :span="1.5">
        <el-button
          style="margin-left: 30px"
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:load:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">

      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:load:export']"
        >导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-eye" size="mini" @click="goToVisualPage"
        >可视化</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="loadList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
<!--      <el-table-column label="编号" align="center" prop="id" width="55" />-->
<!--      -->
      <el-table-column :label="timeColumnLabel"
                       align="center" prop="time"
                       :formatter="formatTime"/>
<!--      <el-table-column label="预测负荷值（kW）" align="center" prop="predictedLoad"-->
<!--                       :formatter="formatPredictedLoad" />-->
      <!-- 自定义表头 -->
      <el-table-column prop="predictedLoad" align="center">
        <template #header>
          <div style="display: flex; flex-direction: column; align-items: center;">
            <span>预测负荷值</span>
            <el-radio-group v-model="unit" size="mini"
                            style="margin: 2px;">
              <el-radio label="kW" style="margin-right: 10px;">kW(千瓦)</el-radio>
              <el-radio label="MW" >MW(兆瓦)</el-radio>
            </el-radio-group>
          </div>
        </template>

        <!-- 格式化数值 -->
        <template #default="scope">
      <span>
        {{ formatLoadValue(scope.row)  }}
      </span>
        </template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-s-data"
            @click="handleShowDetail(scope.row)"
            v-hasPermi="['system:load:list']"
            v-if="timeGranularity === '1h' || timeGranularity === '24h'"
          >数据</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:load:list']"
            v-if="timeGranularity === '15min'"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:load:remove']"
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

    <!-- 添加或修改predicted_load对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label-width="120px" label="时间" prop="time">
          <el-date-picker
            v-model="form.time"
            type="datetime"
            placeholder="请输入时间"
            value-format="yyyy-MM-dd HH:mm:ss"
            clearable
            :disabled-time="disabledTime"
            @change="onTimeChange"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label-width="120px" label="预测的负荷数据" prop="predictedLoad">
          <el-input
            v-model="form.predictedLoad"
            placeholder="请输入预测的负荷数据"
            clearable
            @keyup.enter.native="handleQuery"
          />
           </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 修改predicted_load对话框 -->
    <el-dialog :title="title" :visible.sync="open2" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label-width="120px" label="时间" prop="time">
          <el-date-picker
            v-model="form.time"
            type="datetime"
            placeholder="请输入时间"
            value-format="yyyy-MM-dd HH:mm:ss"
            disabled
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label-width="120px" label="预测的负荷数据" prop="predictedLoad">
          <el-input
            v-model="form.predictedLoad"
            placeholder="请输入预测的负荷数据"
            clearable
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm2">确 定</el-button>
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
      <el-table :data="detailLoadList" border stripe>
        <el-table-column label="编号" type="index" width="60" />
        <el-table-column label="时间" prop="time" :formatter="formatDetailTime"/>
        <el-table-column label="负荷值(kW)" prop="predictedLoad" sortable>
          <template #default="scope">
            {{ scope.row.predictedLoad.toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
    <el-button @click="detailDialogVisible = false">关闭</el-button>
  </span>
    </el-dialog>

  </div>
</template>

<script>
import { listLoad, getLoad, delLoad, addLoad, updateLoad } from "@/api/system/load";
import dayjs from 'dayjs'
import router from "@/router";

export default {
  name: "Load",
  data() {
    return {
      //时间选择限制
      editpickerOptions:{
        // 禁用不合法的分钟
        disabledMinutes(date) {
          const allowed = [0, 15, 30, 45];
          return Array.from({ length: 60 }, (_, i) => i).filter(i => !allowed.includes(i));
        },
        // 禁用所有非0秒
        disabledSeconds() {
          return Array.from({ length: 60 }, (_, i) => i).filter(i => i !== 0);
        }
      },
      // 开始时间限制
      pickerOptions: {
        onPick: ({ minDate }) => {
          if (minDate) {
            this.startTime = minDate;
          }
        }
        // ,
        // disabledDate: (time) => {
        //   const now = new Date();
        //   now.setMinutes(0, 0, 0); // 精确到当前整点小时
        //   const oneYearMs = 365 * 24 * 60 * 60 * 1000;
        //
        //   // 禁止选择当前时间之前（小时级）
        //   if (time.getTime() < now.getTime()) return true;
        //
        //   return false;
        // }
      },
      //具体负荷数据对话框
      detailDialogVisible: false,
      detailLoadList: [], // 明细数据
      //默认单位
      unit: 'kW',
      //表头
      timeColumnLabel: '时间',
      //时间粒度
      timeGranularity: '15min', // 默认粒度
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
      // predicted_load表格数据
      loadList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      open2: false,
      // 预测的负荷数据时间范围
      daterangeTime: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 16,
        time: null,
        beginPredictedLoad:null,
        endPredictedLoad: null,
      },
      // 表单参数
      form: {
        time: '',
      },
      // 表单校验
      rules: {
        // time: [
        //   {required: true, message: "时间不能为空", trigger: "blur"}
        // ],
        time: [
          {
            required: true,
            message: '请选择时间',
            trigger: 'blur'
          },
          {
            validator: this.validateTimeFormat,
            trigger: 'blur'
          }]
      }
    };
  },
  created() {


    this.getList();
  },

  watch: {
    //根据时间粒度实时修改表格
    timeGranularity(val) {
      if (val === '15min') {
        this.timeColumnLabel = '时间（15分钟）';
      } else if (val === '1h') {
        this.timeColumnLabel = '时间（小时）';
      } else if (val === '24h') {
        this.timeColumnLabel = '时间（天）';
      }
      this.handleQuery(); // 粒度变化时重新查询
    }
  }
,
  methods: {
    validateTimeFormat(rule, value, callback) {
      if (!value) {
        return callback();
      }

      const timeStr = value.split(' ')[1]; // 获取 HH:mm:ss
      if (!timeStr) {
        return callback(new Error('时间格式不正确'));
      }

      const [hh, mm, ss] = timeStr.split(':');

      if (mm !== '00'&&mm !== '15'&&mm !== '30'&&mm !== '45') {
        return callback(new Error('分钟只能为00,15,30,45'));
      }

      if (ss !== '00') {
        return callback(new Error('秒钟只能为00'));
      }

      return callback(); // 校验通过
    },

    onTimeChange(val) {
      if (!val) return;

      const date = new Date(val);

      // 取分钟值，四舍五入到最近的合法值（0,15,30,45）
      const minutes = date.getMinutes();
      const allowedMinutes = [0, 15, 30, 45];
      let nearestMinute = allowedMinutes.reduce((prev, curr) =>
        Math.abs(curr - minutes) < Math.abs(prev - minutes) ? curr : prev
      );

      // 秒数固定为0
      date.setSeconds(0);
      date.setMilliseconds(0);
      date.setMinutes(nearestMinute);

      // 更新修正后的时间
      this.form.time = this.$moment(date).format("YYYY-MM-DD HH:mm:ss");
    },
    disabledTime(date) {
      return {
        disabledMinutes: () => {
          const allowed = [0, 15, 30, 45];
          return Array.from({ length: 60 }, (_, i) => i).filter(i => !allowed.includes(i));
        },
        disabledSeconds: () => {
          return Array.from({ length: 60 }, (_, i) => i !== 0);
        }
      };
    },

    //具体负荷数据对话框
    handleShowDetail(row) {
      let start, end;

      // 判断当前的时间粒度，决定查询范围
      if (this.timeGranularity === '1h') {
        // 小时粒度：展示该小时内的15分钟数据（例如 14:00 ~ 15:00）
        start = dayjs(row.time).startOf('hour').format("YYYY-MM-DD HH:mm:ss");
        end = dayjs(row.time).endOf('hour').format("YYYY-MM-DD HH:mm:ss");
        const params = {
          pageNum: 1,
          pageSize: 1000, // 保证拉取所有15分钟的数据
          params: {
            beginTime: start,
            endTime: end,
            granularity: '15min',
          }
        };

        listLoad(params).then(response => {
          this.detailLoadList = response.rows;
          this.detailDialogVisible = true;
        });

      } else if (this.timeGranularity === '24h') {
        // 天粒度：展示整天的15分钟数据（例如 2025-05-16 00:00 ~ 2025-05-16 23:59:59）
        start = dayjs(row.time).startOf('day').format("YYYY-MM-DD HH:mm:ss");
        end = dayjs(row.time).endOf('day').format("YYYY-MM-DD HH:mm:ss");
        const params = {
          pageNum: 1,
          pageSize: 1000, // 保证拉取所有15分钟的数据
          params: {
            beginTime: start,
            endTime: end,
            granularity: '1h',
          }
        };

        listLoad(params).then(response => {
          this.detailLoadList = response.rows;
          this.detailDialogVisible = true;
        });

      }

    },

    //时间格式调整
    formatTime(row) {
      const raw = row.time;
      if (this.timeGranularity === '15min') {
        return dayjs(raw).format('YYYY-MM-DD HH:mm');
      } else if (this.timeGranularity === '1h') {
        return dayjs(raw).format('YYYY-MM-DD HH')+"时";
        return raw; // 已为 "2025-06-08 22时" 格式
      } else if (this.timeGranularity === '24h') {
        return dayjs(raw).format('YYYY-MM-DD');
        return raw; // 已为 "2025-06-08"
      }
      return raw;
      //return dayjs(row.time).format('YYYY-MM-DD HH:mm');
    },
    //具体负荷dialog
    formatDetailTime(row) {
      const raw = row.time;
      if (this.timeGranularity === '1h')
     return dayjs(row.time).format('YYYY-MM-DD HH:mm');
      else
        return dayjs(row.time).format('YYYY-MM-DD HH')+"时";
    },


    //负荷数值小数位数限制
    formatPredictedLoad(row, column, cellValue, index) {
      if (cellValue != null) {
        return cellValue.toFixed(2); // 格式化为两位小数
      }
      return '';
    },
    //千瓦 兆瓦转化
    formatLoadValue(row) {
      if (this.unit === 'MW') {
        return (row.predictedLoad / 1000).toFixed(2);
      }
      return row.predictedLoad.toFixed(2);
    },
    /** 查询predicted_load列表 */
    // getList() {
    //   this.loading = true;
    //   this.queryParams.params = {};
    //   if (null != this.daterangeTime && '' != this.daterangeTime) {
    //     this.queryParams.params["beginTime"] = this.daterangeTime[0] ;
    //     this.queryParams.params["endTime"] = this.daterangeTime[1] ;
    //   }
    //   listLoad(this.queryParams).then(response => {
    //     this.loadList = response.rows;
    //     this.total = response.total;
    //     this.loading = false;
    //   });
    // },
    getList() {

      this.loading = true;
      this.queryParams.params = {};
      if (this.daterangeTime && this.daterangeTime.length) {
        this.queryParams.params["beginTime"] = this.daterangeTime[0];
        this.queryParams.params["endTime"] = this.daterangeTime[1];
      }
      this.queryParams.params["granularity"] = this.timeGranularity; // 加入时间粒度
      this.queryParams.params["beginPredictedLoad"] = this.queryParams.beginPredictedLoad;
      this.queryParams.params["endPredictedLoad"] = this.queryParams.endPredictedLoad;
      if(this.queryParams.params["beginPredictedLoad"]==null)this.queryParams.params["beginPredictedLoad"]=0;

      const now = new Date();
      now.setMinutes(0);
      now.setSeconds(0);
      now.setMilliseconds(0);
      const pad = (n) => (n < 10 ? '0' + n : n);
      const formatted = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:00:00`;
      if( !this.daterangeTime[0])this.queryParams.params["beginTime"] = formatted;
      console.log( this.queryParams.params["beginTime"] )

      listLoad(this.queryParams).then(response => {
        this.loadList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    }
    ,

    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        time: null,
        predictedLoad: null,
        beginPredictedLoad:null,
        endPredictedLoad: null,
      };
      this.resetForm("form");
    },
    /** 可视化跳转按钮操作 */
    goToVisualPage(){
      router.push({
        path: '/monitor/loadVis',
      })
    },

    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    /** 重置按钮操作 */
    resetQuery() {
      this.daterangeTime = [];
      this.queryParams={};
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.time)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加预测负荷记录";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const time = row.time || this.ids
      this.timeGranularity='15min'
      this.queryParams.params["granularity"] = this.timeGranularity; // 加入时间粒度
      getLoad(time).then(response => {
        this.form = response.data;
        this.open2 = true;
        this.title = "修改预测负荷";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          // if (this.form.time != null) {
          //   updateLoad(this.form).then(response => {
          //     this.$modal.msgSuccess("修改成功");
          //     this.open = false;
          //     this.getList();
          //   });
          // } else {
            addLoad(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          // }
        }
      });
    },
    submitForm2() {
      this.$refs["form"].validate(valid => {
        if (valid) {

            updateLoad(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });

        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const times = row.time || this.ids;
      this.$modal.confirm('是否确认删除' + times + '"的数据项？').then(function () {
        return delLoad(times);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/load/export', {
        ...this.queryParams
      }, `load_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
