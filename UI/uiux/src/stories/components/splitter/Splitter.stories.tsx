import type { Meta, StoryObj } from '@storybook/react'
import { Splitter, SplitterPanel } from 'primereact/splitter'
import React from 'react'

const meta = {
  title: 'Component/Splitter/Splitter',
  component: Splitter,
  parameters: {
    layout: 'padded',
    docs: {
      subtitle: '화면 분할',
      description: {
        component: `
- <a href='https://primereact.org/splitter/' target='_blank'>primereact > splitter</a> 참조        

\`\`\`js
import { Splitter } from 'primereact/splitter'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta<typeof Splitter>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render() {
    return (
      <Splitter className='h-[300px]'>
        <SplitterPanel
          className='flex items-center justify-center'
          minSize={10}
          size={25}
        >
          화면1
        </SplitterPanel>
        <SplitterPanel className='flex items-center justify-center' size={75}>
          화면2
        </SplitterPanel>
      </Splitter>
    )
  },
}
