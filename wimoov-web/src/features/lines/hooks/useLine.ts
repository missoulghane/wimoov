import { useQuery } from '@tanstack/react-query'
import { lineService } from '../services/line.service'

export function useLine(id: string) {
  return useQuery({
    queryKey: ['admin', 'lines', id],
    queryFn: () => lineService.getLine(id),
    enabled: !!id,
  })
}
