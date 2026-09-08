import { FormSelect } from '@/components'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import {
  BusinessCodeRegisterCommand,
  BusinessCodeResponse,
  BusinessCodeSearchParam,
  BusinessCodeUpdateCommand,
  BzStndConfType,
} from '@/core/dto/system/businessCode.dto'
import businessCodeService from '@/core/services/system/businessCode.service'
import { ModifiedRows } from '@components/shared/datatable/DataTableTopBtns'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import { useBusinessCode } from '@hooks/shared/useBusinessCode'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useBusinessCodeStore } from '@store/useBusinessCodeDetailStore'
import { ColumnEditorOptions } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const initialSearchValues: BusinessCodeSearchParam = {
  cateNm: '',
  useYn: undefined,
  bizType: undefined,
}

// 30분 = 30 * 60 * 1000 밀리초
const REFRESH_INTERVAL = 30 * 60 * 1000

export const useBusinessCodeManagements = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: BusinessCodeSearchParam
    searchParam: BusinessCodeSearchParam
  }>({ version: 1 })

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [selectedBz, setSelectedBz] = useState<BusinessCodeResponse | null>(
    null
  )
  const [selectedBzCode, setSelectedBzCode] = useState<BusinessCodeResponse[]>(
    []
  )
  const [detailsData, setDetailsData] = useState<any[]>([])
  const [paramRefreshKey, setParamRefreshKey] = useState<number>(0)

  const { setAllBusinessCodes, selectBusinessCode, lastFetchTime } =
    useBusinessCodeStore()

  // useBusinessCode에서 refresh 함수 가져오기
  const { refresh } = useBusinessCode()

  const refreshTable = () => {
    setParamRefreshKey(prev => prev + 1)
  }

  const { systemCodes } = useSystemCode(['BSDT', 'BD'])

  useEffect(() => {
    if (selectedBz) {
      const codes = systemCodes['BSDT'] || []
      // const processedData = (selectedBz.confVal || []).map(item => {
      //   const originalType = item.type
      //   const codeInfo = codes.find(c => c.cd === originalType)
      //
      //   const newRow: any = { ...item, si: undefined, sc: undefined }
      //
      //   if (codeInfo && codeInfo.upCd) {
      //     if (codeInfo.upCd === 'BSDT_SI') {
      //       newRow.type = 'BSDT_SI'
      //       newRow.si = originalType
      //     } else if (codeInfo.upCd === 'BSDT_SC') {
      //       newRow.type = 'BSDT_SC'
      //       newRow.sc = originalType
      //     }
      //   }
      //   return newRow
      // })

      const processedData = (selectedBz.confVal || []).map((item, idx) => {
        const originalType = item.type
        const codeInfo = codes.find(c => c.cd === originalType)

        const newRow: any = {
          ...item,
          _rowId: idx,
          si: undefined,
          sc: undefined,
        }

        if (codeInfo && codeInfo.upCd) {
          if (codeInfo.upCd === 'BSDT_SI') {
            newRow.type = 'BSDT_SI'
            newRow.si = originalType
          } else if (codeInfo.upCd === 'BSDT_SC') {
            newRow.type = 'BSDT_SC'
            newRow.sc = originalType
          }
        }
        return newRow
      })

      setDetailsData(processedData.sort((a, b) => a.orderNum - b.orderNum))
    } else {
      setDetailsData([])
    }
  }, [selectedBz, systemCodes])

  const bzTypeOptions = useMemo(() => {
    const codes = systemCodes['BD'] || []
    return codes
      .filter(c => !c.upCd)
      .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes])

  const typeOptions = useMemo(() => {
    const codes = systemCodes['BSDT'] || []
    return codes
      .filter(c => !c.upCd)
      .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes['BSDT']])

  const siOptions = useMemo(() => {
    const codes = systemCodes['BSDT'] || []
    return codes
      .filter(c => c.upCd === 'BSDT_SI')
      .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes['BSDT']])

  const scOptions = useMemo(() => {
    const codes = systemCodes['BSDT'] || []
    return codes
      .filter(c => c.upCd === 'BSDT_SC')
      .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes['BSDT']])

  const {
    searchParam,
    values,
    handleChange,
    submitForm,
    setValues,
    setSearchParams,
  } = useSearchForm(initialSearchValues, () => {})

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

  // 생성 API
  const { callApi: createBusinessCode } = useApi({
    api: (data: BusinessCodeRegisterCommand) =>
      businessCodeService.registerBusinessCode(data),
  })

  // 수정 API
  const { callApi: updateBusinessCode } = useApi({
    api: (params: { cateCd: string; data: BusinessCodeUpdateCommand }) =>
      businessCodeService.updateBusinessCode(params.cateCd, params.data),
  })

  const useYnOptions = useMemo(
    () => [
      { label: '전체', value: undefined },
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  const handleSearchDeptChange = useCallback(
    (e: any) => {
      handleChange({ target: { name: 'bizType', value: e.value } })
    },
    [handleChange]
  )

  const handleSearchYnTypeChange = useCallback(
    (e: any) => {
      handleChange({ target: { name: 'useYn', value: e.value } })
    },
    [handleChange]
  )

  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
  }, [setValues])

  const handleBzSelect = useCallback(
    (e: any) => {
      const selected = e.value
      setSelectedBz(selected)

      // Store에 선택된 분류코드 저장 (confVal은 allBusinessCodes에서 조회)
      if (selected) {
        selectBusinessCode(selected.cateCd)
      } else {
        selectBusinessCode(null)
      }
    },
    [selectBusinessCode]
  )

  // 테이블 데이터가 로드되면 store에 전체 데이터 저장
  const handleBusinessCodesLoaded = useCallback(
    (dataList: BusinessCodeResponse[]) => {
      setAllBusinessCodes(dataList)
    },
    [setAllBusinessCodes]
  )

  // 30분마다 자동 갱신 (SWR 캐시 무효화 + 테이블)
  useEffect(() => {
    const refreshAll = () => {
      refresh() // SWR 캐시 무효화 (useBusinessCode가 자동으로 다시 fetch)
      refreshTable() // 테이블 리렌더
    }

    // 마지막 fetch 이후 30분 경과 시 갱신 트리거
    if (lastFetchTime) {
      const timeSinceLastFetch = Date.now() - lastFetchTime
      const timeUntilRefresh = REFRESH_INTERVAL - timeSinceLastFetch

      if (timeUntilRefresh > 0) {
        // 남은 시간만큼 대기 후 갱신
        const timer = setTimeout(() => {
          refreshAll()
        }, timeUntilRefresh)

        return () => clearTimeout(timer)
      }
    }

    // 30분 주기 타이머 설정
    const intervalId = setInterval(() => {
      refreshAll()
    }, REFRESH_INTERVAL)

    return () => clearInterval(intervalId)
  }, [lastFetchTime, refresh])

  const handleBzLoaded = useCallback((data: BusinessCodeResponse[]) => {
    if (data.length > 0) {
      setSelectedBz(data[0])
    }
  }, [])

  const handleSystemRowSelect = useCallback((data: any) => {
    setSelectedBzCode([data.value])
  }, [])

  const handleModifyAction = useCallback(
    async (modifiedRows?: ModifiedRows) => {
      if (!modifiedRows) {
        openAlert('알림', '저장할 데이터가 없습니다.')
        return
      }

      const { createdRows, updatedRows } = modifiedRows

      // 변경사항 검증
      if (createdRows.length === 0 && updatedRows.length === 0) {
        openAlert('알림', '변경된 내용이 없습니다.')
        return
      }

      // 데이터 변환 헬퍼 함수
      const extractBusinessCodeFields = (row: any) => {
        const { dataTableIds, originalData, ...cleanRow } = row
        const { cateCd, cateNm, bzDivCd, cateDesc, useYn, confVal } = cleanRow
        return {
          cateCd,
          cateNm,
          bzDivCd,
          cateDesc,
          useYn: useYn ?? true, // 기본값: true
          confVal: confVal || [], // 기본값: 빈 배열
        }
      }

      try {
        // ===== 1. 생성 처리 =====
        if (createdRows.length > 0) {
          const createPromises = createdRows.map(row => {
            const data = extractBusinessCodeFields(row)
            return createBusinessCode(data as BusinessCodeRegisterCommand)
          })
          await Promise.all(createPromises)
        }

        // ===== 2. 수정 처리 =====
        if (updatedRows.length > 0) {
          const updatePromises = updatedRows.map(row => {
            if (!row.cateCd) {
              console.error('cateCd가 없습니다:', row)
              return Promise.resolve()
            }

            const data = extractBusinessCodeFields(row)
            return updateBusinessCode({
              cateCd: row.cateCd,
              data: data as BusinessCodeUpdateCommand,
            })
          })
          await Promise.all(updatePromises)
        }

        // ===== 3. 캐시 갱신 및 성공 알림 =====
        refresh()
        refreshTable()
        openAlert('성공', '저장되었습니다.')
      } catch (error) {
        console.error('저장 중 오류 발생:', error)
      }
    },
    [createBusinessCode, updateBusinessCode, refresh, openAlert]
  )

  const handleConfValModifyAction = useCallback(
    async (modifiedRows?: ModifiedRows) => {
      if (!modifiedRows || !selectedBz) {
        openAlert('알림', '수정할 내용이 없거나 선택된 업무 코드가 없습니다.')
        return
      }

      const { createdRows, updatedRows } = modifiedRows

      if (createdRows.length === 0 && updatedRows.length === 0) {
        openAlert('알림', '수정된 내용이 없습니다.')
        return
      }

      // let currentConfVal: BzStndConfType[] = JSON.parse(
      //   JSON.stringify(selectedBz.confVal || [])
      // )

      // const processRow = (row: any) => {
      //   const { dataTableIds, originalData, uniqueKey, ...rest } = row
      //   const processed = { ...rest }
      //   if (processed.type === 'BSDT_SI') {
      //     processed.type = processed.si
      //   } else if (processed.type === 'BSDT_SC') {
      //     processed.type = processed.sc
      //   }
      //   delete processed.si
      //   delete processed.sc
      //   return processed
      // }

      let currentConfVal: any[] = JSON.parse(JSON.stringify(detailsData || []))

      const processRow = (row: any) => {
        const { dataTableIds, originalData, uniqueKey, ...rest } = row
        const processed = { ...rest }
        if (processed.type === 'BSDT_SI') {
          processed.type = processed.si
        } else if (processed.type === 'BSDT_SC') {
          processed.type = processed.sc
        }
        delete processed.si
        delete processed.sc
        return processed
      }

      // 생성된 행 추가
      createdRows.forEach(newRow => {
        currentConfVal.push(processRow(newRow))
      })

      // 수정된 행 업데이트
      // updatedRows.forEach(updatedRow => {
      //   // originalData에서 원본 colName을 찾음 (없으면 현재 colName 사용)
      //   const originalColName = updatedRow.originalData?.colName
      //
      //   if (originalColName) {
      //     // 기존 항목 찾아서 업데이트
      //     const index = currentConfVal.findIndex(
      //       item => item.colName === originalColName
      //     )
      //     if (index !== -1) {
      //       currentConfVal[index] = {
      //         ...currentConfVal[index],
      //         ...processRow(updatedRow),
      //       }
      //     }
      //   } else {
      //     // originalData가 없는 경우 (새로 추가된 후 수정된 경우)
      //     // colName으로 찾아서 업데이트
      //     const index = currentConfVal.findIndex(
      //       item => item.colName === updatedRow.colName
      //     )
      //     if (index !== -1) {
      //       currentConfVal[index] = {
      //         ...currentConfVal[index],
      //         ...processRow(updatedRow),
      //       }
      //     }
      //   }
      // })

      updatedRows.forEach(updatedRow => {
        const key = updatedRow._rowId
        const index = currentConfVal.findIndex((item: any, idx: number) => {
          const itemKey = item._rowId ?? idx
          return itemKey === key
        })

        if (index !== -1) {
          currentConfVal[index] = {
            ...currentConfVal[index],
            ...processRow(updatedRow),
            _rowId: key,
          }
        }
      })

      // currentConfVal.sort((a, b) => a.orderNum - b.orderNum)
      //
      // const updateCommand: BusinessCodeUpdateCommand = {
      //   cateCd: selectedBz.cateCd,
      //   cateNm: selectedBz.cateNm,
      //   bzDivCd: selectedBz.bzDivCd,
      //   cateDesc: selectedBz.cateDesc,
      //   useYn: selectedBz.useYn,
      //   confVal: currentConfVal,
      // }
      //
      // await updateBusinessCode({
      //   cateCd: selectedBz.cateCd,
      //   data: updateCommand,
      // })
      //
      // // selectedBz 즉시 업데이트 (detailsData 바로 반영)
      // setSelectedBz(prev =>
      //   prev ? { ...prev, confVal: currentConfVal } : prev
      // )

      const cleanedConfVal = currentConfVal
        .sort((a: any, b: any) => a.orderNum - b.orderNum)
        .map((item: any) => {
          const { _rowId, ...rest } = item
          return rest
        })

      const updateCommand: BusinessCodeUpdateCommand = {
        cateCd: selectedBz.cateCd,
        cateNm: selectedBz.cateNm,
        bzDivCd: selectedBz.bzDivCd,
        cateDesc: selectedBz.cateDesc,
        useYn: selectedBz.useYn,
        confVal: cleanedConfVal,
      }

      await updateBusinessCode({
        cateCd: selectedBz.cateCd,
        data: updateCommand,
      })

      // selectedBz 즉시 업데이트 (detailsData 바로 반영)
      setSelectedBz(prev =>
        prev ? { ...prev, confVal: cleanedConfVal } : prev
      )

      // SWR 캐시 무효화 (다른 페이지에도 반영)
      refresh()
      refreshTable()
    },
    // [selectedBz, updateBusinessCode, refresh, openAlert]
    [selectedBz, detailsData, updateBusinessCode, refresh, openAlert]
  )

  const bzColumns1: EditorColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '36px', minWidth: '36px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '업무구분',
        field: 'bzDivCd',
        style: { minWidth: '80px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'select',
        editorOptions: bzTypeOptions,
        body: (rowData: any) => {
          const selectedOption = bzTypeOptions.find(
            opt => opt.val === rowData.bzDivCd
          )
          return selectedOption ? selectedOption.txt : rowData.bzDivCd
        },
      },
      {
        header: '분류코드',
        field: 'cateCd',
        style: { minWidth: '100px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '코드명',
        field: 'cateNm',
        style: { minWidth: '150px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '설명',
        field: 'cateDesc',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '60px', minWidth: '60px' },
        editorType: 'select',
        editorOptions: [
          { txt: 'Y', val: true },
          { txt: 'N', val: false },
        ],
        body: (rowData: BusinessCodeResponse) => (rowData.useYn ? 'Y' : 'N'),
      },
    ],
    [bzTypeOptions]
  )

  // SI 에디터 함수 (메모이제이션)
  const siEditor = useCallback(
    (options: ColumnEditorOptions) => {
      if (options.rowData.type !== 'BSDT_SI') return null

      const handleChange = (e: any) => {
        if (options.editorCallback) {
          options.editorCallback(e.value)
        }
      }

      return (
        <FormSelect
          value={options.value}
          onChange={handleChange}
          options={siOptions}
          optionLabel='txt'
          optionValue='val'
        />
      )
    },
    [siOptions]
  )

  // SC 에디터 함수 (메모이제이션)
  const scEditor = useCallback(
    (options: ColumnEditorOptions) => {
      if (options.rowData.type !== 'BSDT_SC') return null

      const handleChange = (e: any) => {
        if (options.editorCallback) {
          options.editorCallback(e.value)
        }
      }

      return (
        <FormSelect
          value={options.value}
          onChange={handleChange}
          options={scOptions}
          optionLabel='txt'
          optionValue='val'
        />
      )
    },
    [scOptions]
  )

  // Type body 함수 (메모이제이션)
  const typeBody = useCallback(
    (rowData: any) => {
      const selectedOption = typeOptions.find(opt => opt.val === rowData.type)
      return selectedOption ? selectedOption.txt : rowData.type
    },
    [typeOptions]
  )

  // SI body 함수 (메모이제이션)
  const siBody = useCallback(
    (rowData: any) => {
      const selectedOption = siOptions.find(opt => opt.val === rowData.si)
      return selectedOption ? selectedOption.txt : ''
    },
    [siOptions]
  )

  // SC body 함수 (메모이제이션)
  const scBody = useCallback(
    (rowData: any) => {
      const selectedOption = scOptions.find(opt => opt.val === rowData.sc)
      return selectedOption ? selectedOption.txt : ''
    },
    [scOptions]
  )

  const bzColumns2: EditorColumnProps[] = useMemo(
    () => [
      {
        header: '',
        style: { width: '36px' },
        bodyClassName: 'bg-layout-bg',
        body: cstmClmnRowIndex,
      },
      {
        header: '컬럼제목',
        field: 'colName',
        style: { width: '200px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: 'type',
        field: 'type',
        style: { width: '120px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'select',
        editorOptions: typeOptions,
        body: typeBody,
      },
      {
        header: 'size',
        field: 'size',
        style: { width: '100px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '80px' },
        editorType: 'checkbox',
      },
      {
        header: '필수여부',
        field: 'requiredYn',
        style: { width: '80px' },
        editorType: 'checkbox',
      },
      {
        header: '검색여부',
        field: 'searchable',
        style: { width: '80px' },
        editorType: 'checkbox',
      },
      {
        header: '정렬순서',
        field: 'orderNum',
        style: { width: '80px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editorType: 'input',
      },
      {
        header: '기준정보',
        field: 'si',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editor: siEditor,
        body: siBody,
      },
      {
        header: '분류코드',
        field: 'sc',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editor: scEditor,
        body: scBody,
      },
    ],
    [typeOptions, siEditor, scEditor, typeBody, siBody, scBody, selectedBz]
  )

  return {
    values,
    searchParam: {
      ...searchParam,
      _refreshKey: paramRefreshKey,
    },
    useYnOptions,
    bzColumns1,
    bzColumns2,
    selectedBz,
    selectedBzCode,
    detailsData,
    handleChange,
    handleSearchDeptChange,
    handleInitializeSearch,
    handleSearchYnTypeChange,
    handleBzSelect,
    handleBzLoaded,
    handleBusinessCodesLoaded,
    handleSystemRowSelect,
    submitForm,
    handleModifyAction,
    handleConfValModifyAction,
  }
}
