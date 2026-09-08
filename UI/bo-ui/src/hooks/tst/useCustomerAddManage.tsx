import {ColumnProps} from 'primereact/column'
import {useSystemCode} from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import {
  AdditionalInfo,
  PatientDetailResponse,
  RefItem,
  RefItemResponse,
  RefItemSaveCommand,
  TestRequestPatientSearchParam,
} from '@/core/dto/tst/testRequest.dto'
import {useSearchForm} from '@hooks/shared/useSearchForm'
import React, {useCallback, useEffect, useMemo, useRef, useState} from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import testRequestService from '@/core/services/tst/testRequest.service'
import {FormBtn} from "@/components";
import {EditorColumnProps} from "@/core/dto/shared/shared.dto";
import useApi from "@hooks/shared/api/useApi";
import tstReferenceService from "@/core/services/tst/tstReference.service";
import {TestReferenceResponse} from "@/core/dto/tst/tstReference.dto";
import {ModifiedRows} from '@components/shared/datatable/DataTableTopBtns';
import useDialog from "@hooks/shared/useDialog";
import {DialogType} from "@enums/shared/common.enums";
import {InputText} from 'primereact/inputtext'
import {FormRadioGroups, FormSelect} from '@/components'


type refCdOption = TestReferenceResponse & {
  label: string
  value: string
}

const initialPatientSearchValues: TestRequestPatientSearchParam = {
  startTstReqDt: dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  endTstReqDt: dayjs().format('YYYY-MM-DD'),
  startTstReqNo: null,
  endTstReqNo: null,
  deptCd: null,
  custCdNm: null,
  custCd: null,
  custCds: [],
  patNm: null,
  // 신규 파라미터 (백엔드 미지원, 추후 추가 예정)
  directAcctCd: null,
  directAcctNm: null,
  directAcctCdNm: null,
  hospChartNo: null,
  creator: null,
  creatorNm: null,
  creatorIdNm: null,
  empUserId: null,
  empUserNm: null,
  empUserIdNm: null,
  salsTeamCd: null,
  useYn: null,
}

const allOption = { label: '전체', value: '' }

