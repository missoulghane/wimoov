import { useState } from 'react'
import { useNavigate } from 'react-router'
import type { GridPaginationModel } from '@mui/x-data-grid'
import AddIcon from '@mui/icons-material/Add'
import { AppButton } from '@/shared/components/AppButton'
import { ErrorState } from '@/shared/components/ErrorState'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import type { LineResponse, LineStatus } from '@/shared/types/line'
import { useLinesList } from '../hooks/useLinesList'
import { useChangeLineStatus } from '../hooks/useChangeLineStatus'
import { LinesDataGrid } from '../components/LinesDataGrid'
import { DeleteLineDialog } from '../components/DeleteLineDialog'

export default function LinesListPage() {
  const navigate = useNavigate()
  const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({
    page: 0,
    pageSize: 20,
  })
  const [deletingLine, setDeletingLine] = useState<LineResponse | null>(null)

  const linesQuery = useLinesList(paginationModel.page, paginationModel.pageSize)
  const changeLineStatusMutation = useChangeLineStatus()
  const { notify } = useNotification()

  const handleChangeStatus = (line: LineResponse, status: LineStatus) => {
    changeLineStatusMutation.mutate(
      { id: line.id, status },
      {
        onSuccess: () => notify('Statut de la ligne mis à jour avec succès.'),
        onError: (error) => notify(getErrorMessage(error), 'error'),
      },
    )
  }

  return (
    <>
      <PageHeader
        title="Gestion des lignes"
        subtitle="Consultez, créez et gérez les lignes"
        actions={
          <AppButton
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => navigate('/admin/lines/new')}
          >
            Nouvelle ligne
          </AppButton>
        }
      />

      {linesQuery.isError ? (
        <ErrorState
          message={getErrorMessage(linesQuery.error)}
          onRetry={() => linesQuery.refetch()}
        />
      ) : (
        <LinesDataGrid
          rows={linesQuery.data?.content ?? []}
          rowCount={linesQuery.data?.totalElements ?? 0}
          loading={linesQuery.isLoading || linesQuery.isFetching}
          paginationModel={paginationModel}
          onPaginationModelChange={setPaginationModel}
          onEdit={(line) => navigate(`/admin/lines/${line.id}/edit`)}
          onChangeStatus={handleChangeStatus}
          onDelete={(line) => setDeletingLine(line)}
        />
      )}

      {deletingLine && (
        <DeleteLineDialog open line={deletingLine} onClose={() => setDeletingLine(null)} />
      )}
    </>
  )
}
