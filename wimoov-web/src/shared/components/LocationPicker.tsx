import Stack from '@mui/material/Stack'
import type { NominatimResult } from '@/shared/types/geocoding'
import { AddressSearchField } from './AddressSearchField'
import { LocationMap } from './LocationMap'

interface LocationPickerProps {
  latitude: number | null
  longitude: number | null
  onChange: (latitude: number, longitude: number) => void
}

export function LocationPicker({ latitude, longitude, onChange }: LocationPickerProps) {
  const handleAddressSelect = (result: NominatimResult) => {
    onChange(result.latitude, result.longitude)
  }

  return (
    <Stack spacing={1.5}>
      <AddressSearchField onSelect={handleAddressSelect} />
      <LocationMap latitude={latitude} longitude={longitude} onPick={onChange} />
    </Stack>
  )
}
