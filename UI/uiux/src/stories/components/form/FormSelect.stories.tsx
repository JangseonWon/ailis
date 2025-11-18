import { FormSelect } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormSelect',
  component: FormSelect,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '셀렉트',
      description: {
        component: `
- <a href='https://primereact.org/dropdown/' target='_blank'>primereact > dropdown</a> 참조

\`\`\`js
import { FormSelect } from '@components/index'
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
  },
  args: {
    value: { name: 'value00', code: '전체' },
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormSelect>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}

export const Disabled: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormSelect {...args} disabled />
      </div>
    )
  },
}
