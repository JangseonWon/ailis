import { SmsLogResponse } from '@/core/dto/system/smslog.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import smsService, { SmsSendFile } from '@/core/services/tst/sms.service'
import { CALLBACK_NUM } from '@components/shared/dialog/SmsSendDlg'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { SMS_MAX_BYTES, smsByteLength } from '@utils/sms.util'
import { useEffect, useState } from 'react'

const blobToBase64 = (blob: Blob): Promise<string> =>
  new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(String(reader.result).split(',')[1] ?? '')
    reader.onerror = reject
    reader.readAsDataURL(blob)
  })

export const useSmsLogDetailDlg = () => {
  const { isDialogShow, closeDialog, dialogData } = useDialog(
    DialogType.SmsLogDetailDlg
  )
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const rowData = dialogData as SmsLogResponse | undefined

  const [editMsg, setEditMsg] = useState('')
  const [isResending, setIsResending] = useState(false)
  const [imageUrls, setImageUrls] = useState<string[]>([])

  useEffect(() => {
    if (isDialogShow) setEditMsg(rowData?.smsMsg ?? '')
  }, [isDialogShow, rowData?.smLogId])

  useEffect(() => {
    setImageUrls([])
    if (!isDialogShow || !rowData?.atchFileGrupId) return

    let cancelled = false
    const urls: string[] = []
    ;(async () => {
      try {
        const filesRes = await attachFileService.getFilesByGroupId(
          rowData.atchFileGrupId!
        )
        for (const f of filesRes.data ?? []) {
          const imgRes = await attachFileService.downloadImage(f.attachedFileId)
          urls.push(URL.createObjectURL(imgRes.data))
        }
        if (!cancelled) setImageUrls([...urls])
      } catch {
        if (!cancelled) setImageUrls([])
      }
    })()

    return () => {
      cancelled = true
      urls.forEach(u => URL.revokeObjectURL(u))
    }
  }, [isDialogShow, rowData?.smLogId])

  const handleResend = async () => {
    if (!rowData?.smsRecvNo) {
      openAlert('알림', '수신번호가 없어 재발송할 수 없습니다.')
      return
    }
    if (!editMsg.trim()) {
      openAlert('알림', '발송할 내용을 입력하세요.')
      return
    }

    const accepted = await openConfirm(
      '알림',
      `${rowData.smsRecvNo} 번호로 재발송하시겠습니까?`
    )
    if (!accepted) return

    setIsResending(true)

    let fileList: SmsSendFile[] = []
    if (rowData.atchFileGrupId) {
      try {
        const filesRes = await attachFileService.getFilesByGroupId(
          rowData.atchFileGrupId
        )
        fileList = await Promise.all(
          (filesRes.data ?? []).map(async (f, i) => {
            const imgRes = await attachFileService.downloadImage(
              f.attachedFileId
            )
            return {
              file: await blobToBase64(imgRes.data),
              fileName: `image${i + 1}.jpg`,
              fileNo: String(i + 1),
            }
          })
        )
      } catch {
        openAlert('오류', '첨부 이미지를 불러오지 못해 재발송을 중단했습니다.')
        setIsResending(false)
        return
      }
    }

    try {
      await smsService.sendSms({
        tstReqDt: rowData.tstReqDt,
        tstReqNo: rowData.tstReqNo?.toString(),
        patNm: rowData.patNm,
        custCd: rowData.custCd,
        custNm: rowData.custNm,
        ...(rowData.atchFileGrupId && {
          atchFileGrupId: rowData.atchFileGrupId,
        }),
        receiveList: [
          {
            receiveNum: rowData.smsRecvNo.replace(/-/g, ''),
          },
        ],
        messageInfo: {
          msgKind: 'I',
          content: editMsg,
          callbackNum: CALLBACK_NUM,
          ...(fileList.length > 0
            ? {
                channel: 'MMS' as const,
                fileList,
              }
            : smsByteLength(editMsg) > SMS_MAX_BYTES && {
                channel: 'LMS' as const,
              }),
        },
      })
      openAlert('알림', '재발송되었습니다.')
      closeDialog()
    } catch {
      openAlert('오류', 'SMS 재발송 중 오류가 발생했습니다.')
    } finally {
      setIsResending(false)
    }
  }

  return {
    isDialogShow,
    closeDialog,
    rowData,
    editMsg,
    setEditMsg,
    isResending,
    handleResend,
    imageUrls,
  }
}
