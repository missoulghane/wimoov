import { lineApi } from '../api/line.api'
import type {
  ChangeLineStatusRequest,
  CreateLineRequest,
  UpdateLineRequest,
} from '../types/line.types'

export const lineService = {
  listLines: (page: number, size: number) => lineApi.listLines(page, size),
  getLine: (id: string) => lineApi.getLine(id),
  createLine: (payload: CreateLineRequest) => lineApi.createLine(payload),
  updateLine: (id: string, payload: UpdateLineRequest) => lineApi.updateLine(id, payload),
  changeLineStatus: (id: string, payload: ChangeLineStatusRequest) =>
    lineApi.changeLineStatus(id, payload),
  deleteLine: (id: string) => lineApi.deleteLine(id),
}
