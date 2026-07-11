import { DataGrid, type GridColDef, type GridPaginationModel } from '@mui/x-data-grid'
import Box from '@mui/material/Box'
import IconButton from '@mui/material/IconButton'
import Tooltip from '@mui/material/Tooltip'
import DeleteIcon from '@mui/icons-material/Delete'
import EditIcon from '@mui/icons-material/Edit'
import type { LineResponse } from '@/shared/types/line'
import type { RouteResponse } from '@/shared/types/route'
import type { StopResponse } from '@/shared/types/stop'

interface RoutesDataGridProps {
  rows: RouteResponse[]
  rowCount: number
  loading: boolean
  paginationModel: GridPaginationModel
  onPaginationModelChange: (model: GridPaginationModel) => void
  lines: LineResponse[]
  stops: StopResponse[]
  onEdit: (route: RouteResponse) => void
  onDelete: (route: RouteResponse) => void
}

export function RoutesDataGrid({
  rows,
  rowCount,
  loading,
  paginationModel,
  onPaginationModelChange,
  lines,
  stops,
  onEdit,
  onDelete,
}: RoutesDataGridProps) {
  const lineNumberById = new Map(lines.map((line) => [line.id, line.number]))
  const stopNameById = new Map(stops.map((stop) => [stop.id, stop.name]))

  const columns: GridColDef<RouteResponse>[] = [
    {
      field: 'lineId',
      headerName: 'Ligne',
      width: 120,
      valueGetter: (value: string) => lineNumberById.get(value) ?? value,
    },
    { field: 'direction', headerName: 'Direction', flex: 1, minWidth: 160 },
    {
      field: 'originStopId',
      headerName: 'Origine',
      flex: 1,
      minWidth: 160,
      valueGetter: (value: string) => stopNameById.get(value) ?? value,
    },
    {
      field: 'destinationStopId',
      headerName: 'Destination',
      flex: 1,
      minWidth: 160,
      valueGetter: (value: string) => stopNameById.get(value) ?? value,
    },
    {
      field: 'stops',
      headerName: "Nb. d'arrêts",
      width: 110,
      sortable: false,
      valueGetter: (value: RouteResponse['stops']) => value.length,
    },
    {
      field: 'actions',
      headerName: 'Actions',
      width: 120,
      sortable: false,
      filterable: false,
      renderCell: (params) => (
        <Box>
          <Tooltip title="Modifier">
            <IconButton size="small" onClick={() => onEdit(params.row)}>
              <EditIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          <Tooltip title="Supprimer">
            <IconButton size="small" onClick={() => onDelete(params.row)}>
              <DeleteIcon fontSize="small" />
            </IconButton>
          </Tooltip>
        </Box>
      ),
    },
  ]

  return (
    <Box sx={{ width: '100%' }}>
      <DataGrid
        rows={rows}
        columns={columns}
        rowCount={rowCount}
        loading={loading}
        paginationMode="server"
        paginationModel={paginationModel}
        onPaginationModelChange={onPaginationModelChange}
        pageSizeOptions={[10, 20, 50]}
        disableRowSelectionOnClick
        autoHeight
      />
    </Box>
  )
}
