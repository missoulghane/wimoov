// Mirrors RouteResponse / RouteStopResponse from the OpenAPI schema.
export interface RouteStopResponse {
  stopId: string
  sequence: number
  timeFromPreviousSeconds: number | null
  distanceFromPreviousMeters: number | null
}

export interface RouteResponse {
  id: string
  lineId: string
  direction: string
  originStopId: string
  destinationStopId: string
  stops: RouteStopResponse[]
}
