// ID - TST_ITEM_DOC_MNG
import {
  TestItemListResponse,
  TestItemResponse,
} from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import {
  ApiDataTable,
  FileEmbedViewer,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
} from '@components/index'
import { useTstItemDoc } from '@hooks/tst/tstItem/tstDoc/useTstItemDoc'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useState } from 'react'

interface TabTestReferenceProps {
  selectedItem: TestItemListResponse | null
}

function Page({ selectedItem }: TabTestReferenceProps) {
  const [activeIndex, setActiveIndex] = useState<number>(0)

  const {
    dtColumns,
    mergedSearchParam,
    handleAddEssDoc,
    submitForm,
    selectedSpe,
    setSelectedSpe,
    reqDocOptions,
    reqDisplay,
    setReqDisplay,
    handleSeclectedRow,
    handleDeleteReqDoc,
    saveType,
    getFileNmById,
    emptyMessage,
    fileNm,
    setFileNm,
    docDivOptions,
  } = useTstItemDoc({ selectedItem })

  return (
    <TwPgContentInner>
      <div className='grid grid-cols-[1fr_1fr] gap-8'>
        <TwGridBox>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={tstItemService.getEssentialDocsByTest}
            columns={dtColumns}
            dataKey='itemEstlDocId'
            emptyMessage={emptyMessage}
            params={mergedSearchParam}
            scrollHeight='440px'
            selectionMode='single'
            selection={selectedSpe}
            onSelectionChange={e => setSelectedSpe(e.value)}
            onRowClick={handleSeclectedRow}
            topBtns={[
              { key: 'add', action: handleAddEssDoc, authorities: ['AU_BOM'] },
              {
                key: 'del',
                action: handleDeleteReqDoc,
                authorities: ['AU_BOM'],
              },
            ]}
            isHideTotal
          />
          {/* ApiDataTable e */}
          <div className='flex justify-end'>
            <FormBtns
              btnsList={[
                {
                  key: 'save',
                  action: submitForm,
                  disabled: saveType === 'edit',
                  authorities: ['AU_BOM'],
                },
              ]}
            />
          </div>
          <Form>
            <FormRow dlClass='grid-cols-[30%_70%]' rowType='custom'>
              <FormField label='서류구분' required>
                <FormSelect
                  name='docDivCd'
                  value={reqDisplay?.docDivCd ?? ''}
                  options={docDivOptions}
                  optionLabel='label'
                  optionValue='value'
                  onChange={e => {
                    setReqDisplay({
                      docDivCd: e.value,
                      docCd: '',
                      docNm: '',
                      docEngNm: '',
                      docFileId: '',
                      docEngFileId: '',
                    })
                    setFileNm({
                      docFileNm: '',
                      docEngFileNm: '',
                    })
                  }}
                  disabled={saveType == 'edit'}
                />
              </FormField>
              <FormField label='서류명' required>
                <FormSelect
                  name='docCd'
                  value={reqDisplay?.docCd ?? ''}
                  options={reqDocOptions}
                  optionLabel='label'
                  optionValue='value'
                  onChange={async e => {
                    const selectedValue = e.value ?? e.target?.value

                    const selectedOption = reqDocOptions?.find(
                      opt => opt.value === selectedValue
                    )

                    setFileNm({
                      docFileNm: await getFileNmById(selectedOption?.docFileId),
                      docEngFileNm: await getFileNmById(
                        selectedOption?.docEngFileId
                      ),
                    })

                    setReqDisplay({
                      ...reqDisplay,
                      docCd: selectedOption?.value ?? '',
                      docNm: selectedOption?.label ?? '',
                      docEngNm: selectedOption?.docEngNm ?? '',
                      docFileId: selectedOption?.docFileId ?? '',
                      docEngFileId: selectedOption?.docEngFileId ?? '',
                    })
                  }}
                  disabled={saveType == 'edit'}
                />
              </FormField>
              <FormField label='영문명'>
                <FormInput
                  name='docEngNm'
                  value={reqDisplay?.docEngNm ?? ''}
                  readOnly
                />
              </FormField>
              <FormField label='한글파일'>
                <FormInput
                  name='docFileId'
                  value={fileNm?.docFileNm ?? reqDisplay?.docFileId ?? ''}
                  readOnly
                />
              </FormField>
              <FormField label='영문파일'>
                <FormInput
                  name='docEngFileId'
                  value={fileNm?.docEngFileNm ?? ''}
                  readOnly
                />
              </FormField>
            </FormRow>
          </Form>
        </TwGridBox>

        <TabView
          activeIndex={activeIndex}
          onTabChange={e => setActiveIndex(e.index)}
        >
          <TabPanel contentClassName='px-4 h-[600px]' header='한글'>
            <FileEmbedViewer
              emptyMessage='한글 파일이 없습니다.'
              fileGroupId={reqDisplay?.docFileId}
              height='100%'
              pdfOptions='#navpanes=0'
              type='application/pdf'
              width='100%'
            />
          </TabPanel>
          <TabPanel contentClassName='px-4 h-[600px]' header='영문'>
            <div className='h-[500px] bg-gray-100'>
              <FileEmbedViewer
                emptyMessage='영문 파일이 없습니다.'
                fileGroupId={reqDisplay?.docEngFileId}
                height='100%'
                pdfOptions='#navpanes=0'
                type='application/pdf'
                width='100%'
              />
            </div>
          </TabPanel>
        </TabView>
      </div>
    </TwPgContentInner>
  )
}

export default Page
