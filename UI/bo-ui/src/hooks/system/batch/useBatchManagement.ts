import { FormBtn } from '@/components'
import {
  BatchJobResponse,
  BatchJobSearchParam,
} from '@/core/dto/system/batch.dto'
import batchService from '@/core/services/system/batch.service'
import { pageDefaultParams } from '@components/shared/datatable/ApiDataTableSWR'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

const initialSearchValues: BatchJobSearchParam = {
  batchJobNm: '',
  bzDivCd: undefined,
  useYn: undefined,
  page: pageDefaultParams.page,
  size: pageDefaultParams.size,
}

export const useBatchManagement = () => {
  const { pageTitle } = usePageManagement('배치작업관리')
  const BatchDetailDlg = useDialog(DialogType.BatchDetailDlg)
  const { useCodeOptions, getSystemCodeName } = useSystemCode(['BT'])
  const bdOptions = useCodeOptions('BT')

  const [selectedBatchJob, setSelectedBatchJob] =
    useState<BatchJobResponse | null>(null)

  const { values, handleChange, searchParam, setValues, setSearchParams } =
    useSearchForm(initialSearchValues, () => {})

  const refresh = useCallback(() => {
    setSearchParams({ ...values, _rev: Date.now() })
  }, [values, setSearchParams])

  const handleAddBatchJob = useCallback(() => {
    BatchDetailDlg.openDialog({
      dialogKind: 'create',
      actions: { refresh },
    })
  }, [BatchDetailDlg, refresh])

  const handleEditBatchJob = useCallback(
    (batchJobId: string) => {
      BatchDetailDlg.openDialog({
        dialogKind: 'modify',
        data: { batchJobId },
        actions: { refresh },
      })
    },
    [BatchDetailDlg, refresh]
  )

  const handleModifyBatchJob = useCallback(() => {
    if (!selectedBatchJob) {
      alert('수정할 작업을 선택해주세요.')
      return
    }
    handleEditBatchJob(selectedBatchJob.batchJobId)
  }, [selectedBatchJob, handleEditBatchJob])

  const handleSearch = useCallback(async () => {
    const v: BatchJobSearchParam = {
      ...values,
      batchJobNm: values.batchJobNm?.trim?.() || '',
      bzDivCd: values.bzDivCd || undefined,
      useYn: values.useYn ?? undefined,
      page: values.page,
      size: values.size,
      _rev: Date.now(),
    }
    setSearchParams(v)
  }, [values, setSearchParams])

  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
    setSearchParams({ ...initialSearchValues, _rev: Date.now() })
  }, [setValues, setSearchParams])

  const useYnOptions = useMemo(
    () => [
      { label: '전체', value: undefined },
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '배치번호',
        field: 'batchJobId',
        style: { width: '100px' },
      },
      {
        header: '작업명',
        field: 'batchJobNm',
        style: { width: '200px' },
      },
      {
        header: '작업설명',
        field: 'batchJobDesc',
        style: { width: '300px' },
      },
      {
        header: '작업종류',
        field: 'bzDivCd',
        style: { width: '100px' },
        body: (rowData: BatchJobResponse) =>
          getSystemCodeName('BT', rowData.bzDivCd),
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '80px' },
        body: (rowData: BatchJobResponse) =>
          rowData.useYn ? '사용' : '미사용',
      },
      {
        header: '중복실행여부',
        field: 'dupRunYn',
        style: { width: '100px' },
        body: (rowData: BatchJobResponse) =>
          rowData.dupRunYn ? '허용' : '차단',
      },
      {
        header: '담당자',
        field: 'picId',
        style: { width: '100px' },
      },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '150px' },
        body: (rowData: BatchJobResponse) => {
          if (rowData.createDtime) {
            return dayjs(rowData.createDtime).format('YYYY-MM-DD HH:mm')
          }
          return ''
        },
      },
    ],
    [getSystemCodeName]
  )

  const btnsList: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: handleAddBatchJob,
      },
      {
        key: 'edit',
        action: handleModifyBatchJob,
        disabled: !selectedBatchJob,
      },
    ],
    [handleAddBatchJob, handleModifyBatchJob, selectedBatchJob]
  )

  return {
    pageTitle,
    values,
    handleChange,
    submitForm: handleSearch,
    searchParam,
    handleInitializeSearch,
    dtColumns,
    btnsList,
    batchService,
    bdOptions,
    useYnOptions,
    selectedBatchJob,
    setSelectedBatchJob,
    getSystemCodeName,
  }
}
