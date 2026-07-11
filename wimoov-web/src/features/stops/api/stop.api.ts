import { apiDelete, apiGet, apiPost, apiPut } from '@/shared/api/api-client'
import type { PageResponse } from '@/shared/types/page'
import type { StopResponse } from '@/shared/types/stop'
import type { CreateStopRequest, UpdateStopRequest } from '../types/stop.types'

export const stopApi = {
  listStops: (page: number, size: number) =>
    apiGet<PageResponse<StopResponse>>('/stops', { params: { page, size } }),
  getStop: (id: string) => apiGet<StopResponse>(`/stops/${id}`),
  createStop: (payload: CreateStopRequest) =>
    apiPost<void>('/stops', { ...payload, servedLines: [], equipment: [] }),
  updateStop: (id: string, payload: UpdateStopRequest) =>
    apiPut<StopResponse>(`/stops/${id}`, { ...payload, equipment: [] }),
  deleteStop: (id: string) => apiDelete<void>(`/stops/${id}`),
}
