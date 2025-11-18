import { FormEditor } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/FormEditor',
  component: FormEditor,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: 'Textarea',
      description: {
        component: `
- <a href='https://primereact.org/editor/' target='_blank'>primereact > editor</a> 참조

\`\`\`js
import { FormEditor } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='flex items-center gap-[8px]'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof FormEditor>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
