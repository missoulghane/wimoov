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
import { LINE_TYPE_OPTIONS } from '../constants/line-options'
import { useCreateLine } from '../hooks/useCreateLine'
import { createLineSchema, type CreateLineFormValues } from '../schemas/create-line.schema'

export default function CreateLinePage() {
  const navigate = useNavigate()
  const { control, handleSubmit } = useForm<CreateLineFormValues>({
    resolver: zodResolver(createLineSchema),
    defaultValues: {
      number: '',
      type: '' as unknown as CreateLineFormValues['type'],
      description: '',
    },
  })
  const createLineMutation = useCreateLine()
  const { notify } = useNotification()

  const onSubmit = handleSubmit((values) => {
    createLineMutation.mutate(values, {
      onSuccess: () => {
        notify('Ligne créée avec succès.')
        navigate('/admin/lines')
      },
    })
  })

  return (
    <>
      <PageHeader title="Nouvelle ligne" subtitle="Créez une nouvelle ligne" />
      <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ maxWidth: 480 }}>
        {createLineMutation.isError && (
          <Alert severity="error">{getErrorMessage(createLineMutation.error)}</Alert>
        )}
        <FormTextField name="number" control={control} label="Numéro" autoFocus />
        <FormTextField select name="type" control={control} label="Type">
          <MenuItem value="">
            <em>Sélectionner un type</em>
          </MenuItem>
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
          <AppButton type="submit" variant="contained" loading={createLineMutation.isPending}>
            Créer
          </AppButton>
          <AppButton
            variant="outlined"
            disabled={createLineMutation.isPending}
            onClick={() => navigate('/admin/lines')}
          >
            Annuler
          </AppButton>
        </Stack>
      </Stack>
    </>
  )
}
