import iconAsterisk from '@/assets/images/icon_asterisk.svg'
import {
  ContentTitle,
  FormDate,
  FormField,
  FormInput,
  FormList,
  FormRadio,
  FormSelect,
  FormTextarea,
  PageContent,
  PageFooter,
  PageHeader,
  PageTitle,
  TestLisSearchDlg,
} from '@/components'
import { Button } from 'primereact/button'
import { Tooltip } from 'primereact/tooltip'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import type { RadioButtonChangeEvent } from 'primereact/radiobutton'
import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useTestRequestFormEn } from '@/hooks/testRequest/useTestRequestFormEn'
import type { AdditionalInfoRow, TestItemRowEn } from '@/hooks/testRequest/useTestRequestFormEn'

function parseOptionsFromRegex(dataFormat?: string | null): string[] {
  if (!dataFormat) return []
  const match = dataFormat.match(/\(([^)]+)\)/)
  if (!match) return []
  return match[1].split('|').map((s) => s.trim())
}

const placeholderCache = new Map<string, string | undefined>()

type TFunc = (key: string, opts?: Record<string, unknown>) => string

function getPlaceholderFromDataFormat(
  dataFormat: string | null | undefined,
  t: TFunc,
  lang: string,
): string | undefined {
  if (!dataFormat) return undefined
  const cacheKey = `${lang}:${dataFormat}`
  if (placeholderCache.has(cacheKey)) return placeholderCache.get(cacheKey)
  let result: string | undefined
  try {
    const regex = new RegExp(dataFormat)
    const maxLenMatch = dataFormat.match(/^\^?\.\{0,(\d+)\}\$?$/)
    if (maxLenMatch) {
      result = t('placeholder.maxChars', { n: maxLenMatch[1] })
      placeholderCache.set(cacheKey, result)
      return result
    }
    if (regex.test('abc') || regex.test('ABC') || regex.test('가나다')) {
      placeholderCache.set(cacheKey, undefined)
      return undefined
    }
    const acceptsDecimal = regex.test('1.5') || regex.test('0.1')
    let min: number | null = null
    let max: number | null = null
    for (let i = 0; i <= 9999; i++) {
      if (regex.test(String(i))) {
        if (min === null) min = i
        max = i
      }
    }
    const bounded = min !== null && max !== null && max < 9999
    if (bounded)
      result = t(acceptsDecimal ? 'placeholder.numberRangeDecimal' : 'placeholder.numberRange', {
        min,
        max,
      })
    else if (acceptsDecimal) result = t('placeholder.numberDecimal')
    else if (min !== null) result = t('placeholder.number')
  } catch {}
  placeholderCache.set(cacheKey, result)
  return result
}

function renderAddonInput(
  item: AdditionalInfoRow,
  value: string,
  onChange: (refCd: string, val: string) => void,
  lang: string,
  t: TFunc,
) {
  const handleChange = (val: string) => onChange(item.refCd, val)

  switch (item.refType) {
    case 'TA_SB':
    case 'TA_10': {
      const opts = parseOptionsFromRegex(item.dataFormat).map((v) => ({ label: v, value: v }))
      return <FormSelect onChange={(e) => handleChange(e.value)} options={opts} value={value} />
    }
    case 'TA_RB': {
      const radioItems = parseOptionsFromRegex(item.dataFormat).map((v) => ({ name: v, key: v }))
      return (
        <FormRadio
          name={item.refCd}
          onChange={(e: RadioButtonChangeEvent) => handleChange(e.value)}
          radioItems={radioItems}
          value={value}
        />
      )
    }
    case 'TA_50': {
      const yesNo = [
        { name: 'Yes', key: 'Y' },
        { name: 'No', key: 'N' },
      ]
      return (
        <FormRadio
          name={item.refCd}
          onChange={(e: RadioButtonChangeEvent) => handleChange(e.value)}
          radioItems={yesNo}
          value={value}
        />
      )
    }
    case 'TA_40':
      return (
        <FormInput
          inputClassName='placeholder:text-xs'
          keyfilter='int'
          onChange={(e) => handleChange(e.target.value)}
          placeholder={getPlaceholderFromDataFormat(item.dataFormat, t, lang)}
          value={value}
        />
      )
    case 'TA_30':
      return (
        <FormInput
          inputClassName='placeholder:text-xs'
          keyfilter='num'
          onChange={(e) => handleChange(e.target.value)}
          placeholder={getPlaceholderFromDataFormat(item.dataFormat, t, lang)}
          value={value}
        />
      )
    case 'TA_IB':
    case 'TA_TB':
    case 'TA_20':
    default:
      return (
        <FormInput
          inputClassName='placeholder:text-xs'
          onChange={(e) => handleChange(e.target.value)}
          placeholder={getPlaceholderFromDataFormat(item.dataFormat, t, lang)}
          value={value}
        />
      )
  }
}

