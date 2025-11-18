import type { Preview } from '@storybook/react'
import { PrimeReactProvider } from 'primereact/api'
import { twMerge } from 'tailwind-merge'
import React from 'react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import '../src/assets/scss/style.scss'
import { DialogComponentList } from '../src/components/dialog'
import primeCustomTheme from '../src/primereact.custom.theme'
import store from '../src/store'

// @ts-ignore
const preview: Preview = {
  tags: ['!dev'],
  parameters: {
    options: {
      storySort: {
        method: 'alphabetical',
        order: [
          'Doc',
          ['Web Publishing Guide', 'Theme Color', 'Font', 'Temp'],
          'Component',
          'MarkupList',
          ['PageList', 'ModalList'],
        ],
        includeNames: false,
        locales: '',
      },
    },
    controls: {
      matchers: {
        color: /(background|color)$/i,
        date: /Date$/i,
      },
    },
  },

  decorators: [
    Story => (
      <Provider store={store}>
        <MemoryRouter>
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
            <DialogComponentList />
            {/* 👇 Decorators in Storybook also accept a function. Replace <Story/> with Story() to enable it  */}
            <Story />
          </PrimeReactProvider>
        </MemoryRouter>
      </Provider>
    ),
  ],
}

export default preview