export const useCustomerAddManage = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: TestRequestPatientSearchParam
    searchParam: TestRequestPatientSearchParam
    directAcctNmDisplay: string
    retrustCustDisplay: string
    creatorDisplay: string
    salsPicDisplay: string
  }>({ version: 1 })

  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { useCodeOptions } = useSystemCode(['RQST', 'GD', 'SLTM'])
  const rqstOptions = useCodeOptions('RQST')
  const gdOptions = useCodeOptions('GD')
  const sltmOptions = useCodeOptions('SLTM')

  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([])
  const [directAcctNmDisplay, setDirectAcctNmDisplay] = useState('')
  const [retrustCustDisplay, setRetrustCustDisplay] = useState('')
  const [creatorDisplay, setCreatorDisplay] = useState('')
  const [salsPicDisplay, setSalsPicDisplay] = useState('')
  const [selectedPatient, setSelectedPatient] = useState<any>(null);
  const [refCdOptions, setRefCdOptions] = useState<refCdOption[]>([])
  const [originalRefItems, setOriginalRefItems] = useState<RefItemResponse[]>([]);
  const [additionalItemsDisplayData, setAdditionalItemsDisplayData] = useState<any[]>([]);

  const {
    values,
    handleChange: formikHandleChange,
    submitForm,
    searchParam,
    handleReset: handleSearchFormReset,
    formik,
    setValues,
    setSearchParams,
  } = useSearchForm(initialPatientSearchValues, () => {})

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
      setDirectAcctNmDisplay(draft.directAcctNmDisplay)
      setRetrustCustDisplay(draft.retrustCustDisplay)
      setCreatorDisplay(draft.creatorDisplay)
      setSalsPicDisplay(draft.salsPicDisplay)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values,
      searchParam,
      directAcctNmDisplay,
      retrustCustDisplay,
      creatorDisplay,
      salsPicDisplay,
    })
  }, [
    values,
    searchParam,
    directAcctNmDisplay,
    retrustCustDisplay,
    creatorDisplay,
    salsPicDisplay,
    saveDraft,
  ])

  const { callApi: getRefCd } = useApi({
    api: tstReferenceService.getSelectReferences,
    onSuccess: (res: TestReferenceResponse[]) => {
      const mapped = res.map(item => ({
        ...item,
        label: item.refNm,
        value: item.refCd,
      }))
      setRefCdOptions(mapped)
    },
  })

  useEffect(() => {
    getRefCd({})
  }, []);

  const additionalItemsParams = React.useMemo(() => {
    if (!selectedPatient) return null;
    return {
      tstReqDt: selectedPatient.tstReqDt,
      tstReqNo: selectedPatient.tstReqNo,
    };
  }, [selectedPatient]);

  const getAdditionalItems = useCallback(async (params: { tstReqDt: string, tstReqNo: string | number } | null): Promise<any> => {
    if (!params?.tstReqDt || params?.tstReqNo == null) {
      setOriginalRefItems([]);
      setAdditionalItemsDisplayData([]);
      return;
    }
    try {
      const [savedRes, tstItemsRes] = await Promise.all([
        testRequestService.findRefItemsByTstReqDtAndTstReqNo(params.tstReqDt, String(params.tstReqNo)),
        testRequestService.getTstItemsByPatient(params.tstReqDt, Number(params.tstReqNo)),
      ]);

      const tstCds = [...new Set(tstItemsRes.data.map((i: any) => i.tstCd))];
      const additionalInfoArrays = await Promise.all(
        tstCds.map((tstCd: any) =>
          testRequestService.getAdditionalInfoByTestCode(tstCd).then((r: any) => r.data)
        )
      );

      // 기준 항목(bts_ref_item 정의)과 저장된 항목(rbs_ref_item 값)의 합집합으로 표시.
      // tst_cd 연관 항목은 참조값이 없어도 항상 노출되어야 하고,
      // tst_cd 무관 저장 항목도 함께 노출되어야 함(TestRequest.tsx와 동일 패턴).
      const defMap = new Map<string, AdditionalInfo>();
      (additionalInfoArrays.flat() as AdditionalInfo[]).forEach(info => {
        if (!defMap.has(info.refCd)) {
          defMap.set(info.refCd, info);
        }
      });
      const savedMap = new Map<string, RefItemResponse>(
        savedRes.data.map((item: RefItemResponse) => [item.refCd, item])
      );
      const allRefCds = new Set([...defMap.keys(), ...savedMap.keys()]);

      const displayItems = Array.from(allRefCds)
        .map(refCd => ({
          ...defMap.get(refCd),
          ...savedMap.get(refCd),
          refCd,
          estlYn: defMap.get(refCd)?.estlYn ?? false,
        }))
        .sort((a, b) => (a.refNm ?? '').localeCompare(b.refNm ?? ''));

      setOriginalRefItems(savedRes.data);
      setAdditionalItemsDisplayData(displayItems);
    } catch (error) {
      setOriginalRefItems([]);
      setAdditionalItemsDisplayData([]);
    }
  }, []);

  const handleSaveRefItems = useCallback(async (modifiedRows?: ModifiedRows) => {
    if (!selectedPatient) {
      openAlert('환자 선택', '저장할 환자를 선택해주세요.')
      return;
    }

    if (!modifiedRows) {
      openAlert('환자 선택', '변경사항이 없습니다.')
      return;
    }

    const { createdRows, updatedRows, deletedRows } = modifiedRows;
    if(createdRows.length === 0 && updatedRows.length === 0 && deletedRows.length === 0) {
      openAlert('알림', '변경된 내용이 없습니다.');
      return;
    }

    let currentRefItems: RefItemResponse[] = JSON.parse(JSON.stringify(originalRefItems));

    deletedRows.forEach(deletedRow => {
      const key = deletedRow.originalData?.refCd || deletedRow.refCd;
      currentRefItems = currentRefItems.filter(item => item.refCd !== key);
    });

    updatedRows.forEach(updatedRow => {
      const originalRefCd = updatedRow.originalData?.refCd || updatedRow.refCd;
      const index = currentRefItems.findIndex(item => item.refCd === originalRefCd);
      if (index !== -1) {
          currentRefItems[index] = { ...currentRefItems[index], ...updatedRow };
      } else {
          currentRefItems.push({ ...updatedRow });
      }
    });

    createdRows.forEach(newRow => {
      currentRefItems.push({ ...newRow });
    });

    const refItemsToSave: RefItem[] = currentRefItems
      .map(item => ({
          refCd: item.refCd,
          refCont: item.refCont || '',
      }));

    const uniqueRefItems = Array.from(new Map(refItemsToSave.map(item => [item.refCd, item])).values())
      .filter(item => item.refCd);

    const saveCommand: RefItemSaveCommand = {
      refItems: uniqueRefItems,
      hstCd: "HST_M",
      hstMemo: "참조항목 수정",
    };

    try {
      await testRequestService.saveRefItemsByTstReqDtAndTstReqNo(
          selectedPatient.tstReqDt,
          selectedPatient.tstReqNo,
          saveCommand
      );
      openAlert('성공', '참조항목이 성공적으로 저장되었습니다.');
      if (additionalItemsParams) {
        getAdditionalItems(additionalItemsParams);
      }
    } catch (error: any) {
        console.error("Failed to save additional items:", error);
        openAlert('에러', `참조항목 저장에 실패했습니다: ${error.message || error}`);
    }
  }, [selectedPatient, originalRefItems, openAlert, getAdditionalItems, additionalItemsParams]);

  const handleDeleteSelectedRefItems = useCallback(async (modifiedRows?: ModifiedRows) => {
    if (!selectedPatient) {
      openAlert('환자 선택', '저장할 환자를 선택해주세요.')
      return
    }

    const selected: any[] = modifiedRows?.selectedRows
      ? Array.isArray(modifiedRows.selectedRows)
        ? modifiedRows.selectedRows
        : [modifiedRows.selectedRows]
      : []

    if (selected.length === 0) {
      openAlert('알림', '삭제할 항목을 선택해주세요.')
      return
    }

    const refCds = selected.map((row: any) => row.refCd).filter(Boolean)
    if (refCds.length === 0) {
      openAlert('알림', '저장된 항목만 삭제할 수 있습니다.')
      return
    }

    try {
      await testRequestService.deleteRefItemsByTstReqDtAndTstReqNo(
        selectedPatient.tstReqDt,
        selectedPatient.tstReqNo,
        { refCds, hstCd: 'HST_M', hstMemo: '참조항목 삭제' }
      )
      openAlert('성공', '선택한 항목이 삭제되었습니다.')
      if (additionalItemsParams) {
        getAdditionalItems(additionalItemsParams)
      }
    } catch (error: any) {
      console.error('Failed to delete ref items:', error)
      openAlert('에러', `삭제에 실패했습니다: ${error.message || error}`)
    }
  }, [selectedPatient, openAlert, getAdditionalItems, additionalItemsParams])

  const topBtns = useMemo(
    () =>
      [
        { key: 'add', txt: '+ 추가', authorities: ['AU_RQR'] },
        { key: 'save', action: handleSaveRefItems, txt: '저장', authorities: ['AU_RQR'] },
        { key: 'del', action: handleDeleteSelectedRefItems, txt: '삭제', authorities: ['AU_RQR'] },
      ] as FormBtn[],
    [handleSaveRefItems, handleDeleteSelectedRefItems]
  )

  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement>
        | { target: { name: string; value: any } }
    ) => {
      if (e.target.value instanceof Date) {
        const formattedDate = dayjs(e.target.value).format('YYYY-MM-DD')
        formik.setFieldValue(e.target.name, formattedDate)
      } else {
        formikHandleChange(e as React.ChangeEvent<HTMLInputElement>)
      }
    },
    [formik, formikHandleChange]
  )

  const directAcctNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setDirectAcctNmDisplay(
          `${e.selectedItem.directAcctCd} - ${e.selectedItem.directAcctNm}`,
        )
        formik.setFieldValue('directAcctCd', e.selectedItem.directAcctCd)
      } else {
        setDirectAcctNmDisplay(e.value)
        formik.setFieldValue('directAcctCd', null)
      }
    },
    [formik],
  )
  const retrustCustAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setRetrustCustDisplay(
          `${e.selectedItem.custCd} - ${e.selectedItem.custNm}`,
        )
        formik.setFieldValue('custCds', [e.selectedItem.custCd])
      } else {
        setRetrustCustDisplay(e.value)
        formik.setFieldValue('custCds', e.value ? [e.value] : [])
      }
    },
    [formik],
  )
  const creatorAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCreatorDisplay(
          `${e.selectedItem.userId} - ${e.selectedItem.userNm}`,
        )
        formik.setFieldValue('creatorIdNm', e.selectedItem.userId)
      } else {
        setCreatorDisplay(e.value)
        formik.setFieldValue('creatorIdNm', e.value)
      }
    },
    [formik],
  )
  const salsPicAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setSalsPicDisplay(
          `${e.selectedItem.empUserId} - ${e.selectedItem.empUserNm}`,
        )
        formik.setFieldValue('empUserIdNm', e.selectedItem.empUserId)
      } else {
        setSalsPicDisplay(e.value)
        formik.setFieldValue('empUserIdNm', e.value)
      }
    },
    [formik],
  )

  useEffect(() => {
    const fetchInitialOptions = async () => {
      try {
        const salesOfficesRes = await testRequestService.getSalesOffices()
        const salesOptions = salesOfficesRes.data
          .map(office => ({
            label: office.deptNm,
            value: office.deptCd,
          }))
          .sort((a, b) => a.label.localeCompare(b.label))
        setSalesOfficeOptions([allOption, ...salesOptions])
      } catch (error) {
        console.error('Failed to fetch initial options:', error)
      }
    }
    fetchInitialOptions()
  }, [])

  const nonEmptySalesOfficeOptions = useMemo(
    () => salesOfficeOptions.filter(o => o.value !== ''),
    [salesOfficeOptions]
  )

  useEffect(() => {
    if (nonEmptySalesOfficeOptions.length === 1 && !values.deptCd) {
      formik.setFieldValue('deptCd', nonEmptySalesOfficeOptions[0].value)
    }
  }, [nonEmptySalesOfficeOptions, formik, values.deptCd])

  const isSingleOffice = nonEmptySalesOfficeOptions.length === 1

  const handleReset = useCallback(() => {
    handleSearchFormReset()
    setDirectAcctNmDisplay('')
    setRetrustCustDisplay('')
    setCreatorDisplay('')
    setSalsPicDisplay('')
    if (nonEmptySalesOfficeOptions.length === 1) {
      formik.setFieldValue('deptCd', nonEmptySalesOfficeOptions[0].value)
    }
  }, [handleSearchFormReset, nonEmptySalesOfficeOptions, formik])

  const patientListColumns: ColumnProps[] = [
    {
      header: '단계',
      field: 'tstReqStatCd',
      body: (rowData: PatientDetailResponse) => {
        const statusCode = rowData.tstReqStatCd
        const statusOption = rqstOptions.find(
          option => option.value === statusCode,
        )
        return statusOption ? statusOption.label : statusCode
      },
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      body: (row: PatientDetailResponse) => String(row.tstReqNo ?? ''),
    },
    {
      header: '수진자명',
      field: 'patNm',
    },
    {
      header: '고객코드',
      field: 'custCd',
    },
    {
      header: '고객명',
      field: 'custNm',
    },
    {
      header: '직접거래처',
      field: 'directAcctNm',
    },
    {
      header: '생년월일',
      field: 'patBday',
    },
    {
      header: '차트번호',
      field: 'hospChartNo',
    },
    {
      header: '나이',
      field: 'patAge',
      body: (row: PatientDetailResponse) => String(row.patAge ?? ''),
    },
    {
      header: '성별',
      field: 'patGenderCd',
      body: (rowData: PatientDetailResponse) => {
        const genderCode = rowData.patGenderCd
        const genderOption = gdOptions.find(option => option.value === genderCode)
        return genderOption ? genderOption.label : genderCode
      },
    },
    {
      header: '기타메모',
      field: 'memo',
    },
    {
      header: '영업소',
      field: 'bzoffiNm',
    },
    {
      header: '등록자',
      field: 'creator',
    },
    {
      header: '등록일시',
      field: 'createDtime',
      body: (row: PatientDetailResponse) =>
        row.createDtime
          ? dayjs(row.createDtime).format('YYYY-MM-DD HH:mm:ss')
          : '',
    },
  ]

  const parseOptionsFromFormat = (dataFormat?: string): string[] => {
    if (!dataFormat) return []
    const match = dataFormat.match(/\(([^)]+)\)/)
    if (!match) return []
    return match[1].split('|').map(s => s.trim())
  }

  const additionalItemsColumns = useMemo((): EditorColumnProps[] => {
    const existingRefCds = new Set(
      additionalItemsDisplayData.map((item: any) => item.refCd).filter(Boolean)
    )
    const availableRefCdOptions = refCdOptions.filter(o => !existingRefCds.has(o.value))

    return [
    {
      header: '참조코드',
      field: 'refCd',
      sortable: true,
      sortField: 'refNm',
      style: { width: '90px' },
      editorType: 'select',
      editorOptions: availableRefCdOptions.map(o => ({
        txt: o.label,
        val: o.value,
      })),
      body: (rowData: any) => {
        return rowData.refNm || refCdOptions.find(o => o.value === rowData.refCd)?.label || rowData.refCd;
      }
    },
    {
      header: '참조값',
      field: 'refCont',
      sortable: true,
      style: { width: '180px' },
      editor: (options: any) => {
        const refType = options.rowData.refType ??
          refCdOptions.find(o => o.value === options.rowData.refCd)?.refType ??
          'TA_IB'
        const dataFormat = options.rowData.dataFormat ??
          refCdOptions.find(o => o.value === options.rowData.refCd)?.dataFormat ??
          ''

        if (refType === 'TA_SB') {
          const selectOptions = parseOptionsFromFormat(dataFormat).map(v => ({ label: v, value: v }))
          return (
            <FormSelect
              value={options.value}
              options={selectOptions}
              optionLabel='label'
              optionValue='value'
              onChange={(e) => options.editorCallback?.(e.value)}
              placeholder='선택'
            />
          )
        }
        if (refType === 'TA_RB') {
          const radioOptions = parseOptionsFromFormat(dataFormat).map(v => ({ val: v, txt: v }))
          return (
            <div className='flex justify-center'>
              <FormRadioGroups
                name={options.rowData.refCd}
                inputData={radioOptions}
                value={options.value}
                onChange={(e) => options.editorCallback?.(e.value)}
              />
            </div>
          )
        }
        return (
          <InputText
            value={options.value ?? ''}
            onChange={(e) => options.editorCallback?.(e.target.value)}
          />
        )
      },
    },
  ]
  }, [additionalItemsDisplayData, refCdOptions])

  return {
    values,
    handleChange,
    submitForm,
    searchParam,
    handleReset,
    salesOfficeOptions,
    isSingleOffice,
    sltmOptions,
    directAcctNmDisplay,
    directAcctNmAutoCompleteHandleChange,
    retrustCustDisplay,
    retrustCustAutoCompleteHandleChange,
    creatorDisplay,
    creatorAutoCompleteHandleChange,
    salsPicDisplay,
    salsPicAutoCompleteHandleChange,
    patientListColumns,
    additionalItemsColumns,
    selectedPatient,
    setSelectedPatient,
    additionalItemsParams,
    getAdditionalItems,
    topBtns,
    additionalItemsDisplayData,
  }
}
