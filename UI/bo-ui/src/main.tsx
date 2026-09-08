import { PrimeReactProvider } from 'primereact/api'
import { twMerge } from 'tailwind-merge'
import React from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App'
import 'primeicons/primeicons.css'
import './assets/scss/style.scss'
import primeCustomTheme from './primereact.custom.theme'
import reportWebVitals from './reportWebVitals'

const root = createRoot(document.getElementById('root')!)
root.render(
  // <React.StrictMode>
  <BrowserRouter
    future={{
      v7_startTransition: true,
    }}
  >
    <PrimeReactProvider
      value={{
        // unstyled: true,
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
  // </React.StrictMode>
)

// If you want to start measuring performance in your app, pass a function
// to log results (for example: reportWebVitals(console.log))
// or send to an analytics endpoint. Learn more: https://bit.ly/CRA-vitals
reportWebVitals()
