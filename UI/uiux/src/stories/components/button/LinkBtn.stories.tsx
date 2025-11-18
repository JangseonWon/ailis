import { LinkBtn } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Button/LinkBtn',
  component: LinkBtn,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '링크버튼',
      description: {
        component: `
\`\`\`js
import { LinkBtn } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    path: 'https://www.naver.com/',
    txt: '링크버튼',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof LinkBtn>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
