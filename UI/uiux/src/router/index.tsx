import React, { Suspense, lazy } from 'react'
import { Route, Routes } from 'react-router-dom'

import { LoadingLayer } from '@components/index'

import { LayoutAccount, LayoutDefault, LayoutLanding } from '../layouts'
import RouterAccount from './router-account'
import RouterLanding from './router-landing'
import RouterPage from './router-page'

function RootRouter() {
  const Page404 = lazy(() => import('../pages/common/Page404'))
  return (
    <Suspense fallback={<LoadingLayer />}>
      <Routes>
        <Route element={<LayoutDefault />}>
          {RouterPage.map(page => (
            <Route key={page.path} {...page} />
          ))}
          <Route element={<Page404 />} path='*' />
        </Route>
        <Route element={<LayoutLanding />}>
          {RouterLanding.map(page => (
            <Route key={page.path} {...page} />
          ))}
        </Route>
        <Route element={<LayoutAccount />}>
          {RouterAccount.map(page => (
            <Route key={page.path} {...page} />
          ))}
        </Route>
      </Routes>
    </Suspense>
  )
}

export default RootRouter
