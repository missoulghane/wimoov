import { ConfirmDialog } from '@/shared/components/ConfirmDialog'
import { useNotification } from '@/shared/hooks/useNotification'
import type { StopResponse } from '@/shared/types/stop'
import { useDeleteStop } from '../hooks/useDeleteStop'

interface DeleteStopDialogProps {
  open: boolean
  stop: StopResponse
  onClose: () => void
}

export function DeleteStopDialog({ open, stop, onClose }: DeleteStopDialogProps) {
  const deleteStopMutation = useDeleteStop()
  const { notify } = useNotification()

  const handleConfirm = () => {
    deleteStopMutation.mutate(stop.id, {
      onSuccess: () => {
        notify('Arrêt supprimé avec succès.')
        onClose()
      },
    })
  }

  return (
    <ConfirmDialog
      open={open}
      title="Supprimer l'arrêt"
      message={`Voulez-vous vraiment supprimer l'arrêt "${stop.name}" ? Cette action est irréversible.`}
      confirmLabel="Supprimer"
      destructive
      loading={deleteStopMutation.isPending}
      onConfirm={handleConfirm}
      onCancel={onClose}
    />
  )
}
