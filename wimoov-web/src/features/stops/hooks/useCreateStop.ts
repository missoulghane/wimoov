import { useMutation, useQueryClient } from '@tanstack/react-query'
import { stopService } from '../services/stop.service'
import { ADMIN_STOPS_QUERY_KEY } from './useStopsList'
import type { CreateStopRequest } from '../types/stop.types'

export function useCreateStop() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: CreateStopRequest) => stopService.createStop(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ADMIN_STOPS_QUERY_KEY }),
  })
}
