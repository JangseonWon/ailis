import {
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
} from '@/components'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useHolyYearDetailDlg } from '@hooks/system/holyYear/useHolyYearDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import AuthButton from '@components/shared/button/AuthButton'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function HolyYearDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.HolyYearDetailDlg)

  const { formik, useYnOptions, handleDelete } = useHolyYearDetailDlg({
    dialogKind,
    dialogData,
    isDialogShow,
    onSuccess: () => {
      actionTrigger('refresh')
      closeDialog()
    },
  })

  const headerTemplate = (
    <div>{dialogKind === 'create' ? '공휴일 등록' : '공휴일 수정'}</div>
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
      {dialogKind === 'modify' && (
        <AuthButton
          label='삭제'
          severity='danger'
          size='large'
          authorities={['AU_CTM']}
          onClick={() => handleDelete()}
        />
      )}
      <AuthButton
        label='저장'
        size='large'
        authorities={['AU_CTM']}
        onClick={() => formik.handleSubmit()}
      />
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
            <FormField label='공휴일명' required error={formik.errors.holyNm}>
              <FormInput
                name='holyNm'
                value={formik.values.holyNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='공휴일일자' required error={formik.errors.holyDt}>
              <FormDate
                name='holyDt'
                value={
                  formik.values.holyDt ? dayjs(formik.values.holyDt).toDate() : null
                }
                onChange={e =>
                  formik.setFieldValue(
                    'holyDt',
                    e.value ? dayjs(e.value as Date).format('YYYY-MM-DD') : ''
                  )
                }
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='적용연도'>
              <FormInput
                value={
                  formik.values.applyYear ||
                  (formik.values.holyDt
                    ? formik.values.holyDt.slice(0, 4)
                    : '')
                }
                disabled
              />
            </FormField>
            <FormField label='사용여부' required>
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
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
