import { FormFileInput } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Form/FormFileInput',
  component: FormFileInput,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '파일 업로드',
      description: {
        component: `
\`\`\`js
import { FormFileInput } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta<typeof FormFileInput>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
