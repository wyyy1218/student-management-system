import request from './request'

export const getRewardPunishmentPage = (params) => {
  return request({
    url: '/reward-punishments/page',
    method: 'get',
    params
  })
}

export const getRewardPunishmentById = (id) => {
  return request({
    url: `/reward-punishments/${id}`,
    method: 'get'
  })
}

export const addRewardPunishment = (data) => {
  return request({
    url: '/reward-punishments',
    method: 'post',
    data
  })
}

export const updateRewardPunishment = (data) => {
  return request({
    url: '/reward-punishments',
    method: 'put',
    data
  })
}

export const deleteRewardPunishment = (id) => {
  return request({
    url: `/reward-punishments/${id}`,
    method: 'delete'
  })
}

