import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { routeService } from '../services/route.service'

export const ADMIN_ROUTES_QUERY_KEY = ['admin', 'routes'] as const

export function useRoutesList(page: number, size: number, lineId?: string) {
  return useQuery({
    queryKey: [...ADMIN_ROUTES_QUERY_KEY, page, size, lineId],
    queryFn: () => routeService.listRoutes(page, size, lineId),
    placeholderData: keepPreviousData,
  })
}
