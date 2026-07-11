import { ConfirmDialog } from '@/shared/components/ConfirmDialog'
import { useNotification } from '@/shared/hooks/useNotification'
import type { LineResponse } from '@/shared/types/line'
import { useDeleteLine } from '../hooks/useDeleteLine'

interface DeleteLineDialogProps {
  open: boolean
  line: LineResponse
  onClose: () => void
}

export function DeleteLineDialog({ open, line, onClose }: DeleteLineDialogProps) {
  const deleteLineMutation = useDeleteLine()
  const { notify } = useNotification()

  const handleConfirm = () => {
    deleteLineMutation.mutate(line.id, {
      onSuccess: () => {
        notify('Ligne supprimée avec succès.')
        onClose()
      },
    })
  }

  return (
    <ConfirmDialog
      open={open}
      title="Supprimer la ligne"
      message={`Voulez-vous vraiment supprimer la ligne "${line.number}" ? Cette action est irréversible.`}
      confirmLabel="Supprimer"
      destructive
      loading={deleteLineMutation.isPending}
      onConfirm={handleConfirm}
      onCancel={onClose}
    />
  )
}
