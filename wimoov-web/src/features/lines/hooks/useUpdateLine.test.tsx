import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPut } from '@/shared/api/api-client'
import { useUpdateLine } from './useUpdateLine'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useUpdateLine', () => {
  beforeEach(() => {
    vi.mocked(apiPut).mockReset()
  })

  it('calls the update-line endpoint with the given payload', async () => {
    vi.mocked(apiPut).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useUpdateLine('1'), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ number: '12A', type: 'EXPRESS', description: 'Ligne express' })
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPut).toHaveBeenCalledWith('/lines/1', {
      number: '12A',
      type: 'EXPRESS',
      description: 'Ligne express',
    })
  })
})
