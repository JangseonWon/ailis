import { Form, FormField, FormRow, FormText } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/Form/Form',
  component: Form,
  parameters: {
    docs: {
      subtitle: '폼',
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
    children: (
      <FormRow>
        <FormField label='제목1'>
          <FormText>내용1</FormText>
        </FormField>
        <FormField label='제목2'>
          <FormText>내용2</FormText>
        </FormField>
      </FormRow>
    ),
  },
  tags: ['autodocs'],
} satisfies Meta<typeof Form>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {}
