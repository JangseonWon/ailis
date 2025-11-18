import departmentService from '@/core/services/system/department.service'
import userService from '@/core/services/system/user.service'
import { useEffect, useState } from 'react'

/**
 * ID를 받아 부서명을 조회하는 훅
 * FormDlgSearch의 displayValue에 사용
 *
 * @example
 * const deptNm = useDepartmentName(formik.values.deptCd)
 *
 * <FormDlgSearch
 *   dialogType={DialogType.DepartmentSearchDlg}
 *   value={formik.values.deptCd}
 *   displayValue={deptNm}
 * />
 */
export const useDepartmentName = (deptCd?: string) => {
  const [deptNm, setDeptNm] = useState('')
  const [isLoading, setIsLoading] = useState(false)

  useEffect(() => {
    if (!deptCd) {
      setDeptNm('')
      return
    }

    const fetchDeptNm = async () => {
      try {
        setIsLoading(true)
        const res = await departmentService.getDepartmentDetail(deptCd)
        setDeptNm(res.data.deptNm)
      } catch (error) {
        console.error(`Failed to fetch department name for ${deptCd}:`, error)
        setDeptNm('')
      } finally {
        setIsLoading(false)
      }
    }

    fetchDeptNm()
  }, [deptCd])

  return { deptNm, isLoading }
}

/**
 * ID를 받아 사용자명을 조회하는 훅
 * FormDlgSearch의 displayValue에 사용
 *
 * TODO: userService.getUserDetail API가 구현되면 활성화
 *
 * @example
 * const { userNm } = useUserName(formik.values.userId)
 *
 * <FormDlgSearch
 *   dialogType={DialogType.UserSearchDlg}
 *   value={formik.values.userId}
 *   displayValue={userNm}
 * />
 */
export const useUserName = (userId?: string) => {
  const [userNm, setUserNm] = useState('')
  const [isLoading, setIsLoading] = useState(false)

  useEffect(() => {
    if (!userId) {
      setUserNm('')
      return
    }

    const fetchUserNm = async () => {
      try {
        setIsLoading(true)
        const res = await userService.searchUsers({ userId: userId, userNm: '' })
        if (res.data && res.data.length > 0) {
          setUserNm(res.data[0].userNm)
        } else {
          setUserNm('')
        }
      } catch (error) {
        console.error(`Failed to fetch user name for ${userId}:`, error)
        setUserNm('')
      } finally {
        setIsLoading(false)
      }
    }
    fetchUserNm()
  }, [userId])

  return { userNm, isLoading }
}

/**
 * 범용 display name 조회 훅
 *
 * @example
 * const deptNm = useDisplayName(
 *   formik.values.deptCd,
 *   (deptCd) => departmentService.getDepartmentDetail(deptCd).then(res => res.data.deptNm)
 * )
 *
 * <FormDlgSearch
 *   value={formik.values.deptCd}
 *   displayValue={deptNm}
 * />
 */
export const useDisplayName = <T = any>(
  value: T | undefined,
  fetcher: (value: T) => Promise<string>
) => {
  const [displayName, setDisplayName] = useState('')
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  useEffect(() => {
    if (!value) {
      setDisplayName('')
      setError(null)
      return
    }

    const fetchDisplayName = async () => {
      try {
        setIsLoading(true)
        setError(null)
        const name = await fetcher(value)
        setDisplayName(name)
      } catch (err) {
        const error = err instanceof Error ? err : new Error('Unknown error')
        console.error('Failed to fetch display name:', error)
        setError(error)
        setDisplayName('')
      } finally {
        setIsLoading(false)
      }
    }

    fetchDisplayName()
  }, [value, fetcher])

  return { displayName, isLoading, error }
}
