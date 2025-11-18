import {
  IconBan,
  IconBars,
  IconBell,
  IconBuilding,
  IconChevronDown,
  IconChevronUp,
  IconClock,
  IconClose,
  IconCloseSmall,
  IconDownload,
  IconExclamationCircle,
  IconFile,
  IconLock,
  IconObjectColums,
  IconPaperClip,
  IconSearch,
  IconUpload,
  IconUser,
  IconUsers,
} from '@components/icons/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Icon/Icon',
  component: IconBars,
  parameters: {
    componentSubtitle: '아이콘',
  },
  argTypes: {
    size: {
      description: '아이콘 사이즈 지정',
      control: { type: 'number' },
    },
  },
  args: {
    size: 24,
  },
  tags: ['autodocs'],
} satisfies Meta<typeof IconBars>

export default meta
type Story = StoryObj<typeof meta>

const icons = [
  { Component: IconBars, name: 'IconBars' },
  { Component: IconBell, name: 'IconBell' },
  { Component: IconBuilding, name: 'IconBuilding' },
  { Component: IconChevronDown, name: 'IconChevronDown' },
  { Component: IconChevronUp, name: 'IconChevronUp' },
  { Component: IconClock, name: 'IconClock' },
  { Component: IconClose, name: 'IconClose' },
  { Component: IconCloseSmall, name: 'IconCloseSmall' },
  { Component: IconDownload, name: 'IconDownload' },
  { Component: IconUpload, name: 'IconUpload' },
  { Component: IconFile, name: 'IconFile' },
  { Component: IconLock, name: 'IconLock' },
  { Component: IconObjectColums, name: 'IconObjectColums' },
  { Component: IconPaperClip, name: 'IconPaperClip' },
  { Component: IconSearch, name: 'IconSearch' },
  { Component: IconUser, name: 'IconUser' },
  { Component: IconUsers, name: 'IconUsers' },
  { Component: IconBan, name: 'IconBan' },
  { Component: IconExclamationCircle, name: 'IconExclamationCircle' },
]

export const Default: Story = {
  tags: ['!autodocs'],
}

export const List: Story = {
  render: function Render(args) {
    return (
      <div className='grid grid-cols-5 border-l border-t border-gray-600'>
        {icons.map(({ Component, name }) => (
          <div
            className='flex flex-col items-center gap-1 border-b border-r border-gray-600 p-4'
            key={name}
          >
            <Component {...args} />
            {name}
          </div>
        ))}
      </div>
    )
  },
}
