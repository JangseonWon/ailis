import { TemplateResponse } from '@/core/dto/system/template.dto'
import businessCodeService from '@/core/services/system/businessCode.service'
import templateService from '@/core/services/system/template.service'
import smsService, { SmsSendFile } from '@/core/services/tst/sms.service'
import { ApiDataTable, ApiDataTableSWR } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useFileUpload } from '@hooks/shared/useFileUpload'
import useSystemCodeStore from '@store/useSystemCodeStore'
import {
  PHNO_MAX_LENGTH,
  formatPhno,
  isValidPhno,
  normalizePhno,
} from '@utils/phone.util'
import {
  type FieldResolvers,
  substituteCodeParams,
  substituteCodePreview,
} from '@utils/shared/substitute.utils'
import { SMS_MAX_BYTES, smsByteLength, stripHtml } from '@utils/sms.util'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import React, { useEffect, useRef, useState } from 'react'

interface SmsRow {
  [key: string]: any
  _rowId: string
  tstReqDt: string
  tstReqNo: string
  patNm: string
  patBday: string
  hospChartNo: string
  directAcctNm: string
  phno: string
  custCd: string
  custNm: string
  content: string
  files: SmsFileItem[]
}

export const CALLBACK_NUM = '0312809900'

type SmsFileItem = SmsSendFile & { rawFile: File }

const SMS_RESOLVERS: FieldResolvers = {
  rdrn: row => {
    const date = String(row.tstReqDt ?? '').replace(/-/g, '')
    const no = String(row.tstReqNo ?? '').padStart(7, '0')
    return `${date}-${no.slice(0, 3)}-${no.slice(3)}`
  },
}

