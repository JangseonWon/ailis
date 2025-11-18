// ID - CUST_HOSP_INFO_VIEW
import { ApiDataTable, PageFormBtns } from '@/components'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import React from 'react'
import { useNavigate } from 'react-router-dom'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const navigate = useNavigate()

  const CustomerHistoryViewDlg = useDialog(DialogType.CustomerHistoryViewDlg)

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '수정일시',
      field: 'columns01',
      style: { width: '160px' },
    },
    {
      header: '수정자',
      field: 'columns02',
      style: { width: '120px' },
    },
    {
      header: '수정사유',
      field: 'columns03',
      style: { width: '400px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '수정항목 및 내용',
      field: 'columns04',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '',
      field: 'columns05',
      style: { width: '130px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: (
        <div className='flex items-center gap-[8px]'>
          <Button
            severity='danger'
            outlined
            onClick={() => CustomerHistoryViewDlg.openDialog()}
          >
            상세
          </Button>
          <Button severity='secondary' outlined>
            복원
          </Button>
        </div>
      ),
    },
  ]

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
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
            action: () => navigate(`/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
