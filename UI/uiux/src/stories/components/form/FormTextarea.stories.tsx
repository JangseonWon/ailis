import { FormTextarea } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormTextarea',
  component: FormTextarea,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: 'Textarea',
      description: {
        component: `
- <a href='https://primereact.org/inputtextarea/' target='_blank'>primereact > inputtextarea</a> 참조

\`\`\`js
import { FormTextarea } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {
    disabled: {
      description: 'true시 disabled 속성 부여',
      control: { type: 'boolean' },
      table: {
        defaultValue: { summary: 'false' },
      },
    },
    rows: {
      description: '줄 수',
      control: { type: 'number' },
    },
  },
  args: {
    rows: 5,
    placeholder: '',
    disabled: false,
  },
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='flex items-center gap-[8px]'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof FormTextarea>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  tags: ['!autodocs'],
}

export const Rows: Story = {
  render: function Render() {
    return (
      <div>
        <FormTextarea rows={10} />
      </div>
    )
  },
}

export const Disabled: Story = {
  render: function Render() {
    return (
      <div>
        <FormTextarea rows={5} disabled />
      </div>
    )
  },
}
