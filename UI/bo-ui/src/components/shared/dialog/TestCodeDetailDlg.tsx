// ID - CUST_TST_CD_MPG_REG
import { TestCodeMappingResponse } from '@/core/dto/customer/testCodeMapping.dto';
import customerService from '@/core/services/customer/customer.service'
import testCodeMappingService from '@/core/services/customer/testCodeMapping.service'
import {
  Form,
  FormAutoInput,
  FormField,
  FormInput,
  FormRow,
  PageSubTitle,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useTestCodeDetailDlg } from '@hooks/system/testCodeMapping/useTestCodeDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function TestCodeDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.TestCodeDetailDlg)

  const {
    headerTemplate,
    formik,
    custCdNmDisplay,
    tstCdNmDisplay,
    custCdNmAutoCompleteHandleChange,
    tstCdNmAutoCompleteHandleChange,
  } = useTestCodeDetailDlg({
    dialogKind: dialogKind,
    isDialogShow: isDialogShow,
    onSuccess: () => {
      actionTrigger('refresh')
      closeDialog()
    },
    dialogData: dialogData as TestCodeMappingResponse,
  })

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button
        label='저장'
        size='large'
        type='button'
        onClick={async () => {
          const errors = await formik.validateForm()
          formik.setTouched({
            custCd: true,
            custTstCd: true,
            tstCd: true,
          })
          if (Object.keys(errors).length === 0) {
            formik.submitForm()
          }
        }}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '600px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <PageSubTitle>고객</PageSubTitle>
        <Form>
          <FormRow dlClass='grid grid-cols-[20%_80%]' rowType='custom'>
            <FormField
              label='고객명'
              required
              error={formik.touched.custCd && formik.errors.custCd}
            >
              <FormAutoInput
                name='custCd'
                value={custCdNmDisplay}
                apiService={customerService.getCustCdNmAutoCompleteList}
                searchParamKey='custCdNm'
                displayField='custNm'
                itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                placeholder='고객코드 또는 고객명 입력'
                onChange={custCdNmAutoCompleteHandleChange}
              />
            </FormField>
            <FormField
              label='검사코드'
              required
              error={formik.touched.custTstCd && formik.errors.custTstCd}
            >
              <FormInput
                name='custTstCd'
                value={formik.values.custTstCd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='부속코드'>
              <FormInput
                name='custSubTstCd'
                value={formik.values.custSubTstCd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='검사항목명'>
              <FormInput
                name='custTstNm'
                value={formik.values.custTstNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
        </Form>
        <PageSubTitle>지놈</PageSubTitle>
        <Form>
          <FormRow dlClass='grid grid-cols-[20%_80%]' rowType='custom'>
            <FormField
              label='검사코드'
              required
              error={formik.touched.tstCd && formik.errors.tstCd}
            >
              <FormAutoInput
                name='tstCd'
                value={tstCdNmDisplay}
                apiService={testCodeMappingService.getTestCdAutoCompleteList}
                searchParamKey='keyword' // tst-service api param
                displayField='tstCd'
                itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                placeholder='검사코드 입력'
                onChange={tstCdNmAutoCompleteHandleChange}
              />
            </FormField>
            <FormField label='검사항목명'>
              <FormInput
                name='tstNm'
                value={formik.values.tstNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
