import { SearchFormBtns } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Button/SearchFormBtns',
  component: SearchFormBtns,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '조회 버튼',
      description: {
        component: `
\`\`\`js
import { SearchFormBtns } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta<typeof SearchFormBtns>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
