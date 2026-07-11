import type { SvgIconComponent } from '@mui/icons-material'
import AltRouteIcon from '@mui/icons-material/AltRoute'
import DirectionsBusIcon from '@mui/icons-material/DirectionsBus'
import HomeIcon from '@mui/icons-material/Home'
import PeopleIcon from '@mui/icons-material/People'
import PersonIcon from '@mui/icons-material/Person'
import PinDropIcon from '@mui/icons-material/PinDrop'

export interface NavigationItem {
  label: string
  path: string
  icon: SvgIconComponent
  requiredRole?: string
}

// New business features register their entry point here — no change to MainLayout needed.
export const navigationItems: NavigationItem[] = [
  { label: 'Accueil', path: '/', icon: HomeIcon },
  { label: 'Profil', path: '/profile', icon: PersonIcon },
  { label: 'Utilisateurs', path: '/admin/users', icon: PeopleIcon, requiredRole: 'ROLE_ADMIN' },
  { label: 'Arrêts', path: '/admin/stops', icon: PinDropIcon, requiredRole: 'ROLE_ADMIN' },
  { label: 'Lignes', path: '/admin/lines', icon: DirectionsBusIcon, requiredRole: 'ROLE_ADMIN' },
  { label: 'Itinéraires', path: '/admin/routes', icon: AltRouteIcon, requiredRole: 'ROLE_ADMIN' },
]
