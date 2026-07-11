import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPut } from '@/shared/api/api-client'
import { useUpdateStop } from './useUpdateStop'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useUpdateStop', () => {
  beforeEach(() => {
    vi.mocked(apiPut).mockReset()
  })

  it('calls the update-stop endpoint with the given payload', async () => {
    vi.mocked(apiPut).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useUpdateStop('1'), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ name: 'Gare centrale', latitude: 33.5731, longitude: -7.5898 })
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPut).toHaveBeenCalledWith('/stops/1', {
      name: 'Gare centrale',
      latitude: 33.5731,
      longitude: -7.5898,
      equipment: [],
    })
  })
})
