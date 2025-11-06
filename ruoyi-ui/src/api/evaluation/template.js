import request from '@/utils/request'

// 查询考核模板列表
export function listTemplate(query) {
  return request({
    url: '/evaluation/template/list',
    method: 'get',
    params: query
  })
}

// 查询考核模板详情
export function getTemplate(id) {
  return request({
    url: '/evaluation/template/' + id,
    method: 'get'
  })
}

// 新增考核模板
export function addTemplate(data) {
  return request({
    url: '/evaluation/template/add',
    method: 'post',
    data: data
  })
}

// 修改考核模板
export function updateTemplate(data) {
  return request({
    url: '/evaluation/template',
    method: 'put',
    data: data
  })
}

// 删除考核模板
export function delTemplate(id) {
  return request({
    url: '/evaluation/template/' + id,
    method: 'delete'
  })
}

// 修改状态
export function changeStatus(id, status) {
  const data = {
    id,
    status
  }
  return request({
    url: '/evaluation/template/changeStatus',
    method: 'put',
    data: data
  })
}