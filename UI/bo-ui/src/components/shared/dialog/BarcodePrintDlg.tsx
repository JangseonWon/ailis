import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useBarcodeSerial } from '@hooks/tst/useBarcodeSerial'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { InputNumber } from 'primereact/inputnumber'
import React, { useEffect, useState } from 'react'

const LS_X_KEY = 'barcode_x_offset'
const LS_Y_KEY = 'barcode_y_offset'

type PrintItem = {
  tstReqDt: string
  tstReqNo: number
  patNm: string
  hospChartNo: string | null
  copies: number
}

export default function BarcodePrintDlg() {
  const { isDialogShow, closeDialog, dialogData } = useDialog(
    DialogType.BarcodePrintDlg
  )

  const {
    isSupported,
    isConnected,
    isPrinting,
    statusMessage,
    portLabel,
    connect,
    disconnect,
    printPayload,
  } = useBarcodeSerial()

  const selectedPatients: any[] = dialogData?.selectedPatients ?? []

  const [printList, setPrintList] = useState<PrintItem[]>([])
  const [xOffset, setXOffset] = useState<number>(() =>
    typeof window !== 'undefined'
      ? Number(localStorage.getItem(LS_X_KEY) ?? 0)
      : 0
  )
  const [yOffset, setYOffset] = useState<number>(() =>
    typeof window !== 'undefined'
      ? Number(localStorage.getItem(LS_Y_KEY) ?? 0)
      : 0
  )

  useEffect(() => {
    const seen = new Set<string>()
    const deduped: PrintItem[] = []
    selectedPatients.forEach((p: any) => {
      const key = `${p.tstReqDt}_${p.tstReqNo}`
      if (!seen.has(key)) {
        seen.add(key)
        deduped.push({
          tstReqDt: p.tstReqDt as string,
          tstReqNo: p.tstReqNo as number,
          patNm: (p.patNm as string) ?? '',
          hospChartNo: (p.hospChartNo as string) ?? null,
          copies: 1,
        })
      }
    })
    setPrintList(deduped)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [dialogData])

  const handleXChange = (value: number) => {
    setXOffset(value)
    localStorage.setItem(LS_X_KEY, String(value))
  }

  const handleYChange = (value: number) => {
    setYOffset(value)
    localStorage.setItem(LS_Y_KEY, String(value))
  }

  const handleHide = () => {
    closeDialog()
  }

  const handlePrint = () => {
    if (printList.length === 0) return
    printPayload(
      printList.map(p => ({
        tstReqDt: p.tstReqDt,
        tstReqNo: p.tstReqNo,
        copies: p.copies,
      })),
      xOffset,
      yOffset
    )
  }

  const handleCopiesChange = (key: string, value: number) => {
    setPrintList(prev =>
      prev.map(p =>
        `${p.tstReqDt}_${p.tstReqNo}` === key ? { ...p, copies: value } : p
      )
    )
  }

  const copiesBodyTemplate = (rowData: PrintItem) => (
    <InputNumber
      max={99}
      min={1}
      showButtons
      value={rowData.copies}
      onValueChange={e =>
        handleCopiesChange(`${rowData.tstReqDt}_${rowData.tstReqNo}`, e.value ?? 1)
      }
    />
  )

  const footerTemplate = (
    <div className='flex w-full items-center justify-between border-t border-gray-200 px-8 py-4'>
      <span className='text-sm text-gray-500'>{statusMessage}</span>
      <div className='flex gap-2'>
        <Button
          label='취소'
          severity='secondary'
          outlined
          size='large'
          onClick={handleHide}
        />
        <Button
          disabled={!isConnected || isPrinting || printList.length === 0}
          label='인쇄'
          loading={isPrinting}
          size='large'
          onClick={handlePrint}
        />
      </div>
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header='바코드 인쇄'
      style={{ width: '620px' }}
      visible={isDialogShow}
      blockScroll
      onHide={handleHide}
    >
      <TwDlgBodyInner>
        {!isSupported && (
          <div className='rounded border border-yellow-300 bg-yellow-50 p-4 text-sm text-yellow-800'>
            ⚠ Web Serial API는 Chrome/Edge 브라우저에서만 지원됩니다.
          </div>
        )}

        {/* 수진자 목록 그리드 */}
        <DataTable
          emptyMessage='선택된 수진자가 없습니다.'
          scrollHeight='240px'
          size='small'
          value={printList}
          scrollable
        >
          <Column field='patNm' header='수진자명' style={{ minWidth: '80px' }} />
          <Column
            field='tstReqDt'
            header='의뢰일자'
            style={{ minWidth: '90px' }}
          />
          <Column
            field='tstReqNo'
            header='의뢰번호'
            style={{ minWidth: '100px' }}
          />
          <Column
            field='hospChartNo'
            header='차트번호'
            style={{ minWidth: '90px' }}
          />
          <Column
            body={copiesBodyTemplate}
            header='매수'
            style={{ minWidth: '110px' }}
          />
        </DataTable>

        {/* 그리드 하단: 좌 - 포트 / 우 - 위치 조정 */}
        <div className='flex items-center justify-between gap-4'>
          {/* 좌: 연결 상태 + 연결 버튼 */}
          <div className='flex items-center gap-3'>
            <span
              className={`h-3 w-3 rounded-full ${isConnected ? 'bg-green-500' : 'bg-gray-400'}`}
            />
            <div>
              <div className='text-sm text-gray-700'>
                {isConnected ? '연결됨' : '연결 안 됨'}
              </div>
              {isConnected && portLabel && (
                <div className='text-xs text-gray-400'>{portLabel}</div>
              )}
            </div>
            <Button
              disabled={!isSupported || isConnected}
              label='포트 연결'
              severity='info'
              size='small'
              outlined
              onClick={connect}
            />
            {isConnected && (
              <Button
                label='연결 해제'
                severity='secondary'
                size='small'
                outlined
                onClick={disconnect}
              />
            )}
          </div>

          {/* 우: 위치 조정 */}
          <div>
            <div className='mb-2 text-sm font-medium text-gray-700'>위치 조정 (dot)</div>
            <div className='flex items-center gap-3'>
              <span className='text-sm text-gray-600'>X</span>
              <InputNumber
                max={100}
                min={-100}
                showButtons
                value={xOffset}
                inputStyle={{ width: '60px', textAlign: 'center' }}
                onValueChange={e => handleXChange(e.value ?? 0)}
              />
              <span className='text-sm text-gray-600'>Y</span>
              <InputNumber
                max={100}
                min={-100}
                showButtons
                value={yOffset}
                inputStyle={{ width: '60px', textAlign: 'center' }}
                onValueChange={e => handleYChange(e.value ?? 0)}
              />
            </div>
          </div>
        </div>
      </TwDlgBodyInner>
    </Dialog>
  )
}
