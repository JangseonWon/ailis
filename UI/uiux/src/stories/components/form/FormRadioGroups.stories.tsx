import { FormRadioGroups } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormRadioGroups',
  component: FormRadioGroups,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '라디오 그룹',
      description: {
        component: `
- <a href='https://primereact.org/radiobutton/' target='_blank'>primereact > radiobutton</a> 참조

\`\`\`js
import { FormRadioGroups } from '@components/index'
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
    inputData: [
      { val: '1', txt: '전체' },
      { val: '2', txt: '읽음' },
      { val: '3', txt: '읽지않음' },
    ],
    name: 'radio01',
    defaultValue: '1',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormRadioGroups>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  tags: ['!autodocs'],
}

export const Disabled: Story = {
  args: {
    name: 'disabled',
  },
  render: function Render({ ...args }) {
    return (
      <div>
        <FormRadioGroups disabled {...args} />
      </div>
    )
  },
}

export const ItemDisabled: Story = {
  args: {
    inputData: [
      { val: '1', txt: '전체' },
      { val: '2', txt: '읽음' },
      { val: '3', txt: '읽지않음', isDisabled: true },
    ],
    name: 'isDisabled',
  },
  render: function Render({ ...args }) {
    return (
      <div>
        <FormRadioGroups {...args} />
      </div>
    )
  },
}
