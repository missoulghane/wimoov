import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { stopService } from '../services/stop.service'

export const ADMIN_STOPS_QUERY_KEY = ['admin', 'stops'] as const

export function useStopsList(page: number, size: number) {
  return useQuery({
    queryKey: [...ADMIN_STOPS_QUERY_KEY, page, size],
    queryFn: () => stopService.listStops(page, size),
    placeholderData: keepPreviousData,
  })
}
