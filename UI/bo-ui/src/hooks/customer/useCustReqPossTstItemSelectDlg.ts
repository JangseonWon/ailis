import chargeService from '@/core/services/customer/charge.service'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

interface SearchValues {
  tstCd: string
  tstNm: string
}

const initialValues: SearchValues = { tstCd: '', tstNm: '' }

interface TstCdRow {
  tstCd: string
  tstNm: string
}

interface Props {
  existingTstCds: string[]
  onConfirm: (selected: TstCdRow[]) => void
}

export const useCustReqPossTstItemSelectDlg = ({
  existingTstCds,
  onConfirm,
}: Props) => {
  const [tableData, setTableData] = useState<TstCdRow[]>([])
  const [selected, setSelected] = useState<TstCdRow[]>([])

  const { values, handleChange, submitForm, handleReset } = useSearchForm(
    initialValues,
    async (params) => {
      const res = await chargeService.getTstCdSimpleList({
        useYn: true,
        tstCd: params.tstCd || undefined,
        tstNm: params.tstNm || undefined,
      })
      const filtered = (res.data ?? []).filter(
        (r: TstCdRow) => !existingTstCds.includes(r.tstCd)
      )
      setTableData(filtered)
    }
  )

  const apiData = useMemo(
    () => ({
      getData: () => tableData,
      getDtData: () => Promise.resolve(tableData),
    }),
    [tableData]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      { selectionMode: 'multiple', style: { width: '36px' } },
      { header: '검사코드', field: 'tstCd', style: { width: '160px' } },
      { header: '검사명', field: 'tstNm' },
    ],
    []
  )

  const handleConfirm = useCallback(() => {
    if (selected.length === 0) return
    onConfirm(selected)
  }, [selected, onConfirm])

  const reset = useCallback(() => {
    handleReset()
    setTableData([])
    setSelected([])
  }, [handleReset])

  return {
    values,
    handleChange,
    submitForm,
    handleReset: reset,
    apiData,
    dtColumns,
    selected,
    setSelected,
    handleConfirm,
  }
}
