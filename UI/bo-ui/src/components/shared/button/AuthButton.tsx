import { useAuthUserStore } from '@store/useAuthUserStore'
import { Button, ButtonProps } from 'primereact/button'
import { Tooltip } from 'primereact/tooltip'
import React from 'react'

interface AuthButtonProps extends ButtonProps {
  authorities?: string[]
  roles?: string[]
}

function AuthButton({
  authorities,
  roles,
  disabled,
  ...rest
}: AuthButtonProps) {
  const { hasAnyAuthorities, hasAnyRoles } = useAuthUserStore()

  const hasAuth =
    !authorities || authorities.length === 0 || hasAnyAuthorities(authorities)
  const hasRole = !roles || roles.length === 0 || hasAnyRoles(roles)
  const isAuthorized = hasAuth && hasRole
  const isDisabled = disabled || !isAuthorized
  const tooltipContent = !isAuthorized ? '사용 권한이 없습니다.' : undefined

  const button = <Button {...rest} disabled={isDisabled} />

  if (!tooltipContent) {
    return button
  }

  return (
    <>
      <Tooltip target='[data-pr-tooltip]' position='top' />
      <span className='inline-block' data-pr-tooltip={tooltipContent}>
        {button}
      </span>
    </>
  )
}

export default AuthButton
