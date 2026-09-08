import { Route, Routes } from 'react-router-dom'

import { LayoutDefault } from '../layouts'
import RouterPage from './router-page'

function RootRouter() {
  return (
    <Routes>
      <Route element={<LayoutDefault />}>
        {RouterPage.map((page) => (
          <Route key={page.path} {...page} />
        ))}
      </Route>
    </Routes>
  )
}

export default RootRouter
