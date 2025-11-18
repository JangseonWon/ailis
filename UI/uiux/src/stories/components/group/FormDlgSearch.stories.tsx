import { FormDlgSearch } from '@components/index'
import { DialogType } from '@enums/common.enums'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Group/FormDlgSearch',
  component: FormDlgSearch,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '모달 검색',
      description: {
        component: `
\`\`\`js
import { FormDlgSearch } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    dialogType: DialogType.UserSearchDlg,
  },
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='flex items-center gap-[8px]'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof FormDlgSearch>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