const AddonInputRow = React.memo(function AddonInputRow({
  item,
  value,
  onChange,
  lang,
  t,
  isRequired,
}: {
  item: AdditionalInfoRow
  value: string
  onChange: (refCd: string, val: string) => void
  lang: string
  t: TFunc
  isRequired: boolean
}) {
  return (
    <>
      <div
        className={`cn-field-style ${isRequired ? 'cn-field-style-required' : 'cn-field-style-default'} flex items-center`}
      >
        <div className='cn-label-wrap'>
          <span className='cn-label text-xs'>{item.refEngNm ?? item.refNm}</span>
        </div>
      </div>
      <div className='flex items-center'>{renderAddonInput(item, value, onChange, lang, t)}</div>
    </>
  )
})

export default function TestRequestFormEn() {
  const { t, i18n } = useTranslation('page/TestRequestForm')
  const navigate = useNavigate()

  const {
    isEditMode,
    tstReqStatCd,
    user,
    carrierOptions,
    patNm,
    setPatNm,
    hospChartNo,
    setHospChartNo,
    patBday,
    setPatBday,
    patGenderCd,
    setPatGenderCd,
    spcmTakeDt,
    setSpcmTakeDt,
    spcmCnt,
    setSpcmCnt,
    mediSbjtNm,
    setMediSbjtNm,
    sikRoom,
    setSikRoom,
    drNm,
    setDrNm,
    remark,
    setRemark,
    testItems,
    selectedTestItems,
    setSelectedTestItems,
    dlgVisible,
    setDlgVisible,
    handleSelectTestItems,
    handleDeleteTestItems,
    handleUpdateSpecimen,
    handleUpdateTestItem,
    handleBulkApplyAwb,
    handleSave,
    addOnItems,
    addOnItemsValues,
    setAddOnItemsValues,
    limsRequiredColumns,
  } = useTestRequestFormEn()

  const canSave = !isEditMode || tstReqStatCd === 'RQST_W'

  // Order List Carrier/AWB 일괄 입력 상태
  const [bulkCarrier, setBulkCarrier] = useState('')
  const [bulkAwbNo, setBulkAwbNo] = useState('')

  useEffect(() => {
    if (carrierOptions.length > 0 && !bulkCarrier) {
      setBulkCarrier(carrierOptions[0].value)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [carrierOptions])

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
      </PageHeader>
      <PageContent className='space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex items-center gap-6 border-b border-gray-110 px-[30px] py-5'>
            <span className='text-lg font-normal text-gray-10'>{t('hospitalName')}</span>
            <FormInput className='max-w-[400px]' readOnly value={user?.custNm ?? ''} />
          </div>
          <div className='px-[30px] py-[15px] [&_.cn-label-wrap]:min-w-[190px]'>
            <FormList col={4}>
              <FormField className='gap-x-2' label={t('form.patientInfo')} styleType='required'>
                <FormInput value={patNm} onChange={(e) => setPatNm(e.target.value)} />
              </FormField>
              <FormField className='gap-x-2' label={t('form.chartNo')} styleType='required'>
                <FormInput value={hospChartNo} onChange={(e) => setHospChartNo(e.target.value)} />
              </FormField>
              <FormField className='gap-x-2' label={t('form.birthDate')} styleType='required'>
                <FormDate value={patBday} onChange={(e) => setPatBday(e.value as Date | null)} />
              </FormField>
              <FormField className='gap-x-2' label={t('form.gender')} styleType='required'>
                <FormSelect
                  options={[
                    { label: t('gender.male'), value: 'M' },
                    { label: t('gender.female'), value: 'F' },
                  ]}
                  value={patGenderCd}
                  onChange={(e) => setPatGenderCd(e.value)}
                />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='gap-x-2' label={t('form.collectionDate')} styleType='required'>
                <FormDate
                  value={spcmTakeDt}
                  onChange={(e) => setSpcmTakeDt(e.value as Date | null)}
                />
              </FormField>
              <FormField className='gap-x-2' label={t('form.specimenQty')} styleType='required'>
                <FormInput
                  keyfilter='int'
                  value={spcmCnt}
                  onChange={(e) => setSpcmCnt(e.target.value)}
                />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='gap-x-2' label={t('form.department')} styleType='default'>
                <FormInput value={mediSbjtNm} onChange={(e) => setMediSbjtNm(e.target.value)} />
              </FormField>
              <FormField className='gap-x-2' label={t('form.ward')} styleType='default'>
                <FormInput value={sikRoom} onChange={(e) => setSikRoom(e.target.value)} />
              </FormField>
              <FormField className='gap-x-2' label={t('form.physician')} styleType='default'>
                <FormInput value={drNm} onChange={(e) => setDrNm(e.target.value)} />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField
                className='col-span-4 gap-x-2'
                label={t('form.remarks')}
                styleType='default'
              >
                <FormTextarea rows={3} value={remark} onChange={(e) => setRemark(e.target.value)} />
              </FormField>
            </FormList>
          </div>
        </div>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex gap-[60px] px-[30px] pb-10 pt-[30px]'>
            <div className='flex-1 space-y-2'>
              <div className='flex items-center justify-between'>
                <ContentTitle>
                  <img
                    alt='required'
                    className='mr-0.5 inline-block w-2 align-middle'
                    src={iconAsterisk}
                  />
                  {t('section.orderList')}
                </ContentTitle>
                <div className='flex items-center gap-5'>
                  <div className='flex items-center gap-2.5'>
                    <FormSelect
                      className='min-w-[150px]'
                      optionLabel='label'
                      optionValue='value'
                      options={carrierOptions}
                      value={bulkCarrier}
                      onChange={(e) => setBulkCarrier(e.value)}
                    />
                    <FormInput
                      className='min-w-[200px]'
                      placeholder={t('awbPlaceholder')}
                      value={bulkAwbNo}
                      onChange={(e) => setBulkAwbNo(e.target.value)}
                    />
                    <span
                      className='awb-bulk-btn-wrapper'
                      data-pr-position='top'
                      data-pr-tooltip={!canSave ? t('msg.editOnlyPendingReception') : undefined}
                    >
                      <Tooltip target='.awb-bulk-btn-wrapper' />
                      <Button
                        disabled={
                          !canSave ||
                          selectedTestItems.length === 0 ||
                          !bulkCarrier ||
                          !bulkAwbNo.trim()
                        }
                        icon='pi pi-plus'
                        severity='secondary'
                        onClick={() => handleBulkApplyAwb(bulkCarrier, bulkAwbNo)}
                      />
                    </span>
                  </div>
                  <div className='flex items-center gap-2.5 border-l border-gray-110 pl-5'>
                    <Button severity='danger' onClick={handleDeleteTestItems}>
                      {t('btn.delete')}
                    </Button>
                    <Button severity='secondary' onClick={() => setDlgVisible(true)}>
                      {t('btn.register')}
                    </Button>
                  </div>
                </div>
              </div>
              <DataTable
                dataKey='id'
                editMode='cell'
                onSelectionChange={(e) => setSelectedTestItems(e.value as TestItemRowEn[])}
                scrollHeight='400px'
                scrollable
                selection={selectedTestItems}
                selectionMode='multiple'
                value={testItems}
              >
                <Column selectionMode='multiple' style={{ width: '40px' }} />
                <Column field='tstCd' header={t('col.testCode')} style={{ maxWidth: '80px' }} />
                <Column
                  bodyStyle={{ textAlign: 'left' }}
                  field='tstNm'
                  header={t('col.testName')}
                  style={{ maxWidth: '500px' }}
                />
                <Column
                  field='spcmCd'
                  header={t('col.specimenCode')}
                  style={{ maxWidth: '80px' }}
                />
                <Column
                  field='spcmNm'
                  header={t('col.specimenName')}
                  style={{ maxWidth: '200px' }}
                  editor={(options) => {
                    const row = options.rowData as TestItemRowEn
                    if (row.specimens.length <= 1) return <span>{options.value}</span>
                    return (
                      <FormSelect
                        className='mx-auto'
                        options={row.specimens.map((s) => ({ label: s.spcmNm, value: s.spcmCd }))}
                        value={row.spcmCd}
                        onChange={(e) => {
                          const selected = row.specimens.find((s) => s.spcmCd === e.value)
                          options.editorCallback?.(selected?.spcmNm ?? '')
                          handleUpdateSpecimen(row.tstCd, e.value, selected?.spcmNm ?? '')
                        }}
                        onKeyDown={(e) => e.stopPropagation()}
                      />
                    )
                  }}
                />
                <Column
                  field='awbCom'
                  header={t('col.carrier')}
                  style={{ maxWidth: '150px' }}
                  body={(rowData: TestItemRowEn) => {
                    const option = carrierOptions.find((o) => o.value === rowData.awbCom)
                    return <span>{option?.label ?? rowData.awbCom}</span>
                  }}
                  editor={(options) => (
                    <FormSelect
                      className='mx-auto'
                      options={[{ label: '', value: '' }, ...carrierOptions]}
                      value={options.value}
                      onChange={(e) => {
                        options.editorCallback?.(e.value)
                        handleUpdateTestItem(
                          (options.rowData as TestItemRowEn).tstCd,
                          'awbCom',
                          e.value,
                        )
                      }}
                      onKeyDown={(e) => e.stopPropagation()}
                    />
                  )}
                />
                <Column
                  field='awbNo'
                  header={t('col.awbNo')}
                  style={{ maxWidth: '160px' }}
                  editor={(options) => (
                    <FormInput
                      className='mx-auto max-w-[140px]'
                      value={options.value}
                      onChange={(e) => {
                        options.editorCallback?.(e.target.value)
                        handleUpdateTestItem(
                          (options.rowData as TestItemRowEn).tstCd,
                          'awbNo',
                          e.target.value,
                        )
                      }}
                      onKeyDown={(e) => e.stopPropagation()}
                    />
                  )}
                />
              </DataTable>
            </div>
            <div className='flex-1 space-y-2'>
              <ContentTitle>{t('section.additionalInfo')}</ContentTitle>
              <div className='max-h-[400px] overflow-y-auto pt-[15px]'>
                {addOnItems.length > 0 && (
                  <div className='grid grid-cols-[10fr_3fr_10fr_3fr] items-center gap-x-2 gap-y-1'>
                    {addOnItems.map((item) => (
                      <AddonInputRow
                        key={item.refCd}
                        isRequired={
                          limsRequiredColumns.has(`refItems(${item.refCd})`) ||
                          (limsRequiredColumns.size === 0 && item.estlYn)
                        }
                        item={item}
                        lang={i18n.language}
                        onChange={(refCd, val) =>
                          setAddOnItemsValues((prev) => ({ ...prev, [refCd]: val }))
                        }
                        t={t}
                        value={addOnItemsValues[item.refCd] ?? ''}
                      />
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/TestRequest')}>
          {t('btn.cancel')}
        </Button>
        <span
          className='save-btn-wrapper'
          data-pr-tooltip={!canSave ? t('msg.editOnlyPendingReception') : undefined}
          data-pr-position='top'
        >
          <Tooltip target='.save-btn-wrapper' />
          <Button disabled={!canSave} size='large' onClick={handleSave}>
            {t('btn.save')}
          </Button>
        </span>
      </PageFooter>

      <TestLisSearchDlg
        visible={dlgVisible}
        setVisible={setDlgVisible}
        onSelect={handleSelectTestItems}
      />
    </>
  )
}
