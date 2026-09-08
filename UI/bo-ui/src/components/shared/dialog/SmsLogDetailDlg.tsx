import {
  Form,
  FormField,
  FormInput,
  FormRow,
  FormTextarea,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { useSmsLogDetailDlg } from '@hooks/system/smslog/useSmsLogDetailDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function SmsLogDetailDlg() {
  const {
    isDialogShow,
    closeDialog,
    rowData,
    editMsg,
    setEditMsg,
    isResending,
    handleResend,
    imageUrls,
  } = useSmsLogDetailDlg()

  const headerTemplate = <div>SMS 발송로그 상세</div>

  const footerTemplate = (
    <div className='flex w-full justify-center gap-2 border-t border-gray-200 py-8'>
      <Button
        label='재발송'
        severity='success'
        size='large'
        loading={isResending}
        disabled={isResending}
        onClick={handleResend}
      />
      <Button
        label='닫기'
        severity='secondary'
        size='large'
        onClick={() => closeDialog()}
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
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='발신번호'>
              <FormInput
                name='smsSendNo'
                value={rowData?.smsSendNo ?? ''}
                readOnly
              />
            </FormField>
            <FormField label='수신번호'>
              <FormInput
                name='smsRecvNo'
                value={rowData?.smsRecvNo ?? ''}
                readOnly
              />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='SMS내용'>
              <FormTextarea
                name='smsMsg'
                value={editMsg}
                rows={6}
                onChange={e => setEditMsg(e.target.value)}
              />
            </FormField>
          </FormRow>

          {imageUrls.length > 0 && (
            <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
              <FormField label='첨부 이미지'>
                <div className='flex flex-1 flex-wrap gap-2'>
                  {imageUrls.map(url => (
                    <img
                      key={url}
                      alt='첨부 이미지'
                      className='max-h-40 rounded border'
                      src={url}
                    />
                  ))}
                </div>
              </FormField>
            </FormRow>
          )}

          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='수진자명'>
              <FormInput name='patNm' value={rowData?.patNm ?? ''} readOnly />
            </FormField>
            <FormField label='고객코드'>
              <FormInput name='custCd' value={rowData?.custCd ?? ''} readOnly />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='고객명'>
              <FormInput name='custNm' value={rowData?.custNm ?? ''} readOnly />
            </FormField>
            <FormField label='전송성공여부'>
              <FormInput
                name='sendSuccYn'
                value={rowData?.sendSuccYn === true ? 'Y (성공)' : 'N (실패)'}
                readOnly
              />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='의뢰일자'>
              <FormInput
                name='tstReqDt'
                value={rowData?.tstReqDt ?? ''}
                readOnly
              />
            </FormField>
            <FormField label='의뢰번호'>
              <FormInput
                name='tstReqNo'
                value={rowData?.tstReqNo?.toString() ?? ''}
                readOnly
              />
            </FormField>
          </FormRow>

          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='전송자'>
              <FormInput
                name='creatorNm'
                value={rowData?.creatorNm ?? rowData?.creator ?? ''}
                readOnly
              />
            </FormField>
            <FormField label='발송일시'>
              <FormInput
                name='createDtime'
                value={
                  rowData?.createDtime?.replace('T', ' ').split('.')[0] ?? ''
                }
                readOnly
              />
            </FormField>
          </FormRow>

          {rowData?.sendSuccYn === false && (
            <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
              <FormField label='에러메시지'>
                <FormTextarea
                  name='errMsg'
                  value={rowData?.errMsg ?? ''}
                  readOnly
                  rows={4}
                />
              </FormField>
            </FormRow>
          )}
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
