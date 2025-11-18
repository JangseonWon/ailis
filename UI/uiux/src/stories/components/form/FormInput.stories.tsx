import { FormInput } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormInput',
  component: FormInput,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '인풋',
      description: {
        component: `
- <a href='https://primereact.org/inputtext/' target='_blank'>primereact > inputtext</a> 참조

\`\`\`js
import { FormInput } from '@components/index'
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
    readOnly: {
      description: 'true시 readOnly 속성 부여',
      control: { type: 'boolean' },
      table: {
        defaultValue: { summary: 'false' },
      },
    },
  },
  args: {
    placeholder: '',
    value: 'FormInput',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormInput>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}

export const Placeholder: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormInput placeholder='placeholder' />
      </div>
    )
  },
}

export const Disabled: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormInput value='disabled' disabled />
      </div>
    )
  },
}

export const ReadOnly: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormInput value='readOnly' readOnly />
      </div>
    )
  },
}
