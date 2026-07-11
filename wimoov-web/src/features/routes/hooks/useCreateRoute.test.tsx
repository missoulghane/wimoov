import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPost } from '@/shared/api/api-client'
import { useCreateRoute } from './useCreateRoute'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useCreateRoute', () => {
  beforeEach(() => {
    vi.mocked(apiPost).mockReset()
  })

  it('calls the create-route endpoint with the given payload', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useCreateRoute(), { wrapper: createWrapper() })

    const payload = {
      lineId: 'line-1',
      direction: 'Route 1',
      originStopId: 'stop-1',
      destinationStopId: 'stop-2',
      stops: [{ stopId: 'stop-1' }, { stopId: 'stop-2', timeFromPreviousSeconds: 180 }],
    }

    act(() => {
      result.current.mutate(payload)
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPost).toHaveBeenCalledWith('/routes', payload)
  })

  it('surfaces the API error when creation fails', async () => {
    vi.mocked(apiPost).mockRejectedValueOnce({
      isAxiosError: true,
      response: { status: 400, data: { message: 'Unknown line' } },
    })
    const { result } = renderHook(() => useCreateRoute(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({
        lineId: 'line-1',
        direction: 'Route 1',
        originStopId: 'stop-1',
        destinationStopId: 'stop-2',
        stops: [{ stopId: 'stop-1' }, { stopId: 'stop-2' }],
      })
    })

    await waitFor(() => expect(result.current.isError).toBe(true))
  })
})
