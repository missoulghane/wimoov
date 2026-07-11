import { useState } from 'react'
import Box from '@mui/material/Box'
import Button from '@mui/material/Button'
import FormHelperText from '@mui/material/FormHelperText'
import IconButton from '@mui/material/IconButton'
import MenuItem from '@mui/material/MenuItem'
import Paper from '@mui/material/Paper'
import Select from '@mui/material/Select'
import Stack from '@mui/material/Stack'
import Table from '@mui/material/Table'
import TableBody from '@mui/material/TableBody'
import TableCell from '@mui/material/TableCell'
import TableContainer from '@mui/material/TableContainer'
import TableHead from '@mui/material/TableHead'
import TableRow from '@mui/material/TableRow'
import TextField from '@mui/material/TextField'
import Typography from '@mui/material/Typography'
import AddIcon from '@mui/icons-material/Add'
import ArrowDownwardIcon from '@mui/icons-material/ArrowDownward'
import ArrowUpwardIcon from '@mui/icons-material/ArrowUpward'
import DeleteIcon from '@mui/icons-material/Delete'
import type { StopResponse } from '@/shared/types/stop'
import type { RouteStopItemRequest } from '../types/route.types'

interface RouteStopsEditorProps {
  value: RouteStopItemRequest[]
  onChange: (stops: RouteStopItemRequest[]) => void
  availableStops: StopResponse[]
  error?: string
}

// The first stop of an itinerary has no "previous" stop, so it can never carry
// a time/distance-from-previous - mirrors the invariant enforced server-side
// by Route.java. Applied after every mutation so the rule always holds
// regardless of which operation (add/remove/reorder) produced it.
function withFirstStopCleared(stops: RouteStopItemRequest[]): RouteStopItemRequest[] {
  if (stops.length === 0) return stops
  const [first, ...rest] = stops
  return [{ stopId: first.stopId }, ...rest]
}

export function RouteStopsEditor({
  value,
  onChange,
  availableStops,
  error,
}: RouteStopsEditorProps) {
  const [selectedStopId, setSelectedStopId] = useState('')
  const [timeInput, setTimeInput] = useState('')
  const [distanceInput, setDistanceInput] = useState('')

  const stopsById = new Map(availableStops.map((stop) => [stop.id, stop]))
  const unusedStops = availableStops.filter(
    (stop) => !value.some((item) => item.stopId === stop.id),
  )

  const handleAdd = () => {
    if (!selectedStopId) return
    const isFirstStop = value.length === 0
    const newItem: RouteStopItemRequest = {
      stopId: selectedStopId,
      ...(!isFirstStop && timeInput !== '' ? { timeFromPreviousSeconds: Number(timeInput) } : {}),
      ...(!isFirstStop && distanceInput !== ''
        ? { distanceFromPreviousMeters: Number(distanceInput) }
        : {}),
    }
    onChange(withFirstStopCleared([...value, newItem]))
    setSelectedStopId('')
    setTimeInput('')
    setDistanceInput('')
  }

  const handleRemove = (index: number) => {
    onChange(withFirstStopCleared(value.filter((_, i) => i !== index)))
  }

  const handleMove = (index: number, offset: -1 | 1) => {
    const targetIndex = index + offset
    if (targetIndex < 0 || targetIndex >= value.length) return
    const next = [...value]
    ;[next[index], next[targetIndex]] = [next[targetIndex], next[index]]
    onChange(withFirstStopCleared(next))
  }

  return (
    <Box>
      <Typography variant="subtitle2" sx={{ mb: 1 }}>
        Itinéraire
      </Typography>

      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell width={48}>#</TableCell>
              <TableCell>Arrêt</TableCell>
              <TableCell>Temps depuis le précédent (s)</TableCell>
              <TableCell>Distance depuis le précédent (m)</TableCell>
              <TableCell width={140} align="right">
                Actions
              </TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {value.map((item, index) => (
              <TableRow key={item.stopId}>
                <TableCell>{index + 1}</TableCell>
                <TableCell>{stopsById.get(item.stopId)?.name ?? item.stopId}</TableCell>
                <TableCell>{item.timeFromPreviousSeconds ?? '—'}</TableCell>
                <TableCell>{item.distanceFromPreviousMeters ?? '—'}</TableCell>
                <TableCell align="right">
                  <IconButton
                    size="small"
                    disabled={index === 0}
                    onClick={() => handleMove(index, -1)}
                    aria-label="Déplacer vers le haut"
                  >
                    <ArrowUpwardIcon fontSize="small" />
                  </IconButton>
                  <IconButton
                    size="small"
                    disabled={index === value.length - 1}
                    onClick={() => handleMove(index, 1)}
                    aria-label="Déplacer vers le bas"
                  >
                    <ArrowDownwardIcon fontSize="small" />
                  </IconButton>
                  <IconButton
                    size="small"
                    onClick={() => handleRemove(index)}
                    aria-label="Retirer l'arrêt"
                  >
                    <DeleteIcon fontSize="small" />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
            {value.length === 0 && (
              <TableRow>
                <TableCell colSpan={5}>
                  <Typography variant="body2" color="text.secondary">
                    Aucun arrêt dans l'itinéraire.
                  </Typography>
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      {error && (
        <FormHelperText error sx={{ mx: 0 }}>
          {error}
        </FormHelperText>
      )}

      <Stack direction="row" spacing={1} alignItems="center" sx={{ mt: 2 }}>
        <Select
          size="small"
          displayEmpty
          value={selectedStopId}
          onChange={(event) => setSelectedStopId(event.target.value)}
          sx={{ minWidth: 200 }}
          SelectDisplayProps={{ 'aria-label': 'Sélectionner un arrêt' }}
        >
          <MenuItem value="">
            <em>Sélectionner un arrêt</em>
          </MenuItem>
          {unusedStops.map((stop) => (
            <MenuItem key={stop.id} value={stop.id}>
              {stop.name}
            </MenuItem>
          ))}
        </Select>
        <TextField
          size="small"
          type="number"
          label="Temps (s)"
          value={timeInput}
          disabled={value.length === 0}
          onChange={(event) => setTimeInput(event.target.value)}
          slotProps={{ htmlInput: { min: 0 } }}
          sx={{ width: 140 }}
        />
        <TextField
          size="small"
          type="number"
          label="Distance (m)"
          value={distanceInput}
          disabled={value.length === 0}
          onChange={(event) => setDistanceInput(event.target.value)}
          slotProps={{ htmlInput: { min: 0 } }}
          sx={{ width: 140 }}
        />
        <Button
          variant="outlined"
          startIcon={<AddIcon />}
          disabled={!selectedStopId}
          onClick={handleAdd}
        >
          Ajouter
        </Button>
      </Stack>
    </Box>
  )
}
