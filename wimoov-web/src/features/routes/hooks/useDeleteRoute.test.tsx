import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiDelete } from '@/shared/api/api-client'
import { useDeleteRoute } from './useDeleteRoute'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useDeleteRoute', () => {
  beforeEach(() => {
    vi.mocked(apiDelete).mockReset()
  })

  it('calls the delete endpoint with the given route id', async () => {
    vi.mocked(apiDelete).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useDeleteRoute(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate('1')
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiDelete).toHaveBeenCalledWith('/routes/1')
  })
})
