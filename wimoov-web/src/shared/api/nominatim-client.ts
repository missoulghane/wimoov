import axios from 'axios'
import { NOMINATIM_BASE_URL } from '@/shared/constants/env'
import type { NominatimResult } from '@/shared/types/geocoding'

// Deliberately a separate axios instance, not `apiClient`: `apiClient`'s request
// interceptor attaches the Wimoov API bearer token to every call, which must
// never be sent to a third-party host like Nominatim.
const nominatimClient = axios.create({
  baseURL: NOMINATIM_BASE_URL,
  timeout: 8000,
})

interface NominatimApiResult {
  place_id: number
  display_name: string
  lat: string
  lon: string
}

const MAX_RESULTS = 5

export async function searchAddress(
  query: string,
  signal?: AbortSignal,
): Promise<NominatimResult[]> {
  const { data } = await nominatimClient.get<NominatimApiResult[]>('/search', {
    params: { format: 'jsonv2', q: query, limit: MAX_RESULTS },
    signal,
  })
  return data.map((result) => ({
    placeId: result.place_id,
    displayName: result.display_name,
    latitude: Number(result.lat),
    longitude: Number(result.lon),
  }))
}
