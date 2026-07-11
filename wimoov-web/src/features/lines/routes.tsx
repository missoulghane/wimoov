import { lazy } from 'react'
import { Route } from 'react-router'

const LinesListPage = lazy(() => import('./pages/LinesListPage'))
const CreateLinePage = lazy(() => import('./pages/CreateLinePage'))
const EditLinePage = lazy(() => import('./pages/EditLinePage'))

export const linesProtectedRoutes = (
  <>
    <Route path="/admin/lines" element={<LinesListPage />} />
    <Route path="/admin/lines/new" element={<CreateLinePage />} />
    <Route path="/admin/lines/:id/edit" element={<EditLinePage />} />
  </>
)
