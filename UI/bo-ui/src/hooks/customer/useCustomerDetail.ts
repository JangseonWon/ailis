import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import customerService from '@/core/services/customer/customer.service'
import { CustResponse } from '@/core/dto/customer/customer.dto'

export const useCustomerDetail = () => {
  const { custMstId } = useParams<{ custMstId: string }>()
  const [customerData, setCustomerData] = useState<CustResponse | null>(null)
  const [pageTitle, setPageTitle] = useState('고객정보 등록')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchCustomerData = async () => {
      if (custMstId) {
        try {
          setLoading(true)
          const response = await customerService.getCustBasic(custMstId)
          setCustomerData(response.data)
          setPageTitle('고객정보 수정')
        } catch (error) {
          console.error('Failed to fetch customer data', error)
          // You might want to add error handling here, like redirecting to a not-found page
        } finally {
          setLoading(false)
        }
      } else {
        setPageTitle('고객정보 등록')
        setLoading(false)
      }
    }

    fetchCustomerData()
  }, [custMstId])

  return {
    custMstId,
    customerData,
    pageTitle,
    loading,
  }
}
