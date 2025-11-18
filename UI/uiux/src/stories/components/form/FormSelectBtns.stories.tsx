import { FormSelectBtns } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Form/FormSelectBtns',
  component: FormSelectBtns,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '셀렉트버튼',
      description: {
        component: `
- <a href='https://primereact.org/selectbutton/' target='_blank'>primereact > select-button</a> 참조

\`\`\`js
import { FormSelectBtns } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    options: ['1주일', '2주일'],
    defaultValue: '1주일',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormSelectBtns>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
