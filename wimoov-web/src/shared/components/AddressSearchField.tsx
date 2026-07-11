import { useEffect, useRef, useState } from 'react'
import axios from 'axios'
import Autocomplete from '@mui/material/Autocomplete'
import CircularProgress from '@mui/material/CircularProgress'
import TextField from '@mui/material/TextField'
import { searchAddress } from '@/shared/api/nominatim-client'
import type { NominatimResult } from '@/shared/types/geocoding'

interface AddressSearchFieldProps {
  onSelect: (result: NominatimResult) => void
}

export const ADDRESS_SEARCH_DEBOUNCE_MS = 500
const MIN_QUERY_LENGTH = 3

export function AddressSearchField({ onSelect }: AddressSearchFieldProps) {
  const [inputValue, setInputValue] = useState('')
  const [results, setResults] = useState<NominatimResult[]>([])
  const [loading, setLoading] = useState(false)
  const debounceRef = useRef<ReturnType<typeof setTimeout>>(undefined)
  const abortRef = useRef<AbortController>(undefined)

  const query = inputValue.trim()
  const isQueryTooShort = query.length < MIN_QUERY_LENGTH
  const options = isQueryTooShort ? [] : results

  // Debounced so free-text typing doesn't trigger a network call per keystroke,
  // and the previous in-flight request is aborted so a slow earlier response
  // can't overwrite a later one — both required by Nominatim's usage policy
  // (~1 req/s). All state updates happen inside the timeout/fetch callbacks
  // (external-timer/network events), never synchronously in the effect body.
  useEffect(() => {
    abortRef.current?.abort()
    clearTimeout(debounceRef.current)

    if (isQueryTooShort) {
      return
    }

    debounceRef.current = setTimeout(() => {
      const controller = new AbortController()
      abortRef.current = controller
      setLoading(true)
      searchAddress(query, controller.signal)
        .then(setResults)
        .catch((error: unknown) => {
          if (!axios.isCancel(error)) {
            setResults([])
          }
        })
        .finally(() => setLoading(false))
    }, ADDRESS_SEARCH_DEBOUNCE_MS)

    return () => clearTimeout(debounceRef.current)
  }, [query, isQueryTooShort])

  return (
    <Autocomplete<NominatimResult>
      options={options}
      filterOptions={(opts) => opts}
      getOptionLabel={(option) => option.displayName}
      isOptionEqualToValue={(option, value) => option.placeId === value.placeId}
      loading={loading}
      noOptionsText={isQueryTooShort ? 'Tapez au moins 3 caractères' : 'Aucun résultat'}
      onInputChange={(_, value) => setInputValue(value)}
      onChange={(_, value) => {
        if (value) {
          onSelect(value)
        }
      }}
      renderInput={(params) => (
        <TextField
          {...params}
          label="Rechercher une adresse"
          placeholder="Ex: Boulevard Mohammed V, Casablanca"
          slotProps={{
            input: {
              ...params.InputProps,
              endAdornment: (
                <>
                  {loading && <CircularProgress size={16} />}
                  {params.InputProps.endAdornment}
                </>
              ),
            },
          }}
        />
      )}
    />
  )
}
