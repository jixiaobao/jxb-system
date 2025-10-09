/**
 * 360度绩效考评系统路由注册
 * 遵循非侵入式开发原则，不修改若依框架核心文件
 */

import evaluationRouter from './evaluation'

// 路由注册函数
export function registerEvaluationRoutes(router) {
  if (router && router.options && router.options.routes) {
    // 将评估模块路由添加到主路由中
    router.options.routes.push(evaluationRouter)
    // 动态添加路由
    router.addRoute(evaluationRouter)
    console.log('360度绩效考评系统路由注册成功')
  } else {
    console.error('路由注册失败：router对象无效')
  }
}