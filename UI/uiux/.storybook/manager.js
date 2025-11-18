import { addons } from '@storybook/manager-api'
import { themes } from '@storybook/theming'

import storybookTheme from './storybookTheme'

addons.setConfig({
  theme: storybookTheme,
})
