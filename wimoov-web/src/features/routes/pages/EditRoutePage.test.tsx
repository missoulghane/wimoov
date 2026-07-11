import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter, Route, Routes } from 'react-router'
import { ThemeModeProvider } from '@/app/providers/ThemeModeProvider'
import { NotificationProvider } from '@/shared/components/NotificationProvider'
import { AuthProvider } from '@/features/auth'
import { createTestQueryClient } from '@/test/test-utils'
import { apiGet, apiPatch, apiPut } from '@/shared/api/api-client'
import type { PageResponse } from '@/shared/types/page'
import type { LineResponse } from '@/shared/types/line'
import type { RouteResponse } from '@/shared/types/route'
import type { StopResponse } from '@/shared/types/stop'
import EditRoutePage from './EditRoutePage'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

const lines: LineResponse[] = [
  { id: 'line-1', number: '9', type: 'STANDARD', status: 'ACTIVE', description: null },
]

const stops: StopResponse[] = [
  { id: 'stop-1', name: 'Centre ville', latitude: 1, longitude: 1, servedLines: [], equipment: [] },
  { id: 'stop-2', name: 'Plage', latitude: 2, longitude: 2, servedLines: [], equipment: [] },
  { id: 'stop-3', name: 'Corniche', latitude: 3, longitude: 3, servedLines: [], equipment: [] },
]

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

function mockGets() {
  vi.mocked(apiGet).mockImplementation((url: string) => {
    if (url === '/routes/1') return Promise.resolve(route)
    if (url === '/lines') {
      const page: PageResponse<LineResponse> = {
        content: lines,
        pageNumber: 0,
        pageSize: 200,
        totalElements: lines.length,
        totalPages: 1,
      }
      return Promise.resolve(page)
    }
    if (url === '/stops') {
      const page: PageResponse<StopResponse> = {
        content: stops,
        pageNumber: 0,
        pageSize: 200,
        totalElements: stops.length,
        totalPages: 1,
      }
      return Promise.resolve(page)
    }
    return Promise.reject(new Error(`Unexpected URL: ${url}`))
  })
}

function renderEditRoutePage() {
  const client = createTestQueryClient()
  return render(
    <QueryClientProvider client={client}>
      <ThemeModeProvider>
        <NotificationProvider>
          <MemoryRouter initialEntries={['/admin/routes/1/edit']}>
            <AuthProvider>
              <Routes>
                <Route path="/admin/routes/:id/edit" element={<EditRoutePage />} />
              </Routes>
            </AuthProvider>
          </MemoryRouter>
        </NotificationProvider>
      </ThemeModeProvider>
    </QueryClientProvider>,
  )
}

describe('EditRoutePage', () => {
  beforeEach(() => {
    vi.mocked(apiGet).mockReset()
    vi.mocked(apiPut).mockReset()
    vi.mocked(apiPatch).mockReset()
    mockGets()
  })

  it('pre-fills the details form and the itinerary with the route values', async () => {
    renderEditRoutePage()

    expect(await screen.findByLabelText('Direction')).toHaveValue('Route 1')
    expect(screen.getByLabelText('Ligne')).toHaveTextContent('9')
    expect(screen.getByLabelText('Origine')).toHaveTextContent('Centre ville')
    expect(screen.getByLabelText('Destination')).toHaveTextContent('Plage')
    expect(screen.getAllByText('Centre ville').length).toBeGreaterThanOrEqual(2)
    expect(screen.getAllByText('Plage').length).toBeGreaterThanOrEqual(2)
    expect(screen.getByText('180')).toBeInTheDocument()
    expect(screen.getByText('900')).toBeInTheDocument()
  })

  it('updates the route details independently via PUT', async () => {
    vi.mocked(apiPut).mockResolvedValueOnce(route)
    const testUser = userEvent.setup()
    renderEditRoutePage()

    await screen.findByLabelText('Direction')
    await testUser.clear(screen.getByLabelText('Direction'))
    await testUser.type(screen.getByLabelText('Direction'), 'Route 1 bis')

    const detailsForm = screen.getByLabelText('Direction').closest('form')
    expect(detailsForm).not.toBeNull()
    const saveButtons = screen.getAllByRole('button', { name: 'Enregistrer' })
    await testUser.click(saveButtons[0])

    await waitFor(() => {
      expect(apiPut).toHaveBeenCalledWith('/routes/1', {
        lineId: 'line-1',
        direction: 'Route 1 bis',
        originStopId: 'stop-1',
        destinationStopId: 'stop-2',
      })
    })
    expect(apiPatch).not.toHaveBeenCalled()
  })

  it('updates the itinerary independently via PATCH', async () => {
    vi.mocked(apiPatch).mockResolvedValueOnce(route)
    const testUser = userEvent.setup()
    renderEditRoutePage()

    await screen.findByLabelText('Direction')

    await testUser.click(screen.getByRole('combobox', { name: 'Sélectionner un arrêt' }))
    await testUser.click(await screen.findByRole('option', { name: 'Corniche' }))
    await testUser.click(screen.getByRole('button', { name: 'Ajouter' }))

    const saveButtons = screen.getAllByRole('button', { name: 'Enregistrer' })
    await testUser.click(saveButtons[1])

    await waitFor(() => {
      expect(apiPatch).toHaveBeenCalledWith('/routes/1/stops', {
        stops: [
          { stopId: 'stop-1' },
          { stopId: 'stop-2', timeFromPreviousSeconds: 180, distanceFromPreviousMeters: 900 },
          { stopId: 'stop-3' },
        ],
      })
    })
    expect(apiPut).not.toHaveBeenCalled()
  })
})
