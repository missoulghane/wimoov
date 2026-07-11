import { useMutation, useQueryClient } from '@tanstack/react-query'
import { stopService } from '../services/stop.service'
import { ADMIN_STOPS_QUERY_KEY } from './useStopsList'

export function useDeleteStop() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (id: string) => stopService.deleteStop(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ADMIN_STOPS_QUERY_KEY }),
  })
}
