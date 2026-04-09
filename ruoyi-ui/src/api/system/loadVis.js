import request from '@/utils/request'

// 查询predicted_load列表
export function listLoad(query) {
  return request({
    url: '/system/load/list',
    method: 'get',
    params: query
  })
}
