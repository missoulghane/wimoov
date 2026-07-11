import { useNavigate } from 'react-router'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import Alert from '@mui/material/Alert'
import Stack from '@mui/material/Stack'
import { AppButton } from '@/shared/components/AppButton'
import { FormTextField } from '@/shared/components/FormTextField'
import { LocationPicker } from '@/shared/components/LocationPicker'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import { useCreateStop } from '../hooks/useCreateStop'
import {
  createStopSchema,
  type CreateStopFormOutput,
  type CreateStopFormValues,
} from '../schemas/create-stop.schema'

export default function CreateStopPage() {
  const navigate = useNavigate()
  const { control, handleSubmit, setValue, watch } = useForm<
    CreateStopFormValues,
    unknown,
    CreateStopFormOutput
  >({
    resolver: zodResolver(createStopSchema),
    defaultValues: { name: '', latitude: '', longitude: '' },
  })
  const createStopMutation = useCreateStop()
  const { notify } = useNotification()
  const latitude = watch('latitude')
  const longitude = watch('longitude')

  const onSubmit = handleSubmit((values) => {
    createStopMutation.mutate(values, {
      onSuccess: () => {
        notify('Arrêt créé avec succès.')
        navigate('/admin/stops')
      },
    })
  })

  return (
    <>
      <PageHeader title="Nouvel arrêt" subtitle="Créez un nouvel arrêt" />
      <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ maxWidth: 480 }}>
        {createStopMutation.isError && (
          <Alert severity="error">{getErrorMessage(createStopMutation.error)}</Alert>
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
          <AppButton type="submit" variant="contained" loading={createStopMutation.isPending}>
            Créer
          </AppButton>
          <AppButton
            variant="outlined"
            disabled={createStopMutation.isPending}
            onClick={() => navigate('/admin/stops')}
          >
            Annuler
          </AppButton>
        </Stack>
      </Stack>
    </>
  )
}
