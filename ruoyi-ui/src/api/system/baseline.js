import request from '@/utils/request'

// 查询load_baseline列表
export function listBaseline(query) {
  return request({
    url: '/system/load/list',
    method: 'get',
    params: query
  })
}

// 查询load_baseline详细
export function getBaseline(time) {
  return request({
    url: '/system/load/' + time,
    method: 'get'
  })
}

// 新增load_baseline
export function addBaseline(data) {
  return request({
    url: '/system/load',
    method: 'post',
    data: data
  })
}

// 修改load_baseline
export function updateBaseline(data) {
  return request({
    url: '/system/load',
    method: 'put',
    data: data
  })
}

// 删除load_baseline
export function delBaseline(time) {
  return request({
    url: '/system/load/' + time,
    method: 'delete'
  })
}
