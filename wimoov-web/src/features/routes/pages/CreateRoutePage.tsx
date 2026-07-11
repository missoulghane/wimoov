import { useNavigate } from 'react-router'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import Alert from '@mui/material/Alert'
import MenuItem from '@mui/material/MenuItem'
import Stack from '@mui/material/Stack'
import { AppButton } from '@/shared/components/AppButton'
import { FormTextField } from '@/shared/components/FormTextField'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import { useLinesList } from '@/features/lines'
import { useStopsList } from '@/features/stops'
import { useCreateRoute } from '../hooks/useCreateRoute'
import { RouteStopsEditor } from '../components/RouteStopsEditor'
import { createRouteSchema, type CreateRouteFormValues } from '../schemas/create-route.schema'

// Capped at the API's PageRequest.MAX_PAGE_SIZE (100) - a larger value makes
// the list queries fail with 400, leaving the selects silently empty.
const REFERENTIAL_PAGE_SIZE = 100

export default function CreateRoutePage() {
  const navigate = useNavigate()
  const { control, handleSubmit, watch, setValue, formState } = useForm<CreateRouteFormValues>({
    resolver: zodResolver(createRouteSchema),
    defaultValues: {
      lineId: '',
      direction: '',
      originStopId: '',
      destinationStopId: '',
      stops: [],
    },
  })
  const createRouteMutation = useCreateRoute()
  const { notify } = useNotification()
  const linesQuery = useLinesList(0, REFERENTIAL_PAGE_SIZE)
  const stopsQuery = useStopsList(0, REFERENTIAL_PAGE_SIZE)
  const stops = watch('stops')

  const onSubmit = handleSubmit((values) => {
    createRouteMutation.mutate(values, {
      onSuccess: () => {
        notify('Itinéraire créé avec succès.')
        navigate('/admin/routes')
      },
    })
  })

  return (
    <>
      <PageHeader title="Nouvel itinéraire" subtitle="Créez un nouvel itinéraire" />
      <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ maxWidth: 720 }}>
        {createRouteMutation.isError && (
          <Alert severity="error">{getErrorMessage(createRouteMutation.error)}</Alert>
        )}
        <FormTextField select name="lineId" control={control} label="Ligne" autoFocus>
          <MenuItem value="">
            <em>Sélectionner une ligne</em>
          </MenuItem>
          {(linesQuery.data?.content ?? []).map((line) => (
            <MenuItem key={line.id} value={line.id}>
              {line.number}
            </MenuItem>
          ))}
        </FormTextField>
        <FormTextField name="direction" control={control} label="Direction" />
        <FormTextField select name="originStopId" control={control} label="Origine">
          <MenuItem value="">
            <em>Sélectionner un arrêt</em>
          </MenuItem>
          {(stopsQuery.data?.content ?? []).map((stop) => (
            <MenuItem key={stop.id} value={stop.id}>
              {stop.name}
            </MenuItem>
          ))}
        </FormTextField>
        <FormTextField select name="destinationStopId" control={control} label="Destination">
          <MenuItem value="">
            <em>Sélectionner un arrêt</em>
          </MenuItem>
          {(stopsQuery.data?.content ?? []).map((stop) => (
            <MenuItem key={stop.id} value={stop.id}>
              {stop.name}
            </MenuItem>
          ))}
        </FormTextField>

        <RouteStopsEditor
          value={stops}
          onChange={(newStops) =>
            setValue('stops', newStops, { shouldValidate: true, shouldDirty: true })
          }
          availableStops={stopsQuery.data?.content ?? []}
          error={formState.errors.stops?.message}
        />

        <Stack direction="row" spacing={2}>
          <AppButton type="submit" variant="contained" loading={createRouteMutation.isPending}>
            Créer
          </AppButton>
          <AppButton
            variant="outlined"
            disabled={createRouteMutation.isPending}
            onClick={() => navigate('/admin/routes')}
          >
            Annuler
          </AppButton>
        </Stack>
      </Stack>
    </>
  )
}
