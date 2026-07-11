import { lazy } from 'react'
import { Route } from 'react-router'

const StopsListPage = lazy(() => import('./pages/StopsListPage'))
const CreateStopPage = lazy(() => import('./pages/CreateStopPage'))
const EditStopPage = lazy(() => import('./pages/EditStopPage'))

export const stopsProtectedRoutes = (
  <>
    <Route path="/admin/stops" element={<StopsListPage />} />
    <Route path="/admin/stops/new" element={<CreateStopPage />} />
    <Route path="/admin/stops/:id/edit" element={<EditStopPage />} />
  </>
)
