import type { ReactNode } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { LocationMap } from './LocationMap'

// react-leaflet needs real layout/DOM APIs that jsdom doesn't provide, so the
// map primitives are replaced with minimal stand-ins that let tests drive the
// click and recenter behavior directly.
const { clickHandlerRef, mapInstance } = vi.hoisted(() => ({
  clickHandlerRef: {
    current: null as null | ((event: { latlng: { lat: number; lng: number } }) => void),
  },
  mapInstance: { flyTo: vi.fn(), getZoom: () => 12 },
}))

vi.mock('react-leaflet', () => ({
  MapContainer: ({ children }: { children: ReactNode }) => <div>{children}</div>,
  TileLayer: () => null,
  Marker: ({ position }: { position: [number, number] }) => (
    <div data-testid="marker">{position.join(',')}</div>
  ),
  useMap: () => mapInstance,
  useMapEvents: (handlers: {
    click: (event: { latlng: { lat: number; lng: number } }) => void
  }) => {
    clickHandlerRef.current = handlers.click
    return null
  },
}))

describe('LocationMap', () => {
  beforeEach(() => {
    clickHandlerRef.current = null
    mapInstance.flyTo.mockReset()
  })

  it('calls onPick with the clicked coordinates', () => {
    const onPick = vi.fn()
    render(<LocationMap latitude={null} longitude={null} onPick={onPick} />)

    clickHandlerRef.current?.({ latlng: { lat: 33.6, lng: -7.6 } })

    expect(onPick).toHaveBeenCalledWith(33.6, -7.6)
  })

  it('renders a marker at the given position', () => {
    render(<LocationMap latitude={33.5731} longitude={-7.5898} onPick={vi.fn()} />)

    expect(screen.getByTestId('marker')).toHaveTextContent('33.5731,-7.5898')
  })

  it('does not render a marker when no position is set', () => {
    render(<LocationMap latitude={null} longitude={null} onPick={vi.fn()} />)

    expect(screen.queryByTestId('marker')).not.toBeInTheDocument()
  })

  it('recenters the map whenever the position changes', () => {
    const { rerender } = render(
      <LocationMap latitude={33.5731} longitude={-7.5898} onPick={vi.fn()} />,
    )
    expect(mapInstance.flyTo).toHaveBeenCalledWith([33.5731, -7.5898], 15)

    mapInstance.flyTo.mockClear()
    rerender(<LocationMap latitude={34} longitude={-6} onPick={vi.fn()} />)
    expect(mapInstance.flyTo).toHaveBeenCalledWith([34, -6], 15)
  })
})
