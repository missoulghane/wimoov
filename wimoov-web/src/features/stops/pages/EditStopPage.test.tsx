import type { ReactNode } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { act, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter, Route, Routes } from 'react-router'
import { ThemeModeProvider } from '@/app/providers/ThemeModeProvider'
import { NotificationProvider } from '@/shared/components/NotificationProvider'
import { AuthProvider } from '@/features/auth'
import { createTestQueryClient } from '@/test/test-utils'
import { apiGet, apiPut } from '@/shared/api/api-client'
import EditStopPage from './EditStopPage'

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

function renderEditStopPage(id = '1') {
  const client = createTestQueryClient()
  return render(
    <QueryClientProvider client={client}>
      <ThemeModeProvider>
        <NotificationProvider>
          <MemoryRouter initialEntries={[`/admin/stops/${id}/edit`]}>
            <AuthProvider>
              <Routes>
                <Route path="/admin/stops/:id/edit" element={<EditStopPage />} />
              </Routes>
            </AuthProvider>
          </MemoryRouter>
        </NotificationProvider>
      </ThemeModeProvider>
    </QueryClientProvider>,
  )
}

describe('EditStopPage', () => {
  beforeEach(() => {
    vi.mocked(apiGet).mockReset()
    vi.mocked(apiPut).mockReset()
    clickHandlerRef.current = null
  })

  it('pre-fills the form with the stop values', async () => {
    vi.mocked(apiGet).mockResolvedValueOnce({
      id: '1',
      name: 'Gare centrale',
      latitude: 33.5731,
      longitude: -7.5898,
      servedLines: [],
      equipment: [],
    })
    renderEditStopPage()

    expect(await screen.findByLabelText('Libellé')).toHaveValue('Gare centrale')
    expect(screen.getByLabelText('Latitude')).toHaveValue(33.5731)
    expect(screen.getByLabelText('Longitude')).toHaveValue(-7.5898)
  })

  it('fills latitude and longitude when a point is picked on the map', async () => {
    vi.mocked(apiGet).mockResolvedValueOnce({
      id: '1',
      name: 'Gare centrale',
      latitude: 33.5731,
      longitude: -7.5898,
      servedLines: [],
      equipment: [],
    })
    renderEditStopPage()

    await screen.findByLabelText('Libellé')
    act(() => {
      clickHandlerRef.current?.({ latlng: { lat: 34.02, lng: -6.83 } })
    })

    expect(screen.getByLabelText('Latitude')).toHaveValue(34.02)
    expect(screen.getByLabelText('Longitude')).toHaveValue(-6.83)
  })

  it('updates the stop with the entered values', async () => {
    vi.mocked(apiGet).mockResolvedValueOnce({
      id: '1',
      name: 'Gare centrale',
      latitude: 33.5731,
      longitude: -7.5898,
      servedLines: [],
      equipment: [],
    })
    vi.mocked(apiPut).mockResolvedValueOnce(undefined)
    const testUser = userEvent.setup()
    renderEditStopPage()

    await screen.findByLabelText('Libellé')
    await testUser.clear(screen.getByLabelText('Libellé'))
    await testUser.type(screen.getByLabelText('Libellé'), 'Gare de l’Est')
    await testUser.click(screen.getByRole('button', { name: 'Enregistrer' }))

    await waitFor(() => {
      expect(apiPut).toHaveBeenCalledWith('/stops/1', {
        name: 'Gare de l’Est',
        latitude: 33.5731,
        longitude: -7.5898,
        equipment: [],
      })
    })
  })
})
