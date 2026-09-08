import { LimsSendFailResponse } from '@/core/dto/tst/limsSendFail.dto'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormTextarea,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useLimsSendFailList } from '@hooks/tst/lims/useLimsSendFailList'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React from 'react'

function Page() {
  const {
    pageTitle,
    values,
    handleChange,
    searchParam,
    submitForm,
    handleInitialize,
    dtColumns,
    selectedItems,
    setSelectedItems,
    selectedItem,
    handleRowClick,
    handleRetrySelected,
    isRetrying,
    limsSendFailService,
  } = useLimsSendFailList()

  const sendJsonFormatted = (() => {
    if (!selectedItem?.sendJson) return ''
    try {
      return JSON.stringify(JSON.parse(selectedItem.sendJson), null, 2)
    } catch {
      return selectedItem.sendJson
    }
  })()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='의뢰일자'>
                <FormDate
                  name='startReqDt'
                  onChange={handleChange}
                  value={values.startReqDt ? new Date(values.startReqDt) : null}
                />
                ~
                <FormDate
                  name='endReqDt'
                  onChange={handleChange}
                  value={values.endReqDt ? new Date(values.endReqDt) : null}
                />
              </FormField>
              <FormField label='전송일자'>
                <FormDate
                  name='startSendDt'
                  onChange={handleChange}
                  value={
                    values.startSendDt ? new Date(values.startSendDt) : null
                  }
                />
                ~
                <FormDate
                  name='endSendDt'
                  onChange={handleChange}
                  value={values.endSendDt ? new Date(values.endSendDt) : null}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='의뢰번호'>
                <FormInput
                  className='max-w-[200px]'
                  name='tstReqNo'
                  onChange={handleChange}
                  value={values.tstReqNo ?? ''}
                />
              </FormField>
              <FormField label='검사코드'>
                <FormInput
                  className='max-w-[200px]'
                  name='tstCd'
                  onChange={handleChange}
                  value={values.tstCd ?? ''}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitialize}
            submitForm={submitForm}
          />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <ApiDataTable
            api={limsSendFailService.getLimsSendFailList}
            columns={dtColumns}
            dataKey='limsFailId'
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            metaKeySelection={false}
            params={searchParam}
            rows={10}
            selection={selectedItems}
            selectionMode='multiple'
            topBtns={[
              {
                key: 'add',
                txt: '재전송',
                action: handleRetrySelected,
                disabled: isRetrying,
              },
            ]}
            selectedRowKey={selectedItem?.limsFailId}
            selectedRowClassName='bg-green-100'
            onRowClick={e => handleRowClick(e.data as LimsSendFailResponse)}
            onSelectionChange={e =>
              setSelectedItems(e.value as LimsSendFailResponse[])
            }
          />
        </TwPgContentInner>

        {selectedItem && (
          <>
            <TwDivLine />
            <TwPgContentInner>
              <div className='mb-2 text-sm font-semibold text-gray-700'>
                상세 정보
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='의뢰일자'>
                    <FormInput
                      name='tstReqDt'
                      value={selectedItem.tstReqDt ?? ''}
                      readOnly
                    />
                  </FormField>
                  <FormField label='의뢰번호'>
                    <FormInput
                      name='tstReqNo'
                      value={selectedItem.tstReqNo ?? ''}
                      readOnly
                    />
                  </FormField>
                </FormRow>

                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='검사코드'>
                    <FormInput
                      name='tstCd'
                      value={selectedItem.tstCd ?? ''}
                      readOnly
                    />
                  </FormField>
                  <FormField label='HTTP 상태'>
                    <FormInput
                      name='httpStatus'
                      value={selectedItem.httpStatus?.toString() ?? ''}
                      readOnly
                    />
                  </FormField>
                </FormRow>

                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='처리완료'>
                    <FormInput
                      name='resolvedYn'
                      value={selectedItem.resolvedYn ? 'Y' : 'N'}
                      readOnly
                    />
                  </FormField>
                  <FormField label='전송일시'>
                    <FormInput
                      name='createDtime'
                      value={
                        selectedItem.createDtime
                          ? dayjs(selectedItem.createDtime).format(
                              'YYYY-MM-DD HH:mm:ss'
                            )
                          : ''
                      }
                      readOnly
                    />
                  </FormField>
                </FormRow>

                {selectedItem.nullFields &&
                  selectedItem.nullFields.length > 0 && (
                    <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                      <FormField label='누락 필드'>
                        <FormTextarea
                          name='nullFields'
                          value={selectedItem.nullFields
                            .map(f => `${f.label} (${f.field})`)
                            .join('\n')}
                          readOnly
                          rows={Math.min(selectedItem.nullFields.length, 5)}
                        />
                      </FormField>
                    </FormRow>
                  )}

                {selectedItem.errorResponse && (
                  <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                    <FormField label='에러응답'>
                      <FormTextarea
                        name='errorResponse'
                        value={selectedItem.errorResponse}
                        readOnly
                        rows={4}
                      />
                    </FormField>
                  </FormRow>
                )}

                {selectedItem.sendJson && (
                  <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                    <FormField label='전송 JSON'>
                      <FormTextarea
                        name='sendJson'
                        value={sendJsonFormatted}
                        readOnly
                        rows={10}
                      />
                    </FormField>
                  </FormRow>
                )}
              </Form>
            </TwPgContentInner>
          </>
        )}
      </PageContent>
    </>
  )
}

export default Page
