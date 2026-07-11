import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { lineService } from '../services/line.service'

export const ADMIN_LINES_QUERY_KEY = ['admin', 'lines'] as const

export function useLinesList(page: number, size: number) {
  return useQuery({
    queryKey: [...ADMIN_LINES_QUERY_KEY, page, size],
    queryFn: () => lineService.listLines(page, size),
    placeholderData: keepPreviousData,
  })
}
