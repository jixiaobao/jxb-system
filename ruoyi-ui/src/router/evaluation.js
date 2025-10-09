import Layout from '@/layout'

const evaluationRouter = {
  path: '/evaluation',
  component: Layout,
  redirect: '/evaluation/template',
  name: 'Evaluation',
  meta: {
    title: '360度绩效考评',
    icon: 'el-icon-question'
  },
  children: [
    {
      path: 'template',
      name: 'EvaluationTemplate',
      component: () => import('@/views/evaluation/template/index'),
      meta: {
        title: '考核模板管理',
        icon: 'el-icon-document'
      }
    }
  ]
}

export default evaluationRouter