// Mirrors the request schemas from the OpenAPI spec exactly. servedLines and
// equipment are not managed by the admin UI yet, so the api layer always sends
// them empty.
export interface CreateStopRequest {
  name: string
  latitude: number
  longitude: number
}

export interface UpdateStopRequest {
  name: string
  latitude: number
  longitude: number
}
