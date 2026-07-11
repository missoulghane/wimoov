// Mirrors the request schemas from the OpenAPI spec exactly.
export interface RouteStopItemRequest {
  stopId: string
  timeFromPreviousSeconds?: number
  distanceFromPreviousMeters?: number
}

export interface CreateRouteRequest {
  lineId: string
  direction: string
  originStopId: string
  destinationStopId: string
  stops: RouteStopItemRequest[]
}

export interface UpdateRouteRequest {
  lineId: string
  direction: string
  originStopId: string
  destinationStopId: string
}

export interface UpdateRouteStopsRequest {
  stops: RouteStopItemRequest[]
}
