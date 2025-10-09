<template>
  <div class="app-container">
    <!-- 工具栏 -->
    <div class="head-container">
      <el-button
        type="primary"
        icon="el-icon-plus"
        @click="handleAdd"
        size="mini"
      >
        新增
      </el-button>
    </div>

    <!-- 数据表格 - 使用ProTable组件 -->
    <el-table
      v-loading="loading"
      :data="templateList"
      style="width: 100%"
    >
      <el-table-column label="模板名称" prop="templateName" align="center" :show-overflow-tooltip="true" />
      <el-table-column label="状态" align="center" width="100">
        <template slot-scope="scope">
          <span>{{ scope.row.status === '0' ? '正常' : '停用' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" align="center" width="180" />
      <el-table-column label="操作" align="center" width="100">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
          >编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="500px"
      append-to-body
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="模板名称" prop="templateName">
          <el-input
            v-model="form.templateName"
            placeholder="请输入模板名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { publicListTemplate, addTemplate, getTemplate, updateTemplate } from '@/api/evaluation/template'
import { parseTime } from '@/utils/index'
import Pagination from '@/components/Pagination'

export default {
  name: 'EvaluationTemplate',
  components: {
    Pagination
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 总条数
      total: 0,
      // 考核模板列表
      templateList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10
      },
      // 新增对话框显示状态
      open: false,
      // 表单参数
      form: {
        templateId: '',
        templateName: '',
        status: '0'
      },
      // 对话框标题
      title: '',
      // 表单校验规则
      rules: {
        templateName: [
          { required: true, message: '模板名称不能为空', trigger: 'blur' },
          { min: 1, max: 50, message: '长度不能超过50个字符', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 获取列表 - 使用公开接口，无需认证
    getList() {
      this.loading = true
      publicListTemplate().then(response => {
        if (response && response.code === 200) {
          this.templateList = response.data || []
          this.total = this.templateList.length
          console.log('获取考核模板列表成功:', this.templateList)
        } else {
          console.error('获取考核模板列表返回数据格式异常:', response)
          this.templateList = []
          this.total = 0
        }
        this.loading = false
      }).catch(error => {
        console.error('获取考核模板列表失败:', error)
        this.templateList = []
        this.total = 0
        this.loading = false
      })
    },
    // 新增按钮操作
    handleAdd() {
      this.reset()
      this.title = '新增考核模板'
      this.open = true
    },
    // 重置表单
    reset() {
      this.form = {
        templateId: '',
        templateName: '',
        status: '0'
      }
      this.$nextTick(() => {
        this.$refs['form'] && this.$refs['form'].resetFields()
      })
    },
    // 编辑按钮操作
    handleUpdate(row) {
      this.reset()
      const templateId = row.templateId
      getTemplate(templateId).then(response => {
        if (response && response.code === 200) {
          this.form = response.data
          this.title = '编辑考核模板'
          this.open = true
        } else {
          this.$message.error(response?.msg || '获取模板详情失败')
        }
      }).catch(error => {
        console.error('获取模板详情失败:', error)
        this.$message.error('获取模板详情失败，请稍后重试')
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 提交表单
    submitForm() {
      this.$refs['form'].validate((valid) => {
        if (valid) {
          console.log('提交的数据:', this.form)
          const isEdit = this.form.templateId
          const apiMethod = isEdit ? updateTemplate : addTemplate
          const successMessage = isEdit ? '更新成功' : '新增成功'
          
          apiMethod(this.form).then(response => {
            console.log('接口响应:', response)
            if (response && response.code === 200) {
              this.$message.success(successMessage)
              this.open = false
              this.getList()
            } else {
              this.$message.error(response?.msg || `${isEdit ? '更新' : '新增'}失败，响应格式异常`)
            }
          }).catch(error => {
            console.error(`${isEdit ? '更新' : '新增'}考核模板失败:`, error)
            this.$message.error(`${isEdit ? '更新' : '新增'}失败，请稍后重试`)
          })
        }
      })
    },
    // 格式化时间
    parseTime
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.head-container {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
}
</style>