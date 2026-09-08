import { FormBtns, FormCheckboxGroups, FormDate, FormInput } from '@/components'
import {
  WorkFormValue,
  WorkItemFormValue,
  WorkListItemDetailResponse,
  WorkListRegisterRequest,
  WorkListResponse,
  WorkListUpdateRequest,
} from '@/core/dto/tst/workList.dto'
import { DialogType } from '@/core/enums/shared/common.enums'
import specimenService from '@/core/services/tst/specimen.service'
import workListService from '@/core/services/tst/workList.service'
import {
  ApiDataTable,
  Form,
  FormField,
  FormRadioGroups,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { getMessages } from '@utils/shared/common.utils'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useLocation } from 'react-router-dom'
import TabWorkTest from './TabWorkTest'

type WorkSearchFormValue = {
  wrklistCd: string
  wrklistNm: string
  useYn: '' | 'Y' | 'N'
}

type WorkRestoreState = {
  selectedWork: WorkListResponse
  form: WorkFormValue
}

type ItemRestoreState = {
  selectedItem: WorkListItemDetailResponse
  form: WorkItemFormValue
}

const DEFAULT_END_DATE = '9999-12-31'
const createEmptyWorkForm = (): WorkFormValue => ({
  wrklistCd: '',
  useYn: true,
  startDt: dayjs().format('YYYY-MM-DD'),
  endDt: DEFAULT_END_DATE,
  wrklistNm: '',
})

const createEmptyItemForm = (): WorkItemFormValue => ({
  wrklistItmId: null,
  tstCd: '',
  tstNm: '',
  spcmCd: '',
  spcmNm: '',
  tstOption: '',
})

const toWorkForm = (work: WorkListResponse): WorkFormValue => ({
  wrklistCd: work.wrklistCd,
  useYn: work.useYn,
  startDt: work.startDt,
  endDt: work.endDt,
  wrklistNm: work.wrklistNm ?? '',
})

const toItemForm = (item: WorkListItemDetailResponse): WorkItemFormValue => ({
  wrklistItmId: item.wrklistItmId,
  tstCd: item.tstCd,
  tstNm: item.tstNm ?? '',
  spcmCd: item.spcmCd ?? '',
  spcmNm: item.spcmNm ?? '',
  tstOption: item.tstOption ?? '',
})

