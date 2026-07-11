import { useMutation, useQueryClient } from '@tanstack/react-query'
import { stopService } from '../services/stop.service'
import { ADMIN_STOPS_QUERY_KEY } from './useStopsList'
import type { UpdateStopRequest } from '../types/stop.types'

export function useUpdateStop(id: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: UpdateStopRequest) => stopService.updateStop(id, payload),
    onSuccess: (updatedStop) => {
      queryClient.setQueryData(['admin', 'stops', id], updatedStop)
      queryClient.invalidateQueries({ queryKey: ADMIN_STOPS_QUERY_KEY })
    },
  })
}
