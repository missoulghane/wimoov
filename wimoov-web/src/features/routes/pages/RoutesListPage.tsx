import { useState } from 'react'
import { useNavigate } from 'react-router'
import type { GridPaginationModel } from '@mui/x-data-grid'
import MenuItem from '@mui/material/MenuItem'
import Select from '@mui/material/Select'
import AddIcon from '@mui/icons-material/Add'
import { AppButton } from '@/shared/components/AppButton'
import { ErrorState } from '@/shared/components/ErrorState'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import type { RouteResponse } from '@/shared/types/route'
import { useLinesList } from '@/features/lines'
import { useStopsList } from '@/features/stops'
import { useRoutesList } from '../hooks/useRoutesList'
import { RoutesDataGrid } from '../components/RoutesDataGrid'
import { DeleteRouteDialog } from '../components/DeleteRouteDialog'

// Populates the "Line" filter and resolves lineId/stopId to display names in
// the grid, by loading the whole referential in one page (it stays small).
// A server-side search endpoint would replace this if it grows large. Capped
// at the API's PageRequest.MAX_PAGE_SIZE (100) - a larger value makes the
// list queries fail with 400, leaving the selects silently empty.
const REFERENTIAL_PAGE_SIZE = 100

export default function RoutesListPage() {
  const navigate = useNavigate()
  const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({
    page: 0,
    pageSize: 20,
  })
  const [lineIdFilter, setLineIdFilter] = useState('')
  const [deletingRoute, setDeletingRoute] = useState<RouteResponse | null>(null)

  const linesQuery = useLinesList(0, REFERENTIAL_PAGE_SIZE)
  const stopsQuery = useStopsList(0, REFERENTIAL_PAGE_SIZE)
  const routesQuery = useRoutesList(
    paginationModel.page,
    paginationModel.pageSize,
    lineIdFilter || undefined,
  )

  return (
    <>
      <PageHeader
        title="Gestion des itinéraires"
        subtitle="Consultez, créez et gérez les itinéraires des lignes"
        actions={
          <AppButton
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => navigate('/admin/routes/new')}
          >
            Nouvel itinéraire
          </AppButton>
        }
      />

      <Select
        size="small"
        displayEmpty
        value={lineIdFilter}
        onChange={(event) => {
          setLineIdFilter(event.target.value)
          setPaginationModel((model) => ({ ...model, page: 0 }))
        }}
        sx={{ minWidth: 220, mb: 2 }}
        SelectDisplayProps={{ 'aria-label': 'Filtrer par ligne' }}
      >
        <MenuItem value="">
          <em>Toutes les lignes</em>
        </MenuItem>
        {(linesQuery.data?.content ?? []).map((line) => (
          <MenuItem key={line.id} value={line.id}>
            {line.number}
          </MenuItem>
        ))}
      </Select>

      {routesQuery.isError ? (
        <ErrorState
          message={getErrorMessage(routesQuery.error)}
          onRetry={() => routesQuery.refetch()}
        />
      ) : (
        <RoutesDataGrid
          rows={routesQuery.data?.content ?? []}
          rowCount={routesQuery.data?.totalElements ?? 0}
          loading={routesQuery.isLoading || routesQuery.isFetching}
          paginationModel={paginationModel}
          onPaginationModelChange={setPaginationModel}
          lines={linesQuery.data?.content ?? []}
          stops={stopsQuery.data?.content ?? []}
          onEdit={(route) => navigate(`/admin/routes/${route.id}/edit`)}
          onDelete={(route) => setDeletingRoute(route)}
        />
      )}

      {deletingRoute && (
        <DeleteRouteDialog open route={deletingRoute} onClose={() => setDeletingRoute(null)} />
      )}
    </>
  )
}
