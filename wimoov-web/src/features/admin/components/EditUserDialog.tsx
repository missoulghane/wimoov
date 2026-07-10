import { useEffect } from 'react'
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
import type { UserResponse } from '@/shared/types/user'
import { useUpdateUserInfo } from '../hooks/useUpdateUserInfo'
import { editUserSchema, type EditUserFormValues } from '../schemas/edit-user.schema'

interface EditUserDialogProps {
  open: boolean
  user: UserResponse
  onClose: () => void
}

export function EditUserDialog({ open, user, onClose }: EditUserDialogProps) {
  const { control, handleSubmit, reset } = useForm<EditUserFormValues>({
    resolver: zodResolver(editUserSchema),
    defaultValues: { firstName: user.firstName, lastName: user.lastName },
  })
  const updateUserInfoMutation = useUpdateUserInfo(user.id)
  const { notify } = useNotification()

  useEffect(() => {
    reset({ firstName: user.firstName, lastName: user.lastName })
  }, [user, reset])

  const handleClose = () => {
    updateUserInfoMutation.reset()
    onClose()
  }

  const onSubmit = handleSubmit((values) => {
    updateUserInfoMutation.mutate(values, {
      onSuccess: () => {
        notify('Utilisateur mis à jour avec succès.')
        handleClose()
      },
    })
  })

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="xs" fullWidth>
      <DialogTitle>Modifier l'utilisateur</DialogTitle>
      <DialogContent>
        <Stack component="form" onSubmit={onSubmit} spacing={2} noValidate sx={{ mt: 1 }}>
          {updateUserInfoMutation.isError && (
            <Alert severity="error">{getErrorMessage(updateUserInfoMutation.error)}</Alert>
          )}
          <FormTextField
            name="firstName"
            control={control}
            label="Prénom"
            autoComplete="given-name"
            autoFocus
          />
          <FormTextField name="lastName" control={control} label="Nom" autoComplete="family-name" />
        </Stack>
      </DialogContent>
      <DialogActions>
        <AppButton onClick={handleClose} disabled={updateUserInfoMutation.isPending}>
          Annuler
        </AppButton>
        <AppButton
          onClick={() => onSubmit()}
          variant="contained"
          loading={updateUserInfoMutation.isPending}
        >
          Enregistrer
        </AppButton>
      </DialogActions>
    </Dialog>
  )
}
