import type { ExrtRow, ExrtSearchParam } from '@/core/dto/customer/exrt.dto'
import exrtService from '@/core/services/customer/exrt.service'
import { ModifiedRows } from '@components/shared/datatable/DataTableTopBtns'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useCallback, useRef, useState } from 'react'

type ExrtSearchState = ExrtSearchParam & {
  page: number
  size: number
}

const buildCurrentMonthRange = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = now.getMonth() + 1
  const firstDay = `${year}-${String(month).padStart(2, '0')}-01`
  const lastDay = new Date(year, month, 0).getDate()
  const lastDayStr = `${year}-${String(month).padStart(2, '0')}-${String(
    lastDay
  ).padStart(2, '0')}`
  return { firstDay, lastDayStr }
}

export const useExrtManagement = () => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const openAlertRef = useRef(openAlert)
  openAlertRef.current = openAlert
  const openConfirmRef = useRef(openConfirm)
  openConfirmRef.current = openConfirm

  const [searchParams, setSearchParams] = useState<ExrtSearchState>(() => {
    const { firstDay, lastDayStr } = buildCurrentMonthRange()
    return {
      stndDtFrom: firstDay,
      stndDtTo: lastDayStr,
      crcyCd: '',
      page: 0,
      size: 15,
    }
  })

  const { useCodeOptions } = useSystemCode(['CRCY'])
  const currencyOptions = useCodeOptions('CRCY')

  const handleSearch = useCallback(async () => {
    setSearchParams(prev => ({ ...prev, page: 0 }))
  }, [])

  const handleReset = useCallback(() => {
    const { firstDay, lastDayStr } = buildCurrentMonthRange()
    setSearchParams({
      stndDtFrom: firstDay,
      stndDtTo: lastDayStr,
      crcyCd: '',
      page: 0,
      size: 15,
    })
  }, [])

  // 일괄 저장 — 생성 + 수정 + 삭제 한번에 처리
  const handleSave = useCallback(async (modifiedRows?: ModifiedRows) => {
    if (!modifiedRows) return

    const { createdRows = [], updatedRows = [], deletedRows = [] } = modifiedRows

    if (
      createdRows.length === 0 &&
      updatedRows.length === 0 &&
      deletedRows.length === 0
    ) {
      openAlertRef.current('알림', '저장할 항목이 없습니다.')
      return
    }

    try {
      // 신규 행 입력값 검증
      for (const row of createdRows) {
        const exrtRow = row as ExrtRow
        if (!exrtRow.stndDt) throw new Error('기준일자를 입력해주세요.')
        if (!exrtRow.crcyCd) throw new Error('통화코드를 선택해주세요.')
        if (!exrtRow.stndExrt || exrtRow.stndExrt <= 0)
          throw new Error('기준환율은 0보다 큰 숫자를 입력해주세요.')
      }

      for (const row of updatedRows) {
        const exrtRow = row as ExrtRow
        if (!exrtRow.stndExrt || exrtRow.stndExrt <= 0)
          throw new Error('기준환율은 0보다 큰 숫자를 입력해주세요.')
      }

      // 신규 행 사전 중복 체크 (저장 전 검증)
      if (createdRows.length > 0) {
        const duplicates: string[] = []
        for (const row of createdRows) {
          const exrtRow = row as ExrtRow
          const res = await exrtService.getExrtsBy({
            stndDt: exrtRow.stndDt,
            crcyCd: exrtRow.crcyCd,
          })
          if (res.data && res.data.length > 0) {
            duplicates.push(
              `기준일자: ${exrtRow.stndDt}, 통화: ${exrtRow.crcyCd}`
            )
          }
        }
        if (duplicates.length > 0) {
          openAlertRef.current(
            '중복 등록',
            `이미 등록된 환율이 있습니다.\n${duplicates.join('\n')}`
          )
          return
        }
      }

      const creates = createdRows.map((row: any) => {
        const exrtRow = row as ExrtRow
        return exrtService.createExrt({
          stndDt: exrtRow.stndDt,
          crcyCd: exrtRow.crcyCd,
          stndExrt: Number(exrtRow.stndExrt),
        })
      })

      const updates = updatedRows.map((row: any) => {
        const exrtRow = row as ExrtRow
        return exrtService.updateExrt(exrtRow.exrtId, {
          stndExrt: Number(exrtRow.stndExrt),
        })
      })

      const deletes = (deletedRows as ExrtRow[]).map(r =>
        exrtService.deleteExrt(r.exrtId)
      )

      await Promise.all([...creates, ...updates, ...deletes])
      // params 참조 갱신 → ApiDataTable 재조회 트리거
      setSearchParams(prev => ({ ...prev, page: 0 }))
      openAlertRef.current('성공', '저장되었습니다.')
    } catch (error: any) {
      const errorMsg =
        error?.response?.data?.detail ||
        error?.response?.data?.message ||
        error?.message ||
        '환율 저장에 실패했습니다.'
      openAlertRef.current('오류', errorMsg)
    }
  }, [])

  return {
    currencyOptions,
    searchParams,
    setSearchParams,
    handleSearch,
    handleReset,
    handleSave,
  }
}
