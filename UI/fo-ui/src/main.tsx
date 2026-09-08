import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import App from './App.tsx'
import './i18n'
import '@/assets/scss/style.scss'
import 'primeicons/primeicons.css'
import { PrimeReactProvider } from 'primereact/api'
import { twMerge } from 'tailwind-merge'
import primeCustomTheme from './primereact.custom.theme.ts'
import { BrowserRouter } from 'react-router-dom'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <PrimeReactProvider
        value={{
          unstyled: true,
          pt: primeCustomTheme,
          ptOptions: {
            mergeSections: true,
            mergeProps: true,
            classNameMergeFunction: twMerge,
          },
        }}
      >
        <App />
      </PrimeReactProvider>
    </BrowserRouter>
  </StrictMode>,
)
