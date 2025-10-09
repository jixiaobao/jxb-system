import request from '@/utils/request'

// 查询考核模板列表
export function listTemplate(query) {
  return request({
    url: '/api/evaluation/template/list',
    method: 'get',
    params: query
  })
}

// 查询考核模板列表（公开接口）
export function publicListTemplate() {
  return request({
    url: '/api/evaluation/template/public/list',
    method: 'get'
  })
}

// 查询考核模板列表（测试接口）
export function testListTemplate() {
  return request({
    url: '/api/evaluation/template/test/list',
    method: 'get'
  })
}

// 新增考核模板
export function addTemplate(data) {
  return request({
    url: '/api/evaluation/template/add',
    method: 'post',
    data: data
  })
}

// 获取考核模板详情
export function getTemplate(templateId) {
  return request({
    url: `/api/evaluation/template/${templateId}`,
    method: 'get'
  })
}

// 更新考核模板
export function updateTemplate(data) {
  return request({
    url: '/api/evaluation/template/update',
    method: 'put',
    data: data
  })
}