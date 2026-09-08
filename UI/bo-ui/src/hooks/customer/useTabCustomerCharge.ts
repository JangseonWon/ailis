import { ChargeResponse, ChargeSearchParam } from '@/core/dto/customer/charge.dto'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { ColumnProps } from 'primereact/column'
import { useMemo, useEffect, useState, useCallback } from 'react'
import dayjs from 'dayjs'

const initialSearchValues: Partial<ChargeSearchParam> = {
  tstCd: '',
  refDt: null,
}

interface Props {
  custMstId: string | undefined
}

export const useTabCustomerCharge = ({ custMstId }: Props) => {
  const { getSystemCodeName } = useSystemCode(['LAST', 'CRCY'])
  const [tstCdNmDisplay, setTstCdNmDisplay] = useState('')

  const { searchParam, values, handleChange, handleReset, submitForm, formik } =
    useSearchForm(
      {
        ...initialSearchValues,
        custMstId: custMstId,
        includeHistory: true, // 이력 포함 조회
      },
      () => {}
    )

  useEffect(() => {
    if (custMstId) {
      formik.setFieldValue('custMstId', custMstId);
      formik.submitForm();
    }
  }, [custMstId, formik.submitForm, formik.setFieldValue]);

  const tstCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setTstCdNmDisplay(`${e.selectedItem.tstCd} - ${e.selectedItem.tstNm}`)
        formik.setFieldValue('tstCd', e.selectedItem.tstCd)
      } else {
        setTstCdNmDisplay(e.value)
        formik.setFieldValue('tstCd', e.value)
      }
    },
    [formik]
  )

  const customHandleReset = useCallback(() => {
    handleReset()
    setTstCdNmDisplay('')
  }, [handleReset])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '적용시작일자',
        field: 'applyStartDt',
        style: { width: '120px' },
      },
      {
        header: '적용종료일자',
        field: 'applyEndDt',
        style: { width: '120px' },
      },
      {
        header: '검사코드',
        field: 'tstCd',
      },
      {
        header: '검사명',
        field: 'tstNm',
      },
      {
        header: '통화코드',
        field: 'crcyCd',
        body: (rowData: ChargeResponse) =>
          getSystemCodeName('CRCY', rowData.crcyCd),
      },
      {
        header: '보험수가', // TODO: 'stndPrice' 필드 확인 필요
        field: 'stndPrice',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: ChargeResponse) =>
          rowData.stndPrice?.toLocaleString(),
      },
      {
        header: '특별수가',
        field: 'specialCharge',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: ChargeResponse) =>
          rowData.specialCharge?.toLocaleString(),
      },
      {
        header: '공급가액',
        field: 'supval',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: ChargeResponse) => rowData.supval?.toLocaleString(),
      },
      {
        header: '부가세',
        field: 'addtax',
        style: { width: '100px' },
        bodyStyle: { textAlign: 'right' },
        body: (rowData: ChargeResponse) => rowData.addtax?.toLocaleString(),
      },
      { header: '결재상신자', field: 'apprSubmsEmpNo' },
      {
        header: '결재상신일자',
        field: 'apprSubmsDtime',
        body: (rowData: ChargeResponse) => rowData.apprSubmsDtime ? dayjs(rowData.apprSubmsDtime).format('YYYY-MM-DD') : ''
      },
      {
        header: '결재상태',
        field: 'lastApprStatCd',
        body: (rowData: ChargeResponse) =>
          getSystemCodeName('LAST', rowData.lastApprStatCd),
      },
      {
        header: '결재완료일자',
        field: 'updateDtime',
        body: (rowData: ChargeResponse) => rowData.updateDtime ? dayjs(rowData.updateDtime).format('YYYY-MM-DD') : ''
      },
      { header: '등록자', field: 'creator' },
      {
        header: '등록일자',
        field: 'createDtime',
        body: (rowData: ChargeResponse) => rowData.createDtime ? dayjs(rowData.createDtime).format('YYYY-MM-DD') : ''
      },
    ],
    [getSystemCodeName]
  )

  return {
    values,
    searchParam,
    dtColumns,
    handleChange,
    submitForm,
    handleReset: customHandleReset,
    tstCdNmDisplay,
    tstCdNmAutoCompleteHandleChange,
  }
}