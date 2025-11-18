import { Button, ButtonProps } from 'primereact/button'
import React from 'react'

export type PageFormBtn = {
  key: 'del' | 'cancel' | 'add' | 'edit' | 'save' | 'sub' | 'custom'
  action?: (params?: any) => void
  txt?: string
  severity?: ButtonProps['severity']
}

interface Props {
  btnsList?: PageFormBtn[]
  btnsRList?: PageFormBtn[]
  btnsLList?: PageFormBtn[]
}

function PageFormBtns({ btnsList, btnsRList, btnsLList }: Props) {
  const getBtn = (btn: PageFormBtn, idx: number) => {
    switch (btn.key) {
      case 'del':
        return (
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            size='large'
            outlined
            onClick={btn.action}
          >
            {btn.txt ?? '삭제'}
          </Button>
        )

      case 'cancel':
        return (
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            size='large'
            outlined
            onClick={btn.action}
          >
            {btn.txt ?? '취소'}
          </Button>
        )

      case 'edit':
        return (
          <Button
            key={`edit-${idx}`}
            severity='info'
            size='large'
            onClick={btn.action}
          >
            {btn.txt ?? '수정'}
          </Button>
        )

      case 'add':
        return (
          <Button key={`add-${idx}`} size='large' onClick={btn.action}>
            {btn.txt ?? '추가'}
          </Button>
        )

      case 'save':
        return (
          <Button key={`save-${idx}`} size='large' onClick={btn.action}>
            {btn.txt ?? '저장'}
          </Button>
        )

      case 'sub':
        return (
          <Button
            key={`sub-${idx}`}
            severity='secondary'
            size='large'
            outlined
            onClick={btn.action}
          >
            {btn.txt ?? '서브'}
          </Button>
        )

      case 'custom':
        return (
          <Button
            key={`custom-${idx}`}
            severity={`${btn.severity ?? 'info'}`}
            size='large'
            outlined
            onClick={btn.action}
          >
            {btn.txt ?? '커스텀'}
          </Button>
        )
      default:
        return null
    }
  }
  return (
    <div className='flex px-8'>
      <div className='flex w-2/12 gap-[8px]'>
        {btnsLList && btnsLList.map((btn, idx) => getBtn(btn, idx))}
      </div>
      <div className='flex w-8/12 flex-wrap justify-center gap-[8px]'>
        {btnsList && btnsList.map((btn, idx) => getBtn(btn, idx))}
      </div>
      <div className='flex w-2/12 justify-end gap-[8px]'>
        {btnsRList && btnsRList.map((btn, idx) => getBtn(btn, idx))}
      </div>
    </div>
  )
}

export default PageFormBtns
