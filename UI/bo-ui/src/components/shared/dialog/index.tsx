import BatchDetailDlg from '@components/shared/dialog/BatchDetailDlg'
import ChargeApproveDetailDlg from '@components/shared/dialog/ChargeApproveDetailDlg'
import ChargeApproveDlg from '@components/shared/dialog/ChargeApproveDlg'
import ChargeApproveHistoryDlg from '@components/shared/dialog/ChargeApproveHistoryDlg'
import ChargeDetailDlg from '@components/shared/dialog/ChargeDetailDlg'
import ChargeUploadDlg from '@components/shared/dialog/ChargeUploadDlg'
import CustomDlg from '@components/shared/dialog/CustomDlg'
import CustomerHistoryViewDlg from '@components/shared/dialog/CustomerHistoryViewDlg'
import CustomerSearchDlg from '@components/shared/dialog/CustomerSearchDlg'
import FeatureAuthDetailDlg from '@components/shared/dialog/FeatureAuthDetailDlg'
import HospitalSearchDlg from '@components/shared/dialog/HospitalSearchDlg'
import PostSearchDlg from '@components/shared/dialog/PostSearchDlg'
import ResourcesSearchDlg from '@components/shared/dialog/ResourcesSearchDlg'
import TestCodeDetailDlg from '@components/shared/dialog/TestCodeDetailDlg'
import TestCodeUploadDlg from '@components/shared/dialog/TestCodeUploadDlg'
import TestSearchDlg from '@components/shared/dialog/TestSearchDlg'
import UserSearchDlg from '@components/shared/dialog/UserSearchDlg'
import React from 'react'
import AddRoleDlg from './AddRoleDlg'
import CodeDetailDlg from './CodeDetailDlg'
import DepartmentDetailDlg from './DepartmentDetailDlg'
import DepartmentSearchDlg from './DepartmentSearchDlg'
import MenuDetailDlg from './MenuDetailDlg'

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
