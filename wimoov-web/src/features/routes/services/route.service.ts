import { routeApi } from '../api/route.api'
import type {
  CreateRouteRequest,
  UpdateRouteRequest,
  UpdateRouteStopsRequest,
} from '../types/route.types'

export const routeService = {
  listRoutes: (page: number, size: number, lineId?: string) =>
    routeApi.listRoutes(page, size, lineId),
  getRoute: (id: string) => routeApi.getRoute(id),
  createRoute: (payload: CreateRouteRequest) => routeApi.createRoute(payload),
  updateRoute: (id: string, payload: UpdateRouteRequest) => routeApi.updateRoute(id, payload),
  updateRouteStops: (id: string, payload: UpdateRouteStopsRequest) =>
    routeApi.updateRouteStops(id, payload),
  deleteRoute: (id: string) => routeApi.deleteRoute(id),
}
