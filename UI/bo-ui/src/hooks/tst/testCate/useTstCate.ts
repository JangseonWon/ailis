import { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'
import {
  MediumCateCdResDto,
  TestCategoryUpdateReqDto,
  TstCategoryRegisterReqDto,
} from '@/core/dto/tst/tstCate.dto'
import systemCodeService from '@/core/services/system/systemCode.service'
import tstCateService from '@/core/services/tst/tstCate.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { getMessages } from '@utils/shared/common.utils'
import { useCallback, useEffect, useMemo, useState } from 'react'

const initialSearchValues: { useYn: boolean | '' } = {
  useYn: '',
}

export const useLargeCateTstCd = (upCd: string[]) => {
  const [largeCateTstCd, setLargeCateTstCd] = useState<SystemCodeResponse[]>()
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const { callApi: getLargeCateCd } = useApi({
    api: systemCodeService.getSystemCodes,
    onSuccess: data => {
      // upCd 배열을 기반으로 평탄화
      const merged = upCd.flatMap(upCd => data[upCd] || [])
      setLargeCateTstCd(merged)
    },
    onError: () => openAlert('오류', '대분류코드 조회에 실패하였습니다.'),
  })

  useEffect(() => {
    getLargeCateCd(upCd)
  }, [])
  return { largeCateTstCd }
}
export const useMediumCateTstCd = (
  largeCd?: string,
  useYn?: boolean,
  refreshKey?: number
) => {
  const [mediumCateTstCdList, setMediumCateTstCdList] =
    useState<MediumCateCdResDto[]>()
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { callApi: getMediumCateCd } = useApi({
    api: (params: { largeCd: string; useYn?: boolean }) =>
      tstCateService.getCategoriesByLargeCategory({
        largeCateCd: params.largeCd,
        useYn: params.useYn,
      }),
    onSuccess: (data: MediumCateCdResDto[]) => {
      setMediumCateTstCdList(data)
    },
    onError: () => openAlert('오류', '중분류 코드 조회에 실패하였습니다.'),
  })
  useEffect(() => {
    if (!largeCd) {
      // largeCd 없으면 중분류 초기화
      setMediumCateTstCdList([])
      return
    }
    getMediumCateCd({ largeCd, useYn })
  }, [largeCd, useYn, refreshKey])

  return { mediumCateTstCdList }
}

export const usehandleTstCate = (refreshTable?: () => void) => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { callApi: createTstCateCd } = useApi({
    api: (body: TstCategoryRegisterReqDto) =>
      tstCateService.registerCategory(body),
    onSuccess: () => {
      // openAlert('등록 완료', '중분류 코드가 등록되었습니다.')
    },
    onError: err =>
      openAlert(
        '오류',
        `중분류 코드 등록에 실패하였습니다. \n ${getMessages(err)}`
      ),
  })

  const { callApi: updateTstCateCd } = useApi({
    api: (params: { mediumCateCd: string; data: TestCategoryUpdateReqDto }) =>
      tstCateService.updateCategory(params.mediumCateCd, params.data),
    onSuccess: () => {
      // openAlert('수정 완료', '중분류 코드가 수정되었습니다.')
    },
    onError: err =>
      openAlert(
        '오류',
        `중분류 코드 수정에 실패하였습니다. \n ${getMessages(err)}`
      ),
  })

  const handleModifiedRows = (modifiedRows: any, selectedLargeCd: string) => {
    if (!modifiedRows) return

    const created = modifiedRows?.createdRows as TstCategoryRegisterReqDto[]
    const updated = modifiedRows?.updatedRows as TestCategoryUpdateReqDto[]

    const hasCreated = created && created.length > 0
    const hasUpdated = updated && updated.length > 0

    if (!hasCreated && !hasUpdated) return

    openConfirm('저장 확인', '해당 항목을 저장하시겠습니까?', async () => {
      const promises: Promise<any>[] = []

      if (hasCreated) {
        const bodies = created.map(row => ({
          ...row,
          tstLargeCateCd: selectedLargeCd,
          useYn: row.useYn ?? true,
        }))
        promises.push(...bodies.map(body => createTstCateCd(body)))
      }

      if (hasUpdated) {
        promises.push(
          ...updated.map(row =>
            updateTstCateCd({
              mediumCateCd: row.tstCateId,
              data: row,
            })
          )
        )
      }

      await Promise.all(promises)
      refreshTable?.()
    })
  }

  const { values, handleChange, setValues } = useSearchForm(initialSearchValues, () => {})

  const useYnParams = useMemo(
    () => ({
      useYn: values.useYn,
    }),
    [values.useYn]
  )
  const handleSearchYnTypeChange = useCallback(
    (e: { value: boolean | undefined }) => {
      handleChange({ target: { value: e.value, name: 'useYn' } })
    },
    [handleChange]
  )
  const useYnOptions = useMemo(
    () => [
      { val: '', txt: '전체' },
      { val: true, txt: '사용중' },
      { val: false, txt: '미사용' },
    ],
    []
  )

  return {
    handleModifiedRows,
    handleChange,
    handleSearchYnTypeChange,
    useYnParams,
    useYnOptions,
    values,
    setValues,
  }
}