export default function SmsSendDlg() {
  const { isDialogShow, closeDialog, dialogData } = useDialog(
    DialogType.SmsSendDlg
  )
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const { systemCodes, getSystemCodes } = useSystemCodeStore()
  const trcCodes = (systemCodes['TRC'] ?? []).filter(c => c.useYn)

  const [smsRows, setSmsRows] = useState<SmsRow[]>([])
  const [selectedRows, setSelectedRows] = useState<SmsRow[]>([])
  const [isSending, setIsSending] = useState(false)
  const [fileTargetRowId, setFileTargetRowId] = useState<string | null>(null)
  const [commonMsg, setCommonMsg] = useState('')
  const [showPreview, setShowPreview] = useState(false)
  const [previewRowId, setPreviewRowId] = useState<string | null>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)
  const { fileUpload, saveAttachedFile } = useFileUpload()

  const templateParams = { tmplDivCd: 'TT_SS', useYn: true }

  useEffect(() => {
    getSystemCodes(['TRC'])
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isDialogShow])

  useEffect(() => {
    if (!isDialogShow) return

    setFileTargetRowId(null)
    setCommonMsg('')
    setShowPreview(false)
    setPreviewRowId(null)

    const patients: any[] = dialogData?.selectedPatients ?? []
    const applyDefaultTemplate: boolean =
      dialogData?.applyDefaultTemplate ?? false

    const rows: SmsRow[] = patients.map(p => ({
      _rowId: crypto.randomUUID(),
      tstReqDt: p.tstReqDt ?? '',
      tstReqNo: String(p.tstReqNo ?? ''),
      patNm: p.patNm ?? '',
      patBday: p.patBday ?? '',
      hospChartNo: p.hospChartNo ?? '',
      directAcctNm: p.directAcctNm ?? '',
      phno: '',
      custCd: p.custCd ?? '',
      custNm: p.custNm ?? '',
      content: '',
      files: [],
    }))
    setSmsRows(rows)
    setSelectedRows(rows)

    // 거래처 폰번호 일괄 조회
    const custCdList = [...new Set(rows.map(r => r.custCd).filter(Boolean))]
    if (custCdList.length > 0) {
      smsService
        .getCustContactPhno(custCdList)
        .then(res => {
          const phnoMap: Record<string, string> = {}
          ;(res.data ?? []).forEach(
            (item: { custCd: string; phno: string }) => {
              phnoMap[item.custCd] = item.phno ?? ''
            }
          )
          setSmsRows(prev =>
            prev.map(r => ({
              ...r,
              phno: formatPhno(phnoMap[r.custCd] ?? r.phno),
            }))
          )
          setSelectedRows(prev =>
            prev.map(r => ({
              ...r,
              phno: formatPhno(phnoMap[r.custCd] ?? r.phno),
            }))
          )
        })
        .catch(() => {
          // phno 조회 실패 시 빈값 유지
        })
    }

    // TMPLMGMT 기본 템플릿 자동 적용
    if (applyDefaultTemplate) {
      Promise.all([
        businessCodeService.getBzValByCateCd('TMPLMGMT'),
        templateService.getTemplates({
          tmplDivCd: 'TT_SS',
          useYn: true,
          size: 1000,
        } as any),
      ])
        .then(([bzValRes, tmplRes]) => {
          const bzVals = bzValRes.data ?? []
          const templates: TemplateResponse[] = tmplRes.data?.content ?? []

          const custCds = new Set(rows.map(r => r.custCd).filter(Boolean))
          const specific =
            custCds.size === 1
              ? bzVals.find(
                  bv =>
                    bv.itemVal01 === 'TT_SS' &&
                    bv.itemVal04 === [...custCds][0] &&
                    bv.useYn
                )
              : undefined
          const fallback = bzVals.find(
            bv => bv.itemVal01 === 'TT_SS' && !bv.itemVal04 && bv.useYn
          )
          const matched = specific ?? fallback
          const template = templates.find(
            t => t.tmplId === Number(matched?.itemVal02)
          )
          if (template) setCommonMsg(stripHtml(template.tmplCont))
        })
        .catch(() => {
          // 조회 실패 시 빈칸 유지
        })
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isDialogShow])

  const handlePhnoChange = (rowId: string, value: string) => {
    const phno = formatPhno(value)
    const patch = (rows: SmsRow[]) =>
      rows.map(r => (r._rowId === rowId ? { ...r, phno } : r))
    setSmsRows(patch)
    setSelectedRows(patch)
  }

  const applyCommonMsg = (text: string) => {
    setCommonMsg(text)
  }

  const buildContent = (row: SmsRow) =>
    substituteCodeParams(commonMsg, row, trcCodes, SMS_RESOLVERS)

  const attachedRowCount = smsRows.filter(r => r.files.length > 0).length

  const previewRow =
    smsRows.find(r => r._rowId === previewRowId) ??
    selectedRows[0] ??
    smsRows[0] ??
    null

  const handleTemplateDoubleClick = (template: TemplateResponse) => {
    const plainText = stripHtml(template.tmplCont)
    applyCommonMsg(commonMsg ? `${commonMsg}\n${plainText}` : plainText)
  }

  const getImageSize = (
    file: File
  ): Promise<{ width: number; height: number }> =>
    new Promise((resolve, reject) => {
      const url = URL.createObjectURL(file)
      const img = new Image()
      img.onload = () => {
        URL.revokeObjectURL(url)
        resolve({ width: img.naturalWidth, height: img.naturalHeight })
      }
      img.onerror = () => {
        URL.revokeObjectURL(url)
        reject(new Error(file.name))
      }
      img.src = url
    })

  const readFileAsBase64 = (file: File): Promise<string> =>
    new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = () => resolve(String(reader.result).split(',')[1] ?? '')
      reader.onerror = reject
      reader.readAsDataURL(file)
    })

  const handleFilesSelected = async (
    e: React.ChangeEvent<HTMLInputElement>
  ) => {
    const selected = Array.from(e.target.files ?? [])
    e.target.value = ''
    const rowId = fileTargetRowId
    setFileTargetRowId(null)
    if (selected.length === 0 || !rowId) return
    const current = smsRows.find(r => r._rowId === rowId)?.files ?? []

    const invalid = selected.find(f => !/\.jpe?g$/i.test(f.name))
    if (invalid) {
      openAlert('알림', 'JPG 이미지만 첨부할 수 있습니다.')
      return
    }
    if (current.length + selected.length > 3) {
      openAlert('알림', '이미지는 최대 3개까지 첨부할 수 있습니다.')
      return
    }
    const totalSize =
      selected.reduce((sum, f) => sum + f.size, 0) +
      current.reduce((sum, f) => sum + f.file.length * 0.75, 0)
    if (totalSize > 1024 * 1024) {
      openAlert('알림', '이미지 전체 용량은 1MB 이하여야 합니다.')
      return
    }

    for (const f of selected) {
      let width = 0
      let height = 0
      try {
        ;({ width, height } = await getImageSize(f))
      } catch {
        openAlert('알림', `${f.name} 파일을 이미지로 읽을 수 없습니다.`)
        return
      }
      if (width < 500 || width > 1500 || height < 250 || height > 1440) {
        openAlert(
          '알림',
          `${f.name}의 해상도(${width}×${height})가 규격에 맞지 않습니다.\n가로 500~1500px, 세로 250~1440px 이미지만 첨부할 수 있습니다.`
        )
        return
      }
    }

    const encoded = await Promise.all(
      selected.map(async f => ({
        file: await readFileAsBase64(f),
        fileName: f.name,
        fileNo: '',
        rawFile: f,
      }))
    )
    const merged = [...current, ...encoded].map((f, i) => ({
      ...f,
      fileNo: String(i + 1),
    }))
    applyRowFiles(rowId, merged)
  }

  const applyRowFiles = (rowId: string, files: SmsFileItem[]) => {
    const patch = (rows: SmsRow[]) =>
      rows.map(r => (r._rowId === rowId ? { ...r, files } : r))
    setSmsRows(patch)
    setSelectedRows(patch)
  }

  const openFilePicker = (rowId: string) => {
    setFileTargetRowId(rowId)
    fileInputRef.current?.click()
  }

  const handleRowFilesClear = (rowId: string) => {
    applyRowFiles(rowId, [])
  }

  const handleSend = async () => {
    if (!commonMsg.trim()) {
      openAlert('알림', '메시지 내용을 입력하세요.')
      return
    }
    if (selectedRows.length === 0) {
      openAlert('알림', '발송할 의뢰를 선택하세요.')
      return
    }
    const emptyPhnoRows = selectedRows.filter(r => !r.phno.trim())
    if (emptyPhnoRows.length > 0) {
      openAlert(
        '알림',
        `받는번호가 입력되지 않은 건이 있습니다.\n${emptyPhnoRows
          .map(r => `· ${r.patNm || r.tstReqNo}`)
          .join('\n')}`
      )
      return
    }
    const invalidPhnoRows = selectedRows.filter(r => !isValidPhno(r.phno))
    if (invalidPhnoRows.length > 0) {
      openAlert(
        '알림',
        `받는번호 형식이 올바르지 않은 건이 있습니다.\n${invalidPhnoRows
          .map(r => `· ${r.patNm || r.tstReqNo} (${r.phno})`)
          .join('\n')}`
      )
      return
    }
    const unresolvedCodes = Array.from(
      new Set(
        selectedRows.flatMap(
          row => buildContent(row).match(/#[A-Z][A-Z0-9_]*#/g) ?? []
        )
      )
    )
    if (unresolvedCodes.length > 0) {
      openAlert(
        '알림',
        trcCodes.length === 0
          ? '치환 정보를 불러오지 못해 발송할 수 없습니다.\n페이지를 새로고침한 후 다시 시도하세요.'
          : `치환되지 않은 코드가 있습니다.\n${unresolvedCodes.join(
              ', '
            )}\n문구를 확인한 후 다시 시도하세요.`
      )
      return
    }
    const targets = selectedRows

    setIsSending(true)

    const grupIdByRow: Record<string, string> = {}
    try {
      for (const row of targets) {
        const files = row.files
        if (files.length === 0) continue
        let grupId = ''
        for (const item of files) {
          const uploadRes = await fileUpload(item.rawFile, 'SMS')
          const info = uploadRes.data
          const saveRes = await saveAttachedFile(
            item.rawFile,
            info.fileName || info.realFileName,
            'SMS',
            grupId,
            info.filePath,
            info.fileExtension
          )
          grupId = saveRes.data.attachedFileGroupId
        }
        grupIdByRow[row._rowId] = grupId
      }
    } catch {
      openAlert('오류', '첨부 이미지 저장 중 오류가 발생했습니다.')
      setIsSending(false)
      return
    }

    try {
      const results = await Promise.allSettled(
        targets.map(row => {
          const files = row.files
          const atchFileGrupId = grupIdByRow[row._rowId]
          return smsService.sendSms({
            tstReqDt: row.tstReqDt,
            tstReqNo: row.tstReqNo,
            patNm: row.patNm,
            custCd: row.custCd,
            custNm: row.custNm,
            ...(atchFileGrupId && { atchFileGrupId }),
            receiveList: [
              {
                receiveNum: normalizePhno(row.phno),
              },
            ],
            messageInfo: {
              msgKind: 'I' as const,
              content: buildContent(row),
              callbackNum: CALLBACK_NUM,
              ...(files.length > 0
                ? {
                    channel: 'MMS' as const,
                    fileList: files.map((f, i) => ({
                      file: f.file,
                      fileName: `image${i + 1}.jpg`,
                      fileNo: f.fileNo,
                    })),
                  }
                : smsByteLength(buildContent(row)) > SMS_MAX_BYTES && {
                    channel: 'LMS' as const,
                  }),
            },
          })
        })
      )
      const failedRows = targets.filter(
        (_, i) => results[i].status === 'rejected'
      )
      if (failedRows.length === 0) {
        openAlert('알림', `${targets.length}건 발송 완료되었습니다.`)
        closeDialog()
        return
      }
      setSelectedRows(failedRows)
      openAlert(
        '오류',
        `${targets.length - failedRows.length}건 발송 완료, ${
          failedRows.length
        }건 발송 실패했습니다.\n${failedRows
          .map(r => `· ${r.patNm || r.tstReqNo}`)
          .join('\n')}\n실패한 건만 선택되어 있습니다. 확인 후 다시 발송하세요.`
      )
    } catch {
      openAlert('오류', 'SMS 발송 중 오류가 발생했습니다.')
    } finally {
      setIsSending(false)
    }
  }

  const leftColumns: ColumnProps[] = [
    { selectionMode: 'multiple', style: { width: '40px' } },
    { header: '의뢰일자', field: 'tstReqDt', style: { width: '100px' } },
    { header: '의뢰번호', field: 'tstReqNo', style: { width: '90px' } },
    { header: '수진자명', field: 'patNm', style: { width: '100px' } },
    { header: '생년월일', field: 'patBday', style: { width: '100px' } },
    { header: '차트번호', field: 'hospChartNo', style: { width: '100px' } },
    { header: '직접거래처', field: 'directAcctNm', style: { width: '140px' } },
    { header: '재수탁거래처', field: 'custNm', style: { width: '140px' } },
    {
      header: '받는번호',
      field: 'phno',
      style: { width: '130px' },
      body: (rowData: SmsRow) => (
        <InputText
          className={
            rowData.phno && !isValidPhno(rowData.phno) ? 'p-invalid' : ''
          }
          value={rowData.phno}
          maxLength={PHNO_MAX_LENGTH}
          style={{ width: '100%' }}
          onChange={e => handlePhnoChange(rowData._rowId, e.target.value)}
        />
      ),
    },
    {
      header: '사진첨부',
      field: '_atchCol',
      style: { width: '200px' },
      body: (rowData: SmsRow) => {
        const files = rowData.files ?? []
        return (
          <div className='flex items-center gap-1'>
            <Button
              className='shrink-0 whitespace-nowrap'
              label='첨부'
              severity='secondary'
              size='small'
              outlined
              onClick={() => openFilePicker(rowData._rowId)}
            />
            {files.length > 0 && (
              <>
                <span
                  className='min-w-0 truncate text-sm'
                  title={files.map(f => f.fileName).join(', ')}
                >
                  {files[0].fileName}
                  {files.length > 1 ? ` +${files.length - 1}` : ''}
                </span>
                <button
                  className='shrink-0'
                  type='button'
                  onClick={() => handleRowFilesClear(rowData._rowId)}
                >
                  ✕
                </button>
              </>
            )}
          </div>
        )
      },
    },
  ]

  const rightColumns: ColumnProps[] = [
    { header: '코드', field: 'tmplId', style: { width: '60px' } },
    { header: '템플릿명', field: 'tmplTitle', style: { minWidth: '100px' } },
    {
      header: '내용 미리보기',
      field: 'tmplCont',
      style: { minWidth: '150px' },
      body: (rowData: TemplateResponse) => {
        const plain = stripHtml(rowData.tmplCont)
        const preview = substituteCodePreview(plain, trcCodes)
        return (
          <span title={preview}>
            {preview.length > 40 ? `${preview.slice(0, 40)}…` : preview}
          </span>
        )
      },
    },
  ]

  const footerTemplate = (
    <div className='flex w-full items-center justify-end gap-2 border-t border-gray-200 px-8 py-4'>
      <Button
        label='발송'
        severity='success'
        size='large'
        loading={isSending}
        disabled={isSending}
        onClick={handleSend}
      />
      <Button
        label='닫기'
        severity='secondary'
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
      header='SMS 발송'
      style={{ width: '95vw', maxWidth: '1700px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        {/* 상단: 수신자(의뢰) 목록 */}
        <ApiDataTable
          apiData={smsRows}
          columns={leftColumns}
          dataKey='_rowId'
          title='의뢰 목록'
          selection={selectedRows}
          selectionMode='checkbox'
          isPaginator
          rows={5}
          isHideTotal={false}
          onRowClick={(e: any) => {
            setPreviewRowId((e.data as SmsRow)._rowId)
            setShowPreview(true)
          }}
          onSelectionChange={(e: any) => setSelectedRows(e.value)}
        />

        {/* 하단: 메시지 입력 + 템플릿 목록 */}
        <div className='mt-4 grid grid-cols-[60%_1fr] gap-8'>
          <div className='flex flex-col gap-1'>
            <div className='flex items-center justify-between'>
              <span className='font-semibold'>메시지 입력</span>
              <span className='text-sm text-gray-500'>
                {smsByteLength(commonMsg)} / {SMS_MAX_BYTES} bytes
                {attachedRowCount > 0
                  ? ` · 첨부 ${attachedRowCount}건은 MMS로 발송`
                  : smsByteLength(commonMsg) > SMS_MAX_BYTES
                    ? ' · LMS로 발송'
                    : ''}
              </span>
            </div>
            <InputTextarea
              value={commonMsg}
              rows={8}
              placeholder='선택한 수신자에게 보낼 문구를 입력하세요. 템플릿을 더블클릭하면 여기에 삽입됩니다.'
              onChange={e => applyCommonMsg(e.target.value)}
            />
            <input
              ref={fileInputRef}
              accept='.jpg,.jpeg'
              className='hidden'
              multiple
              type='file'
              onChange={handleFilesSelected}
            />
            {previewRow && commonMsg && (
              <div>
                <button
                  className='text-sm text-gray-600 underline hover:text-gray-800'
                  type='button'
                  onClick={() => setShowPreview(v => !v)}
                >
                  {showPreview ? '▾' : '▸'} 발송 문구 미리보기 (
                  {previewRow.patNm} 기준)
                </button>
                {showPreview && (
                  <div className='mt-1 whitespace-pre-wrap rounded border border-gray-200 bg-gray-50 p-2 text-sm'>
                    {buildContent(previewRow)}
                  </div>
                )}
              </div>
            )}
          </div>

          <ApiDataTableSWR
            api={templateService.getTemplates}
            params={templateParams}
            columns={rightColumns}
            dataKey='tmplId'
            title='SMS 템플릿'
            isPaginator
            rows={5}
            isHideTotal={false}
            onRowDoubleClick={(e: any) =>
              handleTemplateDoubleClick(e.data as TemplateResponse)
            }
          />
        </div>
      </TwDlgBodyInner>
    </Dialog>
  )
}
