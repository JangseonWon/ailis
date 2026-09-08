import { FormBtn } from '@/components'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { TwBtnDivider } from '@utils/tw-list-guide'
import { Button, ButtonProps } from 'primereact/button'
import { Tooltip } from 'primereact/tooltip'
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
  authorities?: string[]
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
  const { hasAnyAuthorities } = useAuthUserStore()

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

  const wrapWithTooltip = (
    element: JSX.Element,
    tooltip?: string,
    stableKey?: string
  ) => {
    if (!tooltip) return element
    return (
      <span
        className='inline-block'
        data-pr-tooltip={tooltip}
        key={`tooltip-${stableKey}`}
      >
        {element}
      </span>
    )
  }

  const getBtn = (btn: DataTableTopBtn, idx: number) => {
    const hasAuth =
      !btn.authorities ||
      btn.authorities.length === 0 ||
      hasAnyAuthorities(btn.authorities)
    const isDisabled = !hasAuth
    const tooltipTitle = !hasAuth ? '사용 권한이 없습니다.' : undefined

    switch (btn.key) {
      case 'del':
        return wrapWithTooltip(
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            outlined
            onClick={() => handleClickDelete(btn)}
            disabled={isDisabled}
          >
            {btn.txt ?? '삭제'}
          </Button>,
          tooltipTitle,
          `del-${idx}`
        )

      case 'add':
        return wrapWithTooltip(
          <Button
            key={`add-${idx}`}
            severity='secondary'
            outlined
            onClick={() => handleClickAdd(btn)}
            disabled={isDisabled}
          >
            {btn.txt ?? '신규등록'}
          </Button>,
          tooltipTitle,
          `add-${idx}`
        )

      case 'edit':
        return wrapWithTooltip(
          <Button
            key={`edit-${idx}`}
            severity='info'
            onClick={() => btn.action?.(modifiedRows)}
            disabled={isDisabled}
          >
            {btn.txt ?? '수정'}
          </Button>,
          tooltipTitle,
          `edit-${idx}`
        )

      case 'save':
        return wrapWithTooltip(
          <Button
            key={`save-${idx}`}
            onClick={() => handleClickSave(btn)}
            disabled={isDisabled}
          >
            {btn.txt ?? '저장'}
          </Button>,
          tooltipTitle,
          `save-${idx}`
        )

      case 'excel':
        return (
          <div key={`excel-${idx}`}>
            {btnsList.length > 1 ? (
              <TwBtnDivider key='img-btn'>
                {wrapWithTooltip(
                  <Button
                    className='!p-[5px]'
                    severity='danger'
                    type='button'
                    outlined
                    onClick={() => handleClickExcelDown(btn)}
                    disabled={isDisabled}
                  >
                    <img alt='excel' src={imgXlsx} />
                  </Button>,
                  tooltipTitle,
                  `excel-${idx}`
                )}
              </TwBtnDivider>
            ) : (
              wrapWithTooltip(
                <Button
                  className='!p-[5px]'
                  severity='danger'
                  type='button'
                  outlined
                  onClick={() => handleClickExcelDown(btn)}
                  disabled={isDisabled}
                >
                  <img alt='excel' src={imgXlsx} />
                </Button>,
                tooltipTitle,
                `excel-${idx}`
              )
            )}
          </div>
        )

      case 'custom':
        return wrapWithTooltip(
          <Button
            key={`custom-${idx}`}
            severity={`${btn.severity ?? 'info'}`}
            outlined
            onClick={() => handleClickCustomBtn(btn)}
            disabled={isDisabled}
          >
            {btn.txt ?? '커스텀'}
          </Button>,
          tooltipTitle,
          `custom-${idx}`
        )
      default:
        return null
    }
  }
  return (
    <>
      <Tooltip target='[data-pr-tooltip]' position='top' />
      <div className={`flex flex-wrap items-start gap-[8px] ${className}`}>
        {btnsList.map((btn, idx) => getBtn(btn, idx))}
      </div>
    </>
  )
}

export default React.memo(DataTableTopBtns)
