import { FormFileMultiInput } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Form/FormFileMultiInput',
  component: FormFileMultiInput,
  parameters: {
    layout: 'padded',
    docs: {
      subtitle: '다중 파일 업로드',
      description: {
        component: `
\`\`\`js
import { FormFileMultiInput } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta<typeof FormFileMultiInput>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
