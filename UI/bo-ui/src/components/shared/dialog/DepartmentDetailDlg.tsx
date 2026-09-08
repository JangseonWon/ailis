// ID - COMM_DEPT_REG
import {
  Form,
  FormAddress,
  FormDate,
  FormDlgSearch,
  FormField,
  FormInput,
  FormPhoneNum,
  FormRow,
  FormSelect,
} from '@/components'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useDepartmentName, useUserName } from '@hooks/shared/useDisplayName'
import useDepartmentDetailDlg from '@hooks/system/department/useDepartmentDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

function DepartmentDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.DepartmentDetailDlg)

  const { formik, useYnOptions, getDeptTypeDisplayNames } =
    useDepartmentDetailDlg({
      dialogKind,
      dialogData,
      isDialogShow,
      onSuccess: () => {
        actionTrigger('refresh')
        closeDialog()
      },
    })

  // displayValue를 위한 훅
  const { deptNm: upDeptNm } = useDepartmentName(formik.values.upDeptCd)
  const { userNm: deptheadNm } = useUserName(formik.values.deptheadId)

  const headerTemplate = (
    <div>{dialogKind === 'create' ? '부서 등록' : '부서 수정'}</div>
  )

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' onClick={() => formik.handleSubmit()} />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField
              label='부서코드'
              required
              error={formik.touched.deptCd && formik.errors.deptCd}
            >
              <FormInput
                name='deptCd'
                value={formik.values.deptCd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                disabled={dialogKind === 'modify'}
              />
            </FormField>
            <FormField
              label='부서명'
              required
              error={formik.touched.deptNm && formik.errors.deptNm}
            >
              <FormInput
                name='deptNm'
                value={formik.values.deptNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField
              label='상위부서'
              required
              error={formik.touched.upDeptCd && formik.errors.upDeptCd}
            >
              <FormDlgSearch
                dialogType={DialogType.DepartmentSearchDlg}
                name='upDeptCd'
                value={formik.values.upDeptCd ?? ''}
                displayValue={upDeptNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                valueField='deptCd'
              />
            </FormField>
            <FormField label='부서장'>
              <FormDlgSearch
                dialogType={DialogType.UserSearchDlg}
                name='deptheadId'
                value={formik.values.deptheadId ?? ''}
                displayValue={deptheadNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                valueField='userId'
              />
            </FormField>
            <FormField
              label='부서레벨'
              required
              error={formik.touched.deptLvl && formik.errors.deptLvl}
            >
              <FormInput
                name='deptLvl'
                type='number'
                value={String(formik.values.deptLvl)}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField
              label='정렬순서'
              required
              error={formik.touched.sortOrder && formik.errors.sortOrder}
            >
              <FormInput
                name='sortOrder'
                type='number'
                value={String(formik.values.sortOrder)}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField
              label='부서유형'
              required
              error={formik.touched.deptTypes && formik.errors.deptTypes}
            >
              <FormDlgSearch
                dialogType={DialogType.DeptTypeSelectDlg}
                name='deptTypes'
                value={formik.values.deptTypes}
                displayValue={getDeptTypeDisplayNames(formik.values.deptTypes)}
                dialogProps={{
                  initialSelection: formik.values.deptTypes || [],
                }}
                onSelect={(
                  selected: Array<{ deptTypeCd: string; deptTypeNm: string }>
                ) => {
                  formik.setFieldValue('deptTypes', selected)
                }}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='부서약어명'>
              <FormInput
                name='deptAbbrNm'
                value={formik.values.deptAbbrNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='부서영문명'>
              <FormInput
                name='deptEngNm'
                value={formik.values.deptEngNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='부서영문약어명'>
              <FormInput
                name='deptEngAbbrNm'
                value={formik.values.deptEngAbbrNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='부서개설일'>
              <FormDate
                name='deptOpenDt'
                value={formik.values.deptOpenDt}
                onChange={e => formik.setFieldValue('deptOpenDt', e.value)}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='부서폐쇄일'>
              <FormDate
                name='deptCloseDt'
                value={formik.values.deptCloseDt}
                onChange={e => formik.setFieldValue('deptCloseDt', e.value)}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField
              label='사용여부'
              required
              error={formik.touched.useYn && formik.errors.useYn}
            >
              <FormSelect
                name='useYn'
                value={formik.values.useYn}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                options={useYnOptions}
                optionLabel='label'
                optionValue='value'
              />
            </FormField>
            <FormField label='영업소 코드'>
              <FormInput
                name='bzoffiCd'
                value={formik.values.bzoffiCd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='바코드시작번호'>
              <FormInput
                name='barcodeStartNo'
                value={formik.values.barcodeStartNo}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='바코드종료번호'>
              <FormInput
                name='barcodeEndNo'
                value={formik.values.barcodeEndNo}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField
              label='전화번호'
              error={formik.touched.telNo && formik.errors.telNo}
            >
              <FormPhoneNum
                name='telNo'
                value={formik.values.telNo}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='팩스번호'>
              <FormPhoneNum
                name='faxNo'
                value={formik.values.faxNo}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='주소'>
              <FormAddress
                zipCodeName='zipcd'
                addressName='addr1'
                addressDetailName='addr2'
                values={{
                  zipcd: formik.values.zipcd,
                  addr1: formik.values.addr1,
                  addr2: formik.values.addr2,
                }}
                onChange={formik.setFieldValue}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}

export default DepartmentDetailDlg
