// ID - CUST_PRCE_APPR_REG
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormText,
  FormTextarea,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useEffect } from 'react'

export default function ChargeApproveDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.ChargeApproveDetailDlg)

  const dtColumns: ColumnProps[] = [
    {
      header: '적용시작일',
      field: 'columns01',
      style: { width: '130px' },
    },
    {
      header: '적용종료일',
      field: 'columns02',
      style: { width: '130px' },
    },
    {
      header: '통화코드',
      field: 'columns03',
      style: { width: '100px' },
    },
    {
      header: '특별수가',
      field: 'columns04',
      style: { width: '130px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '공급가액',
      field: 'columns05',
      style: { width: '130px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '부가세액',
      field: 'columns06',
      style: { width: '130px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '메모',
      field: 'columns07',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '적용시작일',
      field: 'columns01',
      style: { width: '130px' },
    },
    {
      header: '적용종료일',
      field: 'columns02',
      style: { width: '130px' },
    },
    {
      header: '의보수가',
      field: 'columns03',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '과세',
      field: 'columns04',
      style: { width: '100px' },
    },
    {
      header: '공급가액',
      field: 'columns05',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '부가세액',
      field: 'columns06',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '기준수가',
      field: 'columns07',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '최저수가',
      field: 'columns08',
      bodyStyle: { textAlign: 'right' },
    },
  ]

  const headerTemplate = '고객수가 승인요청'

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
      <Button label='승인요청' size='large' />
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
        <Form>
          <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
            <FormField label='고객명' required>
              <FormAutoInput />
            </FormField>
            <FormField label='고객코드' required>
              <FormText>G043300</FormText>
            </FormField>
            <FormField label='시작일자' required>
              <FormDate />
            </FormField>
            <FormField label='종료일자'>
              <FormDate />
            </FormField>
            <FormField label='검사코드' required>
              <FormAutoInput />
            </FormField>
            <FormField label='검사명'>
              <FormText>가던트 액체생검(G360)</FormText>
            </FormField>
            <FormField label='통화코드' required>
              <FormSelect />
            </FormField>
            <FormField label='특별수가' required>
              <FormInput />
            </FormField>
            <FormField label='공급가액'>
              <FormInput />
            </FormField>
            <FormField label='부가세'>
              <FormInput />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
            <FormField label='메모'>
              <FormTextarea rows={5} />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
      <TwDlgBodyInner>
        <TabView>
          <TabPanel header='고객수가이력'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              scrollHeight='430px'
              isHideTotal
              scrollable
            />
            {/* ApiDataTable e */}
          </TabPanel>
          <TabPanel header='수가정보'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns2}
              scrollHeight='430px'
              isHideTotal
              scrollable
            />
            {/* ApiDataTable e */}
          </TabPanel>
        </TabView>
      </TwDlgBodyInner>
    </Dialog>
  )
}
