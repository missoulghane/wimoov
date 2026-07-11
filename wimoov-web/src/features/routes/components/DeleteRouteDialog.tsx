import { ConfirmDialog } from '@/shared/components/ConfirmDialog'
import { useNotification } from '@/shared/hooks/useNotification'
import type { RouteResponse } from '@/shared/types/route'
import { useDeleteRoute } from '../hooks/useDeleteRoute'

interface DeleteRouteDialogProps {
  open: boolean
  route: RouteResponse
  onClose: () => void
}

export function DeleteRouteDialog({ open, route, onClose }: DeleteRouteDialogProps) {
  const deleteRouteMutation = useDeleteRoute()
  const { notify } = useNotification()

  const handleConfirm = () => {
    deleteRouteMutation.mutate(route.id, {
      onSuccess: () => {
        notify('Itinéraire supprimé avec succès.')
        onClose()
      },
    })
  }

  return (
    <ConfirmDialog
      open={open}
      title="Supprimer l'itinéraire"
      message={`Voulez-vous vraiment supprimer l'itinéraire "${route.direction}" ? Cette action est irréversible.`}
      confirmLabel="Supprimer"
      destructive
      loading={deleteRouteMutation.isPending}
      onConfirm={handleConfirm}
      onCancel={onClose}
    />
  )
}
