// ID - TST_ITEM_GENE_MNG
import { ApiDataTable, FormInput, PageSubTitle } from '@/components'
import {
  TestGeneResponse,
  TestItemGeneResponse,
  TestItemListResponse,
} from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import AuthButton from '@components/shared/button/AuthButton'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import {
  IconChevronDoubleLeft,
  IconChevronDoubleRight,
} from '@components/shared/icons'
import { useTstGene } from '@hooks/tst/tstItem/tstGene/useTstGene'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import React, { useCallback, useEffect, useState } from 'react'

interface TabTestGeneProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}

function Page({ selectedItem, activeIndex }: TabTestGeneProps) {
  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])
  const [allowApiCall, setAllowApiCall] = useState<boolean>(false)
  const [selectedGeneItemRow, setSelectedGeneItemRow] = useState<
    TestItemGeneResponse[]
  >([])
  const [selectedGeneRow, setSelectedGeneRow] = useState<TestGeneResponse[]>([])

  const {
    leftKeyword,
    setLeftKeyword,
    rightKeyword,
    setRightKeyword,
    handleLeftSearch,
    handleRightSearch,
    dtColumns,
    dtColumns2,
    apiParams,
    geneApiParams,
    handleAdd,
    handleDelete,
    handleOpenGeneUploadDlg,
  } = useTstGene({ selectedItem, activeIndex })

  useEffect(() => {
    setAllowApiCall(!!selectedItem)
  }, [selectedItem])

  useEffect(() => {
    setSelectedGeneRow([])
    setSelectedGeneItemRow([])
  }, [selectedItem?.tstCd])

  return (
    <TwPgContentInner>
      <div className='grid grid-cols-[1fr_72px_1fr] gap-4'>
        {/* 좌측: 검사종목 유전자 */}
        <TwGridBox>
          <div className='flex items-end justify-between'>
            <PageSubTitle>검사종목 유전자</PageSubTitle>
            <div className='flex gap-[8px]'>
              <FormInput
                value={leftKeyword}
                onFocus={e => e.target.select()}
                onChange={e => setLeftKeyword(e.target.value)}
                onKeyDown={e => {
                  if (e.key === 'Enter') handleLeftSearch()
                }}
                placeholder='유전자 코드/명 입력'
              />
              <Button
                severity='danger'
                outlined
                onClick={handleLeftSearch}
              >
                조회
              </Button>
            </div>
          </div>
          <ApiDataTable
            api={tstItemService.getGeneItem}
            columns={dtColumns}
            params={apiParams}
            emptyMessage={emptyMessage}
            scrollHeight='560px'
            isPaginator
            rows={20}
            allowApiCall={allowApiCall}
            selectionMode={'multiple'}
            selection={selectedGeneItemRow}
            onSelectionChange={e => setSelectedGeneItemRow(e.value)}
            dataKey={'itemGeneId'}
            topBtns={[
              {
                key: 'custom',
                txt: '엑셀일괄등록',
                severity: 'secondary',
                action: handleOpenGeneUploadDlg,
                authorities: ['AU_BOM'],
              },
            ]}
            onRowClick={e => {
              const row = e.data as TestItemGeneResponse
              const exists = selectedGeneItemRow?.some(
                item => item.itemGeneId === row.itemGeneId
              )
              if (exists) {
                setSelectedGeneItemRow(
                  selectedGeneItemRow.filter(
                    item => item.itemGeneId !== row.itemGeneId
                  )
                )
              } else {
                setSelectedGeneItemRow([...(selectedGeneItemRow ?? []), row])
              }
            }}
          />
        </TwGridBox>

        {/* 중앙: 추가/삭제 버튼 */}
        <div className='flex flex-col items-center justify-center gap-[8px]'>
          <AuthButton
            severity='info'
            outlined
            onClick={() =>
              handleAdd({
                selectedRows: Array.isArray(selectedGeneRow)
                  ? selectedGeneRow
                  : selectedGeneRow
                    ? [selectedGeneRow]
                    : [],
              })
            }
            authorities={['AU_BOM']}
          >
            <IconChevronDoubleLeft />
            추가
          </AuthButton>
          <AuthButton
            severity='info'
            outlined
            onClick={() =>
              handleDelete({
                selectedRows: Array.isArray(selectedGeneItemRow)
                  ? selectedGeneItemRow
                  : selectedGeneItemRow
                    ? [selectedGeneItemRow]
                    : [],
              })
            }
            authorities={['AU_BOM']}
          >
            삭제
            <IconChevronDoubleRight />
          </AuthButton>
        </div>

        {/* 우측: 미지정 유전자 */}
        <TwGridBox>
          <div className='flex items-end justify-between'>
            <PageSubTitle>미지정 유전자</PageSubTitle>
            <div className='flex gap-[8px]'>
              <FormInput
                value={rightKeyword}
                onFocus={e => e.target.select()}
                onChange={e => setRightKeyword(e.target.value)}
                onKeyDown={e => {
                  if (e.key === 'Enter') handleRightSearch()
                }}
                placeholder='유전자 코드/명 입력'
              />
              <Button
                severity='danger'
                outlined
                onClick={handleRightSearch}
              >
                조회
              </Button>
            </div>
          </div>
          <ApiDataTable
            api={tstItemService.getGene}
            params={geneApiParams}
            columns={dtColumns2}
            emptyMessage={emptyMessage}
            scrollHeight='560px'
            isPaginator
            rows={20}
            allowApiCall={allowApiCall}
            selectionMode={'multiple'}
            selection={selectedGeneRow}
            onSelectionChange={e => setSelectedGeneRow(e.value)}
            dataKey={'geneCd'}
            onRowClick={e => {
              const row = e.data as TestGeneResponse
              const exists = selectedGeneRow?.some(
                item => item.geneCd === row.geneCd
              )
              if (exists) {
                setSelectedGeneRow(
                  selectedGeneRow.filter(item => item.geneCd !== row.geneCd)
                )
              } else {
                setSelectedGeneRow([...(selectedGeneRow ?? []), row])
              }
            }}
          />
        </TwGridBox>
      </div>
    </TwPgContentInner>
  )
}

export default Page
