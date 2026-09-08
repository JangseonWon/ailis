import { AdminInfoDto } from '@/core/dto/shared/auth.dto'
import authService from '@/core/services/shared/auth.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { getMessages } from '@utils/shared/common.utils'
import { useLocation, useNavigate } from 'react-router-dom'

const useAuthorization = () => {
  const navigate = useNavigate()
  const location = useLocation()
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const defaultUrls = ['/login']
  const authlessPrefix = ['/join', '/login']
  const setAuthEmployee = useAuthUserStore(
    (state: { setAuthEmployee: any }) => state.setAuthEmployee
  )

  const { callApi } = useApi<any, AdminInfoDto>({
    api: authService.accountMe,
    onSuccess: (res: any) => {
      setAuthEmployee(res)
      // if (isEmpty(adminInfo?.adminInfo)) getCurrentUser('').then()
    },
    onError: err => {
      if (err.response?.status === 403) {
        openAlert('오류', '해당하는 페이지에 대한 권한이 없습니다.')
        navigate('/')
      } else if (!(err.response?.status === 401)) {
        openAlert('오류', getMessages(err))
        console.error(err.response?.data.message ?? err)
        navigate('/login')
      }
    },
  })

  const accountMe = async () => {
    if (
      !authlessPrefix.some(it => location.pathname.startsWith(it)) &&
      !defaultUrls.includes(location.pathname)
    ) {
      await callApi(null)
    }
  }

  return { accountMe }
}

export default useAuthorization
