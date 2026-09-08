import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import {
  NoticeRegisterCommand,
  NoticeUpdateCommand,
} from '@/core/dto/system/notice.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import noticeService from '@/core/services/system/notice.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useFileUpload } from '@hooks/shared/useFileUpload'
import { FileItem } from '@store/useFileStore'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'

const validationSchema = Yup.object().shape({
  notiTypeCd: Yup.string().required('공지유형은 필수입니다.'),
  notiTitle: Yup.string().required('제목은 필수입니다.'),
  notiCont: Yup.string().required('내용은 필수입니다.'),
  putupYn: Yup.boolean().required('게시여부는 필수입니다.'),
})

const initialValues: NoticeRegisterCommand = {
  notiTypeCd: '',
  notiTitle: '',
  notiCont: '',
  putupYn: false,
  popNotiYn: false,
  topPutupStartDt: undefined,
  topPutupEndDt: undefined,
  rprsImgFileGrupId: undefined,
  notiAtchFileGrupId: undefined,
  notiTargetCds: [],
}

export const useNoticeDetail = () => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { openDialog: openTargetDlg } = useDialog(
    DialogType.NoticeTargetSelectDlg
  )
  const { notiId } = useParams<{ notiId: string }>()
  const { fileUpload, saveAttachedFile } = useFileUpload()
  const navigate = useNavigate()
  const isEditMode = useMemo(() => !!notiId, [notiId])

  // 파일 상태 관리
  const [rprsImgFiles, setRprsImgFiles] = useState<AttachedFile[]>([])
  const [atchFiles, setAtchFiles] = useState<AttachedFile[]>([])
  const [uploadRprsImgFile, setUploadRprsImgFile] = useState<File | null>(null)
  const [uploadAtchFiles, setUploadAtchFiles] = useState<FileItem[]>([])
  const [deletedAtchFileIds, setDeletedAtchFileIds] = useState<string[]>([])
  const [isRprsImgChanged, setIsRprsImgChanged] = useState(false)

  // 공지대상 상태 관리
  const [notiTargetCds, setNotiTargetCds] = useState<string[]>([])

  const { callApi: getNoticeDetailApi } = useApi({
    api: noticeService.getNoticeDetail,
    onSuccess: async data => {
      const targetCds = data.notiTargetCds ?? []
      // 내부(BO_ALL) 대상 공지는 팝업 개념이 없으므로 기존 데이터도 강제로 false 정규화
      formik.setValues({
        ...data,
        popNotiYn: targetCds.includes('BO_ALL') ? false : data.popNotiYn,
      })
      setNotiTargetCds(targetCds)

      // 수정 모드일 때 기존 파일 목록 로드
      if (isEditMode) {
        // 대표이미지 파일 로드
        if (data.rprsImgFileGrupId) {
          try {
            const response = await attachFileService.getFilesByGroupId(
              data.rprsImgFileGrupId
            )
            setRprsImgFiles(response.data ?? [])
          } catch (error) {
            console.error('대표이미지 파일 로드 실패:', error)
            setRprsImgFiles([])
          }
        } else {
          setRprsImgFiles([])
        }

        // 첨부파일 로드
        if (data.notiAtchFileGrupId) {
          try {
            const response = await attachFileService.getFilesByGroupId(
              data.notiAtchFileGrupId
            )
            setAtchFiles(response.data ?? [])
          } catch (error) {
            console.error('첨부파일 로드 실패:', error)
            setAtchFiles([])
          }
        }
      }
    },
  })

  const { callApi: registerNoticeApi } = useApi({
    api: noticeService.registerNotice,
    onSuccess: () => {
      openAlert('성공', '공지사항이 등록되었습니다.')
      navigate('/system/Notice')
    },
  })

  const { callApi: updateNoticeApi } = useApi({
    api: (params: { notiId: number; data: NoticeUpdateCommand }) =>
      noticeService.updateNotice(params.notiId, params.data),
    onSuccess: () => {
      openAlert('성공', '공지사항이 수정되었습니다.')
      navigate(`/system/NoticeView/${notiId}`)
    },
  })

  const handleSubmit = async (values: NoticeRegisterCommand) => {
    try {
      // 공지대상 검증
      if (notiTargetCds.length === 0) {
        openAlert('확인', '공지대상은 최소 1개 이상 선택해야 합니다.')
        return
      }

      let rprsImgFileGrupId = values.rprsImgFileGrupId
      let notiAtchFileGrupId = values.notiAtchFileGrupId

      // 1. 대표이미지 처리
      if (isRprsImgChanged) {
        // 기존 파일 삭제
        if (rprsImgFiles.length > 0 && rprsImgFileGrupId) {
          await attachFileService.deleteAttachedFile(rprsImgFileGrupId)
          rprsImgFileGrupId = null
        }

        // 신규 파일 업로드
        if (uploadRprsImgFile) {
          const saveAtchFileInfo = await attachFileService.uploadFile({
            file: uploadRprsImgFile,
            fileType: 'NOTICE',
          })

          const result = await attachFileService.saveAttachedFiles({
            attachedFileGroupId: values.rprsImgFileGrupId ?? null,
            newFiles: [
              {
                uploadType: 'NOTICE',
                filePath: saveAtchFileInfo.data.filePath,
                orgFileName: uploadRprsImgFile.name,
                realFileName: saveAtchFileInfo.data.realFileName,
                fileSize: uploadRprsImgFile.size,
                mimeType: uploadRprsImgFile.type,
                useYn: true,
                fileExtension: saveAtchFileInfo.data.fileExtension,
              },
            ],
          })

          rprsImgFileGrupId = result.data.attachedFileGroupId
        }
      }

      // 팝업공지는 대표이미지 필수
      if (values.popNotiYn && !rprsImgFileGrupId) {
        openAlert('확인', '팝업공지는 대표이미지가 필수입니다.')
        return
      }

      // 2. 첨부파일 처리

      // 삭제된 파일 개별 삭제
      if (deletedAtchFileIds.length > 0) {
        for (const fileId of deletedAtchFileIds) {
          try {
            await attachFileService.deleteAttachedFile(fileId)
          } catch (error) {
            console.error(`파일 삭제 실패 (ID: ${fileId}):`, error)
          }
        }
      }

      // 3. 신규 첨부파일 업로드
      const newFiles = uploadAtchFiles.filter(item => !item.isExisting)

      if (newFiles.length > 0) {
        // 기존 파일 그룹 ID 사용 (있으면)
        let tempGroupId = notiAtchFileGrupId || ''

        for (const fileItem of newFiles) {
          const uploadResponse = await fileUpload(fileItem.file, 'NOTICE')

          if (!uploadResponse.data) {
            openAlert('오류', `파일 업로드 실패: ${fileItem.file.name}`)
            return
          }

          const info = uploadResponse.data

          const saveResponse = await saveAttachedFile(
            fileItem.file,
            info.fileName || info.realFileName,
            'NOTICE',
            tempGroupId,
            info.filePath,
            info.fileExtension
          )

          if (!saveResponse.data?.attachedFileGroupId) {
            openAlert('오류', '파일 DB 저장에 실패했습니다.')
            return
          }

          tempGroupId = saveResponse.data.attachedFileGroupId
        }

        notiAtchFileGrupId = tempGroupId
      } else {
        // 신규 파일이 없고 모든 기존 파일이 삭제되었으면 그룹 ID를 null로
        const remainingFiles = uploadAtchFiles.filter(item => item.isExisting)
        if (remainingFiles.length === 0) {
          notiAtchFileGrupId = null
        }
      }

      // 4. 공지사항 데이터 저장
      const submitData = {
        ...values,
        rprsImgFileGrupId,
        notiAtchFileGrupId,
        notiTargetCds,
      }

      if (isEditMode && notiId) {
        updateNoticeApi({ notiId: parseInt(notiId), data: submitData })
      } else {
        registerNoticeApi(submitData)
      }
    } catch (error) {
      console.error('공지사항 저장 중 오류:', error)
      openAlert('오류', '공지사항 저장에 실패했습니다.')
    }
  }

  const formik = useFormik<NoticeRegisterCommand>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
    enableReinitialize: true,
  })

  useEffect(() => {
    setRprsImgFiles([])
    setAtchFiles([])
    setUploadRprsImgFile(null)
    setUploadAtchFiles([])
    setDeletedAtchFileIds([])
    setIsRprsImgChanged(false)
    setNotiTargetCds([])

    if (notiId) {
      getNoticeDetailApi(parseInt(notiId))
    }

    return () => {
      setRprsImgFiles([])
      setAtchFiles([])
      setUploadRprsImgFile(null)
      setUploadAtchFiles([])
      setDeletedAtchFileIds([])
      setIsRprsImgChanged(false)
      setNotiTargetCds([])
    }
  }, [notiId])

  // 대표이미지 핸들러
  const handleRprsImgChange = useCallback((file: File | null) => {
    setIsRprsImgChanged(true)
    setUploadRprsImgFile(file)
  }, [])

  const handleRprsImgDeleteSuccess = useCallback(() => {
    setIsRprsImgChanged(true)
    setRprsImgFiles([])
    setUploadRprsImgFile(null)
    formik.setFieldValue('rprsImgFileGrupId', undefined)
  }, [formik])

  // 첨부파일 핸들러
  const handleAtchFileChange = useCallback((files: FileItem[]) => {
    setUploadAtchFiles(files)
  }, [])

  const handleAtchFileDeleteSuccess = useCallback(() => {
    // FormFileMultiInput 내부에서 이미 파일이 제거되었으므로
    // 여기서는 추가 작업 불필요
  }, [])

  // deletedAtchFileIds를 uploadAtchFiles 변경 시 동기화
  useEffect(() => {
    const existingFileIds = atchFiles.map(f => f.attachedFileId)
    const currentFileIds = uploadAtchFiles
      .filter(f => f.isExisting)
      .map(f => f.tempAttachedFile.attachedFileId)

    const deleted = existingFileIds.filter(id => !currentFileIds.includes(id))
    setDeletedAtchFileIds(deleted)
  }, [uploadAtchFiles, atchFiles])

  // 공지대상 핸들러
  const handleOpenTargetDlg = useCallback(() => {
    openTargetDlg({
      data: { selectedCodes: notiTargetCds },
      actions: {
        onApply: (codes: string[]) => {
          setNotiTargetCds(codes)
          // 내부(BO_ALL) 대상 선택 시 팝업공지 옵션이 사라지므로 값도 리셋
          if (codes.includes('BO_ALL')) {
            formik.setFieldValue('popNotiYn', false)
          }
        },
      },
    })
  }, [notiTargetCds, openTargetDlg, formik])

  const handleTargetRemove = useCallback((cd: string) => {
    setNotiTargetCds(prev => prev.filter(c => c !== cd))
  }, [])

  return {
    formik,
    isEditMode,
    // 대표이미지 관련
    rprsImgExistingFiles: rprsImgFiles.length > 0 ? rprsImgFiles : undefined,
    handleRprsImgChange,
    handleRprsImgDeleteSuccess,
    // 첨부파일 관련
    atchExistingFiles: atchFiles.length > 0 ? atchFiles : undefined,
    handleAtchFileChange,
    handleAtchFileDeleteSuccess,
    // 공지대상 관련
    notiTargetCds,
    handleOpenTargetDlg,
    handleTargetRemove,
  }
}