function Page() {
  const pageTitle = '워크리스트'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const [activeIndex, setActiveIndex] = useState<number>(0)
  const [workTableRefreshKey, setWorkTableRefreshKey] = useState(0)
  const [itemTableRefreshKey, setItemTableRefreshKey] = useState(0)
  const [selectedWork, setSelectedWork] = useState<WorkListResponse | null>(
    null
  )
  const [selectedItem, setSelectedItem] =
    useState<WorkListItemDetailResponse | null>(null)
  const [workForm, setWorkForm] = useState<WorkFormValue>(createEmptyWorkForm)
  const [workFormOriginal, setWorkFormOriginal] =
    useState<WorkFormValue>(createEmptyWorkForm)
  const [itemForm, setItemForm] =
    useState<WorkItemFormValue>(createEmptyItemForm)
  const [itemFormOriginal, setItemFormOriginal] =
    useState<WorkItemFormValue>(createEmptyItemForm)
  const [isWorkCreateMode, setIsWorkCreateMode] = useState(true)
  const [workRestoreState, setWorkRestoreState] =
    useState<WorkRestoreState | null>(null)
  const [itemRestoreState, setItemRestoreState] =
    useState<ItemRestoreState | null>(null)
  const [specimenOptions, setSpecimenOptions] = useState<
    { label: string; value: string }[]
  >([])

  const searchForm = useSearchForm<WorkSearchFormValue>(
    {
      wrklistCd: '',
      wrklistNm: '',
      useYn: '',
    },
    () => undefined
  )

  // 검색 조건 저장·복원 (히스토리 탭 복귀 시)
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: WorkSearchFormValue
    searchParam: WorkSearchFormValue
  }>({ version: 1 })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      searchForm.setValues(draft.values)
      searchForm.setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchForm.values,
      searchParam: searchForm.searchParam,
    })
  }, [searchForm.values, searchForm.searchParam, saveDraft])

  const clearItemSection = useCallback(() => {
    const emptyItemForm = createEmptyItemForm()

    setSelectedItem(null)
    setItemForm(emptyItemForm)
    setItemFormOriginal(emptyItemForm)
    setItemRestoreState(null)
  }, [])

  const clearWorkSection = useCallback(() => {
    const emptyWorkForm = createEmptyWorkForm()

    setSelectedWork(null)
    setWorkForm(emptyWorkForm)
    setWorkFormOriginal(emptyWorkForm)
    setIsWorkCreateMode(true)
    setWorkRestoreState(null)
    clearItemSection()
  }, [clearItemSection])

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pageHistoryUpdate, pageTitle, pathname])

  useEffect(() => {
    specimenService
      .getSpecimens()
      .then(response => {
        const nextOptions = response.data
          .map(item => ({
            value: item.spcmCd,
            label: `${item.spcmCd} - ${item.spcmNm}`,
          }))
          .sort((left, right) => left.value.localeCompare(right.value))

        setSpecimenOptions(nextOptions)
      })
      .catch(() => {
        setSpecimenOptions([])
      })
  }, [])

  const { callApi: registerWorkApi } = useApi<
    WorkListRegisterRequest,
    WorkListResponse
  >({
    api: workListService.registerWorkList,
    onError: error => openAlert('오류', getMessages(error)),
  })

  const { callApi: updateWorkApi } = useApi<
    { wrklistCd: string; data: WorkListUpdateRequest },
    WorkListResponse
  >({
    api: workListService.updateWorkList,
    onError: error => openAlert('오류', getMessages(error)),
  })

  const { callApi: registerWorkItemApi } = useApi<
    {
      tstCd: string
      spcmCd: string | null
      tstOption: string | null
      wrklistCd: string
    },
    { wrklistItmId: string }
  >({
    api: workListService.registerWorkListItem,
    onError: error => openAlert('오류', getMessages(error)),
  })

  const { callApi: updateWorkItemApi } = useApi<
    {
      wrklistItmId: string
      wrklistCd: string
      data: {
        tstCd: string
        spcmCd: string | null
        tstOption: string | null
      }
    },
    { wrklistItmId: string }
  >({
    api: workListService.updateWorkListItem,
    onError: error => openAlert('오류', getMessages(error)),
  })

  const { callApi: deleteWorkItemApi } = useApi<
    { wrklistItmId: string; wrklistCd: string },
    void
  >({
    api: workListService.deleteWorkListItem,
    onSuccess: () => {
      const emptyItemForm = createEmptyItemForm()

      setSelectedItem(null)
      setItemForm(emptyItemForm)
      setItemFormOriginal(emptyItemForm)
      setItemRestoreState(null)
      setItemTableRefreshKey(prev => prev + 1)
      openAlert('워크 하위 검사항목 삭제', '삭제되었습니다.')
    },
    onError: error => openAlert('워크 하위 검사항목 삭제', getMessages(error)),
  })

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '워크코드',
        field: 'wrklistCd',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '워크명',
        field: 'wrklistNm',
        style: { width: '400px' },
        bodyStyle: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '시작일',
        field: 'startDt',
        style: { width: '140px' },
      },
      {
        header: '종료일',
        field: 'endDt',
        style: { width: '140px' },
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '100px' },
        body: (row: WorkListResponse) => (row.useYn ? '사용' : '미사용'),
      },
    ],
    []
  )

  const workSearchParams = useMemo(
    () => ({
      // 코드도 이름처럼 부분일치 검색 (서버의 wrklistCd는 정확일치 파라미터)
      wrklistCdLike: searchForm.searchParam.wrklistCd || undefined,
      wrklistNm: searchForm.searchParam.wrklistNm || undefined,
      useYn:
        searchForm.searchParam.useYn === ''
          ? undefined
          : searchForm.searchParam.useYn === 'Y',
    }),
    [searchForm.searchParam]
  )

  const handleWorkSearch = useCallback(async () => {
    clearWorkSection()
    await searchForm.submitForm()
  }, [clearWorkSection, searchForm])

  // 검색 폼 초기화 (조건 리셋 후 전체 재조회)
  const handleWorkReset = useCallback(() => {
    searchForm.handleReset()
    clearWorkSection()
    setWorkTableRefreshKey(prev => prev + 1)
  }, [clearWorkSection, searchForm])

  const handleWorkFormChange = useCallback((patch: Partial<WorkFormValue>) => {
    setWorkForm(prev => ({ ...prev, ...patch }))
  }, [])

  const handleItemFormChange = useCallback(
    (patch: Partial<WorkItemFormValue>) => {
      setItemForm(prev => ({ ...prev, ...patch }))
    },
    []
  )

  const handleWorkSelectionChange = useCallback(
    (work: WorkListResponse | null) => {
      if (!work) {
        clearWorkSection()
        return
      }

      const nextWorkForm = toWorkForm(work)

      setSelectedWork(work)
      setWorkForm(nextWorkForm)
      setWorkFormOriginal(nextWorkForm)
      setIsWorkCreateMode(false)
      setWorkRestoreState(null)
      clearItemSection()
    },
    [clearItemSection, clearWorkSection]
  )

  const handleItemSelectionChange = useCallback(
    (item: WorkListItemDetailResponse | null) => {
      if (!item) {
        clearItemSection()
        return
      }

      const nextItemForm = toItemForm(item)

      setSelectedItem(item)
      setItemForm(nextItemForm)
      setItemFormOriginal(nextItemForm)
      setItemRestoreState(null)
    },
    [clearItemSection]
  )

  const handleStartCreateWork = useCallback(() => {
    const emptyWorkForm = createEmptyWorkForm()

    if (selectedWork) {
      setWorkRestoreState({
        selectedWork,
        form: workFormOriginal,
      })
    } else {
      setWorkRestoreState(null)
    }

    setSelectedWork(null)
    setWorkForm(emptyWorkForm)
    setWorkFormOriginal(emptyWorkForm)
    setIsWorkCreateMode(true)
    clearItemSection()
  }, [clearItemSection, selectedWork, workFormOriginal])

  const handleStartCreateItem = useCallback(() => {
    if (!selectedWork) {
      openAlert('알림', '워크를 먼저 선택해주세요.')
      return
    }

    const emptyItemForm = createEmptyItemForm()

    if (selectedItem) {
      setItemRestoreState({
        selectedItem,
        form: itemFormOriginal,
      })
    } else {
      setItemRestoreState(null)
    }

    setSelectedItem(null)
    setItemForm(emptyItemForm)
    setItemFormOriginal(emptyItemForm)
  }, [itemFormOriginal, openAlert, selectedItem, selectedWork])

  const handleWorkCancel = useCallback(() => {
    if (isWorkCreateMode && workRestoreState) {
      setSelectedWork(workRestoreState.selectedWork)
      setWorkForm(workRestoreState.form)
      setWorkFormOriginal(workRestoreState.form)
      setIsWorkCreateMode(false)
      setWorkRestoreState(null)
      clearItemSection()
      setItemTableRefreshKey(prev => prev + 1)
      return
    }

    if (!isWorkCreateMode && selectedWork) {
      setWorkForm(workFormOriginal)
      return
    }

    clearWorkSection()
  }, [
    clearItemSection,
    clearWorkSection,
    isWorkCreateMode,
    selectedWork,
    workFormOriginal,
    workRestoreState,
  ])

  const handleItemCancel = useCallback(() => {
    if (selectedItem) {
      setItemForm(itemFormOriginal)
      return
    }

    if (itemRestoreState) {
      setSelectedItem(itemRestoreState.selectedItem)
      setItemForm(itemRestoreState.form)
      setItemFormOriginal(itemRestoreState.form)
      setItemRestoreState(null)
      return
    }

    const emptyItemForm = createEmptyItemForm()
    setSelectedItem(null)
    setItemForm(emptyItemForm)
    setItemFormOriginal(emptyItemForm)
  }, [itemFormOriginal, itemRestoreState, selectedItem])

  const validateWorkForm = useCallback(() => {
    if (!workForm.wrklistCd.trim()) {
      return '워크코드를 입력해주세요.'
    }

    if (isWorkCreateMode && !/^[A-Za-z0-9]+$/.test(workForm.wrklistCd.trim())) {
      return '워크코드는 영문과 숫자만 입력할 수 있습니다.'
    }

    if (!workForm.startDt) {
      return '시작일을 입력해주세요.'
    }

    if (!workForm.endDt) {
      return '종료일을 입력해주세요.'
    }

    if (workForm.startDt > workForm.endDt) {
      return '종료일은 시작일보다 빠를 수 없습니다.'
    }

    if (!workForm.wrklistNm.trim()) {
      return '워크명을 입력해주세요.'
    }

    return null
  }, [isWorkCreateMode, workForm])

  const validateItemForm = useCallback(() => {
    if (!selectedWork?.wrklistCd) {
      return '워크를 먼저 선택해주세요.'
    }

    if (!itemForm.tstCd.trim()) {
      return '검사코드를 입력해주세요.'
    }

    return null
  }, [itemForm.tstCd, selectedWork?.wrklistCd])

  const handleWorkSave = useCallback(async () => {
    const validationMessage = validateWorkForm()

    if (validationMessage) {
      openAlert('알림', validationMessage)
      return
    }

    const payload = {
      useYn: workForm.useYn,
      startDt: workForm.startDt,
      endDt: workForm.endDt,
      wrklistNm: workForm.wrklistNm.trim(),
    }

    const savedWork = isWorkCreateMode
      ? await registerWorkApi({
          wrklistCd: workForm.wrklistCd.trim(),
          ...payload,
        })
      : await updateWorkApi({
          wrklistCd: workForm.wrklistCd,
          data: payload,
        })

    if (!savedWork) {
      return
    }

    const nextWorkForm = toWorkForm(savedWork)

    setSelectedWork(savedWork)
    setWorkForm(nextWorkForm)
    setWorkFormOriginal(nextWorkForm)
    setIsWorkCreateMode(false)
    setWorkRestoreState(null)
    setWorkTableRefreshKey(prev => prev + 1)
    clearItemSection()
    setItemTableRefreshKey(prev => prev + 1)
    openAlert(
      '알림',
      isWorkCreateMode ? '워크가 저장되었습니다.' : '워크가 수정되었습니다.'
    )
  }, [
    clearItemSection,
    isWorkCreateMode,
    openAlert,
    registerWorkApi,
    updateWorkApi,
    validateWorkForm,
    workForm,
  ])

  const handleItemSave = useCallback(async () => {
    const validationMessage = validateItemForm()

    if (validationMessage) {
      openAlert('알림', validationMessage)
      return
    }

    if (!selectedWork) {
      return
    }

    const payload = {
      tstCd: itemForm.tstCd.trim(),
      spcmCd: itemForm.spcmCd || null,
      tstOption: itemForm.tstOption.trim() || null,
    }

    const savedItem = selectedItem?.wrklistItmId
      ? await updateWorkItemApi({
          wrklistItmId: selectedItem.wrklistItmId,
          wrklistCd: selectedWork.wrklistCd,
          data: payload,
        })
      : await registerWorkItemApi({
          ...payload,
          wrklistCd: selectedWork.wrklistCd,
        })

    if (!savedItem) {
      return
    }

    const emptyItemForm = createEmptyItemForm()

    setSelectedItem(null)
    setItemForm(emptyItemForm)
    setItemFormOriginal(emptyItemForm)
    setItemRestoreState(null)
    setItemTableRefreshKey(prev => prev + 1)
    openAlert(
      '알림',
      selectedItem
        ? '워크 검사항목이 수정되었습니다.'
        : '워크 검사항목이 저장되었습니다.'
    )
  }, [
    itemForm,
    openAlert,
    registerWorkItemApi,
    selectedItem,
    selectedWork,
    updateWorkItemApi,
    validateItemForm,
  ])

  const handleItemDelete = useCallback(async () => {
    if (!selectedWork?.wrklistCd || !selectedItem?.wrklistItmId) {
      return
    }

    const confirmed = await openConfirm(
      '워크 하위 검사항목 삭제',
      '해당 검사항목을 워크에서 삭제하시겠습니까?'
    )

    if (!confirmed) {
      return
    }

    await deleteWorkItemApi({
      wrklistItmId: selectedItem.wrklistItmId,
      wrklistCd: selectedWork.wrklistCd,
    })
  }, [deleteWorkItemApi, openConfirm, selectedItem, selectedWork])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='워크코드'>
                <FormInput
                  name='wrklistCd'
                  value={searchForm.values.wrklistCd}
                  onChange={searchForm.handleChange}
                  enterAction={handleWorkSearch}
                  onFocus={e => e.target.select()}
                />
              </FormField>
              <FormField label='워크명'>
                <FormInput
                  name='wrklistNm'
                  value={searchForm.values.wrklistNm}
                  onChange={searchForm.handleChange}
                  enterAction={handleWorkSearch}
                  onFocus={e => e.target.select()}
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='사용여부'>
                <FormRadioGroups
                  name='useYn'
                  inputData={[
                    { val: 'Y', txt: '사용' },
                    { val: 'N', txt: '미사용' },
                    { val: '', txt: '전체' },
                  ]}
                  value={searchForm.values.useYn}
                  onChange={e =>
                    searchForm.setFieldValue('useYn', e.value as '' | 'Y' | 'N')
                  }
                />
              </FormField>
            </FormRow>
          </Form>

          <div className='flex flex-wrap items-center justify-center gap-4'>
            <SearchFormBtns
              initialize={handleWorkReset}
              submitForm={handleWorkSearch}
            />
            <Button
              outlined
              severity='secondary'
              onClick={handleStartCreateWork}
            >
              신규
            </Button>
          </div>
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[40%_1fr] gap-8'>
            <div className='space-y-8'>
              <ApiDataTable
                key={`work-list-${workTableRefreshKey}`}
                api={workListService.getWorkLists}
                params={workSearchParams}
                columns={dtColumns}
                emptyMessage={customEmptyMessageThin()}
                isHideTotal
                scrollHeight='660px'
                dataKey='wrklistCd'
                selectionMode='single'
                selection={selectedWork}
                onSelectionChange={e =>
                  handleWorkSelectionChange(
                    (e.value as WorkListResponse | null) ?? null
                  )
                }
              />

              <div className='space-y-4'>
                <div className='flex justify-end'>
                  <FormBtns
                    btnsList={[
                      { key: 'save', action: handleWorkSave },
                      {
                        key: 'del',
                        txt: '취소',
                        severity: 'secondary',
                        action: handleWorkCancel,
                      },
                    ]}
                  />
                </div>

                <Form>
                  <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
                    <FormField label='워크코드'>
                      <FormInput
                        className='max-w-[200px]'
                        value={workForm.wrklistCd}
                        onChange={e =>
                          handleWorkFormChange({ wrklistCd: e.target.value })
                        }
                        disabled={!isWorkCreateMode}
                      />
                      <FormCheckboxGroups
                        inputData={[{ val: 'useYn', txt: '사용여부' }]}
                        value={workForm.useYn ? ['useYn'] : []}
                        onChange={e =>
                          handleWorkFormChange({
                            useYn: e.value.includes('useYn'),
                          })
                        }
                      />
                    </FormField>
                  </FormRow>

                  <FormRow
                    dlClass='grid-cols-[20%_30%_20%_30%]'
                    rowType='custom'
                  >
                    <FormField label='시작일'>
                      <FormDate
                        value={
                          workForm.startDt ? new Date(workForm.startDt) : null
                        }
                        onChange={e =>
                          handleWorkFormChange({
                            startDt: (e?.value ?? '') as string,
                          })
                        }
                      />
                    </FormField>
                    <FormField label='종료일'>
                      <FormDate
                        value={workForm.endDt ? new Date(workForm.endDt) : null}
                        onChange={e =>
                          handleWorkFormChange({
                            endDt: (e?.value ?? '') as string,
                          })
                        }
                      />
                    </FormField>
                  </FormRow>

                  <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
                    <FormField label='워크명'>
                      <FormInput
                        value={workForm.wrklistNm}
                        onChange={e =>
                          handleWorkFormChange({ wrklistNm: e.target.value })
                        }
                      />
                    </FormField>
                  </FormRow>
                </Form>
              </div>
            </div>

            <TwGridBox>
              <TabView
                activeIndex={activeIndex}
                onTabChange={e => setActiveIndex(e.index)}
              >
                <TabPanel header='워크 검사항목'>
                  <TabWorkTest
                    selectedWork={selectedWork}
                    selectedItem={selectedItem}
                    itemForm={itemForm}
                    specimenOptions={specimenOptions}
                    tableRefreshKey={itemTableRefreshKey}
                    onItemSelectionChange={handleItemSelectionChange}
                    onItemFormChange={handleItemFormChange}
                    onItemSave={handleItemSave}
                    onItemDelete={handleItemDelete}
                    onItemCancel={handleItemCancel}
                    onStartCreateItem={handleStartCreateItem}
                  />
                </TabPanel>
              </TabView>
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
