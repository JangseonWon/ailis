import { useAuthUserStore } from '@store/useAuthUserStore'
import { has } from 'lodash'
import { Button, ButtonProps } from 'primereact/button'
import { Tooltip } from 'primereact/tooltip'
import React from 'react'

export type PageFormBtn = {
  key: 'del' | 'cancel' | 'add' | 'edit' | 'save' | 'sub' | 'custom'
  action?: (params?: any) => void
  txt?: string
  severity?: ButtonProps['severity']
  authorities?: string[]
  roles?: string[]
}

interface Props {
  btnsList?: PageFormBtn[]
  btnsRList?: PageFormBtn[]
  btnsLList?: PageFormBtn[]
}

function PageFormBtns({ btnsList, btnsRList, btnsLList }: Props) {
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

  const getBtn = (btn: PageFormBtn, idx: number) => {
    const hasAuth =
      !btn.authorities ||
      btn.authorities.length === 0 ||
      hasAnyAuthorities(btn.authorities)
    const hasRole =
      !btn.roles || btn.roles.length === 0 || hasAnyRoles(btn.roles)
    const isDisabled = !hasAuth
    const tooltipTitle =
      !hasAuth || !hasRole ? '사용 권한이 없습니다.' : undefined

    switch (btn.key) {
      case 'del':
        return wrapWithTooltip(
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            size='large'
            outlined
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '삭제'}
          </Button>,
          tooltipTitle,
          `del-${idx}`
        )

      case 'cancel':
        return wrapWithTooltip(
          <Button
            key={`del-${idx}`}
            severity={`${btn.severity ?? 'danger'}`}
            size='large'
            outlined
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '취소'}
          </Button>,
          tooltipTitle,
          `del-${idx}`
        )

      case 'edit':
        return wrapWithTooltip(
          <Button
            key={`edit-${idx}`}
            severity='info'
            size='large'
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '수정'}
          </Button>,
          tooltipTitle,
          `edit-${idx}`
        )

      case 'add':
        return wrapWithTooltip(
          <Button
            key={`add-${idx}`}
            size='large'
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '추가'}
          </Button>,
          tooltipTitle,
          `add-${idx}`
        )

      case 'save':
        return wrapWithTooltip(
          <Button
            key={`save-${idx}`}
            size='large'
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '저장'}
          </Button>,
          tooltipTitle,
          `save-${idx}`
        )

      case 'sub':
        return wrapWithTooltip(
          <Button
            key={`sub-${idx}`}
            severity='secondary'
            size='large'
            outlined
            onClick={btn.action}
            disabled={isDisabled}
          >
            {btn.txt ?? '서브'}
          </Button>,
          tooltipTitle,
          `sub-${idx}`
        )

      case 'custom':
        return wrapWithTooltip(
          <Button
            key={`custom-${idx}`}
            severity={`${btn.severity ?? 'info'}`}
            size='large'
            outlined
            onClick={btn.action}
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
    </>
  )
}

export default PageFormBtns
