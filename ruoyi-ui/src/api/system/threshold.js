import request from '@/utils/request'

// 查询负荷阈值基准列表
export function listThreshold(query) {
  return request({
    url: '/system/threshold/list',
    method: 'get',
    params: query
  })
}

// 查询负荷阈值基准详细
export function getThreshold(time) {
  return request({
    url: '/system/threshold/' + time,
    method: 'get'
  })
}

// 新增负荷阈值基准
export function addThreshold(data) {
  return request({
    url: '/system/threshold',
    method: 'post',
    data: data
  })
}

// 修改负荷阈值基准
export function updateThreshold(data) {
  return request({
    url: '/system/threshold',
    method: 'put',
    data: data
  })
}

// 删除负荷阈值基准
export function delThreshold(time) {
  return request({
    url: '/system/threshold/' + time,
    method: 'delete'
  })
}
