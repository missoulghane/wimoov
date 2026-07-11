import { apiDelete, apiGet, apiPatch, apiPost, apiPut } from '@/shared/api/api-client'
import type { PageResponse } from '@/shared/types/page'
import type { LineResponse } from '@/shared/types/line'
import type {
  ChangeLineStatusRequest,
  CreateLineRequest,
  UpdateLineRequest,
} from '../types/line.types'

export const lineApi = {
  listLines: (page: number, size: number) =>
    apiGet<PageResponse<LineResponse>>('/lines', { params: { page, size } }),
  getLine: (id: string) => apiGet<LineResponse>(`/lines/${id}`),
  createLine: (payload: CreateLineRequest) => apiPost<void>('/lines', payload),
  updateLine: (id: string, payload: UpdateLineRequest) =>
    apiPut<LineResponse>(`/lines/${id}`, payload),
  changeLineStatus: (id: string, payload: ChangeLineStatusRequest) =>
    apiPatch<LineResponse>(`/lines/${id}/status`, payload),
  deleteLine: (id: string) => apiDelete<void>(`/lines/${id}`),
}
