import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiPost } from '@/shared/api/api-client'
import { CreateUserDialog } from './CreateUserDialog'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

describe('CreateUserDialog', () => {
  beforeEach(() => {
    vi.mocked(apiPost).mockReset()
  })

  it('does not render its content when closed', () => {
    renderWithProviders(<CreateUserDialog open={false} onClose={vi.fn()} />)
    expect(screen.queryByText('Nouvel utilisateur')).not.toBeInTheDocument()
  })

  it('requires all fields to be filled', async () => {
    const testUser = userEvent.setup()
    renderWithProviders(<CreateUserDialog open onClose={vi.fn()} />)

    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    expect(await screen.findByText("L'email est requis")).toBeInTheDocument()
    expect(apiPost).not.toHaveBeenCalled()
  })

  it('creates the user with the entered values', async () => {
    vi.mocked(apiPost).mockResolvedValueOnce(undefined)
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<CreateUserDialog open onClose={onClose} />)

    await testUser.type(screen.getByLabelText('Email'), 'new-user@wimoov.ma')
    await testUser.type(screen.getByLabelText('Prénom'), 'Jane')
    await testUser.type(screen.getByLabelText('Nom'), 'Doe')
    await testUser.click(screen.getByRole('button', { name: 'Créer' }))

    await vi.waitFor(() => {
      expect(apiPost).toHaveBeenCalledWith('/users', {
        email: 'new-user@wimoov.ma',
        firstName: 'Jane',
        lastName: 'Doe',
      })
    })
    await vi.waitFor(() => expect(onClose).toHaveBeenCalled())
  })
})
