import {TestCodeMappingCommand, TestCodeMappingResponse} from '@/core/dto/customer/testCodeMapping.dto'
import testCodeMappingService from '@/core/services/customer/testCodeMapping.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { DialogKind } from '@store/useGlobalStore'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useCallback, useEffect, useState } from 'react'

const validationSchema = Yup.object().shape({
  custCd: Yup.string().required('고객명을 선택해주세요.'),
  custTstCd: Yup.string().required('고객 검사코드를 입력해주세요.'),
  tstCd: Yup.string().required('지놈 검사코드를 선택해주세요.'),
})

const initialValues: TestCodeMappingCommand = {
  custMstId: '',
  custCd: '',
  custTstCd: '',
  custSubTstCd: '',
  custTstNm: '',
  tstCd: '',
  tstNm: '',
}

interface UseTestCodeDetailDlgProps {
  dialogKind: DialogKind
  isDialogShow: boolean
  onSuccess: () => void
  dialogData?: TestCodeMappingResponse
}

export const useTestCodeDetailDlg = ({
  dialogKind,
  isDialogShow,
  onSuccess,
  dialogData, // Add dialogData here
}: UseTestCodeDetailDlgProps) => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const headerTemplate = dialogKind === 'create' ? '고객검사코드 맵핑 등록' : '고객검사코드 맵핑 수정';
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [tstCdNmDisplay, setTstCdNmDisplay] = useState('')

  const { callApi: createTestCodeMappingApi } = useApi({
    api: testCodeMappingService.createTestCodeMapping,
    onSuccess: () => {
      openAlert('성공', '저장되었습니다.')
      onSuccess()
    },
    onError: err => {
      console.error(err)
      openAlert('오류', '저장에 실패했습니다.')
    },
  })

  const { callApi: updateTestCodeMappingApi } = useApi({
    api: ({ id, command }: { id: string, command: TestCodeMappingCommand }) =>
      testCodeMappingService.updateTestCodeMapping(id, command),
    onSuccess: () => {
      openAlert('성공', '수정되었습니다.')
      onSuccess()
    },
    onError: err => {
      console.error(err)
      openAlert('오류', '수정에 실패했습니다.')
    },
  });

  const handleSubmit = (values: TestCodeMappingCommand) => {
    const command: TestCodeMappingCommand = {
      custMstId: values.custMstId || undefined,
      custCd: values.custCd,
      custTstCd: values.custTstCd,
      custSubTstCd: values.custSubTstCd || undefined,
      custTstNm: values.custTstNm || undefined,
      tstCd: values.tstCd || undefined,
      tstNm: values.tstNm || undefined,
    }

    if (dialogData && dialogData.custTstCdMpgId) {
      updateTestCodeMappingApi({ id: dialogData.custTstCdMpgId, command })
    } else {
      createTestCodeMappingApi(command)
    }
  }

  const formik = useFormik<TestCodeMappingCommand>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
  })

  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCustCdNmDisplay(
          `${e.selectedItem.custCd} - ${e.selectedItem.custNm}`
        )
        formik.setFieldValue('custCd', e.selectedItem.custCd)
        formik.setFieldValue('custMstId', e.selectedItem.custMstId)
        formik.setFieldTouched('custCd', false)
      } else {
        setCustCdNmDisplay(e.value)
        formik.setFieldValue('custCd', '')
        formik.setFieldValue('custMstId', '')
      }
    },
    [formik]
  )

  const tstCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setTstCdNmDisplay(e.selectedItem.tstCd)
        formik.setFieldValue('tstCd', e.selectedItem.tstCd)
        formik.setFieldValue('tstNm', e.selectedItem.tstNm)
        formik.setFieldTouched('tstCd', false)
      } else {
        setTstCdNmDisplay(e.value)
        formik.setFieldValue('tstCd', '')
        formik.setFieldValue('tstNm', '')
      }
    },
    [formik]
  )

  useEffect(() => {
    if (isDialogShow) {
      formik.resetForm()
      setCustCdNmDisplay('')
      setTstCdNmDisplay('')
      if (dialogKind === 'create') {
        formik.setValues(initialValues)
      } else if (dialogData && Object.keys(dialogData).length > 0 && dialogKind === 'modify') {
        formik.setValues({
          custMstId: dialogData.custMstId || '',
          custCd: dialogData.custCd || '',
          custTstCd: dialogData.custTstCd || '',
          custSubTstCd: dialogData.custSubTstCd || '',
          custTstNm: dialogData.custTstNm || '',
          tstCd: dialogData.tstCd || '',
          tstNm: dialogData.tstNm || '',
        });
        setCustCdNmDisplay(`${dialogData.custCd} - ${dialogData.custNm}`);
        setTstCdNmDisplay(dialogData.tstCd || '');
      }
    }
  }, [isDialogShow, dialogKind, dialogData]);

  return {
    headerTemplate,
    formik,
    custCdNmDisplay,
    tstCdNmDisplay,
    custCdNmAutoCompleteHandleChange,
    tstCdNmAutoCompleteHandleChange,
  }
}
