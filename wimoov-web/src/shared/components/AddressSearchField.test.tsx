import { beforeEach, describe, expect, it, vi } from 'vitest'
import userEvent from '@testing-library/user-event'
import { renderWithProviders, screen, waitFor } from '@/test/test-utils'
import { searchAddress } from '@/shared/api/nominatim-client'
import { ADDRESS_SEARCH_DEBOUNCE_MS, AddressSearchField } from './AddressSearchField'

vi.mock('@/shared/api/nominatim-client', () => ({
  searchAddress: vi.fn(),
}))

describe('AddressSearchField', () => {
  beforeEach(() => {
    vi.mocked(searchAddress).mockReset()
  })

  it('does not search below the minimum query length', async () => {
    const testUser = userEvent.setup()
    renderWithProviders(<AddressSearchField onSelect={vi.fn()} />)

    await testUser.type(screen.getByLabelText('Rechercher une adresse'), 'ab')
    await new Promise((resolve) => setTimeout(resolve, ADDRESS_SEARCH_DEBOUNCE_MS + 100))

    expect(searchAddress).not.toHaveBeenCalled()
  })

  it('searches after the debounce delay and lets the user pick a result', async () => {
    vi.mocked(searchAddress).mockResolvedValueOnce([
      { placeId: 1, displayName: 'Casablanca, Maroc', latitude: 33.5731, longitude: -7.5898 },
    ])
    const onSelect = vi.fn()
    const testUser = userEvent.setup()
    renderWithProviders(<AddressSearchField onSelect={onSelect} />)

    await testUser.type(screen.getByLabelText('Rechercher une adresse'), 'Casablanca')

    await waitFor(
      () => expect(searchAddress).toHaveBeenCalledWith('Casablanca', expect.anything()),
      {
        timeout: ADDRESS_SEARCH_DEBOUNCE_MS + 1000,
      },
    )

    const option = await screen.findByText('Casablanca, Maroc')
    await testUser.click(option)

    expect(onSelect).toHaveBeenCalledWith({
      placeId: 1,
      displayName: 'Casablanca, Maroc',
      latitude: 33.5731,
      longitude: -7.5898,
    })
  })
})
