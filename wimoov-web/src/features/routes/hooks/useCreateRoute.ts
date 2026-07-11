import { useMutation, useQueryClient } from '@tanstack/react-query'
import { routeService } from '../services/route.service'
import { ADMIN_ROUTES_QUERY_KEY } from './useRoutesList'
import type { CreateRouteRequest } from '../types/route.types'

export function useCreateRoute() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: CreateRouteRequest) => routeService.createRoute(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ADMIN_ROUTES_QUERY_KEY }),
  })
}
