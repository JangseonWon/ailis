import { TstAmendDetailResponse } from '@/core/dto/tst/tstAmend.dto'
import tstAmendService from '@/core/services/tst/tstAmend.service'
import { FormField, FormRow, FormText, FormTextarea } from '@components/index'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { getMessages } from '@utils/shared/common.utils'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { confirmDialog } from 'primereact/confirmdialog'
import { Dialog } from 'primereact/dialog'
import React, { useCallback, useEffect, useState } from 'react'

const STATUS_LABEL: Record<string, string> = {
  AMST_PENDING: '확인대기',
  AMST_REJECTED: '반려',
  AMST_APPLIED: '반영완료',
}

const REJECT_REASON_LABEL: Record<string, string> = {
  AMRJ_ITEM_DIFF: '아이템변화(자동)',
  AMRJ_MANUAL: '관리자반려',
  AMRJ_ITEM_DIFF_ON_CONFIRM: 'confirm시 아이템변화',
  AMRJ_STG_CANCELLED: 'stg취소',
}

export default function TstAmendDetailDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } =
    useDialog(DialogType.TstAmendDetailDlg)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [detail, setDetail] = useState<TstAmendDetailResponse | null>(null)
  const [rejectMemo, setRejectMemo] = useState('')
  const [loading, setLoading] = useState(false)

  // 상세 조회
  useEffect(() => {
    if (!isDialogShow || !dialogData?.amendId) return
    setLoading(true)
    tstAmendService
      .getDetail(dialogData.amendId)
      .then(res => setDetail(res.data))
      .catch(err => openAlert('오류', getMessages(err)))
      .finally(() => setLoading(false))
  }, [isDialogShow, dialogData?.amendId])

  // 다이얼로그 닫힐 때 초기화
  useEffect(() => {
    if (!isDialogShow) {
      setDetail(null)
      setRejectMemo('')
    }
  }, [isDialogShow])

  // 승인
  const handleConfirm = useCallback(() => {
    if (!detail) return
    confirmDialog({
      header: '승인 확인',
      message: '환자정보를 반영하시겠습니까?',
      icon: 'pi pi-check-circle',
      acceptLabel: '승인',
      rejectLabel: '취소',
      rejectClassName:
        '!border-secondary !bg-transparent !text-secondary hover:!bg-transparent',
      accept: async () => {
        try {
          await tstAmendService.confirm(detail.amendId)
          openAlert('완료', '반영되었습니다.')
          actionTrigger('refresh')
          closeDialog()
        } catch (err: any) {
          openAlert('오류', getMessages(err))
        }
      },
    })
  }, [detail, actionTrigger, closeDialog, openAlert])

  // 반려
  const handleReject = useCallback(() => {
    if (!detail) return
    confirmDialog({
      header: '반려 확인',
      message: '반려 하시겠습니까?',
      icon: 'pi pi-times-circle',
      acceptLabel: '반려',
      rejectLabel: '취소',
      acceptClassName: '!bg-red-500 !border-red-500',
      rejectClassName:
        '!border-secondary !bg-transparent !text-secondary hover:!bg-transparent',
      accept: async () => {
        try {
          await tstAmendService.reject(detail.amendId, {
            memo: rejectMemo || null,
          })
          openAlert('완료', '반려되었습니다.')
          actionTrigger('refresh')
          closeDialog()
        } catch (err: any) {
          openAlert('오류', getMessages(err))
        }
      },
    })
  }, [detail, rejectMemo, actionTrigger, closeDialog, openAlert])

  // itemDiffSummary 파싱
  const diffSummary = detail?.itemDiffSummary
    ? (() => {
        try {
          return JSON.parse(detail.itemDiffSummary)
        } catch {
          return null
        }
      })()
    : null

  // 의뢰번호 포맷
  const formatDtNo = (dt: string, no: number) => {
    const d = dt?.replace(/-/g, '') ?? ''
    const n = String(no)
    return n.length > 4 ? `${d}-${n.slice(0, -4)}-${n.slice(-4)}` : `${d}-${n}`
  }

  const isPending = detail?.amendStatCd === 'AMST_PENDING'

  const footer = isPending ? (
    <div className="flex justify-end gap-2">
      <Button
        className="!bg-red-500 !border-red-500"
        label="반려"
        onClick={handleReject}
        severity="danger"
      />
      <Button label="승인" onClick={handleConfirm} />
    </div>
  ) : null

  return (
    <Dialog
      footer={footer}
      header="마감후수정 상세"
      onHide={() => closeDialog()}
      style={{ width: '50vw' }}
      visible={isDialogShow}
    >
      {loading && <div className="text-center py-4">조회 중...</div>}
      {detail && (
        <TwDlgBodyInner>
          <FormRow rowType="half">
            <FormField label="상태">
              <FormText>
                {STATUS_LABEL[detail.amendStatCd] ?? detail.amendStatCd}
              </FormText>
            </FormField>
            <FormField label="의뢰번호">
              <FormText>
                {formatDtNo(detail.tstReqDt, detail.tstReqNo)}
              </FormText>
            </FormField>
          </FormRow>

          <FormRow rowType="half">
            <FormField label="거래처코드">
              <FormText>{detail.custCd}</FormText>
            </FormField>
            <FormField label="검사코드">
              <FormText>{detail.custTstCd}</FormText>
            </FormField>
          </FormRow>

          <FormRow rowType="half">
            <FormField label="등록일시">
              <FormText>
                {detail.createDtime?.replace('T', ' ').slice(0, 19)}
              </FormText>
            </FormField>
            <FormField label="수정일시">
              <FormText>
                {detail.updateDtime?.replace('T', ' ').slice(0, 19)}
              </FormText>
            </FormField>
          </FormRow>

          {detail.rejectReasonCd && (
            <FormRow>
              <FormField label="반려사유">
                <FormText>
                  {REJECT_REASON_LABEL[detail.rejectReasonCd] ??
                    detail.rejectReasonCd}
                </FormText>
              </FormField>
            </FormRow>
          )}

          {diffSummary && (
            <FormRow>
              <FormField label="아이템 변화">
                <div className="text-sm">
                  {diffSummary.added?.length > 0 && (
                    <div>
                      <span className="text-green-400 font-semibold">
                        추가:
                      </span>{' '}
                      {diffSummary.added.join(', ')}
                    </div>
                  )}
                  {diffSummary.removed?.length > 0 && (
                    <div>
                      <span className="text-red-400 font-semibold">
                        삭제:
                      </span>{' '}
                      {diffSummary.removed.join(', ')}
                    </div>
                  )}
                </div>
              </FormField>
            </FormRow>
          )}

          {detail.confirmUser && (
            <FormRow rowType="half">
              <FormField label="처리자">
                <FormText>{detail.confirmUser}</FormText>
              </FormField>
              <FormField label="처리일시">
                <FormText>
                  {detail.confirmDtime?.replace('T', ' ').slice(0, 19) ?? ''}
                </FormText>
              </FormField>
            </FormRow>
          )}

          {detail.confirmMemo && (
            <FormRow>
              <FormField label="처리메모">
                <FormText>{detail.confirmMemo}</FormText>
              </FormField>
            </FormRow>
          )}

          {isPending && (
            <FormRow>
              <FormField label="반려 사유 (선택)">
                <FormTextarea
                  name="rejectMemo"
                  onChange={(e: any) => setRejectMemo(e.target.value)}
                  rows={2}
                  value={rejectMemo}
                />
              </FormField>
            </FormRow>
          )}
        </TwDlgBodyInner>
      )}
    </Dialog>
  )
}
