// ID - CUST_HOSP_INFO_VIEW
import {ApiDataTable, PageFormBtns} from '@/components'
import {TwPgContentInner} from '@utils/tw-list-guide'
import {CustResponse} from '@/core/dto/customer/customer.dto'
import React, {useCallback} from 'react'
import {useNavigate} from 'react-router-dom'
import {useTabCustomerHistory} from "@hooks/customer/useTabCustomerHistory";
import {customEmptyMessageThin} from "@components/shared/datatable/customTemplate";

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const {
    custHistoryService,
    historyColumns,
    searchParam,
  } = useTabCustomerHistory({ customerData })

  const navigate = useNavigate()

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={custHistoryService.getCustHistory}
          emptyMessage={emptyMessage}
          params={searchParam}
          columns={historyColumns}
          title='고객정보 변경이력'
          isHideTotal
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
