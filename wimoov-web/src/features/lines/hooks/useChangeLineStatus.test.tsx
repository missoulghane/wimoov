import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, renderHook, waitFor } from '@testing-library/react'
import { createWrapper } from '@/test/test-utils'
import { apiPatch } from '@/shared/api/api-client'
import type { LineResponse } from '@/shared/types/line'
import { useChangeLineStatus } from './useChangeLineStatus'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('useChangeLineStatus', () => {
  beforeEach(() => {
    vi.mocked(apiPatch).mockReset()
  })

  it('calls the change-status endpoint with the given line id and status', async () => {
    const updatedLine: LineResponse = {
      id: '1',
      number: '12A',
      type: 'STANDARD',
      status: 'SUSPENDED',
      description: null,
    }
    vi.mocked(apiPatch).mockResolvedValueOnce(updatedLine)
    const { result } = renderHook(() => useChangeLineStatus(), { wrapper: createWrapper() })

    act(() => {
      result.current.mutate({ id: '1', status: 'SUSPENDED' })
    })

    await waitFor(() => expect(result.current.isSuccess).toBe(true))
    expect(apiPatch).toHaveBeenCalledWith('/lines/1/status', { status: 'SUSPENDED' })
  })
})
