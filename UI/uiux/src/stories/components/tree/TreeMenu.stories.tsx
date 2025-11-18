import { TreeMenu } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Tree/TreeMenu',
  component: TreeMenu,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '트리 메뉴',
      description: {
        component: `
- <a href='https://primereact.org/tree/' target='_blank'>primereact > tree</a> 참조

\`\`\`js
import { TreeMenu } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta<typeof TreeMenu>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
