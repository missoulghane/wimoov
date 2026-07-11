import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiGet, apiPost } from '@/shared/api/api-client'
import type { PageResponse } from '@/shared/types/page'
import type { LineResponse } from '@/shared/types/line'
import type { StopResponse } from '@/shared/types/stop'
import CreateRoutePage from './CreateRoutePage'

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
]

function mockReferentialLists() {
  vi.mocked(apiGet).mockImplementation((url: string) => {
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

describe('CreateRoutePage', () => {
  beforeEach(() => {
    vi.mocked(apiGet).mockReset()
    vi.mocked(apiPost).mockReset()
    mockReferentialLists()
  })

  it('requires all fields to be filled', async () => {
    const testUser = userEvent.setup()
    renderWithProviders(<CreateRoutePage />)

    await testUser.click(await screen.findByRole('button', { name: 'Créer' }))

    expect(await screen.findByText('La ligne est requise')).toBeInTheDocument()
    expect(screen.getByText('La direction est requise')).toBeInTheDocument()
    expect(screen.getByText("L'origine est requise")).toBeInTheDocument()
    expect(screen.getByText('La destination est requise')).toBeInTheDocument()
    expect(screen.getByText('Un itinéraire doit contenir au moins 2 arrêts')).toBeInTheDocument()
    expect(apiPost).not.toHaveBeenCalled()
  })

  it('creates the route with the entered values', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const testUser = userEvent.setup()
    renderWithProviders(<CreateRoutePage />)

    await testUser.click(await screen.findByLabelText('Ligne'))
    await testUser.click(await screen.findByRole('option', { name: '9' }))

    await testUser.type(screen.getByLabelText('Direction'), 'Route 1')

    await testUser.click(screen.getByLabelText('Origine'))
    await testUser.click(await screen.findByRole('option', { name: 'Centre ville' }))

    await testUser.click(screen.getByLabelText('Destination'))
    await testUser.click(await screen.findByRole('option', { name: 'Plage' }))

    await testUser.click(screen.getByRole('combobox', { name: 'Sélectionner un arrêt' }))
    await testUser.click(await screen.findByRole('option', { name: 'Centre ville' }))
    await testUser.click(screen.getByRole('button', { name: 'Ajouter' }))

    await testUser.click(screen.getByRole('combobox', { name: 'Sélectionner un arrêt' }))
    await testUser.click(await screen.findByRole('option', { name: 'Plage' }))
    await testUser.click(screen.getByRole('button', { name: 'Ajouter' }))

    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    await vi.waitFor(() => {
      expect(apiPost).toHaveBeenCalledWith('/routes', {
        lineId: 'line-1',
        direction: 'Route 1',
        originStopId: 'stop-1',
        destinationStopId: 'stop-2',
        stops: [{ stopId: 'stop-1' }, { stopId: 'stop-2' }],
      })
    })
  })
})
