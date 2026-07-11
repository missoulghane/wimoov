import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPut } from '@/shared/api/api-client'
import { useUpdateRoute } from './useUpdateRoute'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useUpdateRoute', () => {
  beforeEach(() => {
    vi.mocked(apiPut).mockReset()
  })

  it('calls the update-route endpoint with the given payload', async () => {
    vi.mocked(apiPut).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useUpdateRoute('1'), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({
        lineId: 'line-1',
        direction: 'Route 1',
        originStopId: 'stop-1',
        destinationStopId: 'stop-2',
      })
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPut).toHaveBeenCalledWith('/routes/1', {
      lineId: 'line-1',
      direction: 'Route 1',
      originStopId: 'stop-1',
      destinationStopId: 'stop-2',
    })
  })
})
