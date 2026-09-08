// ID - TST_CATE_MNG
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'
import { MediumCateCdResDto } from '@/core/dto/tst/tstCate.dto'
import {
  ApiDataTable,
  FormRadioGroups,
  PageContent,
  PageSubTitle,
  PageTitle,
} from '@components/index'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import {
  useLargeCateTstCd,
  useMediumCateTstCd,
  usehandleTstCate,
} from '@hooks/tst/testCate/useTstCate'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { TwBtnDivider, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'

import React, { useEffect, useMemo, useRef, useState } from 'react'

function Page() {
  const { pageTitle } = usePageManagement('검사코드 분류')
  const { largeCateTstCd } = useLargeCateTstCd(['TC'])
  const [selectedOrModifiedRows, setSelectedOrModifiedRows] = useState(null)
  const [selectedLargeCd, setSelectedLargeCd] = useState<string>('')
  const [selectedLargeRow, setSelectedLargeRow] =
    useState<SystemCodeResponse | null>(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const [isInitialized, setIsInitialized] = useState(false)
  const isDraftReadyRef = useRef(false)

  const refreshTable = () => setRefreshKey(prev => prev + 1)
  const {
    handleModifiedRows,
    useYnParams,
    useYnOptions,
    handleSearchYnTypeChange,
    values,
    setValues,
  } = usehandleTstCate(refreshTable)

  const { getDraft, saveDraft } = usePageDraft<{
    selectedLargeCd: string
    selectedLargeRow: SystemCodeResponse | null
    useYn: boolean | ''
  }>({ version: 1 })

  // draft 복원 (largeCateTstCd 로드 후 한 번만)
  useEffect(() => {
    if (!isInitialized && largeCateTstCd && largeCateTstCd.length > 0) {
      const draft = getDraft()
      if (draft) {
        setSelectedLargeCd(draft.selectedLargeCd)
        setSelectedLargeRow(draft.selectedLargeRow)
        setValues({ useYn: draft.useYn })
      } else {
        setSelectedLargeCd(largeCateTstCd[0].cd)
        setSelectedLargeRow(largeCateTstCd[0])
      }
      isDraftReadyRef.current = true
      setIsInitialized(true)
    }
  }, [largeCateTstCd, isInitialized])

  // draft 저장
  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      selectedLargeCd,
      selectedLargeRow,
      useYn: values.useYn,
    })
  }, [selectedLargeCd, selectedLargeRow, values.useYn])

  const { mediumCateTstCdList } = useMediumCateTstCd(
    selectedLargeCd,
    values.useYn === '' ? undefined : values.useYn,
    refreshKey
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '대분류 코드',
        field: 'cd',
        style: { width: '80px', textAlign: 'center' },
      },
      {
        header: '대분류 명',
        field: 'cdNm',
        bodyStyle: { width: '120px', textAlign: 'left' },
      },
    ],
    []
  )

  const dtColumns2: EditorColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '중분류 코드',
        field: 'tstMediumCateCd',
        style: {
          textAlign: 'center',
          width: '120px',
        },
        editorType: 'input',
      },
      {
        header: '순서',
        field: 'sortOrder',
        style: {
          textAlign: 'center',
          width: '100px',
        },
        editorType: 'input',
      },
      {
        header: '이름',
        field: 'cateNm',
        style: {
          textAlign: 'left',
          whiteSpace: 'normal',
          width: '250px',
        },
        editorType: 'input',
      },
      {
        header: '약어',
        field: 'cateAbbrNm',
        style: {
          textAlign: 'left',
          whiteSpace: 'normal',
          width: '250px',
        },
        editorType: 'input',
      },
      {
        header: '영문명',
        field: 'cateEngNm',
        style: {
          textAlign: 'left',
          whiteSpace: 'normal',
          width: '250px',
        },
        editorType: 'input',
      },
      {
        header: '영문약어',
        field: 'cateEngAbbrNm',
        style: {
          textAlign: 'left',
          whiteSpace: 'normal',
          width: '250px',
        },
        editorType: 'input',
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: {
          textAlign: 'center',
          width: '80px',
        },
        editorType: 'checkbox',
        body: (rowdata: MediumCateCdResDto) =>
          rowdata.useYn ? '사용' : '미사용',
      },
    ],
    []
  )

  const topBtns: DataTableTopBtn[] = [
    {
      key: 'add',
      txt: '+ 행 추가',
      authorities: ['AU_BOM'],
    },
    {
      key: 'save',
      action: modifiedRows => handleModifiedRows(modifiedRows, selectedLargeCd),
      authorities: ['AU_BOM'],
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='grid grid-cols-[250px_1fr] gap-8'>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={largeCateTstCd}
                columns={dtColumns}
                emptyMessage={customEmptyMessageThin()}
                title='검사 대분류'
                dataKey={'cd'}
                selection={selectedLargeRow}
                onSelectionChange={e => {
                  if (!e.value) return
                  setSelectedLargeCd(e.value?.cd)
                  setSelectedOrModifiedRows(null)
                  setSelectedLargeRow(e.value) // 수정: 전체 행 객체 저장
                }}
                selectionMode={'single'}
                isHideTotal
                scrollable
              />
              {/* ApiDataTable e */}
            </TwGridBox>
            <TwGridBox>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>검사 중분류</PageSubTitle>
                </div>
                <div className='flex items-center gap-4'>
                  <FormRadioGroups
                    inputData={useYnOptions}
                    name='useYn'
                    onChange={e => handleSearchYnTypeChange(e)}
                    value={values.useYn}
                  />
                  <TwBtnDivider />
                  {/*<FormBtns*/}
                  {/*  btnsList={[*/}
                  {/*    { key: 'add', txt: '+ 행 추가' },*/}
                  {/*    { key: 'del', txt: '- 행 삭제' },*/}
                  {/*    { key: 'save' },*/}
                  {/*  ]}*/}
                  {/*/>*/}
                </div>
              </div>

              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={mediumCateTstCdList}
                dataKey={'uniqueKey'}
                columns={dtColumns2}
                emptyMessage={customEmptyMessageThin()}
                selection={selectedOrModifiedRows}
                onSelectionChange={e => setSelectedOrModifiedRows(e.value)}
                isHideTotal
                topBtns={topBtns}
                buttonType={'datatable'}
                selectionMode={'checkbox'}
                scrollable
                params={useYnParams}
                scrollHeight={'400px'}
              />
              {/* ApiDataTable e */}
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
