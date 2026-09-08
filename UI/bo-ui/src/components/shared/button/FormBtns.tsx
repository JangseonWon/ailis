import { useAuthUserStore } from '@store/useAuthUserStore'
import { TwBtnDivider } from '@utils/tw-list-guide'
import { Button, ButtonProps } from 'primereact/button'
import { Tooltip } from 'primereact/tooltip'
import React from 'react'
import imgXlsx from '@assets/images/icons/icon_xlsx.png'

export type FormBtn = {
  key: 'del' | 'add' | 'edit' | 'save' | 'custom' | 'excel'
  action?: (params?: any) => void
  txt?: string
  severity?: ButtonProps['severity']
  disabled?: boolean
  authorities?: string[]
  roles?: string[]
  noDivider?: boolean
}

interface Props {
  btnsList: FormBtn[]
  className?: string
}

function FormBtns({ className, btnsList }: Props) {
  const { hasAnyAuthorities, hasAnyRoles } = useAuthUserStore()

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

  const getBtn = (btn: FormBtn, idx: number) => {
    const hasAuth =
      !btn.authorities ||
      btn.authorities.length === 0 ||
      hasAnyAuthorities(btn.authorities)
    const hasRole =
      !btn.roles || btn.roles.length === 0 || hasAnyRoles(btn.roles)
    const isDisabled = btn.disabled || !hasAuth || !hasRole
    const tooltipTitle =
      !hasAuth || !hasRole ? '사용 권한이 없습니다.' : undefined

    switch (btn.key) {
      case 'del':
        return wrapWithTooltip(
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            outlined
            onClick={btn.action}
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
            onClick={btn.action}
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
            onClick={btn.action}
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
            type='button'
            key={`save-${idx}`}
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '저장'}
          </Button>,
          tooltipTitle,
          `save-${idx}`
        )

      case 'custom':
        return wrapWithTooltip(
          <Button
            key={`custom-${idx}`}
            severity={`${btn.severity ?? 'info'}`}
            outlined
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '커스텀'}
          </Button>,
          tooltipTitle,
          `custom-${idx}`
        )

      case 'excel':
        return (
          <div key={`excel-${idx}`}>
            {btnsList.length > 1 && !btn.noDivider ? (
              <TwBtnDivider key='img-btn'>
                {wrapWithTooltip(
                  <Button
                    className='!p-[5px]'
                    severity='danger'
                    type='button'
                    outlined
                    onClick={btn.action}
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
                  onClick={btn.action}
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

export default FormBtns
