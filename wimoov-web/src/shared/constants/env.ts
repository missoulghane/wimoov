export const API_BASE_URL: string = import.meta.env.VITE_API_BASE_URL ?? '/api/v1'

// Public Nominatim instance by default — override to point at a self-hosted
// instance if usage volume outgrows the public one's rate limits.
export const NOMINATIM_BASE_URL: string =
  import.meta.env.VITE_NOMINATIM_BASE_URL ?? 'https://nominatim.openstreetmap.org'
