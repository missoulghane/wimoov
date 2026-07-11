import type { ReactNode } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { render, screen, waitFor } from '@testing-library/react'
import { searchAddress } from '@/shared/api/nominatim-client'
import { ADDRESS_SEARCH_DEBOUNCE_MS } from './AddressSearchField'
import { LocationPicker } from './LocationPicker'

vi.mock('@/shared/api/nominatim-client', () => ({
  searchAddress: vi.fn(),
}))

const { clickHandlerRef } = vi.hoisted(() => ({
  clickHandlerRef: {
    current: null as null | ((event: { latlng: { lat: number; lng: number } }) => void),
  },
}))

vi.mock('react-leaflet', () => ({
  MapContainer: ({ children }: { children: ReactNode }) => <div>{children}</div>,
  TileLayer: () => null,
  Marker: ({ position }: { position: [number, number] }) => (
    <div data-testid="marker">{position.join(',')}</div>
  ),
  useMap: () => ({ flyTo: vi.fn(), getZoom: () => 12 }),
  useMapEvents: (handlers: {
    click: (event: { latlng: { lat: number; lng: number } }) => void
  }) => {
    clickHandlerRef.current = handlers.click
    return null
  },
}))

describe('LocationPicker', () => {
  beforeEach(() => {
    vi.mocked(searchAddress).mockReset()
    clickHandlerRef.current = null
  })

  it('propagates a map click as a coordinate change', () => {
    const onChange = vi.fn()
    render(<LocationPicker latitude={null} longitude={null} onChange={onChange} />)

    clickHandlerRef.current?.({ latlng: { lat: 33.6, lng: -7.6 } })

    expect(onChange).toHaveBeenCalledWith(33.6, -7.6)
  })

  it('propagates a selected address as a coordinate change', async () => {
    vi.mocked(searchAddress).mockResolvedValueOnce([
      { placeId: 1, displayName: 'Casablanca, Maroc', latitude: 33.5731, longitude: -7.5898 },
    ])
    const onChange = vi.fn()
    const testUser = userEvent.setup()
    render(<LocationPicker latitude={null} longitude={null} onChange={onChange} />)

    await testUser.type(screen.getByLabelText('Rechercher une adresse'), 'Casablanca')
    await waitFor(() => expect(searchAddress).toHaveBeenCalled(), {
      timeout: ADDRESS_SEARCH_DEBOUNCE_MS + 1000,
    })
    await testUser.click(await screen.findByText('Casablanca, Maroc'))

    expect(onChange).toHaveBeenCalledWith(33.5731, -7.5898)
  })
})
