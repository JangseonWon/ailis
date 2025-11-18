import { FormDate } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Form/FormDate',
  component: FormDate,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '캘린더',
      description: {
        component: `
- <a href='https://primereact.org/calendar/' target='_blank'>primereact > calendar</a> 참조

\`\`\`js
import { FormDate } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta<typeof FormDate>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
