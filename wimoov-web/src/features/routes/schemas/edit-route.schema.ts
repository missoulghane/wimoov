import { z } from 'zod'
import { routeStopItemSchema } from './route-stops.schema'

export const editRouteSchema = z.object({
  lineId: z.string().min(1, 'La ligne est requise'),
  direction: z.string().min(1, 'La direction est requise'),
  originStopId: z.string().min(1, "L'origine est requise"),
  destinationStopId: z.string().min(1, 'La destination est requise'),
})

// The itinerary rides along in the same react-hook-form instance as the
// details fields, unvalidated here (no min-length constraint), so a single
// `reset()` can populate both sections from one fetch - the alternative, a
// separate useState synced from an effect, trips the set-state-in-effect
// lint rule. It's still validated independently via routeStopsSchema right
// before the itinerary is saved, mirroring the API's PUT details / PATCH
// stops split: saving "Détails" never requires the itinerary to be valid.
export const editRouteFormSchema = editRouteSchema.extend({
  stops: z.array(routeStopItemSchema),
})

export type EditRouteFormValues = z.infer<typeof editRouteFormSchema>
