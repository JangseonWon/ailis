import { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'
import {
  UserRegisterCommand,
  UserResponse,
  UserUpdateCommand,
} from '@/core/dto/system/user.dto'
import systemCodeService from '@/core/services/system/systemCode.service'
import userService from '@/core/services/system/user.service'
import { DialogType } from '@/core/enums/shared/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useEffect, useState, useCallback, useMemo } from 'react'
import { useNavigate, useParams } from 'react-router-dom'

const initialUser: Partial<UserResponse> = {
  userId: '',
  userNm: '',
  userEngNm: '',
  deptCd: '',
  dept: undefined,
  ofpoCd: '',
  jbpoCd: '',
  natnCd: '',
  langTypeCd: '',
  emailAddr: '',
  bzMoblPhno: '',
  moblPhno: '',
  offcTelNo: '',
  offcExtnTelNo: '',
  emplDivCd: '',
  userStat: '',
  ecnyDt: new Date(),
  lcnyDt: undefined,
  basicRoleCd: '',
  addRoleLst: '',
  remark: '',
  empNo: '',
  loginPossYn: true,
  useYn: true,
}

const CATE_CDS = 'OP,JP,UN,LG,ED,RO,ES'

type SystemCodeMap = {
  [key: string]: SystemCodeResponse[]
}

const formatDate = (date: Date | string | undefined | null): string | null => {
  if (!date) return null
  const d = new Date(date)
  const year = d.getFullYear()
  const month = (d.getMonth() + 1).toString().padStart(2, '0')
  const day = d.getDate().toString().padStart(2, '0')
  return `${year}-${month}-${day}`
}

export const useUserDetailManagement = () => {
  const { userId } = useParams<{ userId: string }>()
  const navigate = useNavigate()
  const [pageTitle, setPageTitle] = useState('사용자 등록')
  usePageManagement(pageTitle)

  const [user, setUser] = useState<Partial<UserResponse> | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [systemCodes, setSystemCodes] = useState<SystemCodeMap>({})
  const [password, setPassword] = useState('')
  const [passwordConfirm, setPasswordConfirm] = useState('')

  const isEditMode = !!userId

  const addRoleDlg = useDialog(DialogType.AddRoleDlg)

  useEffect(() => {
    const fetchSystemCodes = async () => {
      try {
        const response = await systemCodeService.getSystemCodes(CATE_CDS.split(','))
        setSystemCodes(response.data || {})
      } catch (error) {
        console.error('Failed to fetch system codes:', error)
      }
    }

    fetchSystemCodes()

    if (isEditMode) {
      setPageTitle('사용자 수정')
      const fetchUser = async () => {
        try {
          setIsLoading(true)
          const response = await userService.getUser(userId)
          setUser(response.data)
        } catch (error) {
          console.error('Failed to fetch user:', error)
          setUser(null)
        } finally {
          setIsLoading(false)
        }
      }
      fetchUser()
    } else {
      setPageTitle('사용자 등록')
      setUser(initialUser)
      setPassword('')
      setPasswordConfirm('')
      setIsLoading(false)
    }
  }, [userId, isEditMode])

  const handleChange = useCallback((e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target
    setUser(prev => (prev ? { ...prev, [name]: value } : null))
  }, [])

  const setFieldValue = useCallback((name: keyof UserResponse, value: any) => {
    setUser(prev => (prev ? { ...prev, [name]: value } : null))
  }, [])

  const onRolesSelect = useCallback((selectedRoles: SystemCodeResponse[]) => {
    const roleCds = selectedRoles.map(role => role.cd).join(',')
    setFieldValue('addRoleLst', roleCds)
  }, [setFieldValue])

  const handleOpenRoleDialog = useCallback(() => {
    addRoleDlg.openDialog({
      data: {
        selectedRoleCds: user?.addRoleLst || '',
      },
      actions: {
        onSelect: onRolesSelect,
      },
    })
  }, [addRoleDlg, user?.addRoleLst, onRolesSelect])

  const additionalRoleDisplay = useMemo(() => {
    if (!user?.addRoleLst) return ''
    const allRoles = systemCodes.RO || []
    if (allRoles.length === 0) return ''
    const selectedCds = new Set(user.addRoleLst.split(','))
    return allRoles
      .filter(role => selectedCds.has(role.cd))
      .map(role => role.cdNm)
      .join(',')
  }, [user?.addRoleLst, systemCodes.RO])

  const handleNavigateToList = () => {
    navigate('/system/User')
  }

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const handleResetPassword = async () => {
    if (!userId) return
    openConfirm('확인', '사용자의 비밀번호를 초기화하시겠습니까?', async () => {
      try {
        await userService.resetPassword(userId)
        openAlert('성공', '비밀번호가 초기화되었습니다.')
      } catch (error) {
        console.error('Failed to reset password:', error)
        openAlert('오류', '비밀번호 초기화에 실패했습니다.')
      }
    })
  }

  const handleSave = async () => {
    if (!user) return

    if (!isEditMode && !password) {
      openAlert('알림', '비밀번호를 입력해주세요.')
      return
    }
    if (password && password !== passwordConfirm) {
      openAlert('알림', '비밀번호와 비밀번호 확인이 일치하지 않습니다.')
      return
    }

    try {
      if (isEditMode && userId) {
        const command: UserUpdateCommand = {
          userNm: user.userNm || '',
          deptCd: user.deptCd || null,
          empNo: user.empNo || null,
          langTypeCd: user.langTypeCd || null,
          natnCd: user.natnCd || null,
          userEngNm: user.userEngNm || null,
          ofpoCd: user.ofpoCd || null,
          jbpoCd: user.jbpoCd || null,
          emailAddr: user.emailAddr || null,
          bzMoblPhno: user.bzMoblPhno || null,
          moblPhno: user.moblPhno || null,
          offcTelNo: user.offcTelNo || null,
          offcExtnTelNo: user.offcExtnTelNo || null,
          emplDivCd: user.emplDivCd || '',
          userStat: user.userStat || '',
          pswd: password || null,
          ecnyDt: formatDate(user.ecnyDt) || '',
          lcnyDt: formatDate(user.lcnyDt),
          basicRoleCd: user.basicRoleCd || '',
          addRoleLst: user.addRoleLst || null,
          remark: user.remark || null,
          loginPossYn: user.loginPossYn || false,
          useYn: user.useYn || false,
        }
        await userService.updateUser(userId, command)
        openAlert('성공', '사용자 정보가 수정되었습니다.')
      } else {
        const command: UserRegisterCommand = {
          userId: user.userId || '',
          userNm: user.userNm || '',
          deptCd: user.deptCd || null,
          empNo: user.empNo || null,
          langTypeCd: user.langTypeCd || null,
          natnCd: user.natnCd || null,
          userEngNm: user.userEngNm || null,
          ofpoCd: user.ofpoCd || null,
          jbpoCd: user.jbpoCd || null,
          emailAddr: user.emailAddr || null,
          bzMoblPhno: user.bzMoblPhno || null,
          moblPhno: user.moblPhno || null,
          offcTelNo: user.offcTelNo || null,
          offcExtnTelNo: user.offcExtnTelNo || null,
          emplDivCd: user.emplDivCd || '',
          userStat: user.userStat || '',
          pswd: password,
          ecnyDt: formatDate(user.ecnyDt) || '',
          lcnyDt: formatDate(user.lcnyDt),
          basicRoleCd: user.basicRoleCd || '',
          addRoleLst: user.addRoleLst || null,
          remark: user.remark || null,
        }
        await userService.createUser(command)
        openAlert('성공', '사용자가 등록되었습니다.')
      }
      handleNavigateToList()
    } catch (error) {
      console.error('Failed to save user:', error)
      openAlert('오류', '사용자 정보 저장에 실패했습니다.')
    }
  }

  return {
    pageTitle,
    user,
    isLoading,
    isEditMode,
    systemCodes,
    additionalRoleDisplay,
    password,
    passwordConfirm,
    setPassword,
    setPasswordConfirm,
    handleChange,
    setFieldValue,
    handleOpenRoleDialog,
    handleSave,
    handleNavigateToList,
    handleResetPassword,
  }
}
