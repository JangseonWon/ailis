import { Button } from 'primereact/button'
import {
  ApiDataTable,
  FormDate,
  FormField,
  FormInput,
  FormSelect,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import { type ColumnProps } from 'primereact/column'
import { classNames } from 'primereact/utils'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useCallback, useEffect, useMemo, useState } from 'react'
import useTestRequestEn, { type SummaryKey } from '@/hooks/testRequest/useTestRequestEn'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import type { TstItemListResponse } from '@/core/dto/testRequest.dto'
import testRequestService from '@/core/services/testRequest.service'
import useDialog from '@/hooks/shared/useDialog'
import { DialogType } from '@/core/enums/common.enums'
import BarcodePrintDlg from '@/components/dialog/BarcodePrintDlg'

export default function TestRequestEn() {
  const { t } = useTranslation('page/TestRequest')
  const navigate = useNavigate()
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const {
    values,
    dataList,
    totalElements,
    summary,
    activeSummaryKey,
    selectedItems,
    setSelectedItems,
    handleChange,
    handleSubmit,
    handleSummaryClick,
    handleReset,
    handleDelete,
  } = useTestRequestEn()

  const systemCodeArgs = useMemo(() => ['FDCD'], [])
  const { useCodeOptions } = useSystemCode(systemCodeArgs)
  const fdcdOptions = useCodeOptions('FDCD')
  const rqstOptions = useMemo(
    () =>
      [
        'RQST_LM',
        'RQST_S',
        'RQST_I',
        'RQST_A',
        'RQST_C',
        'RQST_M',
        'RQST_R',
        'RQST_F',
        'RQST_IC',
        'RQST_T',
        'RQST_E',
        'RQST_H',
        'RQST_N',
        'RQST_W',
      ].map((key) => ({ label: t(`status.${key}`), value: key })),
    [t],
  )
  const [selectedCarrier, setSelectedCarrier] = useState<string>('')
  const [awbNo, setAwbNo] = useState<string>('')
  const [barcodeDlgVisible, setBarcodeDlgVisible] = useState(false)

  useEffect(() => {
    if (fdcdOptions.length > 0 && !selectedCarrier) {
      setSelectedCarrier(fdcdOptions[0].value)
    }
  }, [fdcdOptions])

  const handleConfirm = useCallback(async () => {
    if (selectedItems.length === 0) return
    const grouped = selectedItems.reduce<Record<string, TstItemListResponse[]>>((acc, row) => {
      ;(acc[row.patientId] ??= []).push(row)
      return acc
    }, {})
    await Promise.all(
      Object.entries(grouped).map(([patientId, rows]) =>
        testRequestService.confirmTstRequest(patientId, {
          tstItems: rows.map((r) => ({
            tstItemId: r.tstItemId,
            tstCd: r.tstCd,
            spcmCd: r.spcmCd || undefined,
            awbCom: selectedCarrier || undefined,
            awbNo: awbNo || undefined,
          })),
        }),
      ),
    )
    setSelectedItems([])
    handleSubmit()
  }, [selectedItems, selectedCarrier, awbNo, handleSubmit])

  const columns = [
    {
      selectionMode: 'multiple',
      style: { width: '80px' },
    },
    {
      header: t('col.requestDate'),
      field: 'tstReqDt',
      style: { maxWidth: '140px' },
    },
    {
      header: t('col.requestNo'),
      field: 'tstReqNo',
      style: { maxWidth: '80px' },
    },
    {
      header: t('col.patientName'),
      field: 'patNm',
      style: { maxWidth: '100px' },
    },
    {
      header: t('col.testCode'),
      field: 'tstCd',
      style: { maxWidth: '120px' },
    },
    {
      header: t('col.testName'),
      field: 'tstNm',
      style: { maxWidth: '200px' },
    },
    {
      header: t('col.specimenCode'),
      field: 'spcmCd',
      style: { maxWidth: '120px' },
    },
    {
      header: t('col.specimenName'),
      field: 'spcmNm',
      style: { maxWidth: '140px' },
    },
    {
      header: t('col.carrier'),
      field: 'awbCom',
      style: { maxWidth: '140px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        return fdcdOptions.find((opt) => opt.value === value)?.label ?? value
      },
    },
    {
      header: t('col.awbNo'),
      field: 'awbNo',
      style: { maxWidth: '140px' },
    },
    {
      header: t('col.birthDate'),
      field: 'patBday',
      style: { maxWidth: '140px' },
    },
    {
      header: t('col.receiptStatus'),
      field: 'tstReqStatCd',
      style: { maxWidth: '140px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        const label = t(`status.${value}`, { defaultValue: value })
        const colorMap: Record<string, string> = {
          RQST_W: 'bg-gray-130 text-gray-50',
          RQST_S: 'bg-blue-140 text-blue-70',
          RQST_A: 'bg-amber-100 text-amber-700',
          RQST_M: 'bg-amber-100 text-amber-700',
          RQST_R: 'bg-amber-100 text-amber-700',
          RQST_LM: 'bg-amber-100 text-amber-700',
          RQST_F: 'bg-green-140 text-green-30',
          RQST_C: 'bg-red-140 text-red-30',
          RQST_I: 'bg-pink-100 text-pink-700',
          RQST_T: 'bg-pink-100 text-pink-700',
          RQST_N: 'bg-pink-100 text-pink-700',
          RQST_H: 'bg-pink-100 text-pink-700',
          RQST_E: 'bg-pink-100 text-pink-700',
          RQST_IC: 'bg-pink-100 text-pink-700',
        }
        const colorClass = colorMap[value] ?? 'bg-gray-130 text-gray-50'
        return (
          <div className='flex items-center justify-center'>
            <span
              className={classNames('rounded-full px-4 py-[9px] text-xs font-semibold', colorClass)}
            >
              {label}
            </span>
          </div>
        )
      },
    },
  ] as ColumnProps[]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <PageSearch>
          <div className='flex flex-wrap gap-6'>
            <FormField label={t('search.receiptDate')} className='gap-x-2'>
              <div className='flex items-center gap-1'>
                <FormDate
                  className='w-[150px]'
                  name='startTstReqDt'
                  value={values.startTstReqDt ? new Date(values.startTstReqDt) : null}
                  onChange={handleChange}
                />
                ~
                <FormDate
                  className='w-[150px]'
                  name='endTstReqDt'
                  value={values.endTstReqDt ? new Date(values.endTstReqDt) : null}
                  onChange={handleChange}
                />
              </div>
            </FormField>
            <FormField label={t('search.patientName')} className='gap-x-2'>
              <FormInput
                className='w-[200px]'
                name='patNm'
                value={values.patNm}
                onChange={handleChange}
              />
            </FormField>
            <FormField label={t('search.receiptStatus')} className='gap-x-2'>
              <FormSelect
                className='w-[200px]'
                name='tstReqStatCd'
                value={values.tstReqStatCd}
                options={rqstOptions}
                optionLabel='label'
                optionValue='value'
                onChange={handleChange}
                showClear={!!values.tstReqStatCd}
              />
            </FormField>
            <SearchBtns onSearch={handleSubmit} onReset={handleReset} />
          </div>
        </PageSearch>
      </PageHeader>
      <PageContent>
        <div className='rounded-lg border-gray-130 bg-white pb-5'>
          <div className='px-[30px] pb-5 pt-[30px]'>
            <div className='flex h-[110px] rounded-lg border border-gray-60 shadow-[0_0_4px_rgba(0,0,0,0.25)]'>
              {(
                [
                  { key: 'total', num: summary.total },
                  { key: 'pendingApproval', num: summary.pendingApproval },
                  { key: 'approval', num: summary.approval },
                  { key: 'inProgress', num: summary.inProgress },
                  { key: 'completed', num: summary.completed },
                ] as { key: SummaryKey; num: number }[]
              ).map((item, index) => {
                const isActive = item.key !== 'total' && activeSummaryKey === item.key
                return (
                  <div
                    key={item.key}
                    onClick={() => handleSummaryClick(item.key)}
                    className={classNames(
                      'flex flex-1 cursor-pointer flex-col items-center justify-center gap-2.5 border-r border-gray-110 transition-colors last:border-r-0',
                      isActive ? 'bg-blue-50/10' : 'hover:bg-gray-150/50',
                    )}
                  >
                    <span
                      className={classNames(
                        index === 0 ? 'text-blue-70' : 'text-gray-60',
                        isActive && 'font-semibold',
                      )}
                    >
                      {t(`summary.${item.key}`)}
                    </span>
                    <span
                      className={classNames(
                        'text-[28px] leading-[36px]',
                        isActive ? 'text-blue-70' : 'text-gray-10',
                      )}
                    >
                      {item.num.toLocaleString()}
                    </span>
                  </div>
                )
              })}
            </div>
          </div>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-end justify-between'>
              <div className='text-sm text-gray-70'>
                <span>
                  {totalElements.toLocaleString()} {t('unit.count')}
                </span>
              </div>
              <div className='flex items-center gap-2.5'>
                <FormSelect
                  className='min-w-[150px]'
                  options={fdcdOptions}
                  optionLabel='label'
                  optionValue='value'
                  value={selectedCarrier}
                  onChange={(e) => setSelectedCarrier(e.value)}
                />
                <FormInput
                  className='min-w-[300px]'
                  placeholder={t('awbPlaceholder')}
                  value={awbNo}
                  onChange={(e) => setAwbNo(e.target.value)}
                />
                <Button
                  severity='secondary'
                  size='large'
                  icon='pi pi-plus'
                  // 확정은 Carrier+AWB 둘 다 필수, AWB가 이미 기록된 건은 잠금(수정 불가) 정책
                  disabled={
                    selectedItems.length === 0 ||
                    selectedItems.some((p) => !!p.awbNo) ||
                    !selectedCarrier ||
                    !awbNo.trim()
                  }
                  onClick={() =>
                    openConfirm(t('btn.confirm'), t('msg.confirmRequest'), handleConfirm)
                  }
                />
              </div>
              <div className='flex gap-2.5'>
                <Button
                  severity='danger'
                  disabled={
                    selectedItems.length === 0 ||
                    selectedItems.some((p) => p.tstReqStatCd !== 'RQST_W')
                  }
                  onClick={() =>
                    openConfirm(
                      t('btn.delete'),
                      t('msg.deleteConfirm', { count: selectedItems.length }),
                      async () => {
                        try {
                          await handleDelete()
                        } catch (e: any) {
                          const detail = e?.response?.data?.detail
                          openAlert(t('msg.deleteError'), detail ?? t('msg.deleteErrorDefault'))
                        }
                      },
                    )
                  }
                >
                  {t('btn.delete')}
                </Button>
                <Button severity='secondary' onClick={() => setBarcodeDlgVisible(true)}>
                  {t('barcode.title')}
                </Button>
                <Button severity='secondary' onClick={() => navigate('/TestRequestForm')}>
                  {t('btn.register')}
                </Button>
              </div>
            </div>
            <ApiDataTable
              value={dataList}
              columns={columns}
              selectionMode='checkbox'
              selection={selectedItems}
              onSelectionChange={(e: any) => setSelectedItems(e.value as TstItemListResponse[])}
              onRowClick={(e) => navigate(`/TestRequestForm/${e.data.patientId}`)}
            />
          </div>
        </div>
      </PageContent>
      <BarcodePrintDlg
        visible={barcodeDlgVisible}
        setVisible={setBarcodeDlgVisible}
        items={selectedItems}
      />
    </>
  )
}
