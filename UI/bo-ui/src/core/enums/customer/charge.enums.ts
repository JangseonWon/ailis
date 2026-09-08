/**
 * 고객 수가 승인 상태
 */
export enum ApprovalStatus {
  TEMP_SAVE = 'LAST_T', // 임시저장
  IN_PROGRESS = 'LAST_I', // 결재중
  COMPLETED = 'LAST_C', // 결재완료
}