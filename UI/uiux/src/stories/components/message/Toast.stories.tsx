import type { Meta, StoryObj } from '@storybook/react'
import { Button } from 'primereact/button'
import { Toast, ToastMessage } from 'primereact/toast'
import React, { useRef } from 'react'

const meta = {
  title: 'Component/Message/Toast',
  component: Toast,
  parameters: {
    layout: 'centered',
    docs: {
      subtitle: '토스트 메세지',
      description: {
        component: `
- <a href='https://primereact.org/toast/' target='_blank'>primereact > toast</a> 참조

\`\`\`js
import { Toast } from 'primereact/toast';
\`\`\`
        `,
      },
    },
  },
  argTypes: {
    position: {
      description: '토스트 위치',
      control: 'inline-radio',
      options: [
        'top-left',
        'top-center',
        'top-right',
        'center',
        'bottom-left',
        'bottom-center',
        'bottom-right',
      ],
    },
  },
  args: {},
  tags: ['autodocs'],
  decorators: [
    Story => (
      <div className='flex h-[500px] w-[800px] items-center justify-center'>
        <Story />
      </div>
    ),
  ],
} satisfies Meta<typeof Toast>

export default meta
type Story = StoryObj<typeof meta>

export const Default: Story = {
  render: function Render({ ...args }) {
    const toast = useRef<Toast>(null)
    const show = () => {
      toast.current?.show({
        severity: 'info',
        summary: 'Info',
        detail: 'Message Content',
      })
    }
    return (
      <div>
        <Toast ref={toast} {...args} />
        <Button label='Show' onClick={show} />
      </div>
    )
  },
  tags: ['!autodocs'],
}

export const Severity: Story = {
  render: function Render() {
    const toast = useRef<Toast>(null)

    const showSuccess = () => {
      toast.current?.show({
        severity: 'success',
        summary: 'Success',
        detail: 'Message Content',
        life: 3000,
      })
    }
    const showInfo = () => {
      toast.current?.show({
        severity: 'info',
        summary: 'Info',
        detail: 'Message Content',
        life: 3000,
      })
    }
    const showWarn = () => {
      toast.current?.show({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Message Content',
        life: 3000,
      })
    }
    const showError = () => {
      toast.current?.show({
        severity: 'error',
        summary: 'Error',
        detail: 'Message Content',
        life: 3000,
      })
    }
    const showSecondary = () => {
      toast.current?.show({
        severity: 'secondary',
        summary: 'Secondary',
        detail: 'Message Content',
        life: 3000,
      })
    }
    return (
      <div>
        <Toast ref={toast} />
        <div className='flex flex-wrap gap-2'>
          <Button label='Success' onClick={showSuccess} />
          <Button label='Info' onClick={showInfo} />
          <Button label='Warn' onClick={showWarn} />
          <Button label='Error' onClick={showError} />
          <Button label='Secondary' onClick={showSecondary} />
        </div>
      </div>
    )
  },
}

export const Position: Story = {
  render: function Render() {
    const toastTopCenter = useRef<Toast>(null)
    const toastTopLeft = useRef<Toast>(null)
    const toastTopRight = useRef<Toast>(null)
    const toastCenter = useRef<Toast>(null)
    const toastBottomLeft = useRef<Toast>(null)
    const toastBottomCenter = useRef<Toast>(null)
    const toastBottomRight = useRef<Toast>(null)

    const showMessage = (
      event: React.MouseEvent<HTMLButtonElement>,
      ref: React.RefObject<Toast>,
      severity: ToastMessage['severity']
    ) => {
      const target = event.target as HTMLButtonElement
      const label = target.innerText

      ref.current?.show({
        severity,
        summary: label,
        detail: label,
        life: 3000,
      })
    }

    return (
      <div>
        <Toast position='top-left' ref={toastTopLeft} />
        <Toast position='top-center' ref={toastTopCenter} />
        <Toast position='top-right' ref={toastTopRight} />
        <Toast position='center' ref={toastCenter} />
        <Toast position='bottom-left' ref={toastBottomLeft} />
        <Toast position='bottom-center' ref={toastBottomCenter} />
        <Toast position='bottom-right' ref={toastBottomRight} />
        <div className='flex flex-wrap gap-2'>
          <Button
            label='Top Left'
            onClick={e => showMessage(e, toastTopLeft, 'success')}
          />
          <Button
            label='Top Center'
            onClick={e => showMessage(e, toastTopCenter, 'info')}
          />
          <Button
            label='Top Right'
            onClick={e => showMessage(e, toastTopRight, 'warn')}
          />
          <Button
            label='Center'
            onClick={e => showMessage(e, toastCenter, 'error')}
          />
          <Button
            label='Bottom Left'
            onClick={e => showMessage(e, toastBottomLeft, 'success')}
          />
          <Button
            label='Bottom Center'
            onClick={e => showMessage(e, toastBottomCenter, 'info')}
          />
          <Button
            label='Bottom Right'
            onClick={e => showMessage(e, toastBottomRight, 'warn')}
          />
        </div>
      </div>
    )
  },
}
