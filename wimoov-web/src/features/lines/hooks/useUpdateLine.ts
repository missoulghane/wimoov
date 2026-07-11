import { useMutation, useQueryClient } from '@tanstack/react-query'
import { lineService } from '../services/line.service'
import { ADMIN_LINES_QUERY_KEY } from './useLinesList'
import type { UpdateLineRequest } from '../types/line.types'

export function useUpdateLine(id: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: UpdateLineRequest) => lineService.updateLine(id, payload),
    onSuccess: (updatedLine) => {
      queryClient.setQueryData(['admin', 'lines', id], updatedLine)
      queryClient.invalidateQueries({ queryKey: ADMIN_LINES_QUERY_KEY })
    },
  })
}
