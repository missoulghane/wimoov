import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiDelete } from '@/shared/api/api-client'
import type { LineResponse } from '@/shared/types/line'
import { DeleteLineDialog } from './DeleteLineDialog'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

const line: LineResponse = {
  id: '1',
  number: '12A',
  type: 'STANDARD',
  status: 'ACTIVE',
  description: 'Ligne centre-ville',
}

describe('DeleteLineDialog', () => {
  beforeEach(() => {
    vi.mocked(apiDelete).mockReset()
  })

  it('does not call the API when cancelled', async () => {
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<DeleteLineDialog open line={line} onClose={onClose} />)

    await testUser.click(screen.getByText('Annuler'))

    expect(apiDelete).not.toHaveBeenCalled()
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('deletes the line when confirmed', async () => {
    vi.mocked(apiDelete).mockResolvedValueOnce(undefined)
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<DeleteLineDialog open line={line} onClose={onClose} />)

    await testUser.click(screen.getByText('Supprimer'))

    await vi.waitFor(() => expect(apiDelete).toHaveBeenCalledWith('/lines/1'))
    expect(onClose).toHaveBeenCalledTimes(1)
  })
})
