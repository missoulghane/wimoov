import type { LineStatus, LineType } from '@/shared/types/line'

// Mirrors the request schemas from the OpenAPI spec exactly.
export interface CreateLineRequest {
  number: string
  type: LineType
  description?: string
}

export interface UpdateLineRequest {
  number: string
  type: LineType
  description?: string
}

export interface ChangeLineStatusRequest {
  status: LineStatus
}
