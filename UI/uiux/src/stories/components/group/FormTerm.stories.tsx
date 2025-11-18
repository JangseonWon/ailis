import { FormTerm } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Group/FormTerm',
  component: FormTerm,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '기간 설정',
      description: {
        component: `
\`\`\`js
import { FormTerm } from '@components/index'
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
} satisfies Meta<typeof FormTerm>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
