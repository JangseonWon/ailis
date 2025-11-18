import { Form, FormField, FormRow, FormText } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/Form/FormField',
  component: FormField,
  parameters: {
    docs: {
      subtitle: '폼 필드',
      description: {
        component: `
\`\`\`js
import { Form, FormField, FormRow, FormText } from '@components/index'
\`\`\`
        `,
      },
    },
  },
  argTypes: {
    dtClass: {
      description: '제목 영역 Class 부여',
      control: { type: 'text' },
    },
    ddClass: {
      description: '내용 영역 Class 부여',
      control: { type: 'text' },
    },
    label: {
      description: '라벨',
      control: { type: 'text' },
    },
    required: {
      description: '필수 표시',
    },
    error: {
      description: '에러 메세지',
    },
  },
  args: {
    label: '제목1',
    required: false,
    disabled: false,
    error: '',
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormField>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render({ ...args }) {
    return (
      <Form>
        <FormRow>
          <FormField {...args}>
            <FormText>내용1</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
  tags: ['!autodocs'],
}

export const Label: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow>
          <FormField label='라벨'>
            <FormText>내용1</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}

export const Required: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow>
          <FormField label='제목1' required>
            <FormText>내용1</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}

export const Error: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow>
          <FormField error='형식이 맞지 않습니다.' label='제목1'>
            <FormText>내용1</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}

export const Disabled: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow>
          <FormField label='제목1' disabled>
            <FormText>내용1</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}
