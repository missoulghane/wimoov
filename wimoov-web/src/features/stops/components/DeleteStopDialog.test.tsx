import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiDelete } from '@/shared/api/api-client'
import type { StopResponse } from '@/shared/types/stop'
import { DeleteStopDialog } from './DeleteStopDialog'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

const stop: StopResponse = {
  id: '1',
  name: 'Gare centrale',
  latitude: 33.5731,
  longitude: -7.5898,
  servedLines: [],
  equipment: [],
}

describe('DeleteStopDialog', () => {
  beforeEach(() => {
    vi.mocked(apiDelete).mockReset()
  })

  it('does not call the API when cancelled', async () => {
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<DeleteStopDialog open stop={stop} onClose={onClose} />)

    await testUser.click(screen.getByText('Annuler'))

    expect(apiDelete).not.toHaveBeenCalled()
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('deletes the stop when confirmed', async () => {
    vi.mocked(apiDelete).mockResolvedValueOnce(undefined)
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<DeleteStopDialog open stop={stop} onClose={onClose} />)

    await testUser.click(screen.getByText('Supprimer'))

    await vi.waitFor(() => expect(apiDelete).toHaveBeenCalledWith('/stops/1'))
    expect(onClose).toHaveBeenCalledTimes(1)
  })
})
