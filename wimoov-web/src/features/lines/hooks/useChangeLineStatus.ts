import { useMutation, useQueryClient } from '@tanstack/react-query'
import { lineService } from '../services/line.service'
import { ADMIN_LINES_QUERY_KEY } from './useLinesList'
import type { LineStatus } from '@/shared/types/line'

interface ChangeLineStatusVariables {
  id: string
  status: LineStatus
}

export function useChangeLineStatus() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: ({ id, status }: ChangeLineStatusVariables) =>
      lineService.changeLineStatus(id, { status }),
    onSuccess: (updatedLine, variables) => {
      queryClient.setQueryData(['admin', 'lines', variables.id], updatedLine)
      queryClient.invalidateQueries({ queryKey: ADMIN_LINES_QUERY_KEY })
    },
  })
}
