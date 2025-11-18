import { FormPhoneNum } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Group/FormPhoneNum',
  component: FormPhoneNum,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '휴대폰 번호 입력',
      description: {
        component: `
\`\`\`js
import { FormPhoneNum } from '@components/index'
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
} satisfies Meta<typeof FormPhoneNum>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
