// Mirrors StopResponse from the OpenAPI schema. Shared because it may be needed
// outside the admin feature (e.g. line/route display) in the future.
export interface StopResponse {
  id: string
  name: string
  latitude: number
  longitude: number
  servedLines: string[]
  equipment: string[]
}
