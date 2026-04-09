import request from '@/utils/request'

// 查询测试列表
export function listTestgenerator(query) {
  return request({
    url: '/test/testgenerator/list',
    method: 'get',
    params: query
  })
}

// 查询测试详细
export function getTestgenerator(id) {
  return request({
    url: '/test/testgenerator/' + id,
    method: 'get'
  })
}

// 新增测试
export function addTestgenerator(data) {
  return request({
    url: '/test/testgenerator',
    method: 'post',
    data: data
  })
}

// 修改测试
export function updateTestgenerator(data) {
  return request({
    url: '/test/testgenerator',
    method: 'put',
    data: data
  })
}

// 删除测试
export function delTestgenerator(id) {
  return request({
    url: '/test/testgenerator/' + id,
    method: 'delete'
  })
}
