import { z } from 'zod'

export const routeStopItemSchema = z.object({
  stopId: z.string(),
  timeFromPreviousSeconds: z.number().optional(),
  distanceFromPreviousMeters: z.number().optional(),
})

// Mirrors the domain invariant enforced by Route.java: an itinerary needs at
// least an origin and a destination.
export const routeStopsSchema = z
  .array(routeStopItemSchema)
  .min(2, 'Un itinéraire doit contenir au moins 2 arrêts')

export type RouteStopItemFormValues = z.infer<typeof routeStopItemSchema>
