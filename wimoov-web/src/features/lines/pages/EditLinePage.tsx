import { useEffect } from 'react'
import { useNavigate, useParams } from 'react-router'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import Alert from '@mui/material/Alert'
import MenuItem from '@mui/material/MenuItem'
import Stack from '@mui/material/Stack'
import { AppButton } from '@/shared/components/AppButton'
import { ErrorState } from '@/shared/components/ErrorState'
import { FormTextField } from '@/shared/components/FormTextField'
import { LoadingState } from '@/shared/components/LoadingState'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import { LINE_TYPE_OPTIONS } from '../constants/line-options'
import { useLine } from '../hooks/useLine'
import { useUpdateLine } from '../hooks/useUpdateLine'
import { editLineSchema, type EditLineFormValues } from '../schemas/edit-line.schema'

export default function EditLinePage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const lineQuery = useLine(id ?? '')
  const updateLineMutation = useUpdateLine(id ?? '')
  const { notify } = useNotification()
  const { control, handleSubmit, reset } = useForm<EditLineFormValues>({
    resolver: zodResolver(editLineSchema),
    defaultValues: {
      number: '',
      type: '' as unknown as EditLineFormValues['type'],
      description: '',
    },
  })

  useEffect(() => {
    if (lineQuery.data) {
      reset({
        number: lineQuery.data.number,
        type: lineQuery.data.type,
        description: lineQuery.data.description ?? '',
      })
    }
  }, [lineQuery.data, reset])

  const onSubmit = handleSubmit((values) => {
    updateLineMutation.mutate(values, {
      onSuccess: () => {
        notify('Ligne mise à jour avec succès.')
        navigate('/admin/lines')
      },
    })
  })

  return (
    <>
      <PageHeader title="Modifier la ligne" subtitle="Mettez à jour les informations de la ligne" />

      {lineQuery.isLoading && <LoadingState label="Chargement de la ligne..." />}
      {lineQuery.isError && (
        <ErrorState
          message={getErrorMessage(lineQuery.error)}
          onRetry={() => lineQuery.refetch()}
        />
      )}

      {lineQuery.data && (
        <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ maxWidth: 480 }}>
          {updateLineMutation.isError && (
            <Alert severity="error">{getErrorMessage(updateLineMutation.error)}</Alert>
          )}
          <FormTextField name="number" control={control} label="Numéro" autoFocus />
          <FormTextField select name="type" control={control} label="Type">
            {LINE_TYPE_OPTIONS.map((option) => (
              <MenuItem key={option.value} value={option.value}>
                {option.label}
              </MenuItem>
            ))}
          </FormTextField>
          <FormTextField
            name="description"
            control={control}
            label="Description"
            multiline
            minRows={2}
          />
          <Stack direction="row" spacing={2}>
            <AppButton type="submit" variant="contained" loading={updateLineMutation.isPending}>
              Enregistrer
            </AppButton>
            <AppButton
              variant="outlined"
              disabled={updateLineMutation.isPending}
              onClick={() => navigate('/admin/lines')}
            >
              Annuler
            </AppButton>
          </Stack>
        </Stack>
      )}
    </>
  )
}
