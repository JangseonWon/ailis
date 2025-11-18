import { create } from '@storybook/theming/create'

import imgLogo from '../src/assets/images/common/logo_header.png'

export default create({
  base: 'light',
  // Typography
  // fontBase: '"Open Sans", sans-serif',
  // fontCode: 'monospace',

  // brandTitle: 'My custom Storybook',
  // brandUrl: 'https://example.com',
  brandImage: imgLogo,
  brandTarget: '_blank',

  //
  // colorPrimary: '#3A10E5',
  // colorSecondary: '#585C6D',

  // UI
  // appBg: '#ffffff',
  // appContentBg: '#ffffff',
  // appPreviewBg: '#ffffff',
  // appBorderColor: '#585C6D',
  // appBorderRadius: 4,

  // Text colors
  // textColor: '#10162F',
  // textInverseColor: '#ffffff',

  // Toolbar default and active colors
  // barTextColor: '#9E9E9E',
  // barSelectedColor: '#585C6D',
  // barHoverColor: '#585C6D',
  // barBg: '#ffffff',

  // Form colors
  // inputBg: '#ffffff',
  // inputBorder: '#10162F',
  // inputTextColor: '#10162F',
  // inputBorderRadius: 2,
})
