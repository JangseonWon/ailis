import { StateToggleBtn } from '@components/index'
import { useArgs } from '@storybook/preview-api'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Button/StateToggleBtn',
  component: StateToggleBtn,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '상태변경 버튼',
      description: {
        component: `
\`\`\`js
import { StateToggleBtn } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    isAccrdToggle: false,
    handleClick: () => {},
    txtVisible: '펼치기',
    txtHidden: '접기',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof StateToggleBtn>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render({ ...args }) {
    const [{ isAccrdToggle, txtVisible, txtHidden }, updateArgs] = useArgs()

    const handleToggle = () => {
      updateArgs({ isAccrdToggle: !isAccrdToggle })
    }

    return (
      <div>
        <StateToggleBtn
          handleClick={handleToggle}
          isAccrdToggle={isAccrdToggle}
          txtHidden={txtHidden}
          txtVisible={txtVisible}
        />
      </div>
    )
  },
}
