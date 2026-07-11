import { stopApi } from '../api/stop.api'
import type { CreateStopRequest, UpdateStopRequest } from '../types/stop.types'

export const stopService = {
  listStops: (page: number, size: number) => stopApi.listStops(page, size),
  getStop: (id: string) => stopApi.getStop(id),
  createStop: (payload: CreateStopRequest) => stopApi.createStop(payload),
  updateStop: (id: string, payload: UpdateStopRequest) => stopApi.updateStop(id, payload),
  deleteStop: (id: string) => stopApi.deleteStop(id),
}
