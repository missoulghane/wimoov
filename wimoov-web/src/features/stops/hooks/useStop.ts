import { useQuery } from '@tanstack/react-query'
import { stopService } from '../services/stop.service'

export function useStop(id: string) {
  return useQuery({
    queryKey: ['admin', 'stops', id],
    queryFn: () => stopService.getStop(id),
    enabled: !!id,
  })
}
