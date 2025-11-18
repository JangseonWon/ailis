import { TwBtnDivider } from '@utils/tw-list-guide'
import { Button, ButtonProps } from 'primereact/button'
import React from 'react'
import imgXlsx from '@assets/images/icons/icon_xlsx.png'

export type FormBtn = {
  key: 'del' | 'add' | 'edit' | 'save' | 'custom' | 'excel'
  action?: (params?: any) => void
  txt?: string
  severity?: ButtonProps['severity']
  disabled?: boolean
}

interface Props {
  btnsList: FormBtn[]
  className?: string
}

function FormBtns({ className, btnsList }: Props) {
  const getBtn = (btn: FormBtn, idx: number) => {
    switch (btn.key) {
      case 'del':
        return (
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            outlined
            onClick={btn.action}
            disabled={btn.disabled}
          >
            {btn.txt ?? '삭제'}
          </Button>
        )

      case 'add':
        return (
          <Button
            key={`add-${idx}`}
            severity='secondary'
            outlined
            onClick={btn.action}
            disabled={btn.disabled}
          >
            {btn.txt ?? '신규등록'}
          </Button>
        )

      case 'edit':
        return (
          <Button
            key={`edit-${idx}`}
            severity='info'
            onClick={btn.action}
            disabled={btn.disabled}
          >
            {btn.txt ?? '수정'}
          </Button>
        )

      case 'save':
        return (
          <Button
            key={`save-${idx}`}
            onClick={btn.action}
            disabled={btn.disabled}
          >
            {btn.txt ?? '저장'}
          </Button>
        )

      case 'custom':
        return (
          <Button
            key={`custom-${idx}`}
            severity={`${btn.severity ?? 'info'}`}
            outlined
            onClick={btn.action}
            disabled={btn.disabled}
          >
            {btn.txt ?? '커스텀'}
          </Button>
        )

      case 'excel':
        return (
          <div key={`excel-${idx}`}>
            {btnsList.length > 1 ? (
              <TwBtnDivider key='img-btn'>
                <Button
                  className='!p-[5px]'
                  severity='danger'
                  type='button'
                  outlined
                  onClick={btn.action}
                >
                  <img alt='excel' src={imgXlsx} />
                </Button>
              </TwBtnDivider>
            ) : (
              <Button
                className='!p-[5px]'
                severity='danger'
                type='button'
                outlined
                onClick={btn.action}
              >
                <img alt='excel' src={imgXlsx} />
              </Button>
            )}
          </div>
        )

      default:
        return null
    }
  }
  return (
    <div className={`flex flex-wrap items-start gap-[8px] ${className}`}>
      {btnsList.map((btn, idx) => getBtn(btn, idx))}
    </div>
  )
}

export default FormBtns
