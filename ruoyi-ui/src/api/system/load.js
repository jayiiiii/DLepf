import request from '@/utils/request'

// 查询predicted_load列表
export function listLoad(query) {
  return request({
    url: '/system/load/list',
    method: 'get',
    params: query
  })
}

// 查询predicted_load详细
export function getLoad(time) {
  return request({
    url: '/system/load/' + time,
    method: 'get'
  })
}

// 新增predicted_load
export function addLoad(data) {
  return request({
    url: '/system/load',
    method: 'post',
    data: data
  })
}

// 修改predicted_load
export function updateLoad(data) {
  return request({
    url: '/system/load',
    method: 'put',
    data: data
  })
}

// 删除predicted_load
export function delLoad(time) {
  return request({
    url: '/system/load/' + time,
    method: 'delete'
  })
}
