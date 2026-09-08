// ID - COMM_BATCH_REG
import {
  Form,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormTextarea,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useBatchDetailDlg } from '@hooks/system/batch/useBatchDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function BatchDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.BatchDetailDlg)

  const { formik, useYnOptions, dupRunYnOptions, bdOptions } =
    useBatchDetailDlg({
      dialogKind,

      dialogData,

      isDialogShow,

      onSuccess: () => {
        actionTrigger('refresh')

        closeDialog()
      },
    })

  const headerTemplate = (
    <div>{dialogKind === 'create' ? '배치작업 등록' : '배치작업 수정'}</div>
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
      <Button
        label='저장'
        size='large'
        onClick={() => formik.handleSubmit()}
        type='submit'
      />
    </div>
  )
  const dupRunYnInputData = dupRunYnOptions.map(option => ({
    val: option.value,
    txt: option.label,
  }))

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
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField
              label='작업명'
              required
              error={formik.touched.batchJobNm && formik.errors.batchJobNm}
            >
              <FormInput
                name='batchJobNm'
                value={formik.values.batchJobNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='작업종류' required>
              <FormSelect
                name='batchTypeCd'
                value={formik.values.batchTypeCd ?? ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                options={bdOptions}
                optionLabel='label'
                optionValue='value'
              />
            </FormField>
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
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='작업설명'>
              <FormTextarea
                name='batchJobDesc'
                value={formik.values.batchJobDesc || ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                rows={4}
              />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField
              label='작업 ID'
              required
              error={formik.touched.jobId && formik.errors.jobId}
            >
              <FormInput
                name='jobId'
                value={formik.values.jobId}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='실행스케줄'>
              <FormInput
                name='runSche'
                value={formik.values.runSche ?? ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField
              label='담당자'
              required
              error={formik.touched.picId && formik.errors.picId}
            >
              <FormDlgSearch
                name='picId'
                dialogType={DialogType.UserSearchDlg}
                value={formik.values.picId}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                valueField='userId'
                dialogProps={{ filters: { deptCd: formik.values.batchTypeCd } }}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='중복실행여부' required>
              <FormRadioGroups
                name='dupRunYn'
                value={formik.values.dupRunYn}
                onChange={formik.handleChange}
                inputData={dupRunYnInputData}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
