import { z } from 'zod'

export const createLineSchema = z.object({
  number: z.string().min(1, 'Le numéro est requis'),
  type: z.enum(['STANDARD', 'EXPRESS', 'NIGHT', 'SCHOOL'], {
    error: 'Le type est requis',
  }),
  description: z.string().optional(),
})

export type CreateLineFormValues = z.infer<typeof createLineSchema>
