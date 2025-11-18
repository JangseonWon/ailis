import {EditorColumnProps} from '@/core/dto/shared/shared.dto'
import {ColumnProps} from 'primereact/column'
import {useSearchForm} from '@hooks/shared/useSearchForm'
import {SystemCodeResponse} from '@/core/dto/system/systemCode.dto'
import {useCallback, useMemo, useState} from 'react'
import {CateCodeResponse, CateCodeSearchParam, CateCodeUpdateCommand} from '@/core/dto/system/cateCode.dto'
import cateCodeService from "@/core/services/system/cateCode.service";
import useApi from "@hooks/shared/api/useApi";
import {ModifiedRows} from "@components/shared/datatable/DataTableTopBtns";
import {useSystemCode} from "@hooks/shared/useSystemCode";

const initialSearchValues: CateCodeSearchParam = {
  cateNm: "",
  useYn: undefined,
  bizType: undefined
}

export const useCodeManagements = () => {
  const [selectedCate, setSelectedCate] = useState<CateCodeResponse | null>(null)
  const [selectedSystem, setSelectedSystem] = useState<SystemCodeResponse[]>([])
  const [cateCodeRefreshKey, setCateCodeRefreshKey] = useState<(() => void) | null>(null)
  const [systemCodeRefreshKey, setSystemCodeRefreshKey] = useState<number>(0)
  const { systemCodes } = useSystemCode(['BD']);

  const bzTypeOptions = useMemo(() => {
    const codes = systemCodes['BD'] || []
    return codes
        .filter(c => !c.upCd)
        .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes])

  const refreshCateCodeTable = useCallback(() => {
    if (cateCodeRefreshKey) {
      cateCodeRefreshKey()
    }
  }, [cateCodeRefreshKey]);

  const refreshSystemCodeTable = () => {
    setSystemCodeRefreshKey(prev => prev + 1);
  };

  const { searchParam, values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues,
    () => {
      console.log(`onSubmit 호출 ${{selectedCate}}`)
      setSelectedCate(null)
      setSelectedSystem([])
    },
  )

  // 분류 코드 등록 API
  const { callApi: createCateCode } = useApi({
    api: cateCodeService.registerCateCode,
    onSuccess: () => {
      alert('분류 코드가 등록되었습니다.')
      refreshCateCodeTable();
    },
  })
  const { callApi: updateCateCode } = useApi({
    api: (params: { cateCd: string; data: CateCodeUpdateCommand }) =>
      cateCodeService.updateCateCode(params.cateCd, params.data),
    onSuccess: () => {
      alert('분류 코드가 등록되었습니다.')
      refreshCateCodeTable();
    },
  })


  const systemCodeParams = useMemo(() => ({
    cateCd: selectedCate?.cateCd || 'none',
    useYn: values.useYn
  }), [selectedCate, values.useYn])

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

  const handleCateSelect = useCallback((e: any) => {
    setSelectedCate(e.value)
    setSelectedSystem([])
  }, [])

  const handleCateLoaded = useCallback((data: CateCodeResponse[]) => {
    if (data.length > 0) {
      setSelectedCate(data[0])
    } else {
      setSelectedCate(null)
    }
    setSelectedSystem([])
  }, [])

  const handleSystemRowSelect = useCallback((data: any) => {
    setSelectedSystem([data.value]);
  },[])

  const handleModifyAction = useCallback(async (modifiedRows?: ModifiedRows) => {
    console.log(modifiedRows)
    if (!modifiedRows) return

    const { updatedRows, createdRows } = modifiedRows

    if (createdRows.length > 0) {
      const creationPromises = createdRows.map(row =>
          createCateCode(row)
      );
      await Promise.all(creationPromises);
    }
    if (updatedRows.length > 0) {
      const creationPromises = updatedRows.map(row =>
          updateCateCode(row)
      );
      await Promise.all(creationPromises);
    }
  }, [createCateCode,updateCateCode])

  const cateColumns: EditorColumnProps[] = [
    {
      header: '업무구분',
      field: 'bzDivCd',
      style: { width: '100px' },
      editorOptions: bzTypeOptions,
      body: (rowData: any) => {
        const selectedOption = bzTypeOptions.find(opt => opt.val === rowData.bzDivCd);
        return selectedOption ? selectedOption.txt : rowData.bzDivCd;
      }
    },
    {
      header: '분류코드',
      field: 'cateCd',
      style: { width: '120px' },
      editorType: 'input',
    },
    {
      header: '분류코드명',
      field: 'cateNm',
      style: { width: '120px' },
      editorType: 'input',
    },
    {
      header: '사용여부',
      field: 'useYn',
      style: { width: '80px' },
      editorType: 'select',
      editorOptions: [
        { txt: '사용', val: true },
        { txt: '미사용', val: false },
      ],
      body: (rowData: CateCodeResponse) => (rowData.useYn ? '사용' : '미사용'),
    },
  ]

  const systemColumns: ColumnProps[] = [
    {
      selectionMode: 'single',
      style: { width: '36px' },
    },
    {
      header: '코드',
      field: 'cd',
    },
    {
      header: '코드명',
      field: 'cdNm',
    },
    {
      header: '정렬순서',
      field: 'sortOrder',
    },
    {
      header: '사용여부',
      field: 'useYn',
      body: (rowData: SystemCodeResponse) => (rowData.useYn ? '사용' : '미사용'),
    },
  ]

  return {
    values,
    searchParam,
    useYnOptions,
    cateColumns,
    systemColumns,
    selectedCate,
    selectedSystem,
    systemCodeParams: {
      ...systemCodeParams,
      _refreshKey: systemCodeRefreshKey,
    },
    handleChange,
    handleSearchDeptChange,
    handleInitializeSearch,
    handleSearchYnTypeChange,
    handleCateSelect,
    handleCateLoaded,
    handleSystemRowSelect,
    submitForm,
    refreshCateCodeTable,
    refreshSystemCodeTable,
    handleModifyAction
  }
}