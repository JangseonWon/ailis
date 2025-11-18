import { NotiText } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Noti/NotiText',
  component: NotiText,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '알림메세지',
      description: {
        component: `
\`\`\`js
import { NotiText } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    children: '알림메세지',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof NotiText>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  tags: ['!autodocs'],
}

export const Type: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <NotiText type='default'>default</NotiText>
        <NotiText type='error'>error</NotiText>
        <NotiText type='noti'>noti</NotiText>
      </div>
    )
  },
}
