import { z } from 'zod'

// Bounds mirror @DecimalMin/@DecimalMax on UpdateStopRequest server-side.
const coordinate = (label: string, min: number, max: number) =>
  z.preprocess(
    (val) => (val === '' || val === undefined ? undefined : Number(val)),
    z
      .number({ error: `La ${label} est requise` })
      .min(min, `La ${label} doit être comprise entre ${min} et ${max}`)
      .max(max, `La ${label} doit être comprise entre ${min} et ${max}`),
  )

export const editStopSchema = z.object({
  name: z.string().min(1, 'Le libellé est requis'),
  latitude: coordinate('latitude', -90, 90),
  longitude: coordinate('longitude', -180, 180),
})

export type EditStopFormValues = z.input<typeof editStopSchema>
export type EditStopFormOutput = z.output<typeof editStopSchema>
