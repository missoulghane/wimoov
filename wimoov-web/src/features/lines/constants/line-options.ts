import type { LineStatus, LineType } from '@/shared/types/line'

export const LINE_TYPE_OPTIONS: { value: LineType; label: string }[] = [
  { value: 'STANDARD', label: 'Standard' },
  { value: 'EXPRESS', label: 'Express' },
  { value: 'NIGHT', label: 'Nuit' },
  { value: 'SCHOOL', label: 'Scolaire' },
]

export const LINE_STATUS_OPTIONS: { value: LineStatus; label: string }[] = [
  { value: 'ACTIVE', label: 'Actif' },
  { value: 'SUSPENDED', label: 'Suspendu' },
  { value: 'RETIRED', label: 'Retiré' },
]

export const LINE_STATUS_COLORS: Record<LineStatus, 'success' | 'warning' | 'default'> = {
  ACTIVE: 'success',
  SUSPENDED: 'warning',
  RETIRED: 'default',
}
