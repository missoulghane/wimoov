import { useState } from 'react'
import { useNavigate } from 'react-router'
import type { GridPaginationModel } from '@mui/x-data-grid'
import AddIcon from '@mui/icons-material/Add'
import { AppButton } from '@/shared/components/AppButton'
import { ErrorState } from '@/shared/components/ErrorState'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import type { StopResponse } from '@/shared/types/stop'
import { useStopsList } from '../hooks/useStopsList'
import { DeleteStopDialog } from '../components/DeleteStopDialog'
import { StopsDataGrid } from '../components/StopsDataGrid'

export default function StopsListPage() {
  const navigate = useNavigate()
  const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({
    page: 0,
    pageSize: 20,
  })
  const [deletingStop, setDeletingStop] = useState<StopResponse | null>(null)

  const stopsQuery = useStopsList(paginationModel.page, paginationModel.pageSize)

  return (
    <>
      <PageHeader
        title="Gestion des arrêts"
        subtitle="Consultez, créez et gérez les arrêts"
        actions={
          <AppButton
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => navigate('/admin/stops/new')}
          >
            Nouvel arrêt
          </AppButton>
        }
      />

      {stopsQuery.isError ? (
        <ErrorState
          message={getErrorMessage(stopsQuery.error)}
          onRetry={() => stopsQuery.refetch()}
        />
      ) : (
        <StopsDataGrid
          rows={stopsQuery.data?.content ?? []}
          rowCount={stopsQuery.data?.totalElements ?? 0}
          loading={stopsQuery.isLoading || stopsQuery.isFetching}
          paginationModel={paginationModel}
          onPaginationModelChange={setPaginationModel}
          onEdit={(stop) => navigate(`/admin/stops/${stop.id}/edit`)}
          onDelete={(stop) => setDeletingStop(stop)}
        />
      )}

      {deletingStop && (
        <DeleteStopDialog open stop={deletingStop} onClose={() => setDeletingStop(null)} />
      )}
    </>
  )
}
