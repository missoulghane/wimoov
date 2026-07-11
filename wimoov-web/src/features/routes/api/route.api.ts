import { apiDelete, apiGet, apiPatch, apiPost, apiPut } from '@/shared/api/api-client'
import type { PageResponse } from '@/shared/types/page'
import type { RouteResponse } from '@/shared/types/route'
import type {
  CreateRouteRequest,
  UpdateRouteRequest,
  UpdateRouteStopsRequest,
} from '../types/route.types'

export const routeApi = {
  listRoutes: (page: number, size: number, lineId?: string) =>
    apiGet<PageResponse<RouteResponse>>('/routes', {
      params: { page, size, ...(lineId ? { lineId } : {}) },
    }),
  getRoute: (id: string) => apiGet<RouteResponse>(`/routes/${id}`),
  createRoute: (payload: CreateRouteRequest) => apiPost<void>('/routes', payload),
  updateRoute: (id: string, payload: UpdateRouteRequest) =>
    apiPut<RouteResponse>(`/routes/${id}`, payload),
  updateRouteStops: (id: string, payload: UpdateRouteStopsRequest) =>
    apiPatch<RouteResponse>(`/routes/${id}/stops`, payload),
  deleteRoute: (id: string) => apiDelete<void>(`/routes/${id}`),
}
