// ID - CUST_PRCE_APPR_REG
import chargeService from '@/core/services/customer/charge.service'
import { ApprovalStatus } from '@/core/enums/customer/charge.enums'
import {
  ApiDataTableSWR,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormText,
  FormTextarea,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import { useChargeApproveDetailDlg } from '@hooks/customer/chargeApprove/useChargeApproveDetailDlg'
import useDialog from '@hooks/shared/useDialog'
import { formatKrwAmount } from '@utils/shared/common.utils'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useState } from 'react'

export default function ChargeApproveDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.ChargeApproveDetailDlg)

  const [activeIndex, setActiveIndex] = useState<number>(0)

  const {
    charge,
    custOptions,
    tstCdOptions,
    isLoadingCust,
    isLoadingTstCd,
    currencyOptions,
    historyParams,
    standardChargeParams,
    selectedHistory,
    periodType,
    isSaving,
    isDeleting,
    isRequestingApproval,
    handleChange,
    setFieldValue,
    handleCustSelectChange,
    handleTstCdSelectChange,
    handleSave,
    handleRequestApproval,
    handleDelete,
    handleHistorySelect,
    dtColumns,
    dtColumns2,
  } = useChargeApproveDetailDlg({
    isDialogShow,
    custChargeId: dialogData?.custChargeId,
    dialogKind,
    onSaveSuccess: (savedCustChargeId: string) => {
      // 저장 성공: 목록 새로고침만, 다이얼로그는 유지
      actionTrigger('onSuccess')
    },
    onCloseSuccess: () => {
      // 결재요청/삭제 성공: 목록 새로고침 후 다이얼로그 닫기
      actionTrigger('onSuccess')
      closeDialog()
    },
  })

  const handleAmountChange = React.useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      handleChange({
        target: {
          name: e.target.name,
          value: e.target.value.replace(/,/g, ''),
        },
      })
    },
    [handleChange]
  )

  const headerTemplate =
    dialogKind === 'modify' ? '고객수가수정' : '고객수가등록'

  // 수정/저장 버튼 비활성화 조건
  const isSaveDisabled =
    periodType === 'PAST' ||
    (dialogKind === 'modify' &&
      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)

  // 결재 요청 버튼 표시 조건: 신규 등록이거나 LAST_T(임시저장) 상태
  const showRequestApprovalButton =
    dialogKind !== 'modify' || charge.lastApprStatCd === ApprovalStatus.TEMP_SAVE

  // 삭제 버튼 표시 조건: 수정 모드 + LAST_T 상태
  const showDeleteButton =
    dialogKind === 'modify' && charge.lastApprStatCd === ApprovalStatus.TEMP_SAVE

  const footerTemplate = (
    <div className='flex w-full justify-center gap-2 border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      {/* 저장은 보조 액션이므로 아웃라인으로 낮춰 결재 요청만 강조되도록 함 */}
      <Button
        disabled={isSaveDisabled || isSaving}
        label={dialogKind === 'modify' ? '수정' : '저장'}
        loading={isSaving}
        severity='secondary'
        size='large'
        outlined
        onClick={handleSave}
      />
      {/* 이 화면의 최종 액션이므로 severity 미지정(기본 primary)으로 유일한 solid 버튼 유지 */}
      {showRequestApprovalButton && (
        <Button
          disabled={isRequestingApproval}
          label='결재 요청'
          loading={isRequestingApproval}
          size='large'
          onClick={handleRequestApproval}
        />
      )}
      {showDeleteButton && (
        <Button
          disabled={isDeleting}
          label='삭제'
          loading={isDeleting}
          severity='danger'
          size='large'
          onClick={handleDelete}
        />
      )}
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '80vw' }}
      contentStyle={{ minHeight: '600px' }}
      visible={isDialogShow}
      blockScroll
      onShow={() => {
        // 개발자 도구 열 때 Dialog 애니메이션 충돌 방지
        requestAnimationFrame(() => {
          const dialog = document.querySelector('.p-dialog') as HTMLElement
          if (dialog) {
            dialog.style.transform = 'none'
          }
        })
      }}
      onHide={() => {
        closeDialog()
      }}
    >
      <>
        {dialogKind === 'modify' && periodType === 'PAST' && (
          <div className='mb-4 rounded border border-yellow-200 bg-yellow-50 p-3'>
            <p className='text-sm text-yellow-800'>
              과거 구간은 수정하거나 삭제할 수 없습니다.
            </p>
          </div>
        )}
        {dialogKind === 'modify' &&
          charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE && (
            <div className='mb-4 rounded border border-blue-200 bg-blue-50 p-3'>
              <p className='text-sm text-blue-800'>
                임시저장 상태에서만 수정이 가능합니다. (현재 상태:{' '}
                {charge.lastApprStatCd === ApprovalStatus.IN_PROGRESS
                  ? '결재중'
                  : charge.lastApprStatCd === ApprovalStatus.COMPLETED
                    ? '결재완료'
                    : charge.lastApprStatCd}
                )
              </p>
            </div>
          )}
        <TwDlgBodyInner>
          <Form>
            <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
              <FormField label='고객코드' required>
                <FormSelect
                  filter={true}
                  name='custMstId'
                  value={charge.custMstId || ''}
                  onChange={handleCustSelectChange}
                  options={custOptions}
                  optionLabel='label'
                  optionValue='value'
                  placeholder={isLoadingCust ? 'Loading...' : '고객코드/명 선택'}
                  loading={isLoadingCust}
                  disabled={dialogKind === 'modify'}
                />
              </FormField>
              <FormField label='고객명' required>
                <FormText>{charge.custNm ?? ''}</FormText>
              </FormField>
              <FormField label='시작일자' required>
                <FormDate
                  disabled={
                    periodType === 'PAST' ||
                    (dialogKind === 'modify' &&
                      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)
                  }
                  name='applyStartDt'
                  value={
                    charge.applyStartDt ? new Date(charge.applyStartDt) : null
                  }
                  onChange={e => setFieldValue('applyStartDt', e.value)}
                />
              </FormField>
              <FormField label='종료일자' required>
                <FormDate
                  disabled={
                    periodType === 'PAST' ||
                    (dialogKind === 'modify' &&
                      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)
                  }
                  name='applyEndDt'
                  value={charge.applyEndDt ? new Date(charge.applyEndDt) : null}
                  onChange={e => setFieldValue('applyEndDt', e.value)}
                />
              </FormField>
              <FormField label='검사코드' required>
                <FormSelect
                  filter={true}
                  name='tstCd'
                  value={charge.tstCd || ''}
                  onChange={handleTstCdSelectChange}
                  options={tstCdOptions}
                  optionLabel='label'
                  optionValue='value'
                  placeholder={isLoadingTstCd ? 'Loading...' : '검사코드/명 선택'}
                  loading={isLoadingTstCd}
                  disabled={dialogKind === 'modify'}
                />
              </FormField>
              <FormField label='검사명' required>
                <FormText>{charge.tstNm ?? ''}</FormText>
              </FormField>
              <FormField label='통화코드' required>
                <FormSelect
                  disabled
                  name='crcyCd'
                  value={charge.crcyCd ?? ''}
                  onChange={handleChange}
                  options={currencyOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='특별수가' required>
                <FormInput
                  disabled={
                    periodType === 'PAST' ||
                    (dialogKind === 'modify' &&
                      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)
                  }
                  name='specialCharge'
                  inputMode='numeric'
                  value={formatKrwAmount(charge.specialCharge)}
                  onChange={handleAmountChange}
                />
              </FormField>
              <FormField label='공급가액'>
                <FormInput
                  disabled={
                    periodType === 'PAST' ||
                    (dialogKind === 'modify' &&
                      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)
                  }
                  name='supval'
                  inputMode='numeric'
                  value={formatKrwAmount(charge.supval)}
                  onChange={handleAmountChange}
                />
              </FormField>
              <FormField label='부가세'>
                <FormInput
                  disabled={
                    periodType === 'PAST' ||
                    (dialogKind === 'modify' &&
                      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)
                  }
                  name='addtax'
                  inputMode='numeric'
                  value={formatKrwAmount(charge.addtax)}
                  onChange={handleAmountChange}
                />
              </FormField>
            </FormRow>
            <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
              <FormField label='메모'>
                <FormTextarea
                  disabled={
                    periodType === 'PAST' ||
                    (dialogKind === 'modify' &&
                      charge.lastApprStatCd !== ApprovalStatus.TEMP_SAVE)
                  }
                  name='remark'
                  value={charge.remark ?? ''}
                  onChange={handleChange}
                  rows={5}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwDlgBodyInner>
        <TwDlgBodyInner>
          <TabView
            activeIndex={activeIndex}
            onTabChange={e => setActiveIndex(e.index)}
          >
            <TabPanel header='고객수가이력'>
              <ApiDataTableSWR
                allowApiCall={!!historyParams}
                api={chargeService.getCharges}
                columns={dtColumns}
                dataKey='custChargeId'
                isHideTotal
                params={historyParams}
                scrollHeight='430px'
                scrollable
                selection={selectedHistory}
                selectionMode={dialogKind === 'modify' ? 'single' : undefined}
                sortMode='multiple'
                onSelectionChange={
                  dialogKind === 'modify' ? handleHistorySelect : undefined
                }
              />
            </TabPanel>
            <TabPanel header='수가정보'>
              <ApiDataTableSWR
                allowApiCall={!!standardChargeParams}
                api={chargeService.getStandardCharges}
                columns={dtColumns2}
                dataKey='stndChargeId'
                isHideTotal
                params={standardChargeParams}
                scrollHeight='430px'
                scrollable
              />
            </TabPanel>
          </TabView>
        </TwDlgBodyInner>
      </>
    </Dialog>
  )
}
