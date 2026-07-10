import { lazy } from 'react'
import { Route } from 'react-router'

const UsersListPage = lazy(() => import('./pages/UsersListPage'))
const UserDetailPage = lazy(() => import('./pages/UserDetailPage'))

export const adminProtectedRoutes = (
  <>
    <Route path="/admin/users" element={<UsersListPage />} />
    <Route path="/admin/users/:id" element={<UserDetailPage />} />
  </>
)
