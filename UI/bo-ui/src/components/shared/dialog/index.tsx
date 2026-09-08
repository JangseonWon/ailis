import BankHistoryDlg from '@components/shared/dialog/BankHistoryDig'
import BarcodePrintDlg from '@components/shared/dialog/BarcodePrintDlg'
import BatchDetailDlg from '@components/shared/dialog/BatchDetailDlg'
import BatchRunParamDlg from '@components/shared/dialog/BatchRunParamDlg'
import CardHistoryDlg from '@components/shared/dialog/CardHistoryDig'
import ChargeApproveDetailDlg from '@components/shared/dialog/ChargeApproveDetailDlg'
import ChargeApproveDlg from '@components/shared/dialog/ChargeApproveDlg'
import ChargeApproveHistoryDlg from '@components/shared/dialog/ChargeApproveHistoryDlg'
import ChargeDetailDlg from '@components/shared/dialog/ChargeDetailDlg'
import ChargeRecalcDlg from '@components/shared/dialog/ChargeRecalcDlg'
import ChargeUploadDlg from '@components/shared/dialog/ChargeUploadDlg'
import ClncSgnfEditDlg from '@components/shared/dialog/ClncSgnfEditDlg'
import CustomDlg from '@components/shared/dialog/CustomDlg'
import CustomerHistoryViewDlg from '@components/shared/dialog/CustomerHistoryViewDlg'
import CustomerSearchDlg from '@components/shared/dialog/CustomerSearchDlg'
import CustomerUpdateReasonDlg from '@components/shared/dialog/CustomerUpdateReasonDlg'
import FeatureAuthDetailDlg from '@components/shared/dialog/FeatureAuthDetailDlg'
import GeneUploadDlg from '@components/shared/dialog/GeneUploadDlg'
import HospitalSearchDlg from '@components/shared/dialog/HospitalSearchDlg'
import IfFieldMultiSelectDlg from '@components/shared/dialog/IfFieldMultiSelectDlg'
import NoticeTargetSelectDlg from '@components/shared/dialog/NoticeTargetSelectDlg'
import PostSearchDlg from '@components/shared/dialog/PostSearchDlg'
import RefValEditDlg from '@components/shared/dialog/RefValEditDlg'
import ResourcesSearchDlg from '@components/shared/dialog/ResourcesSearchDlg'
import SmsLogDetailDlg from '@components/shared/dialog/SmsLogDetailDlg'
import SmsSendDlg from '@components/shared/dialog/SmsSendDlg'
import SpcmCautionEditDlg from '@components/shared/dialog/SpcmCautionEditDlg'
import SpcmDescEditDlg from '@components/shared/dialog/SpcmDescEditDlg'
import TestCodeDetailDlg from '@components/shared/dialog/TestCodeDetailDlg'
import TestCodeUploadDlg from '@components/shared/dialog/TestCodeUploadDlg'
import TestDescEditDlg from '@components/shared/dialog/TestDescEditDlg'
import TestItemHistoryDlg from '@components/shared/dialog/TestItemHistoryDlg'
import TestItemSpecimenHistoryDlg from '@components/shared/dialog/TestItemSpecimenHistoryDlg'
import TestSearchDlg from '@components/shared/dialog/TestSearchDlg'
import UserSearchDlg from '@components/shared/dialog/UserSearchDlg'
import React from 'react'
import AddRoleDlg from './AddRoleDlg'
import CodeDetailDlg from './CodeDetailDlg'
import ConsentViewDlg from './ConsentViewDlg'
import CustReqPossTstItemSelectDlg from './CustReqPossTstItemSelectDlg'
import DepartmentDetailDlg from './DepartmentDetailDlg'
import DepartmentSearchDlg from './DepartmentSearchDlg'
import DeptTypeSelectDlg from './DeptTypeSelectDlg'
import HolyYearDetailDlg from './HolyYearDetailDlg'
import HpLoginUserDlg from './HpLoginUserDlg'
import MenuDetailDlg from './MenuDetailDlg'
import RequestSearchDlg from './RequestSearchDlg'
import TestApproveDlg from './TestApproveDlg'
import TestCancelDlg from './TestCancelDlg'
import TestDetailDlg from './TestDetailDlg'
import ResampleOrderDlg from './ResampleOrderDlg'
import TstAmendDetailDlg from './TstAmendDetailDlg'

export function DialogComponentList() {
  return (
    <>
      <DepartmentDetailDlg />
      <AddRoleDlg />
      <DepartmentSearchDlg />
      <DeptTypeSelectDlg />
      <CodeDetailDlg />
      <MenuDetailDlg />
      <ResourcesSearchDlg />
      <TestSearchDlg />
      <CustomerSearchDlg />
      <UserSearchDlg />
      <CustomDlg />
      <FeatureAuthDetailDlg />
      <BatchDetailDlg />
      <PostSearchDlg />
      <CustomerHistoryViewDlg />
      <HospitalSearchDlg />
      <ChargeDetailDlg />
      <ChargeUploadDlg />
      <ChargeRecalcDlg />
      <ChargeApproveDetailDlg />
      <ChargeApproveDlg />
      <ChargeApproveHistoryDlg />
      <TestCodeDetailDlg />
      <TestCodeUploadDlg />
      <RequestSearchDlg />
      <CustomerUpdateReasonDlg />
      <TestDetailDlg />
      <TestCancelDlg />
      <TestApproveDlg />
      <ConsentViewDlg />
      <TestItemHistoryDlg />
      <TestItemSpecimenHistoryDlg />
      <CardHistoryDlg />
      <BankHistoryDlg />
      <ClncSgnfEditDlg />
      <TestDescEditDlg />
      <RefValEditDlg />
      <SpcmDescEditDlg />
      <SpcmCautionEditDlg />
      <IfFieldMultiSelectDlg />
      <DeptTypeSelectDlg />
      <HpLoginUserDlg />
      <CustReqPossTstItemSelectDlg />
      <NoticeTargetSelectDlg />
      <BarcodePrintDlg />
      <SmsSendDlg />
      <SmsLogDetailDlg />
      <BatchRunParamDlg />
      <GeneUploadDlg />
      <HolyYearDetailDlg />
      <TstAmendDetailDlg />
      <ResampleOrderDlg />
    </>
  )
}
