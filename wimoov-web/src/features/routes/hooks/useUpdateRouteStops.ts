import { useMutation, useQueryClient } from '@tanstack/react-query'
import { routeService } from '../services/route.service'
import { ADMIN_ROUTES_QUERY_KEY } from './useRoutesList'
import type { UpdateRouteStopsRequest } from '../types/route.types'

export function useUpdateRouteStops(id: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: UpdateRouteStopsRequest) => routeService.updateRouteStops(id, payload),
    onSuccess: (updatedRoute) => {
      queryClient.setQueryData(['admin', 'routes', id], updatedRoute)
      queryClient.invalidateQueries({ queryKey: ADMIN_ROUTES_QUERY_KEY })
    },
  })
}
