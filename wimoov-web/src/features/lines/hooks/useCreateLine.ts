import { useMutation, useQueryClient } from '@tanstack/react-query'
import { lineService } from '../services/line.service'
import { ADMIN_LINES_QUERY_KEY } from './useLinesList'
import type { CreateLineRequest } from '../types/line.types'

export function useCreateLine() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: CreateLineRequest) => lineService.createLine(payload),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ADMIN_LINES_QUERY_KEY }),
  })
}
