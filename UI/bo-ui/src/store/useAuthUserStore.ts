import { AdminInfoDto } from '@/core/dto/shared/auth.dto'
import { create } from 'zustand'

export const useAuthUserStore = create<{
  authEmployee: AdminInfoDto | undefined
  hasAnyAuthorities: (requiredAuths: string[]) => boolean
  hasAnyRoles: (requiredRoles: string[]) => boolean
  setAuthEmployee: (authEmployee?: AdminInfoDto) => void
}>((set, get) => {
  const hasAnyAuthorities = (requiredAuths: string[]): boolean => {
    const authorities = get()?.authEmployee?.authorities ?? []
    return requiredAuths.some(auth => authorities.includes(auth))
  }

  const hasAnyRoles = (requiredRoles: string[]): boolean => {
    const roleCodes = get()?.authEmployee?.roleCodes ?? []
    return requiredRoles.some(role => roleCodes.includes(role))
  }

  return {
    authEmployee: undefined,
    hasAnyAuthorities,
    hasAnyRoles,
    setAuthEmployee: (authEmployee?: AdminInfoDto) =>
      set({ authEmployee }),
  }
})
