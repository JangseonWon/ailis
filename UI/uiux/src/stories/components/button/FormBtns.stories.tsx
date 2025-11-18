import { FormBtns } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Button/FormBtns',
  component: FormBtns,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '폼 버튼',
      description: {
        component: `
\`\`\`js
import { FormBtns } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    btnsList: [
      { key: 'del' },
      { key: 'add' },
      { key: 'edit' },
      { key: 'save' },
      { key: 'custom' },
      { key: 'excel' },
    ],
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormBtns>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  tags: ['!autodocs'],
}

export const Key: Story = {
  args: {
    btnsList: [
      {
        key: 'del',
        txt: 'del',
      },
      {
        key: 'add',
        txt: 'add',
      },
      {
        key: 'edit',
        txt: 'edit',
      },
      {
        key: 'save',
        txt: 'save',
      },
      {
        key: 'custom',
        txt: 'custom',
      },
      {
        key: 'excel',
        txt: 'excel',
      },
    ],
  },
}
