import { useMutation, useQueryClient } from '@tanstack/react-query'
import { routeService } from '../services/route.service'
import { ADMIN_ROUTES_QUERY_KEY } from './useRoutesList'

export function useDeleteRoute() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (id: string) => routeService.deleteRoute(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ADMIN_ROUTES_QUERY_KEY }),
  })
}
