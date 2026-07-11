import type { ReactNode } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { act, renderWithProviders, screen } from '@/test/test-utils'
import { apiPost } from '@/shared/api/api-client'
import CreateStopPage from './CreateStopPage'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

vi.mock('@/shared/api/nominatim-client', () => ({
  searchAddress: vi.fn().mockResolvedValue([]),
}))

// react-leaflet needs real layout/DOM APIs jsdom doesn't provide — stand-ins
// let this test drive a map click without rendering an actual map.
const { clickHandlerRef } = vi.hoisted(() => ({
  clickHandlerRef: {
    current: null as null | ((event: { latlng: { lat: number; lng: number } }) => void),
  },
}))

vi.mock('react-leaflet', () => ({
  MapContainer: ({ children }: { children: ReactNode }) => <div>{children}</div>,
  TileLayer: () => null,
  Marker: () => null,
  useMap: () => ({ flyTo: vi.fn(), getZoom: () => 12 }),
  useMapEvents: (handlers: {
    click: (event: { latlng: { lat: number; lng: number } }) => void
  }) => {
    clickHandlerRef.current = handlers.click
    return null
  },
}))

describe('CreateStopPage', () => {
  beforeEach(() => {
    vi.mocked(apiPost).mockReset()
    clickHandlerRef.current = null
  })

  it('requires all fields to be filled', async () => {
    const testUser = userEvent.setup()
    renderWithProviders(<CreateStopPage />)

    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    expect(await screen.findByText('Le libellé est requis')).toBeInTheDocument()
    expect(apiPost).not.toHaveBeenCalled()
  })

  it('rejects an out-of-range latitude', async () => {
    const testUser = userEvent.setup()
    renderWithProviders(<CreateStopPage />)

    await testUser.type(screen.getByLabelText('Libellé'), 'Gare centrale')
    await testUser.type(screen.getByLabelText('Latitude'), '120')
    await testUser.type(screen.getByLabelText('Longitude'), '-7.5898')
    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    expect(
      await screen.findByText('La latitude doit être comprise entre -90 et 90'),
    ).toBeInTheDocument()
    expect(apiPost).not.toHaveBeenCalled()
  })

  it('fills latitude and longitude when a point is picked on the map', async () => {
    renderWithProviders(<CreateStopPage />)

    act(() => {
      clickHandlerRef.current?.({ latlng: { lat: 33.6, lng: -7.6 } })
    })

    expect(await screen.findByLabelText('Latitude')).toHaveValue(33.6)
    expect(screen.getByLabelText('Longitude')).toHaveValue(-7.6)
  })

  it('creates the stop with the entered values', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const testUser = userEvent.setup()
    renderWithProviders(<CreateStopPage />)

    await testUser.type(screen.getByLabelText('Libellé'), 'Gare centrale')
    await testUser.type(screen.getByLabelText('Latitude'), '33.5731')
    await testUser.type(screen.getByLabelText('Longitude'), '-7.5898')
    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    await vi.waitFor(() => {
      expect(apiPost).toHaveBeenCalledWith('/stops', {
        name: 'Gare centrale',
        latitude: 33.5731,
        longitude: -7.5898,
        servedLines: [],
        equipment: [],
      })
    })
  })
})
