// ID - CUST_PRCE_APPR_HIST
// apprInfoNo 기반 범용 승인이력 다이얼로그
import { ApprovalLineInfo } from '@/core/dto/customer/charge.dto'
import chargeService from '@/core/services/customer/charge.service'
import { ApiDataTable } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React, { useEffect, useMemo, useState } from 'react'
import dayjs from "dayjs";

export default function ChargeApproveHistoryDlg() {
  const { isDialogShow, closeDialog, dialogData } = useDialog(
    DialogType.ChargeApproveHistoryDlg
  )

  const [approvalLines, setApprovalLines] = useState<{
    content: ApprovalLineInfo[]
    totalElements: number
    totalPages: number
    number: number
    size: number
  }>()
  const [isLoading, setIsLoading] = useState(false)

  const { getSystemCodeName } = useSystemCode(['APST'])

  // 다이얼로그가 열릴 때 승인이력 조회 (apprInfoNo 기반)
  useEffect(() => {
    if (!isDialogShow || !dialogData?.apprInfoNo) {
      setApprovalLines({
        content: [],
        totalElements: 0,
        totalPages: 0,
        number: 0,
        size: 0,
      })
      return
    }

    const fetchApprovalHistory = async () => {
      setIsLoading(true)
      try {
        // apprInfoNo 기반 승인이력 API 호출
        const response = await chargeService.getApprovalLines(
          dialogData.apprInfoNo
        )
        const lines = response.data || []
        const pageOfApprovalLines = {
          content: lines,
          totalElements: lines.length,
          totalPages: 1,
          number: 0,
          size: lines.length,
        }
        setApprovalLines(pageOfApprovalLines)
      } catch (error) {
        console.error('Failed to fetch approval history:', error)
        setApprovalLines({
          content: [],
          totalElements: 0,
          totalPages: 0,
          number: 0,
          size: 0,
        })
      } finally {
        setIsLoading(false)
      }
    }

    fetchApprovalHistory()
  }, [isDialogShow, dialogData?.apprInfoNo])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '순번',
        field: 'apprSeq',
        style: { width: '80px' },
        bodyStyle: { textAlign: 'center' },
      },
      {
        header: '승인ID',
        field: 'apprPersonEmpNo',
        style: { width: '80px' },
      },
      {
        header: '승인자',
        field: 'apprPersonNm',
        style: { width: '100px' },
        body: (rowData: ApprovalLineInfo) =>
          rowData.apprPersonNm || rowData.apprPersonEmpNo,
      },
      {
        header: '직책',
        field: 'jbpoNm',
        style: { width: '100px' },
      },
      {
        header: '승인상태',
        field: 'apprStatCd',
        style: { width: '130px' },
        body: (rowData: ApprovalLineInfo) =>
          rowData.apprStatNm ||
          getSystemCodeName('APST', rowData.apprStatCd) ||
          rowData.apprStatCd,
      },
      {
        header: '승인완료일시',
        field: 'apprCmplDtime',
        style: { width: '150px' },
        body: (rowData: ApprovalLineInfo) => {
          if (!rowData.apprCmplDtime) return ''
          return dayjs(rowData.apprCmplDtime).format('YYYY-MM-DD HH:mm:ss')
        },
      },
      {
        header: '승인메모',
        field: 'apprMemo',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    [getSystemCodeName]
  )

  const headerTemplate = '승인이력'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='닫기'
        severity='danger'
        size='large'
        outlined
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
      style={{ width: '50vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        {isLoading ? (
          <div className='flex justify-center py-8'>
            <span>로딩 중...</span>
          </div>
        ) : !approvalLines?.content?.length ? (
          <div className='flex justify-center py-8'>
            <span>승인이력이 없습니다.</span>
          </div>
        ) : (
          <ApiDataTable
            apiData={approvalLines}
            columns={dtColumns}
            dataKey='apprSeq'
            scrollHeight='600px'
            isHideTotal
            scrollable
            allowApiCall={false}
          />
        )}
      </TwDlgBodyInner>
    </Dialog>
  )
}
