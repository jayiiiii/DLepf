import request from '@/utils/request'

// 查询实际数据列表
export function listTrueload(query) {
  return request({
    url: '/system/trueload/list',
    method: 'get',
    params: query
  })
}

// 查询实际数据详细列表
export function listTrueloadDetail(query) {
  return request({
    url: '/system/trueload/detail',
    method: 'get',
    params: query
  })
}

// 查询实际数据详细
export function getTrueload(id) {
  return request({
    url: '/system/trueload/' + id,
    method: 'get'
  })
}

// 新增实际数据
export function addTrueload(data) {
  return request({
    url: '/system/trueload',
    method: 'post',
    data: data
  })
}

// 修改实际数据
export function updateTrueload(data) {
  return request({
    url: '/system/trueload',
    method: 'put',
    data: data
  })
}

// 删除实际数据
export function delTrueload(id) {
  return request({
    url: '/system/trueload/' + id,
    method: 'delete'
  })
}
