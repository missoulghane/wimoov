import { Suspense } from 'react'
import { Route, Routes } from 'react-router'
import { AdminRoute, authPublicRoutes, ProtectedRoute } from '@/features/auth'
import { registerPublicRoutes } from '@/features/register'
import { profileProtectedRoutes } from '@/features/profile'
import { homeProtectedRoutes } from '@/features/home'
import { adminProtectedRoutes } from '@/features/admin'
import { stopsProtectedRoutes } from '@/features/stops'
import { linesProtectedRoutes } from '@/features/lines'
import { routesProtectedRoutes } from '@/features/routes'
import { AuthenticatedLayout } from '@/app/layouts/AuthenticatedLayout'
import { LoadingState } from '@/shared/components/LoadingState'

export function AppRouter() {
  return (
    <Suspense fallback={<LoadingState label="Chargement..." />}>
      <Routes>
        {authPublicRoutes}
        {registerPublicRoutes}
        <Route element={<ProtectedRoute />}>
          <Route element={<AuthenticatedLayout />}>
            {homeProtectedRoutes}
            {profileProtectedRoutes}
            <Route element={<AdminRoute />}>
              {adminProtectedRoutes}
              {stopsProtectedRoutes}
              {linesProtectedRoutes}
              {routesProtectedRoutes}
            </Route>
          </Route>
        </Route>
      </Routes>
    </Suspense>
  )
}
