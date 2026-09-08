// ID - COMM_SYSCODE_REG
import { Form, FormField, FormInput, FormRow, FormSelect } from '@/components'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useCodeDetailDlg } from '@hooks/system/code/useCodeDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import AuthButton from '@components/shared/button/AuthButton'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function CodeDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CodeDetailDlg)

  const { formik, useYnOptions } = useCodeDetailDlg({
    dialogKind,
    dialogData,
    isDialogShow,
    onSuccess: () => {
      actionTrigger('refresh')
      closeDialog()
    },
  })

  const headerTemplate = (
    <div>
      {dialogKind === 'create' ? '시스템 코드 등록' : '시스템 코드 수정'}
    </div>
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
      <AuthButton label='저장' size='large' onClick={() => formik.handleSubmit()} authorities={['AU_SMM']} />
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
            <FormField label='코드' required>
              <FormInput
                name='cd'
                value={formik.values.cd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                disabled={dialogKind === 'modify'}
              />
            </FormField>
            <FormField label='코드명' required>
              <FormInput
                name='cdNm'
                value={formik.values.cdNm}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='분류코드'>
              <FormInput
                name='cateCd'
                value={formik.values.cateCd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                disabled
              />
            </FormField>
            <FormField label='상위코드'>
              <FormInput
                name='upCd'
                value={formik.values.upCd}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='정렬순서' required>
              <FormInput
                name='sortOrder'
                type='number'
                value={String(formik.values.sortOrder)}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='코드 설명'>
              <FormInput
                name='cdDesc'
                value={formik.values.cdDesc}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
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
            <FormField label='etc1'>
              <FormInput
                name='etc1'
                value={formik.values.etc1}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='etc2'>
              <FormInput
                name='etc2'
                value={formik.values.etc2}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />
            </FormField>
            <FormField label='etc3'>
              <FormInput
                name='etc3'
                value={formik.values.etc3}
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
