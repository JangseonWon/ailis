import imgNodata from '@/assets/images/img_nodata.png'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Paginator } from 'primereact/paginator'
import { ProgressSpinner } from 'primereact/progressspinner'
import { SelectButton } from 'primereact/selectbutton'
import { classNames } from 'primereact/utils'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import {
  ContentTitle,
  FormField,
  FormFileList,
  FormInput,
  FormSelect,
  FormText,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import { useGeneList } from '@/hooks/testItem/useGeneList'
import { useTestItem, formatDayweek } from '@/hooks/testItem/useTestItem'
import { useTestItemEssentialDoc } from '@/hooks/testItem/useTestItemEssentialDoc'
import { useTestItemGene } from '@/hooks/testItem/useTestItemGene'

type OrgTab = 'genome' | 'labs'

const orgTabs: { id: OrgTab; labelKey: string }[] = [
  { id: 'genome', labelKey: 'orgTab.genome' },
  { id: 'labs', labelKey: 'orgTab.labs' },
]

export default function TestItem() {
  const { t, i18n } = useTranslation('page/TestManual')
  const isEn = i18n.language === 'en'

  const [selectListItem, setSelectListItem] = useState<string | null>(null)
  const [orgTab, setOrgTab] = useState<OrgTab>('genome')
  const [isMore, setIsMore] = useState(false)
  const allLabel = t('filter.all')
  const [selectedLetter, setSelectedLetter] = useState<string>(allLabel)

  const {
    list,
    total,
    first,
    rows,
    onPageChange,
    isLoading,
    isLoaded,
    labsList,
    labsTotal,
    labsFirst,
    onLabsPageChange,
    isLabsLoading,
    isLabsLoaded,
    largeCateOptions,
    mediumCateOptions,
    selectedLargeCd,
    selectedMediumCd,
    selectedKeyword,
    setSelectedKeyword,
    handleLargeCdChange,
    setSelectedMediumCd,
    handleSearchWithKeyword,
    handleReset,
    detail,
    containerImageUrl,
    isDetailLoading,
    getSystemCodeName,
  } = useTestItem(selectListItem, i18n.language)

  const {
    setKeyword: setGeneKeyword,
    genes: geneList,
    total: geneTotal,
    first: geneFirst,
    rows: geneRows,
    onPageChange: geneOnPageChange,
    isLoading: isGeneListLoading,
    isInitialized: isGeneListInitialized,
    expandedGeneCd,
    geneTests,
    geneDiseases,
    testsLoading,
    handleReset: handleGeneReset,
    searchWithKeyword: geneSearchWithKeyword,
    toggleExpand,
  } = useGeneList(true)

  const { genes, isGeneLoading } = useTestItemGene(selectListItem, i18n.language)
  const { docs, handleDownload, handleDownloadAll } = useTestItemEssentialDoc(selectListItem)

  const printRef = useRef<HTMLDivElement>(null)
  const handlePrint = useCallback(() => {
    window.print()
  }, [])

  const geneLetterOptions = useMemo(() => {
    const letters = [...new Set(genes.map((g) => g.geneCd[0].toUpperCase()))].sort()
    return [allLabel, ...letters]
  }, [genes, allLabel])

  useEffect(() => {
    setSelectedLetter(allLabel)
  }, [selectListItem, allLabel])

  const filteredGenes = useMemo(
    () =>
      selectedLetter === allLabel
        ? genes
        : genes.filter((g) => g.geneCd.toUpperCase().startsWith(selectedLetter)),
    [genes, selectedLetter, allLabel],
  )

  const activeList = orgTab === 'genome' ? list : labsList
  const activeTotal = orgTab === 'genome' ? total : labsTotal
  const activeFirst = orgTab === 'genome' ? first : labsFirst
  const activeOnPageChange = orgTab === 'genome' ? onPageChange : onLabsPageChange
  const activeIsLoading = orgTab === 'genome' ? isLoading : isLabsLoading

  const handleUnifiedSearch = () => {
    handleSearchWithKeyword(selectedKeyword)
    geneSearchWithKeyword(selectedKeyword)
  }

  const handleUnifiedReset = () => {
    handleReset()
    handleGeneReset()
    setGeneKeyword('')
  }

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <PageSearch>
          <div className='flex flex-wrap gap-6'>
            <FormField label={t('search.category')} className='gap-x-2'>
              <FormSelect
                options={largeCateOptions}
                value={selectedLargeCd}
                onChange={(e) => handleLargeCdChange(e.value as string)}
                className='min-w-[200px]'
                placeholder={t('search.largeCatePlaceholder')}
              />
              <FormSelect
                options={mediumCateOptions}
                value={selectedMediumCd}
                onChange={(e) => setSelectedMediumCd(e.value as string)}
                className='min-w-[300px]'
                placeholder={t('search.mediumCatePlaceholder')}
                disabled={!selectedLargeCd}
              />
            </FormField>
            <FormField label={t('search.testName')} className='gap-x-2'>
              <FormInput
                value={selectedKeyword}
                onChange={(e) => setSelectedKeyword(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') handleUnifiedSearch()
                }}
                placeholder={t('search.testNamePlaceholder')}
                className='w-[400px]'
              />
            </FormField>
            <SearchBtns onSearch={handleUnifiedSearch} onReset={handleUnifiedReset} />
          </div>
        </PageSearch>
      </PageHeader>

      <PageContent className='flex gap-x-6'>
        {/* 좌측: 유전자 + 검사항목 */}
        <div className='sticky top-[90px] h-fit w-[500px] shrink-0 desktop:w-[680px]'>
          {/* ── 유전자 + 검사항목 하나의 카드 ── */}
          <div className='rounded-lg bg-white'>
            {/* ── 유전자 섹션 ── */}
            <div>
              <div className='border-b border-gray-110 px-[30px] py-3'>
                <h3 className='text-sm font-semibold text-gray-30'>
                  {t('gene.sectionTitle')}
                  <span className='ml-1 text-blue-50'>({geneTotal})</span>
                </h3>
              </div>
              <div className='px-5 py-4'>
                {isGeneListLoading && (
                  <div className='flex justify-center py-4'>
                    <ProgressSpinner strokeWidth='6' />
                  </div>
                )}
                {isGeneListInitialized && !isGeneListLoading && geneList.length === 0 && (
                  <p className='py-3 text-center text-sm text-gray-60'>{t('list.noData')}</p>
                )}
                {geneList.map((gene) => (
                  <div key={gene.geneCd}>
                    <button
                      className='flex w-full items-center justify-between border-b border-gray-110 px-5 py-3'
                      onClick={() => toggleExpand(gene.geneCd)}
                    >
                      <span className='font-semibold text-gray-10'>{gene.geneCd}</span>
                      <i
                        className={classNames(
                          'pi text-xs',
                          expandedGeneCd === gene.geneCd ? 'pi-chevron-up' : 'pi-chevron-down',
                        )}
                      />
                    </button>
                    {expandedGeneCd === gene.geneCd && (
                      <div className='space-y-4 px-5 py-4'>
                        <div className='space-y-3 rounded-lg bg-gray-150 px-5 py-3'>
                          <FormField type='col' styleType='accent' label={t('gene.alias')}>
                            <FormText>{gene.geneNm ?? '-'}</FormText>
                          </FormField>
                          <FormField type='col' styleType='accent' label={t('gene.relatedDisease')}>
                            <FormText>
                              {(geneDiseases.get(gene.geneCd) ?? [])
                                .map((d) => d.diseaseNm)
                                .join(', ') || '-'}
                            </FormText>
                          </FormField>
                        </div>
                        <div className='space-y-2'>
                          <ContentTitle>{t('gene.relatedTests')}</ContentTitle>
                          {testsLoading.has(gene.geneCd) ? (
                            <div className='flex justify-center py-3'>
                              <ProgressSpinner strokeWidth='6' />
                            </div>
                          ) : (
                            <div className='max-h-[160px] overflow-y-auto'>
                              <ul className='space-y-1 px-2'>
                                {(geneTests.get(gene.geneCd) ?? []).map((test) => (
                                  <li key={test.tstCd}>
                                    <button
                                      onClick={() => setSelectListItem(test.tstCd)}
                                      className={classNames(
                                        'w-full rounded-lg border p-3 text-left text-sm',
                                        selectListItem === test.tstCd
                                          ? 'border-blue-70 bg-blue-150'
                                          : 'border-white hover:border-gray-150 hover:bg-gray-150',
                                      )}
                                    >
                                      <span className='truncate text-gray-20'>{test.tstNm}</span>
                                      <span className='ml-2 text-gray-60'>({test.tstCd})</span>
                                    </button>
                                  </li>
                                ))}
                              </ul>
                            </div>
                          )}
                        </div>
                      </div>
                    )}
                  </div>
                ))}
                <Paginator
                  first={geneFirst}
                  rows={geneRows}
                  totalRecords={geneTotal}
                  onPageChange={geneOnPageChange}
                />
              </div>
            </div>

            {/* ── 검사항목 섹션 ── */}
            <div className='border-t border-gray-110'>
              {/* GC지놈 / GC녹십자의료재단 탭 */}
              <div className='flex justify-center gap-2.5 border-b border-gray-60'>
                {orgTabs.map(({ id, labelKey }) => {
                  const isTabLoaded = id === 'genome' ? isLoaded : isLabsLoaded
                  const count = id === 'genome' ? total : labsTotal
                  return (
                    <button
                      key={id}
                      className={classNames(
                        'relative -mb-[1px] h-[40px] flex-1 rounded-t border-b-0 border-t',
                        orgTab === id
                          ? 'border border-gray-60 bg-white'
                          : 'border-gray-140 bg-gray-140 text-gray-90 after:absolute after:bottom-0 after:left-0 after:h-[1px] after:w-full after:bg-gray-60',
                      )}
                      onClick={() => setOrgTab(id)}
                    >
                      <span className='text-sm'>
                        {t(labelKey)}
                        {isTabLoaded && <span className='ml-1 text-blue-50'>({count})</span>}
                      </span>
                    </button>
                  )
                })}
              </div>
              <div className='relative'>
                {activeIsLoading && (
                  <div className='absolute inset-0 z-10 flex items-center justify-center rounded-b-lg bg-white/70'>
                    <ProgressSpinner strokeWidth='6' />
                  </div>
                )}
                <DataTable
                  value={activeList}
                  emptyMessage={t('list.noData')}
                  selectionMode='single'
                  selection={activeList.find((i) => i.id === selectListItem) ?? null}
                  onSelectionChange={(e) =>
                    setSelectListItem((e.value as (typeof activeList)[0])?.id ?? null)
                  }
                  rowClassName={(data) => classNames({ 'bg-blue-150': selectListItem === data.id })}
                  className='text-sm'
                >
                  <Column field='testCode' header={t('list.testCode')} className='text-blue-50' />
                  <Column
                    field='insuranceCode'
                    header={t('list.insuranceCode')}
                    className='text-gray-60'
                  />
                  <Column field='title' header={t('list.testName')} />
                  <Column
                    header={t('list.testDay')}
                    body={(row) => formatDayweek(row.tstDayweek, isEn)}
                    className='text-gray-60'
                  />
                  <Column
                    field='tstTatday'
                    header={t('list.turnaround')}
                    body={(row) => row.tstTatday ?? '-'}
                    className='text-gray-60'
                  />
                </DataTable>
                <Paginator
                  first={activeFirst}
                  rows={rows}
                  totalRecords={activeTotal}
                  onPageChange={activeOnPageChange}
                />
              </div>
            </div>
          </div>
        </div>

        {/* 우측: 상세 패널 */}
        {selectListItem ? (
          <div className='relative min-w-0 flex-1 rounded-lg bg-white pb-5'>
            {(isDetailLoading || isGeneLoading) && (
              <div className='absolute inset-0 z-50 flex items-center justify-center rounded-lg bg-white/70 backdrop-blur-sm'>
                <ProgressSpinner strokeWidth='6' />
              </div>
            )}
            <div ref={printRef} className='print-area'>
              <div className='flex items-center justify-between border-b border-gray-110 px-[30px] py-5'>
                <h3 className='text-xl text-blue-10'>
                  <span className='mr-2 inline-block rounded-full bg-blue-150 px-4 py-1 text-sm leading-[22px] text-blue-50'>
                    {t('detail.testCode')} : {detail?.tstCd ?? ''}
                  </span>
                  <span>{detail?.tstNm}</span>
                </h3>
                <div className='flex gap-2.5 print:hidden'>
                  <Button icon='pi pi-print' severity='danger' onClick={handlePrint} />
                </div>
              </div>
              <div className='space-y-5 border-b border-gray-110 px-[30px] py-5'>
                <div className='grid grid-cols-3 gap-x-2.5 gap-y-5 rounded-lg bg-gray-150 px-[30px] py-[14px]'>
                  <FormField type='col' styleType='accent' label={t('detail.testMethod')}>
                    <FormText>{getSystemCodeName('TM', detail?.tstMethodCd ?? '') || '-'}</FormText>
                  </FormField>
                  <FormField type='col' styleType='accent' label={t('detail.testDay')}>
                    <FormText>{formatDayweek(detail?.tstDayweek, isEn)}</FormText>
                  </FormField>
                  <FormField type='col' styleType='accent' label={t('detail.turnaround')}>
                    <FormText>
                      {detail?.tstTatday != null ? String(detail.tstTatday) : '-'}
                    </FormText>
                  </FormField>
                  <FormField type='col' styleType='accent' label={t('detail.testFee')}>
                    <FormText>
                      {detail?.stndPrice != null
                        ? `${detail.stndPrice.toLocaleString('ko-KR')}${t('detail.won')}`
                        : '-'}
                    </FormText>
                  </FormField>
                  <FormField type='col' styleType='accent' label={t('detail.insuranceCode')}>
                    <FormText>{detail?.insuCd ?? '-'}</FormText>
                  </FormField>
                  <FormField type='col' styleType='accent' label={t('detail.classNo')}>
                    <FormText>{detail?.insuCateNo ?? '-'}</FormText>
                  </FormField>
                </div>
                <div className='grid grid-cols-3 gap-x-2.5 gap-y-6 px-[30px]'>
                  <FormField type='col' styleType='default' label={t('detail.collectionAmount')}>
                    <FormText>{detail?.takeQnty ?? '-'}</FormText>
                  </FormField>
                  <FormField type='col' styleType='default' label={t('detail.specimenStorage')}>
                    <FormText>{detail?.strgMethod ?? '-'}</FormText>
                  </FormField>
                  <div className='row-span-3 flex h-fit flex-col items-center space-y-2.5 rounded-lg border border-gray-110 py-[14px]'>
                    {containerImageUrl ? (
                      <img alt='sample' className='h-auto max-w-full' src={containerImageUrl} />
                    ) : (
                      <span className='text-sm text-gray-60'>No image</span>
                    )}
                    <p className='font-normal text-gray-50'>{detail?.cntnNm ?? ''}</p>
                  </div>
                  <FormField type='col' styleType='default' label={t('detail.stability')}>
                    <FormText>{detail?.spcmStbl ?? '-'}</FormText>
                  </FormField>
                  <FormField
                    type='col'
                    className='col-span-2'
                    styleType='default'
                    label={t('detail.caution')}
                  >
                    <FormText>
                      {detail?.caution
                        ? detail.caution.split('\n').map((line, i) => <p key={i}>{line}</p>)
                        : '-'}
                    </FormText>
                  </FormField>
                  <FormField
                    className='col-span-3'
                    type='col'
                    styleType='default'
                    label={t('detail.specimenInfo')}
                  >
                    <FormText>
                      {detail?.specimenInfo
                        ? detail.specimenInfo.split('\n').map((line, i) => <p key={i}>{line}</p>)
                        : '-'}
                    </FormText>
                  </FormField>
                  <FormField
                    className='col-span-3'
                    type='col'
                    styleType='default'
                    label={t('detail.clinicalSignificance')}
                  >
                    <FormText>
                      {detail?.clncSgnf
                        ? detail.clncSgnf.split('\n').map((line, i) => <p key={i}>{line}</p>)
                        : '-'}
                    </FormText>
                  </FormField>
                  <FormField
                    className='col-span-3'
                    type='col'
                    styleType='default'
                    label={t('detail.notes')}
                  >
                    <FormText>-</FormText>
                  </FormField>
                </div>
              </div>
            </div>
            {/* 검사유전자 */}
            <div className='border-b border-gray-110 px-[30px] py-5'>
              <div className='px-[30px]'>
                <FormField
                  className='space-y-2.5'
                  type='col'
                  styleType='default'
                  label={t('detail.testGene')}
                >
                  <SelectButton
                    value={selectedLetter}
                    onChange={(e) => setSelectedLetter(e.value as string)}
                    options={geneLetterOptions}
                    allowEmpty={false}
                  />
                  <div className={classNames(!isMore && 'max-h-[80px] overflow-y-auto')}>
                    <p className='text-sm font-normal text-gray-50'>
                      {filteredGenes.map((g) => g.geneCd).join(', ') || '-'}
                    </p>
                  </div>
                  <button
                    className={classNames(
                      'flex items-center gap-[2px]',
                      filteredGenes.length < 100 && 'hidden',
                    )}
                    onClick={() => setIsMore(!isMore)}
                  >
                    <span className='text-sm text-gray-90'>
                      {isMore ? t('detail.collapse') : t('detail.expand')}
                    </span>
                    <i
                      className={classNames(
                        'pi text-xs text-gray-50',
                        isMore ? 'pi-chevron-up' : 'pi-chevron-down',
                      )}
                    />
                  </button>
                  {filteredGenes.length > 0 && (
                    <p className='text-xs text-red-10'>{t('detail.geneLoadWarning')}</p>
                  )}
                </FormField>
              </div>
            </div>
            {/* 필수서류 */}
            {docs.length > 0 && (
              <div className='px-[30px] py-5'>
                <div className='space-y-2.5 px-[30px]'>
                  <div className='cn-field-style-default cn-field-style flex items-center justify-between'>
                    <div className='cn-label-wrap'>
                      <span className='cn-label'>{t('detail.requiredDocs')}</span>
                    </div>
                    <button
                      className='flex items-center gap-[2px] text-blue-50'
                      onClick={() => handleDownloadAll(i18n.language)}
                    >
                      <span>{t('detail.downloadAll')}</span>
                      <i className='pi pi-download flex h-[22px] w-[22px] items-center justify-center' />
                    </button>
                  </div>
                  <FormFileList
                    fileItems={docs.map((doc) => ({
                      name: isEn ? (doc.docEngNm ?? doc.docNm) : doc.docNm,
                      key: isEn ? (doc.docEngFileId ?? doc.docFileId ?? '') : (doc.docFileId ?? ''),
                    }))}
                    onDownload={(key) => {
                      const doc = docs.find(
                        (d) => (isEn ? (d.docEngFileId ?? d.docFileId) : d.docFileId) === key,
                      )
                      if (doc) handleDownload(doc, i18n.language)
                    }}
                  />
                </div>
              </div>
            )}
          </div>
        ) : (
          <div className='flex min-h-[600px] min-w-0 flex-1 flex-col items-center justify-center gap-4 rounded-lg bg-white'>
            <img alt='nodata' src={imgNodata} className='w-[120px]' />
            <p className='text-xl font-normal text-gray-60'>{t('noData')}</p>
          </div>
        )}
      </PageContent>
    </>
  )
}
