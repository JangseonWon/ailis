import { useEffect, useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuthStore } from '@/store/useAuthStore'
import testRequestService from '@/core/services/testRequest.service'
import testItemService from '@/core/services/testItem.service'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import useDialog from '@/hooks/shared/useDialog'
import { DialogType } from '@/core/enums/common.enums'
import type {
  LimsSendRuleInfo,
  RefItemSaveCommand,
  TstItemSaveCommand,
} from '@/core/dto/testRequest.dto'

const toDateString = (date: Date | null | undefined): string => {
  if (!date) return ''
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

const today = new Date()

export interface TestItemRowEn {
  id: string
  tstCd: string
  tstNm: string
  spcmCd: string
  spcmNm: string
  awbCom: string
  awbNo: string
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

export function useTestRequestFormEn() {
  const navigate = useNavigate()
  const { patientId } = useParams<{ patientId?: string }>()
  const isEditMode = !!patientId
  const { user } = useAuthStore()

  const { t } = useTranslation('page/TestRequestForm')
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { useCodeOptions } = useSystemCode(['FDCD'])
  const rawCarrierOptions = useCodeOptions('FDCD')

  const carrierOptions = useMemo(
    () => rawCarrierOptions.map((o) => ({ label: o.label, value: o.value })),
    [rawCarrierOptions],
  )

  const reportLanCd = 'LG_EN'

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
  const [remark, setRemark] = useState('')

  const [tstReqStatCd, setTstReqStatCd] = useState<string | null>(null)

  const [testItems, setTestItems] = useState<TestItemRowEn[]>([])
  const [selectedTestItems, setSelectedTestItems] = useState<TestItemRowEn[]>([])
  const [dlgVisible, setDlgVisible] = useState(false)

  const [addOnItems, setAddOnItems] = useState<AdditionalInfoRow[]>([])
  const [addOnItemsValues, setAddOnItemsValues] = useState<Record<string, string>>({})

  // LIMS 룰 기반 필수 sourceColumn 집합 (해외만)
  const [limsRequiredColumns, setLimsRequiredColumns] = useState<Set<string>>(new Set())

  useEffect(() => {
    if (!user?.frgnAcctYn || testItems.length === 0) {
      setLimsRequiredColumns(new Set())
      return
    }
    const tstCds = testItems.map((item) => item.tstCd)
    testRequestService
      .getLimsSendRules(tstCds)
      .then((res) => {
        const rules: LimsSendRuleInfo[] = res.data ?? []
        const columns = new Set<string>()
        for (const rule of rules) {
          for (const field of rule.requiredFields) {
            if (field.requiredYn && field.sourceColumn) {
              columns.add(field.sourceColumn)
            }
          }
        }
        setLimsRequiredColumns(columns)
      })
      .catch(() => setLimsRequiredColumns(new Set()))
  }, [user?.frgnAcctYn, testItems])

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
        setTstReqStatCd(detail.tstReqStatCd ?? null)
        setTstReqDivCd(detail.tstReqDivCd ?? 'RQDV_NR')
        setMediSbjtNm(detail.mediSbjtNm ?? '')
        setSikRoom(detail.sikRoom ?? '')
        setDrNm(detail.drNm ?? '')
        setRemark(detail.remark ?? '')

        const rows: TestItemRowEn[] = []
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
            awbCom: item.awbCom ?? '',
            awbNo: item.awbNo ?? '',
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

    const addedRows: TestItemRowEn[] = []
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
        awbCom: '',
        awbNo: '',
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

  const handleUpdateSpecimen = (tstCd: string, spcmCd: string, spcmNm: string) => {
    setTestItems((prev) =>
      prev.map((item) => (item.tstCd === tstCd ? { ...item, spcmCd, spcmNm } : item)),
    )
  }

  const handleUpdateTestItem = (tstCd: string, field: 'awbCom' | 'awbNo', value: string) => {
    setTestItems((prev) =>
      prev.map((item) => (item.tstCd === tstCd ? { ...item, [field]: value } : item)),
    )
  }

  // 선택 항목에 Carrier/AWB 일괄 반영 (Order List [+] 버튼)
  const handleBulkApplyAwb = (awbCom: string, awbNo: string) => {
    const selectedIds = new Set(selectedTestItems.map((i) => i.id))
    setTestItems((prev) =>
      prev.map((item) => (selectedIds.has(item.id) ? { ...item, awbCom, awbNo } : item)),
    )
    setSelectedTestItems([])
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
      openAlert(t('msg.alert'), t('msg.addOnItemRequired'))
      return
    }

    // 임신주수(TA0003) 형식 검증: 0~42주+0~6일 (예: 10+0, 12+3)
    const gestVal = addOnItemsValues['TA0003']?.trim()
    if (gestVal && !/^([0-9]|[1-3][0-9]|4[0-2])\+[0-6]$/.test(gestVal)) {
      openAlert(t('msg.alert'), t('msg.gestationalAgeFormat'))
      return
    }

    // 확정 조건(운송사+운송장번호 모두 입력)과 어긋나는 반쪽 입력 차단
    const awbHalfFilledItems = testItems.filter((item) => !!item.awbCom !== !!item.awbNo)
    if (awbHalfFilledItems.length > 0) {
      openAlert(
        t('msg.alert'),
        t('msg.awbPairRequired', { tstCds: awbHalfFilledItems.map((i) => i.tstCd).join(', ') }),
      )
      return
    }

    // LIMS 전송 필수값 검증 (해외 거래처만)
    if (user?.frgnAcctYn) {
      const tstCds = testItems.map((item) => item.tstCd)
      try {
        const rulesRes = await testRequestService.getLimsSendRules(tstCds)
        const rules: LimsSendRuleInfo[] = rulesRes.data ?? []
        const missingFields: string[] = []

        for (const rule of rules) {
          for (const field of rule.requiredFields) {
            if (!field.requiredYn || !field.sourceColumn) continue

            const refMatch = field.sourceColumn.match(/^refItems\((.+)\)$/)
            let value: string | undefined | null

            if (refMatch) {
              const refCd = refMatch[1]
              value = addOnItemsValues[refCd]?.trim() || null
            } else {
              switch (field.sourceColumn) {
                case 'patNm':
                  value = patNm.trim()
                  break
                case 'patBday':
                  value = patBday ? toDateString(patBday) : null
                  break
                case 'patAge':
                  value = patAge || null
                  break
                case 'patGenderCd':
                  value = patGenderCd || null
                  break
                case 'hospChartNo':
                  value = hospChartNo || null
                  break
                case 'mediSbjtNm':
                  value = mediSbjtNm || null
                  break
                case 'sikRoom':
                  value = sikRoom || null
                  break
                case 'drNm':
                  value = drNm || null
                  break
                case 'spcmTakeDt':
                  value = spcmTakeDt ? toDateString(spcmTakeDt) : null
                  break
                case 'spcmCnt':
                  value = spcmCnt || null
                  break
                case 'remark':
                  value = remark || null
                  break
                case 'spcmNm':
                  value = testItems.find((i) => i.tstCd === rule.tstCd)?.spcmCd || null
                  break
                case 'tstReqDt':
                  value = toDateString(today)
                  break
                case 'custCd':
                  value = user?.custCd || null
                  break
                default:
                  value = 'skip'
              }
            }

            if (value === 'skip') continue
            if (!value) {
              missingFields.push(
                `${t(`limsSendField.${field.fieldCd}`, field.fieldNm)}(${rule.tstCd})`,
              )
            }
          }
        }

        if (missingFields.length > 0) {
          openAlert(
            t('msg.alert'),
            t('msg.limsSendRuleMissing', { fields: missingFields.join(', ') }),
          )
          return
        }
      } catch {
        // 룰 조회 실패 시 검증 skip (백엔드에서 2차 검증함)
      }
    }

    // AWB·확정 상태는 저장 payload에 싣지 않음 — 확정은 저장 성공 후 confirm API(+버튼과 동일 경로)로 처리
    const tstItems: TstItemSaveCommand[] = testItems.map((item) => ({
      tstCd: item.tstCd,
      spcmCd: item.spcmCd || undefined,
      tstReqStatCd: 'RQST_W',
    }))

    const refItems: RefItemSaveCommand[] = Object.entries(addOnItemsValues)
      .filter(([, val]) => val.trim() !== '')
      .map(([refCd, refCont]) => ({ refCd, refCont }))

    let targetPatientId = patientId
    try {
      if (isEditMode && patientId) {
        await testRequestService.updateTstRequest(patientId, {
          tstReqDivCd,
          patNm: patNm.trim(),
          reportLanCd,
          tstReqStatCd: 'RQST_W',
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
        const res = await testRequestService.saveTstRequest({
          custCd,
          tstReqDt: toDateString(today),
          tstReqDivCd,
          patNm: patNm.trim(),
          reportLanCd,
          tstReqStatCd: 'RQST_W',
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
        targetPatientId = res.data.patientId
      }
    } catch (err) {
      const errorCode = (err as any)?.response?.data?.errorCode
      let msg: string
      if (errorCode === 'PATIENT_BILLING_LOCKED') {
        msg = t('msg.billingLocked')
      } else if (errorCode === 'LIMS_REQUIRED_FIELD_MISSING') {
        msg = (err as any)?.response?.data?.message ?? t('msg.saveError')
      } else {
        msg = t('msg.saveError')
      }
      openAlert(t('msg.alert'), msg)
      return
    }

    // 저장 성공 후: 운송사+운송장번호가 모두 입력된 항목은 확정 처리
    // (update가 항목을 재생성하므로 상세 재조회로 새 tstItemId를 얻어 confirm 호출)
    const awbItems = testItems.filter((item) => item.awbCom && item.awbNo)
    if (awbItems.length > 0 && targetPatientId) {
      try {
        const detailRes = await testRequestService.getTstRequestDetail(targetPatientId)
        const confirmItems = detailRes.data.tstItems
          .filter((d) => awbItems.some((a) => a.tstCd === d.tstCd))
          .map((d) => {
            const src = awbItems.find((a) => a.tstCd === d.tstCd)!
            return {
              tstItemId: d.tstItemId,
              tstCd: d.tstCd,
              spcmCd: d.spcmCd || undefined,
              awbCom: src.awbCom,
              awbNo: src.awbNo,
            }
          })
        await testRequestService.confirmTstRequest(targetPatientId, {
          tstItems: confirmItems,
        })
      } catch {
        // 신규 등록은 이미 저장이 성공한 상태 — 폼에서 재저장하면 중복 생성되므로 생성된 의뢰의 수정 폼으로 이동
        openAlert(t('msg.alert'), t('msg.confirmFailedAfterSave'), t('msg.confirm'), () => {
          if (!isEditMode) navigate(`/TestRequestForm/${targetPatientId}`)
        })
        return
      }
    }

    openAlert(t('msg.alert'), t('msg.saveSuccess'), t('msg.confirm'), () =>
      navigate('/TestRequest'),
    )
  }

  return {
    isEditMode,
    tstReqStatCd,
    user,
    carrierOptions,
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
    testItems,
    setTestItems,
    selectedTestItems,
    setSelectedTestItems,
    dlgVisible,
    setDlgVisible,
    handleSelectTestItems,
    handleDeleteTestItems,
    handleUpdateSpecimen,
    handleUpdateTestItem,
    handleBulkApplyAwb,
    handleSave,
    addOnItems,
    addOnItemsValues,
    setAddOnItemsValues,
    limsRequiredColumns,
  }
}
