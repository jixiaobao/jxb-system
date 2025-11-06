import request from '@/utils/request'

// 查询考核模板列表
export function listEvaluationTemplate(query) {
  return request({
    url: '/evaluation/template/list',
    method: 'get',
    params: query
  })
}

// 查询考核模板详细
export function getEvaluationTemplate(id) {
  return request({
    url: '/evaluation/template/' + id,
    method: 'get'
  })
}

// 新增考核模板
export function addEvaluationTemplate(data) {
  return request({
    url: '/evaluation/template/add',
    method: 'post',
    data: data
  })
}

// 修改考核模板
export function updateEvaluationTemplate(data) {
  return request({
    url: '/evaluation/template',
    method: 'put',
    data: data
  })
}

// 删除考核模板
export function delEvaluationTemplate(ids) {
  return request({
    url: '/evaluation/template/' + ids,
    method: 'delete'
  })
}

// 导出考核模板
export function exportEvaluationTemplate(query) {
  return request({
    url: '/evaluation/template/export',
    method: 'post',
    params: query
  })
}