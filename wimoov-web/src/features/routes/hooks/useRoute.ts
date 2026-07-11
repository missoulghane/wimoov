import { useQuery } from '@tanstack/react-query'
import { routeService } from '../services/route.service'

export function useRoute(id: string) {
  return useQuery({
    queryKey: ['admin', 'routes', id],
    queryFn: () => routeService.getRoute(id),
    enabled: !!id,
  })
}
