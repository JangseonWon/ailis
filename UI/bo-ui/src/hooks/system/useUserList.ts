import { PageParams } from '@/core/dto/shared/shared.dto'
import { UserResponse, UserSearchParam } from '@/core/dto/system/user.dto'
import systemService from '@/core/services/system/user.service'
import useSWR from 'swr'
import { useState } from 'react'

export const useUserList = (params: UserSearchParam, pageParam: PageParams) => {
  const [useList, setUseList] = useState<UserResponse[]>([])
  const { data, error, isLoading, mutate } = useSWR(
    ['getUserList', params],
    ([_, searchParams]) =>
      systemService.getUserList({ ...searchParams, ...pageParam }),
    {
      revalidateOnFocus: false,
      revalidateOnReconnect: true,
    }
  )

  return {
    data,
    error,
    isLoading,
    mutate,
  }
}
