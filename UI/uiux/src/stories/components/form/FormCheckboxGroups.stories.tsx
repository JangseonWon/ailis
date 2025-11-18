import { FormCheckboxGroups } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormCheckboxGroups',
  component: FormCheckboxGroups,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '우편번호 찾기',
      description: {
        component: `
- <a href='https://primereact.org/checkbox/' target='_blank'>primereact > checkbox</a> 참조

\`\`\`js
import { FormCheckboxGroups } from '@components/index'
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
    isFnAll: {
      description: 'true시 전체선택 기능 활성화',
      control: { type: 'boolean' },
      table: {
        defaultValue: { summary: 'false' },
      },
    },
    isGrid: {
      description: '특정 페이지에서 사용하는 레이아웃',
      control: { type: 'boolean' },
      table: {
        defaultValue: { summary: 'false' },
      },
    },
  },
  args: {
    inputData: [
      { txt: '체크01', val: '1' },
      { txt: '체크02', val: '2' },
      { txt: '체크03', val: '3' },
    ],
    isFnAll: false,
    isGrid: false,
  },
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='flex items-center gap-[8px]'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof FormCheckboxGroups>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  tags: ['!autodocs'],
}

export const IsFnAll: Story = {
  args: {
    id: 'isFnAll',
  },
  render: function Render({ ...args }) {
    return (
      <div>
        <FormCheckboxGroups {...args} isFnAll />
      </div>
    )
  },
}

export const Disabled: Story = {
  args: {
    id: 'disabled',
  },
  render: function Render({ ...args }) {
    return (
      <div>
        <FormCheckboxGroups disabled {...args} />
      </div>
    )
  },
}

export const ItemDisabled: Story = {
  args: {
    inputData: [
      { val: '1', txt: '체크01' },
      { val: '2', txt: '체크02' },
      { val: '3', txt: '체크03', isDisabled: true },
    ],
    id: 'isDisabled',
  },
  render: function Render({ ...args }) {
    return (
      <div>
        <FormCheckboxGroups {...args} />
      </div>
    )
  },
}
