import {
  DeptGrpItmTstReqDto,
  DeptGrpItmTstResDto,
} from '@/core/dto/tst/deptTstItm.dto'
import deptTstItmService from '@/core/services/tst/deptTstItm.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

export const useDeptGrpItmTst = (
  deptCd: string,
  tstCateCd: string | undefined,
  tstCateItmCd: string | undefined,
  setSelectedDeptTstRow: (v: any) => void,
  largeCateCd: string,
  mediumCateCd: string,
  onOperationComplete?: () => void,
  existingItems: any[] = []
) => {
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])
  const apiParams = useMemo(() => {
    return {
      deptCd: deptCd,
      tstCateCd: tstCateCd,
      tstCateItmCd: tstCateItmCd,
      refreshKey,
    }
  }, [deptCd, tstCateCd, tstCateItmCd, refreshKey])

  const itemParams = useMemo(() => {
    return {
      deptCd: deptCd,
      tstLargeCateCd: largeCateCd,
      tstMediumCateCd: mediumCateCd,
      tstCateCd: tstCateCd,
      tstCateItemCd: tstCateItmCd,
      refreshKey,
    }
  }, [deptCd, largeCateCd, mediumCateCd, tstCateCd, tstCateItmCd, refreshKey])

  const deptGrpItmTstColumn: ColumnProps[] = useMemo(
    () => [
      //bbs_dept_grp_itm_tst
      {
        header: '검사코드',
        field: 'tstCd',
        style: { width: '120px' },
      },
      {
        header: '검사명',
        field: 'tstNm',
        style: { textAlign: 'left' },
      },
    ],
    []
  )

  const { callApi: createDeptGrpTestItm } = useApi({
    api: (params: DeptGrpItmTstReqDto) =>
      deptTstItmService.registerDeptGrpItmTst(params),
    // onSuccess: () => {
    //   openAlert('등록 완료', '분류항목 검사종목이 등록되었습니다.')
    // },
    // onError: () => {
    //   openAlert('오류', '분류항목 검사종목 등록에 실패하였습니다.')
    // },
  })
  const { callApi: deleteDeptGrpTstItm } = useApi({
    api: (params: string) => deptTstItmService.deleteDeptGrpItmTst(params),
    // onSuccess: () =>
    //   openAlert('삭제 완료', '분류항목 검사종목이 삭제되었습니다.'),
    // onError: () => openAlert('오류', '분류항목 삭제에 실패하였습니다.'),
  })

  const handleAdd = useCallback(
    (modifiedRows: any) => {
      if (!modifiedRows) return
      const selected = modifiedRows?.selectedRows
      if (!selected || selected.length === 0) return

      if (!tstCateCd || !tstCateItmCd) {
        openAlert('오류', '분류그룹과 분류항목을 먼저 선택해주세요.')
        return
      }

      const duplicates = selected.filter((rowToAdd: any) =>
        existingItems.some(
          (existingRow: any) => existingRow.tstCd === rowToAdd.tstCd
        )
      )

      if (duplicates.length > 0) {
        openAlert('오류', '동일한 항목은 추가될 수 없습니다.')
        return
      }

      openConfirm(
        '등록 확인',
        '선택한 검사항목을 추가하시겠습니까?',
        async () => {
          const promises = selected.map((row: DeptGrpItmTstReqDto) => {
            const body = {
              deptCd: deptCd,
              tstCateCd: tstCateCd,
              tstCateItemCd: tstCateItmCd,
              tstCd: row.tstCd,
            }
            return createDeptGrpTestItm(body)
          })

          try {
            const results = await Promise.all(promises)
            const failedCount = results.filter(
              result => result === undefined
            ).length

            if (failedCount === 0) {
              openAlert('완료', '선택한 항목이 추가되었습니다.')
            } else if (failedCount === results.length) {
              openAlert('오류', '선택한 항목 추가에 실패했습니다.')
            } else {
              openAlert(
                '오류',
                `일부 항목(${failedCount}건) 추가에 실패했습니다.`
              )
            }
            refreshTable()
          } catch (e) {
            console.error('error:', e)
            openAlert('오류', '선택한 일부 항목 추가에 실패했습니다.')
          } finally {
            refreshTable()
            if (onOperationComplete) onOperationComplete()
            setSelectedDeptTstRow([])
          }
        }
      )
    },
    [
      deptCd,
      tstCateCd,
      tstCateItmCd,
      createDeptGrpTestItm,
      existingItems,
      onOperationComplete,
      refreshTable,
      setSelectedDeptTstRow,
      openConfirm,
      openAlert,
    ]
  )

  const handleDelete = useCallback(
    async (modifiedRows: any) => {
      if (!modifiedRows) return
      const selected = modifiedRows?.selectedRows
      if (!selected || selected.length === 0) return

      openConfirm('삭제 확인', '선택한 항목을 삭제하시겠습니까?', async () => {
        const promises = selected.map((row: DeptGrpItmTstResDto) => {
          return deleteDeptGrpTstItm(row.deptGrpItmTstId)
        })

        try {
          await Promise.all(promises)
          refreshTable()
          openAlert('삭제 완료', '선택한 항목이 삭제되었습니다.')
        } catch (e) {
          console.error('error:', e)
          openAlert('오류', '선택한 항목 삭제에 실패했습니다.')
        } finally {
          refreshTable()
          if (onOperationComplete) onOperationComplete()
        }
      })
    },
    [deleteDeptGrpTstItm, onOperationComplete, refreshTable]
  )

  return {
    deptGrpItmTstColumn,
    deptGrpItmTstApiParams: apiParams,
    handleAdd,
    handleDelete,
    itemParams,
  }
}
