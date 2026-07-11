import { z } from 'zod'
import { routeStopsSchema } from './route-stops.schema'

export const createRouteSchema = z.object({
  lineId: z.string().min(1, 'La ligne est requise'),
  direction: z.string().min(1, 'La direction est requise'),
  originStopId: z.string().min(1, "L'origine est requise"),
  destinationStopId: z.string().min(1, 'La destination est requise'),
  stops: routeStopsSchema,
})

export type CreateRouteFormValues = z.infer<typeof createRouteSchema>
