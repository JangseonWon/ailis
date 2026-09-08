import {
  AdditionalInfo,
  ResampleOrderCommand,
  TestRequestResponse,
} from '@/core/dto/tst/testRequest.dto'
import testRequestService from '@/core/services/tst/testRequest.service'
import { getMessages } from '@/utils/shared/common.utils'
import {
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormText,
  FormTextarea,
} from '@components/index'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import {
  getExamplesFromDataFormat,
  parseOptionsFromRegex,
} from '@hooks/tst/testRequest/useTestRequest'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useEffect, useState } from 'react'

/** 서버가 강제 주입하는 원 의뢰번호 참조항목. 팝업에서는 입력받지 않는다 */
const RESAMPLE_ORIGIN_REF_CD = 'TA0093'

/**
 * 리샘플 의뢰 팝업 (검사결과보고서 [리샘플 의뢰] 버튼)
 *
 * - 변하지 않는 정보(거래처·검사·환자·검체종류·원 의뢰번호)는 읽기전용으로 표시만 하고 서버가 복사한다
 * - 채취일·검체수는 필수 입력, 진료과·의사는 원 의뢰 값으로 프리필
 * - 참조항목은 검사코드의 정의(bts_ref_item)를 불러와 유형별로 입력받는다 (TA0093 제외)
 * - 의뢰번호는 서버 자동 채번이라 입력 필드가 없다
 *
 * dialogData: 검사결과보고서 행 { tstReqDt, tstReqNo, tstCd, tstNm, directAcctNm, custNm, patientNm, hospChartNo }
 * actions: { refresh } — 저장 성공 시 목록 새로고침
 */
function ResampleOrderDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.ResampleOrderDlg
  )
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { getSystemCodeName } = useSystemCode(['GD'])

  const [patient, setPatient] = useState<TestRequestResponse | null>(null)
  const [spcmNm, setSpcmNm] = useState<string>('')
  const [addOnItems, setAddOnItems] = useState<AdditionalInfo[]>([])
  const [refValues, setRefValues] = useState<Record<string, string>>({})
  const [spcmTakeDt, setSpcmTakeDt] = useState<string>('')
  const [spcmCnt, setSpcmCnt] = useState<string>('1')
  const [mediSbjtNm, setMediSbjtNm] = useState<string>('')
  const [drNm, setDrNm] = useState<string>('')
  const [memo, setMemo] = useState<string>('')
  const [saving, setSaving] = useState(false)

  const srcTstReqDt: string = dialogData?.tstReqDt ?? ''
  const srcTstReqNo: number = dialogData?.tstReqNo ?? 0
  const tstCd: string = dialogData?.tstCd ?? ''
  // 원 의뢰 15자리 접수번호 (yyyyMMdd + 7자리). 표시용 — 서버도 같은 규칙으로 TA0093을 만든다
  const originKey = `${srcTstReqDt.replace(/-/g, '')}${String(srcTstReqNo).padStart(7, '0')}`

  // 열릴 때 원 의뢰 정보와 참조항목 정의를 불러온다
  useEffect(() => {
    if (!isDialogShow || !srcTstReqDt || !tstCd) return
    let cancelled = false
    ;(async () => {
      try {
        const [patientRes, itemsRes, addOnRes] = await Promise.all([
          testRequestService.getTestRequestPatient(srcTstReqDt, String(srcTstReqNo)),
          testRequestService.getTstItemsByPatient(srcTstReqDt, srcTstReqNo),
          testRequestService.getAdditionalInfoByTestCode(tstCd),
        ])
        if (cancelled) return
        setPatient(patientRes.data)
        setMediSbjtNm(patientRes.data.mediSbjtNm ?? '')
        setDrNm(patientRes.data.drNm ?? '')
        setSpcmNm(itemsRes.data.find(item => item.tstCd === tstCd)?.spcmNm ?? '')
        setAddOnItems(
          addOnRes.data
            .filter(item => item.refCd !== RESAMPLE_ORIGIN_REF_CD)
            .sort((a, b) => a.sortOrder - b.sortOrder)
        )
      } catch (err) {
        if (!cancelled) openAlert('오류', getMessages(err))
      }
    })()
    return () => {
      cancelled = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isDialogShow, srcTstReqDt, srcTstReqNo, tstCd])

  // 다이얼로그는 항상 마운트되어 있으므로 닫힐 때 상태를 초기화한다
  useEffect(() => {
    if (isDialogShow) return
    setPatient(null)
    setSpcmNm('')
    setAddOnItems([])
    setRefValues({})
    setSpcmTakeDt('')
    setSpcmCnt('1')
    setMediSbjtNm('')
    setDrNm('')
    setMemo('')
    setSaving(false)
  }, [isDialogShow])

  const setRefValue = (refCd: string, value: string) =>
    setRefValues(prev => ({ ...prev, [refCd]: value }))

  /** 참조항목 유형별 입력. 검사의뢰등록 화면(RefItemInputCell)과 같은 규칙, IME 우회 없이 직접 바인딩 */
  const renderRefInput = (item: AdditionalInfo) => {
    const value = refValues[item.refCd] ?? ''
    const handle = (e: any) => setRefValue(item.refCd, e.target?.value ?? e.value ?? '')
    switch (item.refType) {
      case 'TA_SB': {
        const options = parseOptionsFromRegex(item.dataFormat).map(v => ({ label: v, value: v }))
        return (
          <FormSelect
            name={item.refCd}
            optionLabel='label'
            optionValue='value'
            options={options}
            value={value}
            onChange={handle}
          />
        )
      }
      case 'TA_RB': {
        const radioOptions = parseOptionsFromRegex(item.dataFormat).map(v => ({ val: v, txt: v }))
        return (
          <FormRadioGroups
            inputData={radioOptions}
            name={item.refCd}
            value={value}
            onChange={handle}
          />
        )
      }
      default:
        return (
          <FormInput
            name={item.refCd}
            placeholder={getExamplesFromDataFormat(item.dataFormat)}
            value={value}
            onChange={handle}
          />
        )
    }
  }

  const handleSave = async () => {
    // 1. 채취 정보 필수값
    const missing: string[] = []
    if (!spcmTakeDt) missing.push('채취일')
    const cnt = parseInt(spcmCnt, 10)
    if (!spcmCnt || Number.isNaN(cnt) || cnt < 1) missing.push('검체수(1 이상)')
    // 2. 참조항목 필수값
    addOnItems
      .filter(item => item.estlYn && !(refValues[item.refCd] ?? '').trim())
      .forEach(item => missing.push(item.refNm))
    if (missing.length > 0) {
      openAlert('리샘플 의뢰', `필수값을 입력 부탁드립니다.\n- ${missing.join('\n- ')}`)
      return
    }
    // 3. 참조항목 형식 (select/radio 는 목록에서 고르므로 제외)
    const invalid = addOnItems.filter(item => {
      const value = (refValues[item.refCd] ?? '').trim()
      if (!value || !item.dataFormat) return false
      if (item.refType === 'TA_SB' || item.refType === 'TA_RB') return false
      return !new RegExp(item.dataFormat).test(value)
    })
    if (invalid.length > 0) {
      openAlert('리샘플 의뢰', `입력 형식이 올바르지 않습니다.\n- ${invalid.map(i => i.refNm).join('\n- ')}`)
      return
    }

    const body: ResampleOrderCommand = {
      srcTstReqDt,
      srcTstReqNo,
      tstCd,
      spcmTakeDt,
      spcmCnt: cnt,
      mediSbjtNm: mediSbjtNm.trim() || null,
      drNm: drNm.trim() || null,
      memo: memo.trim() || null,
      refItems: Object.entries(refValues)
        .filter(([, v]) => v.trim() !== '')
        .map(([refCd, refCont]) => ({ refCd, refCont })),
    }
    try {
      setSaving(true)
      const res = await testRequestService.saveResampleOrder(body)
      openAlert(
        '리샘플 의뢰',
        `재의뢰가 등록되었습니다.\n의뢰번호: ${res.data.tstReqDt} / ${res.data.tstReqNo}`
      )
      actionTrigger('refresh')
      closeDialog()
    } catch (err) {
      openAlert('오류', getMessages(err))
    } finally {
      setSaving(false)
    }
  }

  const footer = (
    <div className='flex justify-end gap-2'>
      <Button label='닫기' outlined severity='danger' onClick={() => closeDialog()} />
      {/* TODO: 권한 AU_RSMP 등록 후 AuthButton(authorities=['AU_RSMP'])으로 교체 */}
      <Button label='의뢰' loading={saving} onClick={handleSave} />
    </div>
  )

  return (
    <Dialog
      footer={footer}
      header='리샘플 의뢰'
      style={{ width: '760px' }}
      visible={isDialogShow}
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        {/* 원 의뢰 정보 (읽기전용, 서버가 복사) */}
        <FormRow rowType='half'>
          <FormField label='원 의뢰번호'>
            <FormText>{originKey}</FormText>
          </FormField>
          <FormField label='검사'>
            <FormText>{`${tstCd} ${dialogData?.tstNm ?? ''}`}</FormText>
          </FormField>
          <FormField label='거래처'>
            <FormText>{dialogData?.directAcctNm ?? ''}</FormText>
          </FormField>
          <FormField label='재수탁거래처'>
            <FormText>{dialogData?.custNm ?? ''}</FormText>
          </FormField>
          <FormField label='수진자'>
            <FormText>{dialogData?.patientNm ?? ''}</FormText>
          </FormField>
          <FormField label='성별'>
            <FormText>{getSystemCodeName('GD', patient?.patGenderCd ?? '') ?? ''}</FormText>
          </FormField>
          <FormField label='생년월일'>
            <FormText>{patient?.patBday ?? ''}</FormText>
          </FormField>
          <FormField label='차트번호'>
            <FormText>{dialogData?.hospChartNo ?? patient?.hospChartNo ?? ''}</FormText>
          </FormField>
          <FormField label='검체종류'>
            <FormText>{spcmNm}</FormText>
          </FormField>
        </FormRow>

        {/* 채취 정보 (입력) */}
        <FormRow rowType='half'>
          <FormField label='채취일' required>
            <FormDate
              name='spcmTakeDt'
              value={spcmTakeDt ? dayjs(spcmTakeDt).toDate() : null}
              onChange={(e: any) =>
                setSpcmTakeDt(e.value ? dayjs(e.value as Date).format('YYYY-MM-DD') : '')
              }
            />
          </FormField>
          <FormField label='검체수' required>
            <FormInput
              name='spcmCnt'
              value={spcmCnt}
              onChange={e => setSpcmCnt(e.target.value.replace(/[^0-9]/g, ''))}
            />
          </FormField>
          <FormField label='진료과'>
            <FormInput
              name='mediSbjtNm'
              value={mediSbjtNm}
              onChange={e => setMediSbjtNm(e.target.value)}
            />
          </FormField>
          <FormField label='의사명'>
            <FormInput name='drNm' value={drNm} onChange={e => setDrNm(e.target.value)} />
          </FormField>
        </FormRow>

        {/* 참조항목 (검사코드별 정의, TA0093 제외) */}
        {addOnItems.length > 0 && (
          <FormRow rowType='half'>
            {addOnItems.map(item => (
              <FormField
                key={item.refCd}
                label={item.refNm}
                required={item.estlYn}
              >
                {renderRefInput(item)}
              </FormField>
            ))}
          </FormRow>
        )}

        <FormRow rowType='full'>
          <FormField label='메모'>
            <FormTextarea
              name='memo'
              rows={2}
              value={memo}
              onChange={e => setMemo(e.target.value)}
            />
          </FormField>
        </FormRow>
      </TwDlgBodyInner>
    </Dialog>
  )
}

export default ResampleOrderDlg
