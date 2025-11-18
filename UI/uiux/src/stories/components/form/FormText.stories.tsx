import { Form, FormField, FormRow, FormText } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/Form/FormText',
  component: FormText,
  parameters: {
    docs: {
      subtitle: '폼 텍스트',
      description: {
        component: `
\`\`\`js
import { Form, FormField, FormRow, FormText } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {},
  args: {
    children: '내용1',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormText>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render({ ...args }) {
    return (
      <Form>
        <FormRow>
          <FormField label='제목1'>
            <FormText {...args} />
          </FormField>
        </FormRow>
      </Form>
    )
  },
}
