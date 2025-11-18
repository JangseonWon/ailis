import {EditorColumnProps} from '@/core/dto/shared/shared.dto'
import {useSearchForm} from '@hooks/shared/useSearchForm'
import React, {useCallback, useEffect, useMemo, useState} from 'react'
import useApi from "@hooks/shared/api/useApi";
import {ModifiedRows} from "@components/shared/datatable/DataTableTopBtns";
import {
  BusinessCodeResponse,
  BusinessCodeSearchParam,
  BusinessCodeUpdateCommand,
  BzStndConfType
} from "@/core/dto/system/businessCode.dto";
import businessCodeService from "@/core/services/system/businessCode.service";
import {cstmClmnRowIndex} from "@components/shared/datatable/customTemplate";
import { FormSelect } from '@/components';
import {useSystemCode} from "@hooks/shared/useSystemCode";
import {ColumnBodyOptions, ColumnEditorOptions} from "primereact/column";
import {Checkbox, CheckboxChangeEvent} from "primereact/checkbox";

const initialSearchValues: BusinessCodeSearchParam = {
  cateNm: "",
  useYn: undefined,
  bizType: undefined
}

export const useBusinessCodeManagements = () => {
  const [selectedBz, setSelectedBz] = useState<BusinessCodeResponse | null>(null)
  const [selectedBzCode, setSelectedBzCode] = useState<BusinessCodeResponse[]>([])
  const [detailsData, setDetailsData] = useState<any[]>([]);
  const [paramRefreshKey, setParamRefreshKey] = useState<number>(0);

  const refreshTable = () => {
    setParamRefreshKey(prev => prev + 1);
  };

  const { systemCodes } = useSystemCode(['BSDT','BD']);

  useEffect(() => {
    if (selectedBz) {
      const codes = systemCodes['BSDT'] || [];
      const processedData = (selectedBz.confVal || []).map(item => {
        const originalType = item.type;
        const codeInfo = codes.find(c => c.cd === originalType);

        const newRow: any = { ...item, si: undefined, sc: undefined };

        if (codeInfo && codeInfo.upCd) {
          if (codeInfo.upCd === 'BSDT_SI') {
            newRow.type = 'BSDT_SI';
            newRow.si = originalType;
          } else if (codeInfo.upCd === 'BSDT_SC') {
            newRow.type = 'BSDT_SC';
            newRow.sc = originalType;
          }
        }
        return newRow;
      });
      setDetailsData(processedData.sort((a, b) => a.orderNum - b.orderNum));
    } else {
      setDetailsData([]);
    }
  }, [selectedBz, systemCodes]);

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
  }, [systemCodes])

  const siOptions = useMemo(() => {
    const codes = systemCodes['BSDT'] || []
    return codes
      .filter(c => c.upCd === 'BSDT_SI')
      .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes])

  const scOptions = useMemo(() => {
    const codes = systemCodes['BSDT'] || []
    return codes
      .filter(c => c.upCd === 'BSDT_SC')
      .map(item => ({ txt: item.cdNm, val: item.cd }))
  }, [systemCodes])

  const { searchParam, values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues, () => {}
  )

  const { callApi: updateBusinessCode } = useApi({
    api: (params: { cateCd: string; data: BusinessCodeUpdateCommand }) =>
      businessCodeService.updateBusinessCode(params.cateCd, params.data),
    onSuccess: (params) => {
      const newConfValLength = params?.data.confVal?.length || 0;
      if (newConfValLength > (selectedBz?.confVal?.length || 0)) {
        alert('업무기준 코드가 등록되었습니다.')
      } else {
        alert('업무기준 코드가 수정되었습니다.')
      }
    },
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

  const handleBzSelect = useCallback((e: any) => {
    setSelectedBz(e.value)
  }, [])

  const handleBzLoaded = useCallback((data: BusinessCodeResponse[]) => {
    if (data.length > 0) {
      setSelectedBz(data[0])
    }
  }, [])

  const handleSystemRowSelect = useCallback((data: any) => {
    setSelectedBzCode([data.value]);
  },[])

  const handleModifyAction = useCallback(async (modifiedRows?: ModifiedRows) => {
    console.log(modifiedRows)
    if (!modifiedRows) return

    const extractBusinessCodeResponseFields = (row: any) => {
     const { cateCd, cateNm, bzDivCd, cateDesc, useYn, confVal } = row;
     return { cateCd, cateNm, bzDivCd, cateDesc, useYn, confVal };
   };

    const { updatedRows } = modifiedRows

    if (updatedRows.length === 0) {
      alert('수정된 내용이 없습니다.')
      return
    }

    if (updatedRows.length > 0) {
      const updatePromises = updatedRows.map(row => {
        return updateBusinessCode({ cateCd: row.cateCd, data: extractBusinessCodeResponseFields(row) });
      });
      await Promise.all(updatePromises);
    }

    refreshTable();
  }, [updateBusinessCode])

  const editableCheckboxBodyTemplate = (rowData: any, options: ColumnBodyOptions) => {
    const value = rowData[options.field]
    const isChecked = value === true

    const handleChange = (e: CheckboxChangeEvent) => {
      const newValue = e.target.checked;
      if (newValue === value) return

      const newRowData = {
        ...rowData,
        [options.field]: newValue,
      }

      if (options.column.props.onCellEditComplete) {
        const event = {
          originalEvent: e.originalEvent as React.SyntheticEvent,
          value: value,
          newValue: newValue,
          field: options.field,
          rowData: rowData,
          rowIndex: options.rowIndex,
          newRowData: newRowData,
          cellIndex: -1,
          selected: false,
          column: options.column,
        }
        options.column.props.onCellEditComplete(event) }
    }

    return (
        <div onClick={(e) => e.stopPropagation()}>
            <Checkbox checked={isChecked} onChange={handleChange} />
        </div>
    )
  }

  const handleConfValModifyAction = useCallback(async (modifiedRows?: ModifiedRows) => {
    if (!modifiedRows || !selectedBz) {
      alert('수정할 내용이 없거나 선택된 업무 코드가 없습니다.')
      return
    }

    const { createdRows, updatedRows } = modifiedRows

    if (createdRows.length === 0 && updatedRows.length === 0) {
      alert('수정된 내용이 없습니다.')
      return
    }

    let currentConfVal: BzStndConfType[] = JSON.parse(JSON.stringify(selectedBz.confVal || []));

    const processRow = (row: any) => {
      const { dataTableIds, originalData, ...rest } = row;
      const processed = { ...rest };
      if (processed.type === 'BSDT_SI') {
        processed.type = processed.si;
      } else if (processed.type === 'BSDT_SC') {
        processed.type = processed.sc;
      }
      return processed;
    };

    createdRows.forEach(newRow => {
      currentConfVal.push(processRow(newRow));
    });

    updatedRows.forEach(updatedRow => {
      const originalColName = (updatedRow as any).originalData?.colName || updatedRow.colName;
      const index = currentConfVal.findIndex(item => item.colName === originalColName);
      if (index !== -1) {
        currentConfVal[index] = { ...currentConfVal[index], ...processRow(updatedRow) };
      }
    });

    currentConfVal.sort((a, b) => a.orderNum - b.orderNum);

    const updateCommand: BusinessCodeUpdateCommand = {
      cateCd: selectedBz.cateCd,
      cateNm: selectedBz.cateNm,
      bzDivCd: selectedBz.bzDivCd,
      cateDesc: selectedBz.cateDesc,
      useYn: selectedBz.useYn,
      confVal: currentConfVal,
    };

    await updateBusinessCode({ cateCd: selectedBz.cateCd, data: updateCommand });
    refreshTable();
  }, [selectedBz, updateBusinessCode]);

  const bzColumns1: EditorColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '업무구분',
      field: 'bzDivCd',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'select',
      editorOptions: bzTypeOptions,
      body: (rowData: any) => {
        const selectedOption = bzTypeOptions.find(opt => opt.val === rowData.bzDivCd);
        return selectedOption ? selectedOption.txt : rowData.bzDivCd;
      }
    },
    {
      header: '분류코드',
      field: 'cateCd',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editorType: 'input',
    },
    {
      header: '코드명',
      field: 'cateNm',
      style: { width: '100px' },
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
      style: { width: '60px' },
      editorType: 'select',
      editorOptions: [
        { txt: 'Y', val: true },
        { txt: 'N', val: false },
      ],
      body: (rowData: BusinessCodeResponse) => (rowData.useYn ? 'Y' : 'N'),
    },
  ]

  const bzColumns2: EditorColumnProps[] = [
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
      body: (rowData: any) => {
        const selectedOption = typeOptions.find(opt => opt.val === rowData.type);
        return selectedOption ? selectedOption.txt : rowData.type;
      }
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
      body: editableCheckboxBodyTemplate,
    },
    {
      header: '필수여부',
      field: 'requiredYn',
      style: { width: '80px' },
      body: editableCheckboxBodyTemplate,
    },
    {
      header: '검색여부',
      field: 'searchable',
      style: { width: '80px' },
      body: editableCheckboxBodyTemplate,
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
      editor: (options: ColumnEditorOptions) => {
        if (options.rowData.type !== 'BSDT_SI') return;

        const handleChange = (e: any) => {
            if (options.editorCallback) {
                options.editorCallback(e.value);
            }
        };

        return (
            <FormSelect
                value={options.value}
                onChange={handleChange}
                options={siOptions}
                optionLabel="txt"
                optionValue="val"
            />
        )
      },
      body: (rowData: any) => {
        const selectedOption = siOptions.find(opt => opt.val === rowData.si);
        return selectedOption ? selectedOption.txt : '';
      }
    },
    {
      header: '분류코드',
      field: 'sc',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      editor: (options: ColumnEditorOptions) => {
        if (options.rowData.type !== 'BSDT_SC') return;

        const handleChange = (e: any) => {
            if (options.editorCallback) {
                options.editorCallback(e.value);
            }
        };

        return (
            <FormSelect
                value={options.value}
                onChange={handleChange}
                options={scOptions}
                optionLabel="txt"
                optionValue="val"
            />
        )
      },
      body: (rowData: any) => {
        const selectedOption = scOptions.find(opt => opt.val === rowData.sc);
        return selectedOption ? selectedOption.txt : '';
      }
    },
  ]

  return {
    values,
    searchParam: {
      ...searchParam,
      _refreshKey: paramRefreshKey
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
    handleSystemRowSelect,
    submitForm,
    handleModifyAction,
    handleConfValModifyAction
  }
}