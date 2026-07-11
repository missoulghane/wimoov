import { DataGrid, type GridColDef, type GridPaginationModel } from '@mui/x-data-grid'
import Box from '@mui/material/Box'
import IconButton from '@mui/material/IconButton'
import Tooltip from '@mui/material/Tooltip'
import DeleteIcon from '@mui/icons-material/Delete'
import EditIcon from '@mui/icons-material/Edit'
import type { StopResponse } from '@/shared/types/stop'

interface StopsDataGridProps {
  rows: StopResponse[]
  rowCount: number
  loading: boolean
  paginationModel: GridPaginationModel
  onPaginationModelChange: (model: GridPaginationModel) => void
  onEdit: (stop: StopResponse) => void
  onDelete: (stop: StopResponse) => void
}

export function StopsDataGrid({
  rows,
  rowCount,
  loading,
  paginationModel,
  onPaginationModelChange,
  onEdit,
  onDelete,
}: StopsDataGridProps) {
  const columns: GridColDef<StopResponse>[] = [
    { field: 'name', headerName: 'Libellé', flex: 1.5, minWidth: 200 },
    { field: 'latitude', headerName: 'Latitude', width: 140 },
    { field: 'longitude', headerName: 'Longitude', width: 140 },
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
