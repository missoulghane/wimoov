import { DataGrid, type GridColDef, type GridPaginationModel } from '@mui/x-data-grid'
import Box from '@mui/material/Box'
import Chip from '@mui/material/Chip'
import IconButton from '@mui/material/IconButton'
import MenuItem from '@mui/material/MenuItem'
import Select, { type SelectChangeEvent } from '@mui/material/Select'
import Tooltip from '@mui/material/Tooltip'
import DeleteIcon from '@mui/icons-material/Delete'
import EditIcon from '@mui/icons-material/Edit'
import type { LineResponse, LineStatus } from '@/shared/types/line'
import {
  LINE_STATUS_COLORS,
  LINE_STATUS_OPTIONS,
  LINE_TYPE_OPTIONS,
} from '../constants/line-options'

interface LinesDataGridProps {
  rows: LineResponse[]
  rowCount: number
  loading: boolean
  paginationModel: GridPaginationModel
  onPaginationModelChange: (model: GridPaginationModel) => void
  onEdit: (line: LineResponse) => void
  onChangeStatus: (line: LineResponse, status: LineStatus) => void
  onDelete: (line: LineResponse) => void
}

function lineTypeLabel(type: string) {
  return LINE_TYPE_OPTIONS.find((option) => option.value === type)?.label ?? type
}

function lineStatusLabel(status: string) {
  return LINE_STATUS_OPTIONS.find((option) => option.value === status)?.label ?? status
}

export function LinesDataGrid({
  rows,
  rowCount,
  loading,
  paginationModel,
  onPaginationModelChange,
  onEdit,
  onChangeStatus,
  onDelete,
}: LinesDataGridProps) {
  const columns: GridColDef<LineResponse>[] = [
    { field: 'number', headerName: 'Numéro', flex: 1, minWidth: 140 },
    {
      field: 'type',
      headerName: 'Type',
      width: 130,
      renderCell: (params) => (
        <Chip size="small" label={lineTypeLabel(params.value)} variant="outlined" />
      ),
    },
    { field: 'description', headerName: 'Description', flex: 1.5, minWidth: 200 },
    {
      field: 'status',
      headerName: 'Statut',
      width: 160,
      sortable: false,
      filterable: false,
      renderCell: (params) => (
        <Select
          size="small"
          variant="standard"
          disableUnderline
          value={params.row.status}
          onChange={(event: SelectChangeEvent) =>
            onChangeStatus(params.row, event.target.value as LineStatus)
          }
          onClick={(event) => event.stopPropagation()}
          renderValue={(value) => (
            <Chip
              size="small"
              label={lineStatusLabel(value)}
              color={LINE_STATUS_COLORS[value as LineStatus]}
              variant="outlined"
            />
          )}
        >
          {LINE_STATUS_OPTIONS.map((option) => (
            <MenuItem key={option.value} value={option.value}>
              {option.label}
            </MenuItem>
          ))}
        </Select>
      ),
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
