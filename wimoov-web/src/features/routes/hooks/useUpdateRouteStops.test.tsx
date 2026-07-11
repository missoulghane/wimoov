import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPatch } from '@/shared/api/api-client'
import { useUpdateRouteStops } from './useUpdateRouteStops'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useUpdateRouteStops', () => {
  beforeEach(() => {
    vi.mocked(apiPatch).mockReset()
  })

  it('calls the update-route-stops endpoint with the given payload', async () => {
    vi.mocked(apiPatch).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useUpdateRouteStops('1'), { wrapper: createWrapper() })

    const payload = {
      stops: [{ stopId: 'stop-1' }, { stopId: 'stop-2', timeFromPreviousSeconds: 200 }],
    }

    act(() => {
      result.current.mutate(payload)
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPatch).toHaveBeenCalledWith('/routes/1/stops', payload)
  })
})
