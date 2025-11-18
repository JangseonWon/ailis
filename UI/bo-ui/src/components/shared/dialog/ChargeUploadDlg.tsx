// ID - CUST_PRCE_REG
import { ApiDataTable } from '@components/index'
import {
  customDefaultBadge,
  customEmptyMessage,
} from '@components/shared/datatable/customTemplate'
import FormFileInput from '@components/shared/form/FormFileInput'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TempData } from '@pages/temp/temp.constants'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function ChargeUploadDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.ChargeUploadDlg)

  const tempDtData = {
    getData(): TempData[] {
      return [
        {
          id: '1000',
          columns00: '데이터 00',
          columns01: '데이터 01',
          columns02: '데이터 02',
          columns03: '데이터 03',
          columns04: '데이터 04',
          columns05: '데이터 05',
          columns06: '데이터 06',
          columns07: '데이터 07',
          columns08: '데이터 08',
          columns09: '데이터 09',
          columns10: '데이터 10',
          columns11: '정상',
        },
        {
          id: '1001',
          columns00: '데이터 00',
          columns01: '데이터 01',
          columns02: '데이터 02',
          columns03: '데이터 03',
          columns04: '데이터 04',
          columns05: '데이터 05',
          columns06: '데이터 06',
          columns07: '데이터 07',
          columns08: '데이터 08',
          columns09: '데이터 09',
          columns10: '데이터 10',
          columns11: '고객코드오류',
        },
        {
          id: '1002',
          columns00: '데이터 00',
          columns01: '데이터 01',
          columns02: '데이터 02',
          columns03: '데이터 03',
          columns04: '데이터 04',
          columns05: '데이터 05',
          columns06: '데이터 06',
          columns07: '데이터 07',
          columns08: '데이터 08',
          columns09: '데이터 09',
          columns10: '데이터 10',
          columns11: '검사코드오류',
        },
      ]
    },
    getDtData() {
      // eslint-disable-next-line react/no-this-in-sfc
      return Promise.resolve(this.getData().slice(0, 20))
    },
  }

  const dtColumns: ColumnProps[] = [
    {
      header: '고객코드',
      field: 'columns01',
      style: { width: '120px' },
    },
    {
      header: '고객명',
      field: 'columns02',
      style: { width: '130px' },
    },
    {
      header: '시작일자',
      field: 'columns03',
      style: { width: '130px' },
    },
    {
      header: '종료일자',
      field: 'columns04',
      style: { width: '130px' },
    },
    {
      header: '검사코드',
      field: 'columns05',
      style: { width: '90px' },
    },
    {
      header: '통화코드',
      field: 'columns06',
      style: { width: '90px' },
    },
    {
      header: '특별수가',
      field: 'columns07',
      style: { width: '120px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '공급가액',
      field: 'columns08',
      style: { width: '120px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '부가세액',
      field: 'columns09',
      style: { width: '100px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '메모',
      field: 'columns10',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '상태',
      field: 'columns11',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '0px', paddingBottom: '0px' },
      body: customDefaultBadge,
    },
  ]

  const headerTemplate = '고객수가업로드'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '80vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <FormFileInput
          className='w-[500px]'
          type='group'
          onChange={function (
            event: React.ChangeEvent<HTMLInputElement>
          ): void {
            throw new Error('Function not implemented.')
          }}
        />
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          emptyMessage={customEmptyMessage()}
          topBtns={[
            { key: 'custom', severity: 'secondary', txt: '검증' },
            { key: 'custom', severity: 'danger', txt: '제외' },
          ]}
          isHideTotal
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
