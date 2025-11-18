import { Form, FormField, FormRow, FormText } from '@components/index'
import type { Meta, StoryObj } from '@storybook/react'
import React from 'react'

const meta = {
  title: 'Component/Form/Form/FormRow',
  component: FormRow,
  parameters: {
    docs: {
      subtitle: '폼 배열',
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
    rowType: {
      description: 'FormRow 정렬 방식',
    },
    dlClass: {
      description: 'FormRow Class 부여',
    },
  },
  args: {
    children: (
      <>
        <FormField label='제목1'>
          <FormText>내용1</FormText>
        </FormField>
        <FormField label='제목2'>
          <FormText>내용2</FormText>
        </FormField>
        <FormField label='제목3'>
          <FormText>내용3</FormText>
        </FormField>
        <FormField label='제목4'>
          <FormText>내용4</FormText>
        </FormField>
        <FormField label='제목5'>
          <FormText>내용5</FormText>
        </FormField>
        <FormField label='제목6'>
          <FormText>내용6</FormText>
        </FormField>
      </>
    ),
  },
  tags: ['autodocs'],
} satisfies Meta<typeof FormRow>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render({ ...args }) {
    return (
      <Form>
        <FormRow {...args} />
      </Form>
    )
  },
  tags: ['!autodocs'],
}

export const Half: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow rowType='half'>
          <FormField label='제목1'>
            <FormText>내용1</FormText>
          </FormField>
          <FormField label='제목2'>
            <FormText>내용2</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}

export const Trisect: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow rowType='trisect'>
          <FormField label='제목1'>
            <FormText>내용1</FormText>
          </FormField>
          <FormField label='제목2'>
            <FormText>내용2</FormText>
          </FormField>
          <FormField label='제목3'>
            <FormText>내용3</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}

export const Quarter: Story = {
  render: function Render() {
    return (
      <Form>
        <FormRow rowType='quarter'>
          <FormField label='제목1'>
            <FormText>내용1</FormText>
          </FormField>
          <FormField label='제목2'>
            <FormText>내용2</FormText>
          </FormField>
          <FormField label='제목3'>
            <FormText>내용3</FormText>
          </FormField>
          <FormField label='제목4'>
            <FormText>내용4</FormText>
          </FormField>
        </FormRow>
      </Form>
    )
  },
}
