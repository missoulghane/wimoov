import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter, Route, Routes } from 'react-router'
import { ThemeModeProvider } from '@/app/providers/ThemeModeProvider'
import { NotificationProvider } from '@/shared/components/NotificationProvider'
import { AuthProvider } from '@/features/auth'
import { createTestQueryClient } from '@/test/test-utils'
import { apiGet, apiPut } from '@/shared/api/api-client'
import EditLinePage from './EditLinePage'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

function renderEditLinePage(id = '1') {
  const client = createTestQueryClient()
  return render(
    <QueryClientProvider client={client}>
      <ThemeModeProvider>
        <NotificationProvider>
          <MemoryRouter initialEntries={[`/admin/lines/${id}/edit`]}>
            <AuthProvider>
              <Routes>
                <Route path="/admin/lines/:id/edit" element={<EditLinePage />} />
              </Routes>
            </AuthProvider>
          </MemoryRouter>
        </NotificationProvider>
      </ThemeModeProvider>
    </QueryClientProvider>,
  )
}

describe('EditLinePage', () => {
  beforeEach(() => {
    vi.mocked(apiGet).mockReset()
    vi.mocked(apiPut).mockReset()
  })

  it('pre-fills the form with the line values', async () => {
    vi.mocked(apiGet).mockResolvedValueOnce({
      id: '1',
      number: '12A',
      type: 'STANDARD',
      status: 'ACTIVE',
      description: 'Ligne centre-ville',
    })
    renderEditLinePage()

    expect(await screen.findByLabelText('Numéro')).toHaveValue('12A')
    expect(screen.getByLabelText('Description')).toHaveValue('Ligne centre-ville')
    expect(screen.getByLabelText('Type')).toHaveTextContent('Standard')
  })

  it('updates the line with the entered values', async () => {
    vi.mocked(apiGet).mockResolvedValueOnce({
      id: '1',
      number: '12A',
      type: 'STANDARD',
      status: 'ACTIVE',
      description: 'Ligne centre-ville',
    })
    vi.mocked(apiPut).mockResolvedValueOnce(undefined)
    const testUser = userEvent.setup()
    renderEditLinePage()

    await screen.findByLabelText('Numéro')
    await testUser.clear(screen.getByLabelText('Numéro'))
    await testUser.type(screen.getByLabelText('Numéro'), '12B')
    await testUser.click(screen.getByRole('button', { name: 'Enregistrer' }))

    await waitFor(() => {
      expect(apiPut).toHaveBeenCalledWith('/lines/1', {
        number: '12B',
        type: 'STANDARD',
        description: 'Ligne centre-ville',
      })
    })
  })
})
