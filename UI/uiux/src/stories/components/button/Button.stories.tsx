import type { Meta, StoryObj } from '@storybook/react'
import { fn } from '@storybook/test'
import { Button } from 'primereact/button'
import React from 'react'

const meta = {
  title: 'Component/Button/Button',
  component: Button,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '기본버튼',
      description: {
        component: `
- <a href='https://primereact.org/button/' target='_blank'>primereact > button</a> 참조

\`\`\`js
import { Button } from 'primereact/button'
\`\`\`
        `,
      },
    },
  },
  argTypes: {
    onClick: {
      description: '버튼 클릭 이벤트',
    },
    disabled: {
      description: 'true시 disabled 속성 부여',
      control: { type: 'boolean' },
      table: {
        defaultValue: { summary: 'false' },
      },
    },
    outlined: {
      description: 'true시 outline 스타일',
      control: { type: 'boolean' },
      table: {
        defaultValue: { summary: 'false' },
      },
    },
    severity: {
      description: '버튼 색상 지정',
      options: [
        undefined,
        'success',
        'help',
        'warning',
        'secondary',
        'info',
        'danger',
        'contrast',
      ],
      control: { type: 'inline-radio' },
      table: {
        type: {
          summary: 'string',
        },
        defaultValue: { summary: 'primary' },
      },
    },
    size: {
      description: `small : 24px
        <br>null : 28px
        <br>large : 32px
      `,
      options: ['small', undefined, 'large'],
      control: { type: 'inline-radio' },
      table: {
        type: {
          summary: 'string',
        },
        defaultValue: { summary: 'md' },
      },
    },
    children: {
      description: '자식컴포넌트 지정',
      table: {
        type: {
          summary: 'node',
        },
      },
    },
  },
  args: { onClick: fn(), children: `Button` },
  tags: ['autodocs'],
} satisfies Meta<typeof Button>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}

export const Severity: Story = {
  render: function Render({ ...args }) {
    return (
      <div className='flex items-center gap-2.5'>
        <Button>undefined</Button>
        <Button severity='secondary'>secondary</Button>
        <Button severity='info'>info</Button>
      </div>
    )
  },
}

export const Outlined: Story = {
  render: function Render({ ...args }) {
    return (
      <div className='flex items-center gap-2.5'>
        <Button severity='secondary' outlined>
          secondary
        </Button>
        <Button severity='info' outlined>
          info
        </Button>
      </div>
    )
  },
}

export const Size: Story = {
  render: function Render({ ...args }) {
    return (
      <div className='flex items-center gap-2.5'>
        <Button size='small'>small</Button>
        <Button>undefined</Button>
        <Button size='large'>large</Button>
      </div>
    )
  },
}

export const Disabled: Story = {
  render: function Render({ ...args }) {
    return (
      <div className='flex items-center gap-2.5'>
        <Button disabled>undefined</Button>
        <Button severity='secondary' disabled>
          secondary
        </Button>
        <Button severity='info' disabled>
          info
        </Button>
      </div>
    )
  },
}
