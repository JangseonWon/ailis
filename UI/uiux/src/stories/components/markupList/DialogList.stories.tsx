import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import type { Meta, StoryObj } from '@storybook/react'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

const meta: Meta<typeof Dialog> = {
  title: 'MarkupList/DialogList',
  component: Dialog,
  parameters: {
    layout: 'padded',
    componentSubtitle: '다이얼로그',
    controls: {
      exclude: /.*/g,
    },
  },
  tags: ['autodocs', '!dev'],
}

export default meta

type Story = StoryObj<typeof Dialog>

export const Default: Story = {
  tags: ['!dev', '!autodocs'],
  render: function Render(args) {
    const CustomDlg = useDialog(DialogType.CustomDlg)
    const PostSearchDlg = useDialog(DialogType.PostSearchDlg)
    return (
      <div className='flex flex-wrap items-start gap-2'>
        <Button
          severity='info'
          onClick={() => {
            CustomDlg.openDialog({
              data: {
                header: '안내',
                content: '업데이트가 있습니다 동의 하시겠습니까?',
                footer: {
                  close: { txt: '아니오' },
                  confirm: { txt: '예' },
                },
              },
            })
          }}
        >
          커스텀 다이얼로그
        </Button>
        <Button
          severity='info'
          onClick={() => {
            PostSearchDlg.openDialog({})
          }}
        >
          주소검색
        </Button>
      </div>
    )
  },
}

export const System: Story = {
  render: function Render(args) {
    const DepartmentDetailDlg = useDialog(DialogType.DepartmentDetailDlg)
    const AddRoleDlg = useDialog(DialogType.AddRoleDlg)
    const CodeDetailDlg = useDialog(DialogType.CodeDetailDlg)
    const MenuDetailDlg = useDialog(DialogType.MenuDetailDlg)
    const ResourcesSearchDlg = useDialog(DialogType.ResourcesSearchDlg)
    const FeatureAuthDetailDlg = useDialog(DialogType.FeatureAuthDetailDlg)
    const BatchDetailDlg = useDialog(DialogType.BatchDetailDlg)
    const TestSearchDlg = useDialog(DialogType.TestSearchDlg)
    const CustomerSearchDlg = useDialog(DialogType.CustomerSearchDlg)
    const UserSearchDlg = useDialog(DialogType.UserSearchDlg)
    const DepartmentSearchDlg = useDialog(DialogType.DepartmentSearchDlg)
    return (
      <div className='flex flex-wrap items-start gap-2'>
        <Button
          severity='info'
          onClick={() => {
            DepartmentDetailDlg.openDialog({})
          }}
        >
          부서등록
        </Button>
        <Button
          severity='info'
          onClick={() => {
            AddRoleDlg.openDialog({})
          }}
        >
          추가역할설정
        </Button>
        <Button
          severity='info'
          onClick={() => {
            CodeDetailDlg.openDialog({})
          }}
        >
          시스템코드등록
        </Button>
        <Button
          severity='info'
          onClick={() => {
            MenuDetailDlg.openDialog({})
          }}
        >
          메뉴관리등록
        </Button>
        <Button
          severity='info'
          onClick={() => {
            ResourcesSearchDlg.openDialog({})
          }}
        >
          리소스검색
        </Button>
        <Button
          severity='info'
          onClick={() => {
            TestSearchDlg.openDialog({})
          }}
        >
          검사코드조회
        </Button>
        <Button
          severity='info'
          onClick={() => {
            CustomerSearchDlg.openDialog({})
          }}
        >
          고객조회
        </Button>
        <Button
          severity='info'
          onClick={() => {
            UserSearchDlg.openDialog({})
          }}
        >
          임직원조회
        </Button>
        <Button
          severity='info'
          onClick={() => {
            DepartmentSearchDlg.openDialog({})
          }}
        >
          부서조회
        </Button>
        <Button
          severity='info'
          onClick={() => {
            FeatureAuthDetailDlg.openDialog({})
          }}
        >
          기능별권한등록
        </Button>
        <Button
          severity='info'
          onClick={() => {
            BatchDetailDlg.openDialog({})
          }}
        >
          배치작업등록
        </Button>
      </div>
    )
  },
}

export const Customer: Story = {
  render: function Render(args) {
    const CustomerHistoryViewDlg = useDialog(DialogType.CustomerHistoryViewDlg)
    const HospitalSearchDlg = useDialog(DialogType.HospitalSearchDlg)
    const ChargeDetailDlg = useDialog(DialogType.ChargeDetailDlg)
    const ChargeUploadDlg = useDialog(DialogType.ChargeUploadDlg)
    return (
      <div className='flex flex-wrap items-start gap-2'>
        <Button
          severity='info'
          onClick={() => {
            CustomerHistoryViewDlg.openDialog({})
          }}
        >
          고객데이타변경비교팝업
        </Button>
        <Button
          severity='info'
          onClick={() => {
            HospitalSearchDlg.openDialog({})
          }}
        >
          심평원병원검색
        </Button>
        <Button
          severity='info'
          onClick={() => {
            ChargeDetailDlg.openDialog({})
          }}
        >
          고객수가등록
        </Button>
        <Button
          severity='info'
          onClick={() => {
            ChargeUploadDlg.openDialog({})
          }}
        >
          고객수가업로드
        </Button>
      </div>
    )
  },
}
