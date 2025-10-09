# 360度绩效考评系统 - 前端集成指南

## 项目概述

本项目是基于若依框架开发的360度绩效考评系统前端模块，严格遵循**非侵入式开发**原则，所有代码集中存放在`360-system/frontend`目录中，无需修改若依框架核心文件。

## 已实现功能

- 考核模板列表页面
- API接口封装
- 路由配置
- 非侵入式集成方案

## 快速集成

要将360度绩效考评系统集成到若依框架中，请按照以下步骤操作：

### 步骤1：复制文件

将`360-system/frontend/src`目录下的所有文件和文件夹复制到若依前端项目的对应目录中：

```
360-system/frontend/src/api/evaluation/  --> ruoyi-ui/src/api/
evaluation/
360-system/frontend/src/views/evaluation/  --> ruoyi-ui/src/views/
360-system/frontend/src/router/evaluation.js  --> ruoyi-ui/src/router/
360-system/frontend/src/router/register.js  --> ruoyi-ui/src/router/
360-system/frontend/src/init.js  --> ruoyi-ui/src/
```

### 步骤2：修改主入口文件

在若依前端项目的`src/main.js`文件中，添加以下代码：

```javascript
// 在文件顶部导入初始化函数
import { initEvaluationSystem } from './init'

// 在Vue实例创建后，调用初始化函数
const app = new Vue({
  el: '#app',
  router,
  store,
  render: h => h(App)
})

// 初始化360度绩效考评系统
initEvaluationSystem(app, router)
```

## 验证方法

集成完成后，启动前端项目，按照以下步骤验证功能：

1. **页面访问**：登录系统后，在左侧菜单栏中应该可以看到"360度绩效考评"菜单项
2. **表格验证**：点击"考核模板管理"菜单项，页面应正常加载，表格应显示测试数据
3. **API验证**：打开浏览器开发者工具，在Network面板中可以看到对`/api/evaluation/template/list`接口的调用
4. **控制台验证**：确保浏览器控制台没有JavaScript错误

## 后续开发计划

- 考核模板新增功能
- 考核模板编辑功能
- 考核模板删除功能
- 评价关系管理
- 考核任务管理

## 注意事项

1. 本系统严格遵循非侵入式开发原则，所有修改都在不影响原框架功能的前提下进行
2. 所有API调用均遵循若依框架的接口规范
3. 权限控制使用若依框架的权限指令

## 技术支持

如有任何问题，请参考项目文档或联系开发团队。