import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import Alert from '@mui/material/Alert'
import Dialog from '@mui/material/Dialog'
import DialogActions from '@mui/material/DialogActions'
import DialogContent from '@mui/material/DialogContent'
import DialogTitle from '@mui/material/DialogTitle'
import Stack from '@mui/material/Stack'
import { AppButton } from '@/shared/components/AppButton'
import { FormTextField } from '@/shared/components/FormTextField'
import { getErrorMessage } from '@/shared/api/error-handler'
import { useNotification } from '@/shared/hooks/useNotification'
import { useCreateUser } from '../hooks/useCreateUser'
import { createUserSchema, type CreateUserFormValues } from '../schemas/create-user.schema'

interface CreateUserDialogProps {
  open: boolean
  onClose: () => void
}

export function CreateUserDialog({ open, onClose }: CreateUserDialogProps) {
  const { control, handleSubmit, reset } = useForm<CreateUserFormValues>({
    resolver: zodResolver(createUserSchema),
    defaultValues: { email: '', firstName: '', lastName: '' },
  })
  const createUserMutation = useCreateUser()
  const { notify } = useNotification()

  const handleClose = () => {
    reset()
    createUserMutation.reset()
    onClose()
  }

  const onSubmit = handleSubmit((values) => {
    createUserMutation.mutate(values, {
      onSuccess: () => {
        notify("Utilisateur créé avec succès. Un email d'activation lui a été envoyé.")
        handleClose()
      },
    })
  })

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="xs" fullWidth>
      <DialogTitle>Nouvel utilisateur</DialogTitle>
      <DialogContent>
        <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ mt: 1 }}>
          {createUserMutation.isError && (
            <Alert severity="error">{getErrorMessage(createUserMutation.error)}</Alert>
          )}
          <FormTextField
            name="email"
            control={control}
            label="Email"
            type="email"
            autoComplete="email"
            autoFocus
          />
          <FormTextField
            name="firstName"
            control={control}
            label="Prénom"
            autoComplete="given-name"
          />
          <FormTextField name="lastName" control={control} label="Nom" autoComplete="family-name" />
        </Stack>
      </DialogContent>
      <DialogActions>
        <AppButton onClick={handleClose} disabled={createUserMutation.isPending}>
          Annuler
        </AppButton>
        <AppButton
          onClick={() => onSubmit()}
          variant="contained"
          loading={createUserMutation.isPending}
        >
          Créer
        </AppButton>
      </DialogActions>
    </Dialog>
  )
}
