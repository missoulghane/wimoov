import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPost } from '@/shared/api/api-client'
import { useCreateStop } from './useCreateStop'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useCreateStop', () => {
  beforeEach(() => {
    vi.mocked(apiPost).mockReset()
  })

  it('calls the create-stop endpoint with the given payload', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useCreateStop(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ name: 'Gare centrale', latitude: 33.5731, longitude: -7.5898 })
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPost).toHaveBeenCalledWith('/stops', {
      name: 'Gare centrale',
      latitude: 33.5731,
      longitude: -7.5898,
      servedLines: [],
      equipment: [],
    })
  })

  it('surfaces the API error when creation fails', async () => {
    vi.mocked(apiPost).mockRejectedValueOnce({
      isAxiosError: true,
      response: { status: 400, data: { message: 'name: ne doit pas être vide' } },
    })
    const { result } = renderHook(() => useCreateStop(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ name: '', latitude: 0, longitude: 0 })
    })

    await waitFor(() => expect(result.current.isError).toBe(true))
  })
})
