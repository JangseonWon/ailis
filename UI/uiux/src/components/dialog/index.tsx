import React from 'react'
import AddRoleDlg from './AddRoleDlg'
import BatchDetailDlg from './BatchDetailDlg'
import ChargeApproveDetailDlg from './ChargeApproveDetailDlg'
import ChargeApproveDlg from './ChargeApproveDlg'
import ChargeApproveHistoryDlg from './ChargeApproveHistoryDlg'
import ChargeDetailDlg from './ChargeDetailDlg'
import ChargeUploadDlg from './ChargeUploadDlg'
import CodeDetailDlg from './CodeDetailDlg'
import CustomDlg from './CustomDlg'
import CustomerHistoryViewDlg from './CustomerHistoryViewDlg'
import CustomerSearchDlg from './CustomerSearchDlg'
import DepartmentDetailDlg from './DepartmentDetailDlg'
import DepartmentSearchDlg from './DepartmentSearchDlg'
import FeatureAuthDetailDlg from './FeatureAuthDetailDlg'
import HospitalSearchDlg from './HospitalSearchDlg'
import MenuDetailDlg from './MenuDetailDlg'
import PostSearchDlg from './PostSearchDlg'
import ResourcesSearchDlg from './ResourcesSearchDlg'
import TestCodeDetailDlg from './TestCodeDetailDlg'
import TestCodeUploadDlg from './TestCodeUploadDlg'
import TestSearchDlg from './TestSearchDlg'
import UserSearchDlg from './UserSearchDlg'

export function DialogComponentList() {
  return (
    <>
      <DepartmentDetailDlg />
      <AddRoleDlg />
      <DepartmentSearchDlg />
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
      <ChargeApproveDetailDlg />
      <ChargeApproveDlg />
      <ChargeApproveHistoryDlg />
      <TestCodeDetailDlg />
      <TestCodeUploadDlg />
    </>
  )
}
