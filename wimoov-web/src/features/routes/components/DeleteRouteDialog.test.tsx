import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiDelete } from '@/shared/api/api-client'
import type { RouteResponse } from '@/shared/types/route'
import { DeleteRouteDialog } from './DeleteRouteDialog'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

const route: RouteResponse = {
  id: '1',
  lineId: 'line-1',
  direction: 'Route 1',
  originStopId: 'stop-1',
  destinationStopId: 'stop-2',
  stops: [
    {
      stopId: 'stop-1',
      sequence: 1,
      timeFromPreviousSeconds: null,
      distanceFromPreviousMeters: null,
    },
    {
      stopId: 'stop-2',
      sequence: 2,
      timeFromPreviousSeconds: 180,
      distanceFromPreviousMeters: 900,
    },
  ],
}

describe('DeleteRouteDialog', () => {
  beforeEach(() => {
    vi.mocked(apiDelete).mockReset()
  })

  it('does not call the API when cancelled', async () => {
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<DeleteRouteDialog open route={route} onClose={onClose} />)

    await testUser.click(screen.getByText('Annuler'))

    expect(apiDelete).not.toHaveBeenCalled()
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('deletes the route when confirmed', async () => {
    vi.mocked(apiDelete).mockResolvedValueOnce(undefined)
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<DeleteRouteDialog open route={route} onClose={onClose} />)

    await testUser.click(screen.getByText('Supprimer'))

    await vi.waitFor(() => expect(apiDelete).toHaveBeenCalledWith('/routes/1'))
    expect(onClose).toHaveBeenCalledTimes(1)
  })
})
