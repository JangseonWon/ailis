import useApi from "@hooks/shared/api/useApi";
import systemCodeService from "@/core/services/system/systemCode.service";
import {DialogKind} from "@store/useGlobalStore";
import {SystemCodeResponse} from "@/core/dto/system/systemCode.dto";
import {useFormik} from "formik";
import * as Yup from "yup";
import {useEffect, useMemo} from "react";

const validationSchema = Yup.object().shape({
    cdNm: Yup.string().required('코드명은 필수입니다.'),
    sortOrder: Yup.number()
        .typeError('정렬순서는 숫자여야 합니다.')
        .required('정렬순서는 필수입니다.')
        .integer('정렬순서는 정수여야 합니다.')
        .min(0, '정렬순서는 0 이상이어야 합니다.')
});

const initialValues: SystemCodeResponse = {
    cd: '',
    cdNm: '',
    cdDesc: '',
    cateCd: '',
    depth: 0,
    upCd: '',
    sortOrder: 0,
    etc1: '',
    etc2: '',
    etc3: '',
    remark: '',
    useYn: true
}

interface UseCodeUpsertDlgProps {
    dialogKind: DialogKind
    dialogData?: any
    isDialogShow: boolean
    onSuccess: () => void
}

export const useCodeDetailDlg = ({
  dialogKind,
  dialogData,
  isDialogShow,
  onSuccess,
}: UseCodeUpsertDlgProps) => {
    // 시스템 등록 API
    const { callApi: createSystemCode } = useApi({
        api: systemCodeService.registerSystemCode,
        onSuccess: () => {
            alert('시스템 코드가 등록되었습니다.')
            dialogData?.refreshSystemCodeTable?.()
            onSuccess()
        }
    })

    // 시스템 수정 API
    const { callApi: updateSystemCode } = useApi({
        api: (params: SystemCodeResponse) =>
            systemCodeService.updateSystemCode(params.cd, params),
        onSuccess: () => {
            alert('시스템 코드가 수정되었습니다.')
            dialogData?.refreshSystemCodeTable?.()
            onSuccess()
        }
    })

    // 사용여부 옵션
    const useYnOptions = useMemo(
        () => [
            { label: '사용', value: true },
            { label: '미사용', value: false },
        ],
        []
    )

    // 폼 제출 핸들러
    const handleSubmit = (values: SystemCodeResponse) => {
        if (dialogKind === 'create') {
            createSystemCode(values)
        } else {
            updateSystemCode(values)
        }
    }

    // Formik 설정
    const formik = useFormik<SystemCodeResponse>({
        initialValues,
        validationSchema,
        onSubmit: handleSubmit,
    })

    useEffect(() => {
        if (dialogKind === 'modify' && dialogData) {
            const dataToSet = { ...initialValues, ...dialogData }
            Object.keys(dataToSet).forEach(key => {
                if (dataToSet[key] === null) {
                    dataToSet[key] = ''
                }
            })
            formik.setValues(dataToSet)
        } else {
            const createInitialValues = {
                ...initialValues,
                cateCd: dialogData?.cateCd || '',
                upCd: dialogData?.cateCd || '',
            };
            formik.setValues(createInitialValues)
        }
    }, [isDialogShow, dialogKind, dialogData])

    return {
        formik,
        useYnOptions,
    }
}