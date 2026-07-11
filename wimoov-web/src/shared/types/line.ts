// Mirrors ma.wimoov.line.domain.valueobject.LineType / LineStatus.
export type LineType = 'STANDARD' | 'EXPRESS' | 'NIGHT' | 'SCHOOL'
export type LineStatus = 'ACTIVE' | 'SUSPENDED' | 'RETIRED'

// Mirrors LineResponse from the OpenAPI schema.
export interface LineResponse {
  id: string
  number: string
  type: LineType
  status: LineStatus
  description: string | null
}
