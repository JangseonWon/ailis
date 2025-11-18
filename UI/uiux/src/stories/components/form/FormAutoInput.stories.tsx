import { FormAutoInput } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormAutoInput',
  component: FormAutoInput,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '자동완성',
      description: {
        component: `
- <a href='https://primereact.org/autocomplete/' target='_blank'>primereact > autocomplete</a> 참조

\`\`\`js
import { FormAutoInput } from '@components/index'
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
} satisfies Meta<typeof FormAutoInput>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}

export const Placeholder: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormAutoInput placeholder='placeholder' />
      </div>
    )
  },
}

export const Disabled: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormAutoInput value='disabled' disabled />
      </div>
    )
  },
}

export const ReadOnly: Story = {
  render: function Render({ ...args }) {
    return (
      <div>
        <FormAutoInput value='readOnly' readOnly />
      </div>
    )
  },
}
