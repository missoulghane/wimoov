import { useEffect } from 'react'
import { useNavigate, useParams } from 'react-router'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import Alert from '@mui/material/Alert'
import Stack from '@mui/material/Stack'
import { AppButton } from '@/shared/components/AppButton'
import { ErrorState } from '@/shared/components/ErrorState'
import { FormTextField } from '@/shared/components/FormTextField'
import { LoadingState } from '@/shared/components/LoadingState'
import { LocationPicker } from '@/shared/components/LocationPicker'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import { useStop } from '../hooks/useStop'
import { useUpdateStop } from '../hooks/useUpdateStop'
import {
  editStopSchema,
  type EditStopFormOutput,
  type EditStopFormValues,
} from '../schemas/edit-stop.schema'

export default function EditStopPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const stopQuery = useStop(id ?? '')
  const updateStopMutation = useUpdateStop(id ?? '')
  const { notify } = useNotification()
  const { control, handleSubmit, reset, setValue, watch } = useForm<
    EditStopFormValues,
    unknown,
    EditStopFormOutput
  >({
    resolver: zodResolver(editStopSchema),
    defaultValues: { name: '', latitude: '', longitude: '' },
  })
  const latitude = watch('latitude')
  const longitude = watch('longitude')

  useEffect(() => {
    if (stopQuery.data) {
      reset({
        name: stopQuery.data.name,
        latitude: stopQuery.data.latitude,
        longitude: stopQuery.data.longitude,
      })
    }
  }, [stopQuery.data, reset])

  const onSubmit = handleSubmit((values) => {
    updateStopMutation.mutate(values, {
      onSuccess: () => {
        notify('Arrêt mis à jour avec succès.')
        navigate('/admin/stops')
      },
    })
  })

  return (
    <>
      <PageHeader title="Modifier l'arrêt" subtitle="Mettez à jour les informations de l'arrêt" />

      {stopQuery.isLoading && <LoadingState label="Chargement de l'arrêt..." />}
      {stopQuery.isError && (
        <ErrorState
          message={getErrorMessage(stopQuery.error)}
          onRetry={() => stopQuery.refetch()}
        />
      )}

      {stopQuery.data && (
        <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ maxWidth: 480 }}>
          {updateStopMutation.isError && (
            <Alert severity="error">{getErrorMessage(updateStopMutation.error)}</Alert>
          )}
          <FormTextField name="name" control={control} label="Libellé" autoFocus />
          <LocationPicker
            latitude={typeof latitude === 'number' && !Number.isNaN(latitude) ? latitude : null}
            longitude={typeof longitude === 'number' && !Number.isNaN(longitude) ? longitude : null}
            onChange={(lat, lng) => {
              setValue('latitude', lat, { shouldValidate: true, shouldDirty: true })
              setValue('longitude', lng, { shouldValidate: true, shouldDirty: true })
            }}
          />
          <FormTextField
            name="latitude"
            control={control}
            label="Latitude"
            type="number"
            slotProps={{ htmlInput: { step: 'any' } }}
          />
          <FormTextField
            name="longitude"
            control={control}
            label="Longitude"
            type="number"
            slotProps={{ htmlInput: { step: 'any' } }}
          />
          <Stack direction="row" spacing={2}>
            <AppButton type="submit" variant="contained" loading={updateStopMutation.isPending}>
              Enregistrer
            </AppButton>
            <AppButton
              variant="outlined"
              disabled={updateStopMutation.isPending}
              onClick={() => navigate('/admin/stops')}
            >
              Annuler
            </AppButton>
          </Stack>
        </Stack>
      )}
    </>
  )
}
