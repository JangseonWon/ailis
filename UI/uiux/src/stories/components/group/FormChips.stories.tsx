import { FormChips } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Group/FormChips',
  component: FormChips,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '칩스',
      description: {
        component: `
\`\`\`js
import { FormChips } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    chipsList: [{ txt: 'Chip' }, { txt: 'Chip' }],
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormChips>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
