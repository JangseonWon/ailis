import { PageFormBtns } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Button/PageFormBtns',
  component: PageFormBtns,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '페이지 버튼',
      description: {
        component: `
\`\`\`js
import { PageFormBtns } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {
    btnsList: {
      description: '가운데 정렬 버튼 리스트',
    },
    btnsLList: {
      description: '왼쪽 정렬 버튼 리스트',
    },
    btnsRList: {
      description: '오른쪽 정렬 버튼 리스트',
    },
  },
  args: {},
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='w-[800px]'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof PageFormBtns>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  args: {
    btnsList: [
      {
        key: 'cancel',
      },
      {
        key: 'save',
      },
    ],
    btnsLList: [
      {
        key: 'sub',
      },
    ],
    btnsRList: [
      {
        key: 'del',
      },
    ],
  },
  tags: ['!autodocs'],
}

export const Key: Story = {
  args: {
    btnsList: [
      {
        key: 'cancel',
        txt: 'cancel',
      },
      {
        key: 'save',
        txt: 'save',
      },
      {
        key: 'sub',
        txt: 'sub',
      },
      {
        key: 'edit',
        txt: 'edit',
      },
    ],
  },
}
