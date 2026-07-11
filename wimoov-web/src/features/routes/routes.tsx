import { lazy } from 'react'
import { Route } from 'react-router'

const RoutesListPage = lazy(() => import('./pages/RoutesListPage'))
const CreateRoutePage = lazy(() => import('./pages/CreateRoutePage'))
const EditRoutePage = lazy(() => import('./pages/EditRoutePage'))

export const routesProtectedRoutes = (
  <>
    <Route path="/admin/routes" element={<RoutesListPage />} />
    <Route path="/admin/routes/new" element={<CreateRoutePage />} />
    <Route path="/admin/routes/:id/edit" element={<EditRoutePage />} />
  </>
)
