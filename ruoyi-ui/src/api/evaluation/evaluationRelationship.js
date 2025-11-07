import request from '@/utils/request'

// 查询评价关系列表
export function listEvaluationRelationship(query) {
  return request({
    url: '/evaluation/relationship/list',
    method: 'get',
    params: query
  })
}

// 查询评价关系详细
export function getEvaluationRelationship(id) {
  return request({
    url: '/evaluation/relationship/' + id,
    method: 'get'
  })
}

// 新增评价关系
export function addEvaluationRelationship(data) {
  return request({
    url: '/evaluation/relationship',
    method: 'post',
    data: data
  })
}

// 修改评价关系
export function updateEvaluationRelationship(data) {
  return request({
    url: '/evaluation/relationship',
    method: 'put',
    data: data
  })
}

// 删除评价关系
export function delEvaluationRelationship(ids) {
  return request({
    url: '/evaluation/relationship/' + ids,
    method: 'delete'
  })
}

// 导出评价关系
export function exportEvaluationRelationship(query) {
  return request({
    url: '/evaluation/relationship/export',
    method: 'post',
    params: query
  })
}