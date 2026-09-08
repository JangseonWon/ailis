import {
  TestItemGeneRegisterRequest,
  TestItemGeneResponse,
  TestItemListResponse,
} from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface UseTabTestGeneProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}

export const useTstGene = ({
  selectedItem,
  activeIndex,
}: UseTabTestGeneProps) => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openGeneUploadDialog } = useDialog(DialogType.GeneUploadDlg)
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [leftKeyword, setLeftKeyword] = useState<string>('')
  const [rightKeyword, setRightKeyword] = useState<string>('')
  const [leftSearch, setLeftSearch] = useState<{
    tstCd: string
    keyword: string
  } | null>(null)
  const [rightSearch, setRightSearch] = useState<{
    tstCd: string
    keyword: string
  } | null>(null)

  useEffect(() => {
    setLeftKeyword('')
    setRightKeyword('')
  }, [selectedItem?.tstCd])

  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  const apiParams = useMemo(
    () => ({
      tstCd: selectedItem?.tstCd,
      keyword:
        leftSearch?.tstCd === selectedItem?.tstCd
          ? leftSearch?.keyword
          : undefined,
      refreshKey,
    }),
    [selectedItem?.tstCd, leftSearch, refreshKey]
  )

  const geneApiParams = useMemo(
    () => ({
      tstCd: selectedItem?.tstCd,
      keyword:
        rightSearch?.tstCd === selectedItem?.tstCd
          ? rightSearch?.keyword
          : undefined,
      refreshKey,
    }),
    [selectedItem?.tstCd, rightSearch, refreshKey]
  )

  const { callApi: createGeneItem } = useApi({
    api: (params: TestItemGeneRegisterRequest) =>
      tstItemService.registerGeneItem(params),
    onSuccess: () => {
      refreshTable()
    },
  })

  const { callApi: deleteGeneItem } = useApi({
    api: (params: string) => tstItemService.deleteGeneItem(params),
    onSuccess: () => {
      refreshTable()
    },
  })

  const handleAdd = useCallback(
    async (modifiedRows: any) => {
      if (!modifiedRows) return
      const selected = modifiedRows?.selectedRows
      if (!selected || selected.length === 0) return

      openConfirm('등록 확인', '선택한 항목을 등록하시겠습니까?', async () => {
        try {
          await Promise.all(
            selected.map((row: TestItemGeneResponse) =>
              createGeneItem({ tstCd: selectedItem?.tstCd, geneCd: row.geneCd })
            )
          )
          refreshTable()
          openAlert('성공', '선택된 항목이 추가되었습니다.')
        } catch (error) {
          openAlert('실패', '항목 추가 중 오류가 발생했습니다.')
        }
      })
    },
    [selectedItem?.tstCd, createGeneItem, refreshTable, openConfirm, openAlert]
  )

  const handleDelete = useCallback(
    async (modifiedRows: any) => {
      if (!modifiedRows) return
      const selected = modifiedRows?.selectedRows
      if (!selected || selected.length === 0) return

      openConfirm('삭제 확인', '선택한 항목을 삭제하시겠습니까?', async () => {
        try {
          await Promise.all(
            selected.map((row: TestItemGeneResponse) =>
              deleteGeneItem(row.itemGeneId)
            )
          )
          refreshTable()
          openAlert('성공', '선택된 항목 삭제에 성공하였습니다.')
        } catch (error) {
          openAlert('오류', '항목 삭제 중 오류가 발생하였습니다.')
        }
      })
    },
    [deleteGeneItem, refreshTable, openConfirm, openAlert]
  )

  const handleLeftSearch = useCallback(() => {
    if (!selectedItem?.tstCd) return
    setLeftSearch({ tstCd: selectedItem.tstCd, keyword: leftKeyword })
  }, [leftKeyword, selectedItem?.tstCd])

  const handleRightSearch = useCallback(() => {
    if (!selectedItem?.tstCd) return
    setRightSearch({ tstCd: selectedItem.tstCd, keyword: rightKeyword })
  }, [rightKeyword, selectedItem?.tstCd])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'geneCd',
      },
      {
        header: 'Alias',
        field: 'geneNm',
        style: {
          textAlign: 'left',
        },
      },
    ],
    []
  )

  const dtColumns2: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'geneCd',
      },
      {
        header: 'Alias',
        field: 'geneNm',
        style: { textAlign: 'left' },
      },
    ],
    []
  )

  const handleOpenGeneUploadDlg = useCallback(() => {
    openGeneUploadDialog({
      data: { tstCd: selectedItem?.tstCd },
      actions: { refresh: refreshTable },
    })
  }, [selectedItem?.tstCd, openGeneUploadDialog, refreshTable])

  return {
    leftKeyword,
    setLeftKeyword,
    rightKeyword,
    setRightKeyword,
    handleLeftSearch,
    handleRightSearch,
    dtColumns,
    dtColumns2,
    apiParams,
    geneApiParams,
    handleAdd,
    handleDelete,
    handleOpenGeneUploadDlg,
  }
}
