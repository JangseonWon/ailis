import { FormAddress } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Group/FormAddress',
  component: FormAddress,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '우편번호 찾기',
      description: {
        component: `
\`\`\`js
import { FormAddress } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='flex items-center gap-[8px]'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof FormAddress>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
