import { CustResponse } from '@/core/dto/customer/customer.dto'
import customerService from '@/core/services/customer/customer.service'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { useCallback, useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'

const ALL_CUSTOMER_DETAIL_CODES = [
  'CSST', 'CSTP', 'ASRT', 'CSDV', 'MDSB',
  'PMMT', 'CSMT', 'SPUM', 'UN', 'CRCY', 'LG', 'RQDV', 'LAST',
]

export const useCustomerDetail = () => {
  const { custMstId } = useParams<{ custMstId: string }>()
  const [customerData, setCustomerData] = useState<CustResponse | null>(null)
  const [pageTitle, setPageTitle] = useState('고객정보 등록')
  const [loading, setLoading] = useState(true)

  const { isLoaded: systemCodesLoaded } =
    useSystemCode(ALL_CUSTOMER_DETAIL_CODES)

  const fetchCustomerData = useCallback(async () => {
    if (custMstId) {
      try {
        setLoading(true)
        const response = await customerService.getCustBasic(custMstId)
        setCustomerData(response.data)
        setPageTitle(response.data.custNm || '고객정보 수정')
      } catch (error) {
        console.error('Failed to fetch customer data', error)
      } finally {
        setLoading(false)
      }
    } else {
      setPageTitle('고객정보 등록')
      setLoading(false)
    }
  }, [custMstId])

  useEffect(() => {
    fetchCustomerData()
  }, [fetchCustomerData])

  return {
    custMstId,
    customerData,
    pageTitle,
    loading,
    refetch: fetchCustomerData,
    systemCodesLoaded,
  }
}
