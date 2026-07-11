// Mapped from Nominatim's /search response (place_id, display_name, lat, lon —
// lat/lon are returned as strings by the API, converted to numbers here).
export interface NominatimResult {
  placeId: number
  displayName: string
  latitude: number
  longitude: number
}
