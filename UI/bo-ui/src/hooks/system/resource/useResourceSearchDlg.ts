import {
  ResourceListResponse,
  ResourceSearchParam,
} from '@/core/dto/system/resource.dto'
import resourceService from '@/core/services/system/resource.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

interface UseResourceSearchDlgProps {
  onApply: (resource: ResourceListResponse) => void
}

const initialSearchValues = {
  searchType: undefined,
  searchValue: '',
  q: undefined,
  path: undefined,
  resourceNm: undefined,
  authCd: undefined,
}

export const useResourceSearchDlg = ({
  onApply,
}: UseResourceSearchDlgProps) => {
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['AU'])

  const authCdOptions = useCodeOptions('AU')

  const [apiParams, setApiParams] = useState<ResourceSearchParam>({})
  const [selectedResource, setSelectedResource] =
    useState<ResourceListResponse | null>(null)

  const onSearch = useCallback(
    (values: typeof initialSearchValues) => {
      const newApiParams: ResourceSearchParam = {
        q: undefined,
        path: undefined,
        resourceNm: undefined,
        authCd: undefined,
      }

      if (values.searchValue) {
        if (values.searchType === 'path') {
          newApiParams.path = values.searchValue
        } else if (values.searchType === 'resourceNm') {
          newApiParams.resourceNm = values.searchValue
        } else if (values.searchType === 'authCd') {
          newApiParams.authCd = values.searchValue
        } else {
          newApiParams.q = values.searchValue
        }
      }
      setApiParams(newApiParams)
    },
    [setApiParams]
  )

  const { values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues,
    onSearch
  )

  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
  }, [setValues])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'single',
        style: { width: '36px' },
      },
      { header: 'NO', style: { width: '36px' }, body: cstmClmnRowIndex },
      { header: 'URL', field: 'path', style: { width: '180px' } },
      { header: '리소스명', field: 'resourceNm' },
      {
        header: '권한명',
        field: 'authCd',
        style: { width: '250px' },
        body: rowData => getSystemCodeName('AU', rowData.authCd),
      },
      { header: '메소드', field: 'method', style: { width: '150px' } },
    ],
    []
  )

  const handleSelectionChange = useCallback(
    (e: { value: ResourceListResponse }) => {
      setSelectedResource(e.value)
    },
    []
  )

  const handleApply = useCallback(() => {
    if (selectedResource) {
      onApply(selectedResource)
    }
  }, [selectedResource, onApply])

  const searchOptions = useMemo(
    () => [
      { label: '전체', value: undefined },
      { label: 'URL', value: 'path' },
      { label: '리소스명', value: 'resourceNm' },
      { label: '권한코드', value: 'authCd' },
    ],
    []
  )

  return {
    values,
    handleChange,
    submitForm,
    searchParam: apiParams,
    dtColumns,
    selectedResource,
    handleSelectionChange,
    handleApply,
    handleInitializeSearch,
    searchOptions,
    authCdOptions,
  }
}
