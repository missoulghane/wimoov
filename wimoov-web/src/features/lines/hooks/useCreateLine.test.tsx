import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPost } from '@/shared/api/api-client'
import { useCreateLine } from './useCreateLine'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useCreateLine', () => {
  beforeEach(() => {
    vi.mocked(apiPost).mockReset()
  })

  it('calls the create-line endpoint with the given payload', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const { result } = renderHook(() => useCreateLine(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ number: '12A', type: 'STANDARD', description: 'Ligne centre-ville' })
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPost).toHaveBeenCalledWith('/lines', {
      number: '12A',
      type: 'STANDARD',
      description: 'Ligne centre-ville',
    })
  })

  it('surfaces the API error when creation fails', async () => {
    vi.mocked(apiPost).mockRejectedValueOnce({
      isAxiosError: true,
      response: { status: 400, data: { message: 'A line already exists with number: 12A' } },
    })
    const { result } = renderHook(() => useCreateLine(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ number: '12A', type: 'STANDARD' })
    })

    await waitFor(() => expect(result.current.isError).toBe(true))
  })
})
