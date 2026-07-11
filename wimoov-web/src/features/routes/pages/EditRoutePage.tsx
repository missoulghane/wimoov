import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import Alert from '@mui/material/Alert'
import Divider from '@mui/material/Divider'
import MenuItem from '@mui/material/MenuItem'
import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { AppButton } from '@/shared/components/AppButton'
import { ErrorState } from '@/shared/components/ErrorState'
import { FormTextField } from '@/shared/components/FormTextField'
import { LoadingState } from '@/shared/components/LoadingState'
import { PageHeader } from '@/shared/components/PageHeader'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import { useLinesList } from '@/features/lines'
import { useStopsList } from '@/features/stops'
import { useRoute } from '../hooks/useRoute'
import { useUpdateRoute } from '../hooks/useUpdateRoute'
import { useUpdateRouteStops } from '../hooks/useUpdateRouteStops'
import { RouteStopsEditor } from '../components/RouteStopsEditor'
import { editRouteFormSchema, type EditRouteFormValues } from '../schemas/edit-route.schema'
import { routeStopsSchema } from '../schemas/route-stops.schema'

// Capped at the API's PageRequest.MAX_PAGE_SIZE (100) - a larger value makes
// the list queries fail with 400, leaving the selects silently empty.
const REFERENTIAL_PAGE_SIZE = 100

export default function EditRoutePage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const routeQuery = useRoute(id ?? '')
  const updateRouteMutation = useUpdateRoute(id ?? '')
  const updateRouteStopsMutation = useUpdateRouteStops(id ?? '')
  const { notify } = useNotification()
  const linesQuery = useLinesList(0, REFERENTIAL_PAGE_SIZE)
  const stopsQuery = useStopsList(0, REFERENTIAL_PAGE_SIZE)

  // stops rides along in the same form instance as the details fields (see
  // edit-route.schema.ts) so a single reset() from the fetched route
  // populates both sections - no separate piece of state needs syncing from
  // an effect.
  const { control, handleSubmit, watch, setValue, getValues, reset } = useForm<EditRouteFormValues>(
    {
      resolver: zodResolver(editRouteFormSchema),
      defaultValues: {
        lineId: '',
        direction: '',
        originStopId: '',
        destinationStopId: '',
        stops: [],
      },
    },
  )
  const [stopsError, setStopsError] = useState<string>()
  const stops = watch('stops')

  useEffect(() => {
    if (routeQuery.data) {
      reset({
        lineId: routeQuery.data.lineId,
        direction: routeQuery.data.direction,
        originStopId: routeQuery.data.originStopId,
        destinationStopId: routeQuery.data.destinationStopId,
        stops: routeQuery.data.stops.map((stop) => ({
          stopId: stop.stopId,
          timeFromPreviousSeconds: stop.timeFromPreviousSeconds ?? undefined,
          distanceFromPreviousMeters: stop.distanceFromPreviousMeters ?? undefined,
        })),
      })
    }
  }, [routeQuery.data, reset])

  const onSubmitDetails = handleSubmit((values) => {
    updateRouteMutation.mutate(
      {
        lineId: values.lineId,
        direction: values.direction,
        originStopId: values.originStopId,
        destinationStopId: values.destinationStopId,
      },
      { onSuccess: () => notify('Itinéraire mis à jour avec succès.') },
    )
  })

  const handleSaveStops = () => {
    const currentStops = getValues('stops')
    const result = routeStopsSchema.safeParse(currentStops)
    if (!result.success) {
      setStopsError(result.error.issues[0]?.message)
      return
    }
    setStopsError(undefined)
    updateRouteStopsMutation.mutate(
      { stops: currentStops },
      { onSuccess: () => notify("Arrêts de l'itinéraire mis à jour avec succès.") },
    )
  }

  return (
    <>
      <PageHeader
        title="Modifier l'itinéraire"
        subtitle="Mettez à jour les informations de l'itinéraire"
      />

      {routeQuery.isLoading && <LoadingState label="Chargement de l'itinéraire..." />}
      {routeQuery.isError && (
        <ErrorState
          message={getErrorMessage(routeQuery.error)}
          onRetry={() => routeQuery.refetch()}
        />
      )}

      {routeQuery.data && (
        <Stack spacing={3} sx={{ maxWidth: 720 }}>
          <Paper variant="outlined" sx={{ p: 2 }}>
            <Typography variant="h6" sx={{ mb: 2 }}>
              Détails
            </Typography>
            <Stack component="form" onSubmit={onSubmitDetails} spacing={2} noValidate>
              {updateRouteMutation.isError && (
                <Alert severity="error">{getErrorMessage(updateRouteMutation.error)}</Alert>
              )}
              <FormTextField select name="lineId" control={control} label="Ligne">
                {(linesQuery.data?.content ?? []).map((line) => (
                  <MenuItem key={line.id} value={line.id}>
                    {line.number}
                  </MenuItem>
                ))}
              </FormTextField>
              <FormTextField name="direction" control={control} label="Direction" />
              <FormTextField select name="originStopId" control={control} label="Origine">
                {(stopsQuery.data?.content ?? []).map((stop) => (
                  <MenuItem key={stop.id} value={stop.id}>
                    {stop.name}
                  </MenuItem>
                ))}
              </FormTextField>
              <FormTextField select name="destinationStopId" control={control} label="Destination">
                {(stopsQuery.data?.content ?? []).map((stop) => (
                  <MenuItem key={stop.id} value={stop.id}>
                    {stop.name}
                  </MenuItem>
                ))}
              </FormTextField>
              <Stack direction="row" spacing={2}>
                <AppButton
                  type="submit"
                  variant="contained"
                  loading={updateRouteMutation.isPending}
                >
                  Enregistrer
                </AppButton>
              </Stack>
            </Stack>
          </Paper>

          <Paper variant="outlined" sx={{ p: 2 }}>
            <Typography variant="h6" sx={{ mb: 2 }}>
              Itinéraire
            </Typography>
            {updateRouteStopsMutation.isError && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {getErrorMessage(updateRouteStopsMutation.error)}
              </Alert>
            )}
            <RouteStopsEditor
              value={stops}
              onChange={(newStops) => {
                setValue('stops', newStops, { shouldDirty: true })
                setStopsError(undefined)
              }}
              availableStops={stopsQuery.data?.content ?? []}
              error={stopsError}
            />
            <Stack direction="row" spacing={2} sx={{ mt: 2 }}>
              <AppButton
                variant="contained"
                loading={updateRouteStopsMutation.isPending}
                onClick={handleSaveStops}
              >
                Enregistrer
              </AppButton>
            </Stack>
          </Paper>

          <Divider />
          <AppButton variant="outlined" onClick={() => navigate('/admin/routes')}>
            Retour à la liste
          </AppButton>
        </Stack>
      )}
    </>
  )
}
