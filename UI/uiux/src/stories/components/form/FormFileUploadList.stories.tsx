import { FormFileUploadList } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'

const meta = {
  title: 'Component/Form/FormFileUploadList',
  component: FormFileUploadList,
  parameters: {
    layout: 'padded',
    docs: {
      subtitle: '파일 업로드 리스트',
      description: {
        component: `
\`\`\`js
import { FormFileUploadList } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    fileData: [
      {
        id: '1',
        name: '파일01.pdf',
      },
      {
        id: '2',
        name: '파일02.pdf',
      },
    ],
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormFileUploadList>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
