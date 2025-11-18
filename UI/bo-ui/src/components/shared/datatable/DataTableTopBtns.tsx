import { FormBtn } from '@/components'
import { TwBtnDivider } from '@utils/tw-list-guide'
import { Button, ButtonProps } from 'primereact/button'
import React from 'react'
import imgXlsx from '@assets/images/icons/icon_xlsx.png'

export type ModifiedRows = {
  updatedRows: any[]
  createdRows: any[]
  deletedRows: any[]
  selectedRows: any[]
}

export type DataTableTopBtn = {
  key: // | 'excel'
  'edit' | 'add' | 'del' | 'save' | 'custom' | 'excel'
  action?: (modifiedRows?: ModifiedRows) => void | Promise<void>
  txt?: string
  severity?: ButtonProps['severity']
  content?: React.ReactNode
}

interface Props {
  btnsList: DataTableTopBtn[]
  className?: string
  actions: {
    refresh: () => void
    addRow: () => void
    deleteRows: () => void
  }
  modifiedRows?: ModifiedRows
}

function DataTableTopBtns({
  btnsList,
  actions,
  modifiedRows,
  className,
}: Props) {
  const handleClickDelete = (delBtn: DataTableTopBtn) => {
    if (delBtn.action) delBtn.action(modifiedRows)
    else actions.deleteRows()
  }

  const handleClickExcelDown = (excelBtn: DataTableTopBtn) => {
    excelBtn.action?.(modifiedRows)
  }

  const handleClickAdd = (addBtn: DataTableTopBtn) => {
    if (addBtn.action) addBtn.action(modifiedRows)
    else {
      actions.addRow()
    }
  }

  const handleClickRefresh = (refreshBtn: DataTableTopBtn) => {
    if (refreshBtn.action) refreshBtn.action(modifiedRows)
    else {
      actions.refresh()
    }
  }

  const handleClickSave = (saveBtn: DataTableTopBtn) => {
    saveBtn.action?.(modifiedRows)
  }

  const handleClickCustomBtn = (cusBtn: DataTableTopBtn) => {
    if (cusBtn.action) cusBtn.action()
  }

  const getBtn = (btn: FormBtn, idx: number) => {
    switch (btn.key) {
      case 'del':
        return (
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            outlined
            onClick={() => handleClickDelete(btn)}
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
            onClick={() => handleClickAdd(btn)}
          >
            {btn.txt ?? '신규등록'}
          </Button>
        )

      case 'edit':
        return (
          <Button key={`edit-${idx}`} severity='info' onClick={btn.action}>
            {btn.txt ?? '수정'}
          </Button>
        )

      case 'save':
        return (
          <Button key={`save-${idx}`} onClick={() => handleClickSave(btn)}>
            {btn.txt ?? '저장'}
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

      case 'custom':
        return (
          <Button
            key={`custom-${idx}`}
            severity={`${btn.severity ?? 'info'}`}
            outlined
            onClick={() => handleClickCustomBtn(btn)}
          >
            {btn.txt ?? '커스텀'}
          </Button>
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

export default React.memo(DataTableTopBtns)
