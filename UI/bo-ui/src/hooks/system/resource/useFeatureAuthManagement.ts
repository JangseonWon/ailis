import { FormBtn } from '@/components'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import {
  ResourceResponse,
  ResourceSearchParam,
} from '@/core/dto/system/resource.dto'
import { usePageManagement } from '@/hooks/shared/usePageManagement'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { cstmClmnRowIndex } from '@/components/shared/datatable/customTemplate'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const initialSearchValues: ResourceSearchParam = {
  resourceNm: '',
  path: '',
  useYn: true,
}

export const useFeatureAuthManagement = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: ResourceSearchParam
    searchParam: ResourceSearchParam
  }>({ version: 1 })

  const { pageTitle } = usePageManagement('기능 별 권한 설정')
  const navigate = useNavigate()
  const [selectedResource, setSelectedResource] =
    useState<ResourceResponse | null>(null)

  const { getSystemCodeName } = useSystemCode(['AU'])

  const {
    searchParam,
    values,
    handleChange,
    handleReset,
    submitForm,
    setValues,
    setSearchParams,
  } = useSearchForm(initialSearchValues, () => {
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

  const dtColumns: EditorColumnProps[] = useMemo(
    () => [
      { header: '리소스 ID', field: 'resourceId', style: { width: '5%' } },
      {
        header: '리소스명',
        field: 'resourceNm',
        style: { width: '20%' },
        bodyStyle: { textAlign: 'left' },
      },
      { header: '유형', field: 'resourceTypeCd', style: { width: '10%' } },
      {
        header: '경로',
        field: 'path',
        style: { width: '25%' },
        bodyStyle: { textAlign: 'left' },
      },
      { header: '메서드', field: 'method', style: { width: '10%' } },
      {
        header: '권한',
        field: 'authCd',
        style: { width: '10%' },
        body: (rowData: ResourceResponse) =>
          getSystemCodeName('AU', rowData.authCd),
      },
      { header: '계층', field: 'depth', style: { width: '5%' } },
      { header: '등록자', field: 'creator', style: { width: '10%' } },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '15%' },
        body: (rowData: ResourceResponse) =>
          rowData.createDtime?.replace('T', ' ').split('.')[0] ?? '',
      },
    ],
    [getSystemCodeName]
  )

  const handleNavigateToDetail = useCallback(
    (resourceId?: number) => {
      const path = resourceId
        ? `/system/ResourceDetail/${resourceId}`
        : '/system/ResourceDetail'
      navigate(path)
    },
    [navigate]
  )

  const topBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: () => handleNavigateToDetail(),
        authorities: ['AU_SMM'],
      },
    ],
    [handleNavigateToDetail]
  )

  const handleInitializeSearch = handleReset

  return {
    pageTitle,
    searchParam,
    values,
    dtColumns,
    topBtns,
    selectedResource,
    handleChange,
    handleInitializeSearch,
    submitForm,
    setSelectedResource,
    handleNavigateToDetail,
  }
}
