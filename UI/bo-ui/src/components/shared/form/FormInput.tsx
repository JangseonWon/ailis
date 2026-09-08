import { InputText, InputTextProps } from 'primereact/inputtext'
import React from 'react'

interface Props extends InputTextProps {
  enterAction?: (params?: any) => void | Promise<void>
}

const FormInput = React.forwardRef<HTMLInputElement, Props>(
  ({ size, className, enterAction, ...other }, ref) => {
    return (
      <div className={`flex-1 ${className}`}>
        <InputText ref={ref}           onKeyDown={e => {
          if (e.key === 'Enter') {
            e.preventDefault()
            if (enterAction) {
              enterAction()
            }
          }
        }}
                   {...other} />
      </div>
    )
  }
)

FormInput.displayName = 'FormInput'

export default FormInput
