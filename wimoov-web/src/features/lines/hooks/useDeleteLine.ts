import { useMutation, useQueryClient } from '@tanstack/react-query'
import { lineService } from '../services/line.service'
import { ADMIN_LINES_QUERY_KEY } from './useLinesList'

export function useDeleteLine() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (id: string) => lineService.deleteLine(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ADMIN_LINES_QUERY_KEY }),
  })
}
