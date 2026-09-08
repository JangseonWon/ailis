import { useEffect, useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuthStore } from '@/store/useAuthStore'
import testRequestService from '@/core/services/testRequest.service'
import testItemService from '@/core/services/testItem.service'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import useDialog from '@/hooks/shared/useDialog'
import { DialogType } from '@/core/enums/common.enums'
import type { RefItemSaveCommand, TstItemSaveCommand } from '@/core/dto/testRequest.dto'

const toDateString = (date: Date | null | undefined): string => {
  if (!date) return ''
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

const today = new Date()

export interface TestItemRow {
  id: string
  tstCd: string
  tstNm: string
  spcmCd: string
  spcmNm: string
  specimens: { spcmCd: string; spcmNm: string }[]
}

export interface AdditionalInfoRow {
  refItemId: string
  refCd: string
  refNm: string
  refEngNm: string | null
  estlYn: boolean
  sourceTstCds: string[]
  refType: string | null
  dataFormat: string | null
  refMinVal: number | null
  refMaxVal: number | null
}

export function useTestRequestFormKo() {
  const navigate = useNavigate()
  const { patientId } = useParams<{ patientId?: string }>()
  const isEditMode = !!patientId
  const { user } = useAuthStore()

  const { t, i18n } = useTranslation('page/TestRequestForm')
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { useCodeOptions } = useSystemCode(['LG'])
  const rawReportLanOptions = useCodeOptions('LG')

  const reportLanOptions = useMemo(
    () =>
      rawReportLanOptions.map((o) => ({
        ...o,
        label: t(`reportLan.${o.value}`, { defaultValue: o.label }),
      })),
    [rawReportLanOptions, t],
  )

  const [patNm, setPatNm] = useState('')
  const [hospChartNo, setHospChartNo] = useState('')
  const [patBday, setPatBday] = useState<Date | null>(null)
  const [patAge, setPatAge] = useState('')
  const [patGenderCd, setPatGenderCd] = useState('')
  const [spcmTakeDt, setSpcmTakeDt] = useState<Date | null>(null)
  const [spcmCnt, setSpcmCnt] = useState('')
  const [tstReqDivCd, setTstReqDivCd] = useState('RQDV_NR')
  const [mediSbjtNm, setMediSbjtNm] = useState('')
  const [sikRoom, setSikRoom] = useState('')
  const [drNm, setDrNm] = useState('')
  const [reportLanCd, setReportLanCd] = useState(() => (user?.frgnAcctYn ? 'LG_EN' : 'LG_KO'))
  const [remark, setRemark] = useState('')

  const [testItems, setTestItems] = useState<TestItemRow[]>([])
  const [selectedTestItems, setSelectedTestItems] = useState<TestItemRow[]>([])
  const [dlgVisible, setDlgVisible] = useState(false)

  const [addOnItems, setAddOnItems] = useState<AdditionalInfoRow[]>([])
  const [addOnItemsValues, setAddOnItemsValues] = useState<Record<string, string>>({})

  // 생년월일 변경 시 만나이 자동계산
  useEffect(() => {
    if (!patBday) return
    const today = new Date()
    let age = today.getFullYear() - patBday.getFullYear()
    const hasBirthdayPassed =
      today.getMonth() > patBday.getMonth() ||
      (today.getMonth() === patBday.getMonth() && today.getDate() >= patBday.getDate())
    if (!hasBirthdayPassed) age -= 1
    setPatAge(String(age))
  }, [patBday])

  // edit 모드: 기존 데이터 로드
  useEffect(() => {
    if (!isEditMode || !patientId) return

    const loadDetail = async () => {
      try {
        const res = await testRequestService.getTstRequestDetail(patientId)
        const detail = res.data

        setPatNm(detail.patNm)
        setHospChartNo(detail.hospChartNo ?? '')
        setPatBday(detail.patBday ? new Date(detail.patBday) : null)
        setPatAge(detail.patAge != null ? String(detail.patAge) : '')
        setPatGenderCd(detail.patGenderCd ?? '')
        setSpcmTakeDt(detail.spcmTakeDt ? new Date(detail.spcmTakeDt) : null)
        setSpcmCnt(detail.spcmCnt != null ? String(detail.spcmCnt) : '')
        setTstReqDivCd(detail.tstReqDivCd ?? 'RQDV_NR')
        setMediSbjtNm(detail.mediSbjtNm ?? '')
        setSikRoom(detail.sikRoom ?? '')
        setDrNm(detail.drNm ?? '')
        setRemark(detail.remark ?? '')
        setReportLanCd(detail.reportLanCd ?? (user?.frgnAcctYn ? 'LG_EN' : 'LG_KO'))

        // testItems 및 addOnItems 초기화
        const rows: TestItemRow[] = []
        const pendingRefItems: AdditionalInfoRow[] = []

        for (const item of detail.tstItems) {
          let specimens: { spcmCd: string; spcmNm: string }[] = []
          try {
            const specRes = await testItemService.getSpecimens(item.tstCd)
            specimens = specRes.data.map((s) => ({ spcmCd: s.spcmCd, spcmNm: s.spcmNm ?? '' }))
          } catch {
            // ignore
          }
          rows.push({
            id: item.tstCd,
            tstCd: item.tstCd,
            tstNm: item.tstNm,
            spcmCd: item.spcmCd ?? '',
            spcmNm: item.spcmNm ?? '',
            specimens,
          })

          try {
            const refRes = await testItemService.getRefItems(item.tstCd)
            for (const ref of refRes.data) {
              pendingRefItems.push({
                refItemId: ref.refItemId,
                refCd: ref.refCd,
                refNm: ref.refNm,
                refEngNm: ref.refEngNm,
                estlYn: ref.estlYn,
                sourceTstCds: [item.tstCd],
                refType: ref.refType ?? null,
                dataFormat: ref.dataFormat ?? null,
                refMinVal: ref.refMinVal ?? null,
                refMaxVal: ref.refMaxVal ?? null,
              })
            }
          } catch {
            // ignore
          }
        }

        setTestItems(rows)

        // addOnItems 머지
        const mergedRefItems: AdditionalInfoRow[] = []
        for (const item of pendingRefItems) {
          const existing = mergedRefItems.find((r) => r.refCd === item.refCd)
          if (existing) {
            existing.sourceTstCds.push(...item.sourceTstCds)
          } else {
            mergedRefItems.push({ ...item })
          }
        }
        setAddOnItems(mergedRefItems)

        // 기존 refItem 값 초기화
        const initialValues: Record<string, string> = {}
        for (const refItem of detail.refItems) {
          initialValues[refItem.refCd] = refItem.refCont
        }
        setAddOnItemsValues(initialValues)
      } catch {
        // ignore
      }
    }

    loadDetail()
  }, [isEditMode, patientId]) // eslint-disable-line react-hooks/exhaustive-deps

  const handleSelectTestItems = async (items: { tstCd: string; tstNm: string }[]) => {
    const existingTstCds = new Set(testItems.map((i) => i.tstCd))
    const newItems = items.filter((item) => !existingTstCds.has(item.tstCd))
    if (newItems.length === 0) return

    const addedRows: TestItemRow[] = []
    const pendingRefItems: AdditionalInfoRow[] = []

    for (const item of newItems) {
      let specimens: { spcmCd: string; spcmNm: string }[] = []
      try {
        const specRes = await testItemService.getSpecimens(item.tstCd)
        specimens = specRes.data.map((s) => ({ spcmCd: s.spcmCd, spcmNm: s.spcmNm ?? '' }))
      } catch {
        // ignore
      }
      const spcmCd = specimens[0]?.spcmCd ?? ''
      const spcmNm = specimens[0]?.spcmNm ?? ''

      addedRows.push({
        id: item.tstCd,
        tstCd: item.tstCd,
        tstNm: item.tstNm,
        spcmCd,
        spcmNm,
        specimens,
      })

      try {
        const refRes = await testItemService.getRefItems(item.tstCd)
        for (const ref of refRes.data) {
          pendingRefItems.push({
            refItemId: ref.refItemId,
            refCd: ref.refCd,
            refNm: ref.refNm,
            refEngNm: ref.refEngNm,
            estlYn: ref.estlYn,
            sourceTstCds: [item.tstCd],
            refType: ref.refType ?? null,
            dataFormat: ref.dataFormat ?? null,
            refMinVal: ref.refMinVal ?? null,
            refMaxVal: ref.refMaxVal ?? null,
          })
        }
      } catch {
        // ignore
      }
    }

    setTestItems((prev) => [...prev, ...addedRows])

    setAddOnItems((prev) => {
      const existingRefCds = new Map(prev.map((i) => [i.refCd, i]))
      const merged = prev.map((existing) => {
        const dup = pendingRefItems.find((n) => n.refCd === existing.refCd)
        if (dup) {
          return {
            ...existing,
            sourceTstCds: [...existing.sourceTstCds, ...dup.sourceTstCds],
          }
        }
        return existing
      })
      const uniqueNew = pendingRefItems.filter((n) => !existingRefCds.has(n.refCd))
      return [...merged, ...uniqueNew]
    })
  }

  const handleDeleteTestItems = () => {
    const selectedIds = new Set(selectedTestItems.map((i) => i.id))
    const removedTstCds = new Set(selectedTestItems.map((i) => i.tstCd))
    const remainingTstCds = new Set(
      testItems.filter((i) => !selectedIds.has(i.id)).map((i) => i.tstCd),
    )

    setTestItems((prev) => prev.filter((i) => !selectedIds.has(i.id)))
    setSelectedTestItems([])

    setAddOnItems((prev) =>
      prev
        .map((item) => ({
          ...item,
          sourceTstCds: item.sourceTstCds.filter(
            (tcd) => !removedTstCds.has(tcd) || remainingTstCds.has(tcd),
          ),
        }))
        .filter((item) => item.sourceTstCds.length > 0),
    )
  }

  const handleSave = async () => {
    if (!patNm.trim()) {
      openAlert(t('msg.alert'), t('msg.patNmRequired'))
      return
    }
    if (testItems.length === 0) {
      openAlert(t('msg.alert'), t('msg.testItemRequired'))
      return
    }

    const missingRequired = addOnItems.filter(
      (item) => item.estlYn && !addOnItemsValues[item.refCd]?.trim(),
    )
    if (missingRequired.length > 0) {
      const fieldNames = missingRequired
        .map((item) => (i18n.language === 'en' && item.refEngNm ? item.refEngNm : item.refNm))
        .join(', ')
      openAlert(t('msg.alert'), `${t('msg.addOnItemRequired')}: ${fieldNames}`)
      return
    }

    const tstItems: TstItemSaveCommand[] = testItems.map((item) => ({
      tstCd: item.tstCd,
      spcmCd: item.spcmCd || undefined,
    }))

    const refItems: RefItemSaveCommand[] = Object.entries(addOnItemsValues)
      .filter(([, val]) => val.trim() !== '')
      .map(([refCd, refCont]) => ({ refCd, refCont }))

    try {
      if (isEditMode && patientId) {
        await testRequestService.updateTstRequest(patientId, {
          tstReqDivCd,
          patNm: patNm.trim(),
          reportLanCd,
          patGenderCd: patGenderCd || undefined,
          patBday: patBday ? toDateString(patBday) : undefined,
          patAge: patAge ? Number(patAge) : undefined,
          hospChartNo: hospChartNo || undefined,
          mediSbjtNm: mediSbjtNm || undefined,
          drNm: drNm || undefined,
          sikRoom: sikRoom || undefined,
          spcmTakeDt: spcmTakeDt ? toDateString(spcmTakeDt) : undefined,
          spcmCnt: spcmCnt ? Number(spcmCnt) : undefined,
          remark: remark || undefined,
          tstItems: tstItems.length > 0 ? tstItems : undefined,
          refItems: refItems.length > 0 ? refItems : undefined,
        })
      } else {
        const custCd = user?.custCd ?? ''
        await testRequestService.saveTstRequest({
          custCd,
          tstReqDt: toDateString(today),
          tstReqDivCd,
          patNm: patNm.trim(),
          reportLanCd,
          patGenderCd: patGenderCd || undefined,
          patBday: patBday ? toDateString(patBday) : undefined,
          patAge: patAge ? Number(patAge) : undefined,
          hospChartNo: hospChartNo || undefined,
          mediSbjtNm: mediSbjtNm || undefined,
          drNm: drNm || undefined,
          sikRoom: sikRoom || undefined,
          spcmTakeDt: spcmTakeDt ? toDateString(spcmTakeDt) : undefined,
          spcmCnt: spcmCnt ? Number(spcmCnt) : undefined,
          remark: remark || undefined,
          tstItems: tstItems.length > 0 ? tstItems : undefined,
          refItems: refItems.length > 0 ? refItems : undefined,
        })
      }
      openAlert(t('msg.alert'), t('msg.saveSuccess'), t('msg.confirm'), () =>
        navigate('/TestRequest'),
      )
    } catch (err) {
      const errorCode = (err as any)?.response?.data?.errorCode
      const msg =
        errorCode === 'PATIENT_BILLING_LOCKED' ? t('msg.billingLocked') : t('msg.saveError')
      openAlert(t('msg.alert'), msg)
    }
  }

  return {
    isEditMode,
    user,
    patNm,
    setPatNm,
    hospChartNo,
    setHospChartNo,
    patBday,
    setPatBday,
    patGenderCd,
    setPatGenderCd,
    spcmTakeDt,
    setSpcmTakeDt,
    spcmCnt,
    setSpcmCnt,
    mediSbjtNm,
    setMediSbjtNm,
    sikRoom,
    setSikRoom,
    drNm,
    setDrNm,
    remark,
    setRemark,
    reportLanCd,
    setReportLanCd,
    reportLanOptions,
    testItems,
    selectedTestItems,
    setSelectedTestItems,
    dlgVisible,
    setDlgVisible,
    handleSelectTestItems,
    handleDeleteTestItems,
    handleUpdateSpecimen: (tstCd: string, spcmCd: string, spcmNm: string) => {
      setTestItems((prev) =>
        prev.map((item) => (item.tstCd === tstCd ? { ...item, spcmCd, spcmNm } : item)),
      )
    },
    handleSave,
    addOnItems,
    addOnItemsValues,
    setAddOnItemsValues,
  }
}
