/**
 * 360度绩效考评系统初始化
 * 遵循非侵入式开发原则，提供统一的入口点
 */

import { registerEvaluationRoutes } from './router/register'

// 初始化函数
export function initEvaluationSystem(app, router) {
  console.log('开始初始化360度绩效考评系统...')
  
  // 注册路由
  if (router) {
    registerEvaluationRoutes(router)
  }
  
  console.log('360度绩效考评系统初始化完成')
}

// 导出默认初始化函数
export default { initEvaluationSystem }