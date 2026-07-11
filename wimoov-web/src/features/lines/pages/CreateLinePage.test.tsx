import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiPost } from '@/shared/api/api-client'
import CreateLinePage from './CreateLinePage'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPut: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('CreateLinePage', () => {
  beforeEach(() => {
    vi.mocked(apiPost).mockReset()
  })

  it('requires all fields to be filled', async () => {
    const testUser = userEvent.setup()
    renderWithProviders(<CreateLinePage />)

    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    expect(await screen.findByText('Le numéro est requis')).toBeInTheDocument()
    expect(screen.getByText('Le type est requis')).toBeInTheDocument()
    expect(apiPost).not.toHaveBeenCalled()
  })

  it('creates the line with the entered values', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const testUser = userEvent.setup()
    renderWithProviders(<CreateLinePage />)

    await testUser.type(screen.getByLabelText('Numéro'), '12A')
    await testUser.click(screen.getByLabelText('Type'))
    await testUser.click(await screen.findByRole('option', { name: 'Standard' }))
    await testUser.type(screen.getByLabelText('Description'), 'Ligne centre-ville')
    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    await vi.waitFor(() => {
      expect(apiPost).toHaveBeenCalledWith('/lines', {
        number: '12A',
        type: 'STANDARD',
        description: 'Ligne centre-ville',
      })
    })
  })
})
