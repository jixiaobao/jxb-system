<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="模板名称" prop="templateName">
        <el-input
          v-model="queryParams.templateName"
          placeholder="请输入模板名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="评价人" prop="evaluatorName">
        <el-input
          v-model="queryParams.evaluatorName"
          placeholder="请输入评价人姓名"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="被评价人" prop="evaluatedName">
        <el-input
          v-model="queryParams.evaluatedName"
          placeholder="请输入被评价人姓名"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="关系类型" prop="relationshipType">
        <el-select v-model="queryParams.relationshipType" placeholder="关系类型" clearable size="small">
          <el-option
            v-for="dict in relationshipTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮区域 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['evaluation:relationship:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['evaluation:relationship:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['evaluation:relationship:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['evaluation:relationship:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <!-- 表格区域 -->
    <el-table v-loading="loading" :data="relationshipList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="模板名称" align="center" prop="templateName" />
      <el-table-column label="评价人" align="center" prop="evaluatorName" />
      <el-table-column label="被评价人" align="center" prop="evaluatedName" />
      <!-- 重新添加关系类型列 -->
      <el-table-column label="关系类型" align="center" prop="relationshipType" :formatter="relationshipTypeFormat" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['evaluation:relationship:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['evaluation:relationship:remove']"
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

    <!-- 添加或修改评价关系对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <!-- 考核模板名称放在最上面，改为下拉选择 -->
        <el-form-item label="考核模板" prop="templateId">
          <el-select v-model="form.templateId" placeholder="请选择考核模板" style="width: 100%">
            <el-option
              v-for="template in templateOptions"
              :key="template.id"
              :label="template.templateName"
              :value="template.id"
            />
          </el-select>
        </el-form-item>
        <!-- 评价人改为下拉选择，显示姓名 -->
        <el-form-item label="评价人" prop="evaluatorId">
          <el-select v-model="form.evaluatorId" placeholder="请选择评价人" style="width: 100%">
            <el-option
              v-for="user in userOptions"
              :key="user.userId"
              :label="user.nickName"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
        <!-- 被评价人改为下拉选择，显示姓名 -->
        <el-form-item label="被评价人" prop="evaluatedId">
          <el-select v-model="form.evaluatedId" placeholder="请选择被评价人" style="width: 100%">
            <el-option
              v-for="user in userOptions"
              :key="user.userId"
              :label="user.nickName"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
        <!-- 重新添加关系类型选择器 -->
        <el-form-item label="关系类型" prop="relationshipType">
          <el-select v-model="form.relationshipType" placeholder="请选择关系类型">
            <el-option
              v-for="dict in relationshipTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="dict.dictValue"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listEvaluationRelationship, getEvaluationRelationship, delEvaluationRelationship, addEvaluationRelationship, updateEvaluationRelationship, exportEvaluationRelationship } from "@/api/evaluation/evaluationRelationship";
import { listUser } from "@/api/system/user";
import { listEvaluationTemplate } from "@/api/evaluation/evaluationTemplate";

export default {
  name: "EvaluationRelationship",
  data() {
    return {
      // 用户列表选项
      userOptions: [],
      // 考核模板列表选项
      templateOptions: [],
      // 遮罩层
      loading: true,
      // 是否显示搜索条件
      showSearch: true,
      // 对话框标题
      title: "",
      // 提交加载
      subLoading: false,
      // 总条数
      total: 0,
      // 评价关系表格数据
      relationshipList: [],
      // 对话框是否显示
      open: false,
      // 表单验证状态
      formValid: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        templateName: undefined,
        evaluatorName: undefined,
        evaluatedName: undefined,
        // 重新添加关系类型查询参数
        relationshipType: undefined
      },
      // 表单数据
      form: {
        id: undefined,
        templateId: '',
        evaluatorId: '',
        evaluatedId: '',
        // 重新添加关系类型字段
        relationshipType: '',
        remark: ''
      },
      // 关系类型字典
      // 重新添加关系类型字典
      relationshipTypeOptions: [
        { dictValue: "1", dictLabel: "上级" },
        { dictValue: "2", dictLabel: "同级" },
        { dictValue: "3", dictLabel: "下级" }
      ],
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 表单验证规则
      rules: {
        templateId: [
          { required: true, message: '请选择考核模板', trigger: 'change' }
        ],
        evaluatorId: [
          { required: true, message: '请选择评价人', trigger: 'change' },
          { validator: this.validateEvaluator, trigger: 'change' }
        ],
        evaluatedId: [
          { required: true, message: '请选择被评价人', trigger: 'change' },
          { validator: this.validateEvaluated, trigger: 'change' }
        ],
        // 重新添加关系类型验证规则
        relationshipType: [
          { required: true, message: '请选择关系类型', trigger: 'change' }
        ]
      }
    };
  },
  watch: {
    // 监听表单数据变化，实时更新验证状态
    'form': {
      handler() {
        this.validateForm();
      },
      deep: true
    }
  },
  created() {
    this.getList();
    // 直接使用硬编码的关系类型字典，避免字典API调用失败
    // 如果字典API调用失败，使用默认的字典数据
    this.getDicts("evaluation_relationship_type").then(response => {
      if (response && response.data && response.data.length > 0) {
        this.relationshipTypeOptions = response.data;
      } else {
        console.warn('字典API返回空数据，使用默认关系类型字典');
        // 使用默认的关系类型字典
        this.relationshipTypeOptions = [
          { dictValue: "1", dictLabel: "上级" },
          { dictValue: "2", dictLabel: "同级" },
          { dictValue: "3", dictLabel: "下级" }
        ];
      }
    }).catch(error => {
      console.error('加载关系类型字典失败:', error);
      console.warn('使用默认关系类型字典');
      // 使用默认的关系类型字典
      this.relationshipTypeOptions = [
        { dictValue: "1", dictLabel: "上级" },
        { dictValue: "2", dictLabel: "同级" },
        { dictValue: "3", dictLabel: "下级" }
      ];
    });
    // 加载用户列表和考核模板列表
    this.loadUserOptions();
    this.loadTemplateOptions();
  },
  methods: {
    // 加载用户列表
    loadUserOptions() {
      listUser({ pageSize: 1000, pageNum: 1 }).then(response => {
        console.log('用户列表API返回数据:', response);
        this.userOptions = response.rows || [];
      }).catch(error => {
        console.error('加载用户列表失败:', error);
        this.$message.error('加载用户列表失败');
      });
    },
    // 加载考核模板列表
    loadTemplateOptions() {
      console.log('开始加载考核模板列表...');
      listEvaluationTemplate({ pageSize: 1000, pageNum: 1 }).then(response => {
        console.log('考核模板列表API返回完整响应:', response);
        console.log('考核模板数据:', response.rows);
        console.log('考核模板数据长度:', response.rows ? response.rows.length : 0);
        
        if (response && response.rows) {
          this.templateOptions = response.rows;
          console.log('考核模板选项已设置:', this.templateOptions);
        } else {
          console.warn('考核模板API返回数据格式异常:', response);
          this.templateOptions = [];
        }
      }).catch(error => {
        console.error('加载考核模板列表失败:', error);
        console.error('错误详情:', error.response || error.message);
        this.$message.error('加载考核模板列表失败');
        this.templateOptions = [];
      });
    },
    // 验证表单并更新状态
    validateForm() {
      // 只有在表单打开时才进行验证，避免编辑加载过程中触发不必要的验证
      if (!this.open) {
        return;
      }
      
      if (this.$refs.form) {
        // 只进行自定义验证，不触发element-ui的实时验证（避免警告）
        // 检查必填字段
        const hasEvaluatorId = this.form.evaluatorId && this.form.evaluatorId.trim().length > 0;
        const hasEvaluatedId = this.form.evaluatedId && this.form.evaluatedId.trim().length > 0;
        const hasRelationshipType = this.form.relationshipType !== '';
        const hasTemplateId = this.form.templateId && this.form.templateId.trim().length > 0;
        
        this.formValid = hasEvaluatorId && hasEvaluatedId && hasRelationshipType && hasTemplateId;
      } else {
        this.formValid = false;
      }
    },
    /** 查询评价关系列表 */
    getList() {
      this.loading = true;
      listEvaluationRelationship(this.queryParams).then(res => {
        console.log('评价关系列表API返回数据:', res);
        console.log('关系类型字段值检查:', res.rows ? res.rows.map(item => ({
          id: item.id,
          relationshipType: item.relationshipType,
          typeOf: typeof item.relationshipType
        })) : []);
        
        // 检查评价人姓名字段
        console.log('评价人姓名字段检查:', res.rows ? res.rows.map(item => ({
          id: item.id,
          evaluatorId: item.evaluatorId,
          evaluatorName: item.evaluatorName,
          evaluatedId: item.evaluatedId,
          evaluatedName: item.evaluatedName
        })) : []);
        
        this.relationshipList = res.rows || [];
        this.total = res.total || 0;
        this.loading = false;
      }).catch(error => {
        console.error('获取评价关系列表失败:', error);
        this.$message.error('获取评价关系列表失败');
        this.loading = false;
      });
    },
    // 关系类型字典翻译
    relationshipTypeFormat(row, column) {
      const relationshipType = row.relationshipType;
      
      // 如果字典数据为空，使用默认映射
      if (!this.relationshipTypeOptions || this.relationshipTypeOptions.length === 0) {
        const defaultMap = {'1':'上级','2':'同级','3':'下级'};
        // 兼容处理：如果relationshipType是数字，直接映射；如果是中文，查找对应的键
        if (typeof relationshipType === 'number' || /^\d+$/.test(relationshipType)) {
          return defaultMap[relationshipType] || relationshipType;
        } else {
          // 如果是中文，查找对应的数字代码
          const reverseMap = {'上级': '1', '同级': '2', '下级': '3', 'ä¸çº§': '1', 'åçº§': '2'};
          const numericType = reverseMap[relationshipType];
          return defaultMap[numericType] || relationshipType;
        }
      }
      
      // 如果有字典数据，正常处理
      const option = this.relationshipTypeOptions.find(opt => opt.dictValue == relationshipType);
      return option ? option.dictLabel : relationshipType;
    },
    // 获取关系类型标签样式
    getRelationshipTypeTag(relationshipType) {
      const typeMap = {
        '1': 'success', // 上级 - 绿色
        '2': 'info',    // 同级 - 蓝色
        '3': 'warning'  // 下级 - 橙色
      };
      return typeMap[relationshipType] || '';
    },
    // 搜索按钮操作
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    // 重置按钮操作
    resetQuery() {
      this.$refs.queryForm.resetFields();
      this.handleQuery();
    },
    // 新增按钮操作
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加评价关系";
    },
    // 修改按钮操作
    handleUpdate(row) {
      console.log('编辑行数据:', row);
      this.reset();
      // 尝试多种可能的ID字段名
      const id = row.id || row.relationshipId || row.relationship_id;
      if (!id) {
        this.$message.error('无法获取评价关系ID');
        return;
      }
      getEvaluationRelationship(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改评价关系";
      }).catch(error => {
        console.error('获取评价关系详情失败:', error);
        this.$message.error('获取评价关系详情失败');
      });
    },
    // 删除按钮操作
    handleDelete(row) {
      console.log('删除行数据:', row);
      // 尝试多种可能的ID字段名
      const id = row.id || row.relationshipId || row.relationship_id;
      if (!id) {
        this.$message.error('无法获取评价关系ID');
        return;
      }
      this.$confirm('确定要删除该评价关系吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        delEvaluationRelationship(id).then(() => {
          this.$message.success('删除成功');
          this.getList();
        }).catch(error => {
          console.error('删除评价关系失败:', error);
          this.$message.error('删除失败');
        });
      }).catch(() => {});
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id || item.relationshipId || item.relationship_id);
      this.single = selection.length != 1;
      this.multiple = !selection.length;
    },
    // 提交表单
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.subLoading = true;
          if (this.form.id) {
            // 修改
            updateEvaluationRelationship(this.form).then(() => {
              this.$message.success('修改成功');
              this.open = false;
              this.getList();
              this.subLoading = false;
            }).catch(error => {
              console.error('修改评价关系失败:', error);
              this.$message.error('修改失败');
              this.subLoading = false;
            });
          } else {
            // 新增
            addEvaluationRelationship(this.form).then(() => {
              this.$message.success('新增成功');
              this.open = false;
              this.getList();
              this.subLoading = false;
            }).catch(error => {
              console.error('新增评价关系失败:', error);
              this.$message.error('新增失败');
              this.subLoading = false;
            });
          }
        }
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 重置表单
    reset() {
      this.form = {
        id: undefined,
        templateId: '',
        evaluatorId: '',
        evaluatedId: '',
        relationshipType: '',
        remark: ''
      };
      this.formValid = false;
      if (this.$refs.form) {
        this.$refs.form.resetFields();
      }
    },
    // 导出按钮操作
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有评价关系数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        exportEvaluationRelationship(queryParams);
      });
    },
    // 验证评价人选择
    validateEvaluator(rule, value, callback) {
      if (!value) {
        callback(new Error('请选择评价人'));
        return;
      }
      
      // 检查是否选择了同一人作为评价人和被评价人
      if (value && this.form.evaluatedId && value === this.form.evaluatedId) {
        callback(new Error('评价人和被评价人不能是同一人'));
        return;
      }
      
      // 检查关系是否重复
      if (this.checkDuplicateRelationship()) {
        callback(new Error('该评价关系已存在，请勿重复添加'));
        return;
      }
      
      callback();
    },
    // 验证被评价人选择
    validateEvaluated(rule, value, callback) {
      if (!value) {
        callback(new Error('请选择被评价人'));
        return;
      }
      
      // 检查是否选择了同一人作为评价人和被评价人
      if (value && this.form.evaluatorId && value === this.form.evaluatorId) {
        callback(new Error('评价人和被评价人不能是同一人'));
        return;
      }
      
      // 检查关系是否重复
      if (this.checkDuplicateRelationship()) {
        callback(new Error('该评价关系已存在，请勿重复添加'));
        return;
      }
      
      callback();
    },
    // 检查重复关系
    checkDuplicateRelationship() {
      if (!this.form.templateId || !this.form.evaluatorId || !this.form.evaluatedId || !this.form.relationshipType) {
        return false;
      }
      
      // 检查当前关系是否已存在
      const duplicate = this.relationshipList.find(item => 
        item.templateId === this.form.templateId &&
        item.evaluatorId === this.form.evaluatorId &&
        item.evaluatedId === this.form.evaluatedId &&
        item.relationshipType === this.form.relationshipType
      );
      
      return !!duplicate;
    }
  }
};
</script>