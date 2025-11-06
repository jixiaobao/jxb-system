<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="small"
          @click="handleAdd"
          v-hasPermi="['evaluation:template:add']"
        >新增</el-button>
      </el-col>
    </el-row>

    <!-- 使用ProTable组件 -->
    <el-table
      v-loading="loading"
      :data="templateList"
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="模板名称" prop="templateName" align="center" />
      <el-table-column label="状态" prop="status" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.status === '0' ? '正常' : '停用' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" align="center" width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['evaluation:template:edit']"
          >编辑</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['evaluation:template:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 新增对话框 -->
    <el-dialog
      :title="'新增考核模板'"
      :visible.sync="open"
      width="500px"
      append-to-body
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="模板名称" prop="templateName">
          <el-input
            v-model="form.templateName"
            placeholder="请输入模板名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="form.status"
            placeholder="请选择状态"
            style="width: 100%"
          >
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入备注信息"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm" :disabled="!formValid" :loading="subLoading">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listEvaluationTemplate, getEvaluationTemplate, addEvaluationTemplate, updateEvaluationTemplate, delEvaluationTemplate } from "@/api/evaluation/evaluationTemplate";

export default {
  name: "EvaluationTemplate",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 提交加载
      subLoading: false,
      // 总条数
      total: 0,
      // 考核模板表格数据
      templateList: [],
      // 对话框是否显示
      open: false,
      // 表单验证状态
      formValid: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10
      },
      // 表单数据
      form: {
        templateId: undefined,
        templateName: '',
        status: '0',
        remark: ''
      },
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 表单验证规则
      rules: {
        templateName: [
          { required: true, message: '请输入模板名称', trigger: 'blur' },
          { min: 2, max: 100, message: '模板名称长度在 2 到 100 个字符', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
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
  },
  methods: {
    // 验证表单并更新状态
    validateForm() {
      // 只有在表单打开时才进行验证，避免编辑加载过程中触发不必要的验证
      if (!this.open) {
        return;
      }
      
      if (this.$refs.form) {
        // 只进行自定义验证，不触发element-ui的实时验证（避免警告）
        // 检查必填字段
        const hasTemplateName = this.form.templateName && this.form.templateName.trim().length >= 2 && this.form.templateName.trim().length <= 100;
        const hasStatus = this.form.status !== '';
        
        this.formValid = hasTemplateName && hasStatus;
      } else {
        this.formValid = false;
      }
    },
    /** 查询考核模板列表 */
    getList() {
      this.loading = true;
      listEvaluationTemplate(this.queryParams).then(res => {
        this.templateList = res.rows || [];
        this.total = res.total || 0;
        this.loading = false;
      }).catch(error => {
        console.error('获取考核模板列表失败:', error);
        this.$message.error('获取考核模板列表失败');
        this.loading = false;
      });
    },
    // 新增按钮操作
    handleAdd() {
      this.reset();
      this.open = true;
    },
    // 修改按钮操作
    handleUpdate(row) {
      console.log('编辑行数据:', row);
      this.reset();
      // 尝试多种可能的ID字段名
      const templateId = row.templateId || row.id || row.template_id;
      if (!templateId) {
        this.$message.error('无法获取模板ID');
        return;
      }
      getEvaluationTemplate(templateId).then(response => {
        this.form = response.data;
        this.open = true;
      }).catch(error => {
        console.error('获取考核模板详情失败:', error);
        this.$message.error('获取考核模板详情失败');
      });
    },
    // 删除按钮操作
    handleDelete(row) {
      console.log('删除行数据:', row);
      // 尝试多种可能的ID字段名
      const templateId = row.templateId || row.id || row.template_id;
      if (!templateId) {
        this.$message.error('无法获取模板ID');
        return;
      }
      this.$confirm('确定要删除该考核模板吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        delEvaluationTemplate(templateId).then(() => {
          this.$message.success('删除成功');
          this.getList();
        }).catch(error => {
          console.error('删除考核模板失败:', error);
          this.$message.error('删除失败');
        });
      }).catch(() => {});
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.templateId || item.id || item.template_id);
      this.single = selection.length != 1;
      this.multiple = !selection.length;
    },
    // 提交表单
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.subLoading = true;
          if (this.form.templateId) {
            // 修改
            updateEvaluationTemplate(this.form).then(() => {
              this.$message.success('修改成功');
              this.open = false;
              this.getList();
              this.subLoading = false;
            }).catch(error => {
              console.error('修改考核模板失败:', error);
              this.$message.error('修改失败');
              this.subLoading = false;
            });
          } else {
            // 新增
            addEvaluationTemplate(this.form).then(() => {
              this.$message.success('新增成功');
              this.open = false;
              this.getList();
              this.subLoading = false;
            }).catch(error => {
              console.error('新增考核模板失败:', error);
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
        templateId: undefined,
        templateName: '',
        status: '0',
        remark: ''
      };
      this.formValid = false;
      if (this.$refs.form) {
        this.$refs.form.resetFields();
      }
    }
  }
};
</script>