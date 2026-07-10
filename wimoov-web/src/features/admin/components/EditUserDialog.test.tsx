import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen } from '@/test/test-utils'
import { apiPatch } from '@/shared/api/api-client'
import type { UserResponse } from '@/shared/types/user'
import { EditUserDialog } from './EditUserDialog'

vi.mock('@/shared/api/api-client', () => ({
  apiGet: vi.fn(),
  apiPost: vi.fn(),
  apiPatch: vi.fn(),
  apiDelete: vi.fn(),
}))

const user: UserResponse = {
  id: '1',
  email: 'jane.doe@wimoov.ma',
  firstName: 'Jane',
  lastName: 'Doe',
  roles: ['ROLE_USER'],
  verified: true,
  enabled: true,
}

describe('EditUserDialog', () => {
  beforeEach(() => {
    vi.mocked(apiPatch).mockReset()
  })

  it('pre-fills the form with the current first and last name', () => {
    renderWithProviders(<EditUserDialog open user={user} onClose={vi.fn()} />)
    expect(screen.getByLabelText('Prénom')).toHaveValue('Jane')
    expect(screen.getByLabelText('Nom')).toHaveValue('Doe')
  })

  it('saves the updated first and last name', async () => {
    vi.mocked(apiPatch).mockResolvedValueOnce({ ...user, firstName: 'Janet' })
    const onClose = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<EditUserDialog open user={user} onClose={onClose} />)

    await testUser.clear(screen.getByLabelText('Prénom'))
    await testUser.type(screen.getByLabelText('Prénom'), 'Janet')
    await testUser.click(screen.getByRole('button', { name: 'Enregistrer' }))

    await vi.waitFor(() => {
      expect(apiPatch).toHaveBeenCalledWith('/users/1/profile', {
        firstName: 'Janet',
        lastName: 'Doe',
      })
    })
    await vi.waitFor(() => expect(onClose).toHaveBeenCalled())
  })
})
