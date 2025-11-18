import type { Meta, StoryObj } from '@storybook/react'
import { useEventListener } from 'primereact/hooks'
import React, { useEffect } from 'react'

const meta = {
  title: 'Component/Hook/UseEventListener',
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '키보드 이벤트',
      description: {
        component: `
- <a href='https://primereact.org/hooks/useeventlistener/' target='_blank'>primereact > useeventlistener</a> 참조        

\`\`\`js
import { useEventListener } from 'primereact/hooks'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {},
  tags: ['autodocs'],
} satisfies Meta

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render() {
    const [key, setKey] = React.useState('ESC 또는 Ctrl+S 키를 눌러보세요')
    const [bindKeyDown, unbindKeyDown] = useEventListener({
      type: 'keydown',
      listener: (e: KeyboardEvent) => {
        if (e.ctrlKey && e.key === 's') {
          e.preventDefault()
          setKey('Ctrl+S!')
        }
        if (e.key === 'Escape') {
          setKey('ESC')
        }
      },
    })

    useEffect(() => {
      bindKeyDown()
      return () => unbindKeyDown()
    }, [bindKeyDown, unbindKeyDown])

    return <div>{key}</div>
  },
}
