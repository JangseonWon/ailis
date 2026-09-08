# 파일 업로드 시스템 완전 가이드

> 공지사항(Notice) 페이지 실제 구현 예제 기반 - 기존 파일 통합 방식

## 목차
1. [시스템 개요](#시스템-개요)
2. [핵심 아키텍처](#핵심-아키텍처)
3. [기존 파일 통합 방식](#기존-파일-통합-방식)
4. [단계별 구현 가이드](#단계별-구현-가이드)
5. [실제 코드 예제](#실제-코드-예제)
6. [API 레퍼런스](#api-레퍼런스)
7. [트러블슈팅](#트러블슈팅)

---

## 시스템 개요

### 파일 업로드 플로우

```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐     ┌──────────────┐
│  UI 컴포넌트  │ --> │  useFileStore │ --> │ uploadFiles  │ --> │   백엔드 API  │
│ FormFileInput│     │   (Zustand)   │     │   함수       │     │ AttachedFile │
└─────────────┘     └──────────────┘     └─────────────┘     └──────────────┘
      ↓                    ↓                    ↓                    ↓
  파일 선택          임시 저장              업로드 처리          DB 저장 및
  (기존+새)         (로컬 상태)        (새 파일만 S3 업로드)     그룹 ID 반환
```

### 주요 특징

1. **기존 파일 통합 표시**: 편집 모드에서 기존 파일과 새 파일을 하나의 UI에서 표시
2. **Zustand 기반 상태 관리**: 파일을 컴포넌트 상태가 아닌 전역 스토어에서 관리
3. **신규 등록/수정 자동 구분**: `attachedFileGroupId` 기반으로 신규/수정 로직 자동 선택
4. **기존 파일 삭제**: 백엔드 API 호출로 실제 파일 삭제, 새 파일은 로컬에서만 제거
5. **타입 안전성**: TypeScript로 모든 타입 정의
6. **유효성 검사**: 파일 크기, 확장자, 개수 제한 자동 검증
7. **재사용 가능한 컴포넌트**: `FormFileInput` (단일), `FormFileMultiInput` (다중)

---

## 핵심 아키텍처

### 1. 파일 스토어 (useFileStore)

**위치**: `src/store/useFileStore.ts`

```typescript
export interface FileItem {
  file: File                        // 실제 File 객체
  fileType: AttachedFileType        // 파일 타입
  tempAttachedFile: AttachedFile    // 임시 파일 정보
  uploadedAttachedFile?: AttachedFile // 업로드 완료된 파일 정보
  isExisting?: boolean              // ⭐ 기존 파일 여부 (신규 추가)
}

export interface FileGroup {
  uniqueKey: string                    // 파일 그룹 식별자
  fileType: AttachedFileType          // 파일 타입 (NOTICE, CONTRACT, etc)
  files: FileItem[]                   // 파일 목록 (기존 + 새 파일 모두 포함)
  maxSize?: number                    // 최대 크기 (MB)
  maxCount?: number                   // 최대 개수
  allowedExtensions?: FileExtension[] // 허용 확장자
  attachedFileGroupId?: string        // 업로드 후 그룹 ID (중요!)
}
```

**주요 메서드**:
- `addFile()`: 단일 파일 추가 (새 파일)
- `addFiles()`: 다중 파일 추가 (새 파일)
- `removeFile()`: 파일 삭제 (인덱스 기반)
- `setExistingFiles()`: ⭐ 기존 파일 로드 (신규 추가)
- `removeExistingFile()`: ⭐ 기존 파일 삭제 (ID 기반, 신규 추가)
- `clearFiles()`: 파일 그룹 삭제
- `setAttachedFileGroupId()`: 그룹 ID 설정
- `updateUploadedFiles()`: 업로드 완료 후 정보 업데이트

### 2. 업로드 유틸리티 (useFileUpload)

**위치**: `src/hooks/shared/useFileUpload.ts`

```typescript
export async function uploadFiles(uniqueKey: string): Promise<FileUploadResult>
```

**동작 순서** (⭐ 새 파일만 업로드):
1. Zustand 스토어에서 파일 그룹 조회
2. **기존 파일 필터링** (`isExisting: true`인 파일 제외)
3. 새 파일만 S3에 업로드 (`attachFileService.uploadFile`)
4. 업로드된 파일 정보를 DB에 저장 (`attachFileService.saveAttachedFiles`)
5. 반환된 `attachedFileGroupId`를 스토어에 업데이트

### 3. 파일 입력 컴포넌트

#### FormFileInput (단일 파일)

**위치**: `src/components/shared/form/FormFileInput.tsx`

**특징**:
- 기존 파일이 있으면 자동으로 표시
- 기존 파일이 있을 때 **파일찾기 버튼 비활성화**
- "(기존 파일)" 라벨 표시
- 삭제 버튼으로 기존 파일 삭제 가능 (백엔드 API 호출)
- 삭제 성공 시 `onDeleteSuccess` 콜백 호출

```typescript
interface Props {
  uniqueKey: string
  fileType: AttachedFileType
  maxSize?: number
  allowedExtensions?: FileExtension[]
  disabled?: boolean
  onFileChange?: (file: File | null) => void
  onError?: (error: string) => void
  onDeleteSuccess?: () => void  // ⭐ 신규 추가
}
```

#### FormFileMultiInput (다중 파일)

**위치**: `src/components/shared/form/FormFileMultiInput.tsx`

**특징**:
- 기존 파일과 새 파일을 **하나의 리스트로 통합 표시**
- 각 파일에 "(기존)" 라벨로 구분
- 개별 삭제 가능 (기존 파일은 백엔드 API, 새 파일은 로컬)
- 삭제 중 로딩 상태 표시 (per-file)
- 삭제 성공 시 `onDeleteSuccess` 콜백 호출

```typescript
interface Props {
  uniqueKey: string
  fileType: AttachedFileType
  maxSize?: number
  maxCount?: number
  allowedExtensions?: FileExtension[]
  disabled?: boolean
  onFileChange?: (files: File[]) => void
  onError?: (error: string) => void
  onDeleteSuccess?: () => void  // ⭐ 신규 추가
}
```

### 4. 백엔드 API 서비스

**위치**: `src/core/services/shared/attachFile.service.ts`

**주요 엔드포인트**:
- `POST /api/base/attachements/upload/{fileType}`: 파일 업로드 (S3)
- `POST /api/base/attachements`: 첨부파일 정보 저장
- `GET /api/base/attachements/group/{groupId}`: ⭐ 그룹별 파일 목록 조회
- `GET /api/base/attachements/{id}`: 파일 상세 조회
- `GET /api/base/attachements/image/{id}`: 이미지 다운로드
- `GET /api/base/attachements/download/{id}`: 파일 다운로드
- `DELETE /api/base/attachements/{id}`: ⭐ 파일 삭제

---

## 기존 파일 통합 방식

### 설계 철학

기존 방식에서는 `FormFileUploadList`를 별도로 사용하여 "기존 파일" / "새 파일 추가" 섹션을 분리했습니다. 하지만 이는 UI/UX 관점에서 다음과 같은 문제가 있었습니다:

**❌ 기존 방식 (분리)**:
```
┌─────────────────────────┐
│ 기존 파일               │
│ - file1.jpg  [삭제]     │
│ - file2.png  [삭제]     │
└─────────────────────────┘

┌─────────────────────────┐
│ 새 파일 추가            │
│ [파일찾기]              │
└─────────────────────────┘
```

**문제점**:
- 사용자가 현재 선택된 파일을 한눈에 파악하기 어려움
- 두 개의 UI 영역으로 분리되어 복잡함
- 단일 파일 모드에서는 기존 파일이 있을 때 새 파일을 선택할 수 없어야 하는데 구현 복잡

**✅ 새로운 방식 (통합)**:
```
┌─────────────────────────┐
│ 대표이미지              │
│ [파일찾기] (비활성화)   │
│ file1.jpg (기존 파일) [X]│
└─────────────────────────┘

┌─────────────────────────┐
│ 첨부파일                │
│ [파일찾기 (2/10)]       │
│ - file1.pdf (기존) [X]  │
│ - file2.docx      [X]   │
└─────────────────────────┘
```

**장점**:
- 모든 파일을 한 곳에서 관리
- 직관적인 UI/UX
- 단일 파일 모드에서 자동으로 업로드 버튼 비활성화
- 삭제 후 즉시 업로드 가능

### 구현 방법

#### 1. FileItem에 `isExisting` 플래그 추가

```typescript
export interface FileItem {
  file: File
  fileType: AttachedFileType
  tempAttachedFile: AttachedFile
  uploadedAttachedFile?: AttachedFile
  isExisting?: boolean  // ⭐ true = 백엔드에서 로드된 파일, false/undefined = 새로 선택한 파일
}
```

#### 2. setExistingFiles() 메서드

편집 모드에서 백엔드 API로 조회한 파일 목록을 스토어에 로드합니다.

```typescript
setExistingFiles: (
  uniqueKey: string,
  existingFiles: AttachedFile[],
  fileType: AttachedFileType
) => {
  set(state => {
    const existingFileItems: FileItem[] = existingFiles.map(attachedFile => ({
      file: new File([], attachedFile.orgFileName, {
        type: attachedFile.mimeType || ''
      }),
      fileType,
      tempAttachedFile: attachedFile,
      uploadedAttachedFile: attachedFile,
      isExisting: true,  // ⭐ 기존 파일 표시
    }))

    state.fileGroups[uniqueKey] = {
      uniqueKey,
      fileType,
      files: existingFileItems,
      attachedFileGroupId: existingFiles[0]?.attachedFileGroupId,
    }
  })
}
```

#### 3. removeExistingFile() 메서드

기존 파일을 attachedFileId로 찾아서 제거합니다 (백엔드 API 호출은 컴포넌트에서 수행).

```typescript
removeExistingFile: (uniqueKey: string, attachedFileId: string) => {
  set(state => {
    const group = state.fileGroups[uniqueKey]
    if (!group) return

    const newFiles = group.files.filter(
      fileItem => fileItem.tempAttachedFile.attachedFileId !== attachedFileId
    )

    if (newFiles.length === 0) {
      delete state.fileGroups[uniqueKey]
    } else {
      group.files = newFiles
    }
  })
}
```

#### 4. uploadFiles()에서 새 파일만 필터링

```typescript
export async function uploadFiles(uniqueKey: string): Promise<FileUploadResult> {
  const fileStore = useFileStore.getState()
  const fileGroup = fileStore.getFileGroup(uniqueKey)

  if (!fileGroup || fileGroup.files.length === 0) {
    return { success: false, error: '업로드할 파일이 없습니다.' }
  }

  try {
    const { files, fileType, attachedFileGroupId } = fileGroup

    // ⭐ 새로 추가된 파일만 필터링 (기존 파일 제외)
    const newFilesToUpload = files.filter(fileItem => !fileItem.isExisting)

    // 새 파일이 없으면 기존 파일 그룹 ID 반환
    if (newFilesToUpload.length === 0) {
      return {
        success: true,
        attachedFileGroupId,
        attachedFiles: [],
      }
    }

    // 새 파일만 업로드
    const uploadResults = await Promise.all(
      newFilesToUpload.map(fileItem =>
        attachFileService.uploadFile({ file: fileItem.file, fileType })
      )
    )

    // ... 나머지 로직
  }
}
```

---

## 단계별 구현 가이드

### Step 1: 커스텀 훅 생성

**파일**: `src/hooks/system/notice/useNoticeDetail.ts`

```typescript
import {
  NoticeRegisterCommand,
  NoticeUpdateCommand,
} from '@/core/dto/system/notice.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import noticeService from '@/core/services/system/notice.service'
import { useFileStore } from '@/store/useFileStore'
import useApi from '@hooks/shared/api/useApi'
import { clearFileGroup, uploadFiles } from '@hooks/shared/useFileUpload'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useEffect, useMemo } from 'react'
import { useNavigate, useParams } from 'react-router-dom'

export const useNoticeDetail = () => {
  const { notiId } = useParams<{ notiId: string }>()
  const navigate = useNavigate()
  const isEditMode = useMemo(() => !!notiId, [notiId])

  // 1️⃣ uniqueKey 생성 (중요: 수정 모드에서는 notiId 포함)
  const rprsImgUniqueKey = useMemo(
    () =>
      isEditMode && notiId
        ? `notice-rprs-img-${notiId}`
        : 'notice-rprs-img-create',
    [isEditMode, notiId]
  )

  const atchFileUniqueKey = useMemo(
    () =>
      isEditMode && notiId
        ? `notice-atch-file-${notiId}`
        : 'notice-atch-file-create',
    [isEditMode, notiId]
  )

  // 2️⃣ 데이터 로드 시 기존 파일 목록 조회 및 스토어에 로드
  const { callApi: getNoticeDetailApi } = useApi({
    api: noticeService.getNoticeDetail,
    onSuccess: async data => {
      formik.setValues(data)

      // ⭐ 수정 모드일 때 기존 파일 목록을 스토어에 로드
      if (isEditMode) {
        const fileStore = useFileStore.getState()

        // 대표이미지 파일 로드
        if (data.rprsImgFileGrupId) {
          try {
            const response = await attachFileService.getFilesByGroupId(
              data.rprsImgFileGrupId
            )
            if (response.data && response.data.length > 0) {
              fileStore.setExistingFiles(
                rprsImgUniqueKey,
                response.data,
                'NOTICE'
              )
            }
          } catch (error) {
            console.error('대표이미지 파일 로드 실패:', error)
          }
        }

        // 첨부파일 로드
        if (data.notiAtchFileGrupId) {
          try {
            const response = await attachFileService.getFilesByGroupId(
              data.notiAtchFileGrupId
            )
            if (response.data && response.data.length > 0) {
              fileStore.setExistingFiles(
                atchFileUniqueKey,
                response.data,
                'NOTICE'
              )
            }
          } catch (error) {
            console.error('첨부파일 로드 실패:', error)
          }
        }
      }
    },
  })

  // 3️⃣ Submit 핸들러: 신규/수정 자동 구분
  const handleSubmit = async (values: NoticeRegisterCommand) => {
    try {
      let rprsImgFileGrupId = values.rprsImgFileGrupId
      let notiAtchFileGrupId = values.notiAtchFileGrupId

      const fileStore = useFileStore.getState()

      // 대표이미지 업로드 (새 파일이 있는 경우만)
      const rprsImgFileGroup = fileStore.getFileGroup(rprsImgUniqueKey)
      if (rprsImgFileGroup && rprsImgFileGroup.files.length > 0) {
        // ⭐ 핵심: rprsImgFileGrupId가 있으면 수정, 없으면 null로 신규 등록
        fileStore.setAttachedFileGroupId(
          rprsImgUniqueKey,
          values.rprsImgFileGrupId || null
        )

        const uploadResult = await uploadFiles(rprsImgUniqueKey)

        if (!uploadResult.success) {
          alert(`대표이미지 업로드 실패: ${uploadResult.error}`)
          return
        }

        rprsImgFileGrupId = uploadResult.attachedFileGroupId
      }

      // 첨부파일 업로드 (새 파일이 있는 경우만)
      const atchFileGroup = fileStore.getFileGroup(atchFileUniqueKey)
      if (atchFileGroup && atchFileGroup.files.length > 0) {
        fileStore.setAttachedFileGroupId(
          atchFileUniqueKey,
          values.notiAtchFileGrupId || null
        )

        const uploadResult = await uploadFiles(atchFileUniqueKey)

        if (!uploadResult.success) {
          alert(`첨부파일 업로드 실패: ${uploadResult.error}`)
          return
        }

        notiAtchFileGrupId = uploadResult.attachedFileGroupId
      }

      // 공지사항 데이터 저장
      const submitData = {
        ...values,
        rprsImgFileGrupId,
        notiAtchFileGrupId,
      }

      if (isEditMode && notiId) {
        updateNoticeApi({ notiId: parseInt(notiId), data: submitData })
      } else {
        registerNoticeApi(submitData)
      }
    } catch (error) {
      console.error('공지사항 저장 중 오류:', error)
      alert('공지사항 저장에 실패했습니다.')
    }
  }

  // 4️⃣ Formik 설정
  const formik = useFormik<NoticeRegisterCommand>({
    initialValues: {
      notiTypeCd: '',
      notiTitle: '',
      notiCont: '',
      putupYn: false,
      popNotiYn: false,
      rprsImgFileGrupId: undefined,
      notiAtchFileGrupId: undefined,
    },
    validationSchema: Yup.object().shape({
      notiTypeCd: Yup.string().required('공지유형은 필수입니다.'),
      notiTitle: Yup.string().required('제목은 필수입니다.'),
      notiCont: Yup.string().required('내용은 필수입니다.'),
    }),
    onSubmit: handleSubmit,
    enableReinitialize: true,
  })

  // 5️⃣ 컴포넌트 언마운트 시 정리
  useEffect(() => {
    if (!isEditMode) {
      clearFileGroup(rprsImgUniqueKey)
      clearFileGroup(atchFileUniqueKey)
    }

    if (notiId) {
      getNoticeDetailApi(parseInt(notiId))
    }

    return () => {
      clearFileGroup(rprsImgUniqueKey)
      clearFileGroup(atchFileUniqueKey)
    }
  }, [notiId, rprsImgUniqueKey, atchFileUniqueKey, isEditMode])

  return {
    formik,
    isEditMode,
    rprsImgUniqueKey,
    atchFileUniqueKey,
  }
}
```

### Step 2: UI 컴포넌트 작성

**파일**: `src/pages/system/NoticeDetail.tsx`

```tsx
import {
  Form,
  FormField,
  FormFileInput,
  FormFileMultiInput,
  FormInput,
  FormSelect,
  FormEditor,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { useFileStore } from '@/store/useFileStore'
import { useNoticeDetail } from '@hooks/system/notice/useNoticeDetail'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function NoticeDetail() {
  const { formik, isEditMode, rprsImgUniqueKey, atchFileUniqueKey } = useNoticeDetail()
  const navigate = useNavigate()
  const pageTitle = isEditMode ? '공지사항관리 수정' : '공지사항관리 등록'

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <Form>
          {/* 공지유형, 게시여부 등 기본 필드들... */}

          {/* ⭐ 단일 파일: 대표이미지 (기존 파일 자동 표시) */}
          <FormRow>
            <FormField label='대표이미지'>
              <FormFileInput
                uniqueKey={rprsImgUniqueKey}
                allowedExtensions={['jpg', 'jpeg', 'png', 'gif']}
                fileType='NOTICE'
                maxSize={10}
                name='rprsImgFile'
                onFileChange={(file) => {
                  if (file) {
                    console.log('대표이미지 선택:', file.name)
                  }
                }}
                onError={(error) => {
                  alert(error)
                }}
                onDeleteSuccess={() => {
                  // ⭐ 기존 파일 삭제 성공 시 formik 값도 초기화
                  formik.setFieldValue('rprsImgFileGrupId', undefined)
                }}
              />
            </FormField>
          </FormRow>

          {/* 제목, 내용 */}
          <FormRow>
            <FormField label='제목' required>
              <FormInput
                name='notiTitle'
                value={formik.values.notiTitle}
                onChange={formik.handleChange}
              />
            </FormField>

            <FormField label='내용' required>
              <FormEditor
                name='notiCont'
                value={formik.values.notiCont}
                onTextChange={e => formik.setFieldValue('notiCont', e.htmlValue ?? '')}
              />
            </FormField>
          </FormRow>

          {/* ⭐ 다중 파일: 첨부파일 (기존/새 파일 통합 표시) */}
          <FormRow>
            <FormField label='첨부파일'>
              <FormFileMultiInput
                uniqueKey={atchFileUniqueKey}
                fileType='NOTICE'
                maxCount={10}
                maxSize={50}
                name='notiAtchFiles'
                onFileChange={(files) => {
                  console.log(`첨부파일 선택: ${files.length}개`)
                }}
                onError={(error) => {
                  alert(error)
                }}
                onDeleteSuccess={() => {
                  // ⭐ 기존 파일이 모두 삭제되었는지 확인
                  const fileStore = useFileStore.getState()
                  const fileGroup = fileStore.getFileGroup(atchFileUniqueKey)
                  if (!fileGroup || fileGroup.files.length === 0) {
                    formik.setFieldValue('notiAtchFileGrupId', undefined)
                  }
                }}
              />
            </FormField>
          </FormRow>
        </Form>

        {/* 저장/취소 버튼 */}
        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              action: () => navigate(-1),
            },
            {
              key: 'save',
              action: formik.handleSubmit,
            },
          ]}
        />
      </PageContent>
    </>
  )
}

export default NoticeDetail
```

---

## 실제 코드 예제

### 예제 1: 신규 등록 시나리오

```typescript
// 1. 사용자가 파일 선택
// → FormFileInput이 useFileStore.addFile() 호출
// → fileGroups['notice-rprs-img-create'] = {
//     files: [{ file: File, isExisting: false }],
//     attachedFileGroupId: undefined
//   }

// 2. 저장 버튼 클릭
handleSubmit(values)
  // values.rprsImgFileGrupId = undefined

  // 3. attachedFileGroupId를 null로 설정
  fileStore.setAttachedFileGroupId('notice-rprs-img-create', null)

  // 4. uploadFiles() 호출
  const result = await uploadFiles('notice-rprs-img-create')

  // 5. uploadFiles 내부에서:
  //    - newFilesToUpload = files.filter(f => !f.isExisting) = [새 파일]
  //    - attachFileService.uploadFile() 호출 (S3 업로드)
  //    - attachFileService.saveAttachedFiles() 호출
  //      Request Body: { attachedFileGroupId: null, newFiles: [...] }

  // 6. 백엔드에서 신규 UUID 생성하여 반환
  // result.attachedFileGroupId = "550e8400-e29b-41d4-a716-446655440000"

  // 7. 공지사항 저장
  submitData.rprsImgFileGrupId = "550e8400-e29b-41d4-a716-446655440000"
```

### 예제 2: 수정 - 기존 파일 유지 (변경 없음)

```typescript
// 1. 기존 공지사항 로드
getNoticeDetailApi(123)
  // data.rprsImgFileGrupId = "existing-group-id-123"

  // 2. API로 기존 파일 목록 조회
  const response = await attachFileService.getFilesByGroupId("existing-group-id-123")
  // response.data = [{ attachedFileId: "file-1", orgFileName: "image.jpg", ... }]

  // 3. fileStore에 기존 파일 로드 ⭐
  fileStore.setExistingFiles('notice-rprs-img-123', response.data, 'NOTICE')
  // → fileGroups['notice-rprs-img-123'] = {
  //     files: [{ file: File, isExisting: true, tempAttachedFile: {...} }],
  //     attachedFileGroupId: "existing-group-id-123"
  //   }

// 4. 사용자가 파일을 변경하지 않음
// → FormFileInput에 기존 파일 표시
// → "image.jpg (기존 파일) [X]"

// 5. 저장 버튼 클릭
handleSubmit(values)
  // fileGroup.files.length = 1 (기존 파일)

  // 6. uploadFiles() 호출
  const result = await uploadFiles('notice-rprs-img-123')

  // 7. uploadFiles 내부에서:
  //    - newFilesToUpload = files.filter(f => !f.isExisting) = [] (빈 배열)
  //    - 새 파일이 없으므로 기존 그룹 ID 그대로 반환
  //    - result = { success: true, attachedFileGroupId: "existing-group-id-123" }

  // 8. 기존 rprsImgFileGrupId 유지
  submitData.rprsImgFileGrupId = "existing-group-id-123"
```

### 예제 3: 수정 - 기존 파일 삭제 후 새 파일 추가

```typescript
// 1. 기존 공지사항 로드
getNoticeDetailApi(123)
  // 기존 파일 로드: "old-image.jpg (기존 파일) [X]"

// 2. 사용자가 기존 파일 삭제 버튼 클릭
handleDelete(currentFile)
  // currentFile.isExisting = true

  // ⭐ 백엔드 API 호출
  await attachFileService.deleteAttachedFile("file-1")

  // ⭐ 스토어에서 제거
  fileStore.removeExistingFile('notice-rprs-img-123', "file-1")
  // → files = [] (빈 배열)

  // onDeleteSuccess 콜백 호출
  formik.setFieldValue('rprsImgFileGrupId', undefined)

// 3. 사용자가 새 파일 선택
// → useFileStore.addFile() 호출
// → files = [{ file: newFile, isExisting: false }]

// 4. 저장 버튼 클릭
handleSubmit(values)
  // values.rprsImgFileGrupId = undefined (삭제되었으므로)

  // 5. attachedFileGroupId를 null로 설정 (신규 등록)
  fileStore.setAttachedFileGroupId('notice-rprs-img-123', null)

  // 6. uploadFiles() 호출
  const result = await uploadFiles('notice-rprs-img-123')

  // 7. 새 파일만 업로드
  // Request Body: { attachedFileGroupId: null, newFiles: [...] }

  // 8. 백엔드에서 신규 UUID 생성
  // result.attachedFileGroupId = "new-group-id-789"

  // 9. 공지사항 저장
  submitData.rprsImgFileGrupId = "new-group-id-789"
```

### 예제 4: 수정 - 기존 파일 유지하고 새 파일 추가 (다중 파일)

```typescript
// 1. 기존 공지사항 로드
getNoticeDetailApi(123)
  // 기존 파일 로드:
  // - file1.pdf (기존) [X]
  // - file2.docx (기존) [X]

  fileStore.setExistingFiles('notice-atch-file-123', response.data, 'NOTICE')
  // → files = [
  //     { file: File, isExisting: true, tempAttachedFile: {...} },  // file1.pdf
  //     { file: File, isExisting: true, tempAttachedFile: {...} }   // file2.docx
  //   ]

// 2. 사용자가 새 파일 추가 선택
// → useFileStore.addFiles() 호출
// → files = [
//     { isExisting: true },   // file1.pdf (기존)
//     { isExisting: true },   // file2.docx (기존)
//     { isExisting: false },  // file3.xlsx (새)
//   ]

// 3. FormFileMultiInput에 표시:
// - file1.pdf (기존) [X]
// - file2.docx (기존) [X]
// - file3.xlsx [X]

// 4. 저장 버튼 클릭
handleSubmit(values)
  // values.notiAtchFileGrupId = "existing-group-id-123"

  // 5. 기존 그룹 ID 설정
  fileStore.setAttachedFileGroupId('notice-atch-file-123', 'existing-group-id-123')

  // 6. uploadFiles() 호출
  const result = await uploadFiles('notice-atch-file-123')

  // 7. uploadFiles 내부에서:
  //    - newFilesToUpload = files.filter(f => !f.isExisting) = [file3.xlsx]
  //    - file3.xlsx만 S3 업로드
  //    - Request Body: {
  //        attachedFileGroupId: "existing-group-id-123",
  //        newFiles: [file3.xlsx 정보]
  //      }

  // 8. 백엔드에서 기존 그룹에 새 파일 추가
  // result.attachedFileGroupId = "existing-group-id-123" (동일)

  // 9. DB에는 총 3개 파일 저장됨:
  //    - file1.pdf (기존, 유지)
  //    - file2.docx (기존, 유지)
  //    - file3.xlsx (신규, 추가)
```

### 예제 5: 수정 - 처음 파일 등록 ⭐ 중요!

```typescript
// 1. 기존 공지사항 로드 (파일 없음)
getNoticeDetailApi(123)
  // data.rprsImgFileGrupId = undefined

  // 2. rprsImgFileGrupId가 없으므로 파일 로드 스킵
  // → fileStore에 그룹 생성 안 함

// 3. 사용자가 처음으로 파일 선택
// → FormFileInput이 useFileStore.addFile() 호출
// → fileStore에 자동으로 그룹 생성됨
// → files = [{ file: newFile, isExisting: false }]
// → attachedFileGroupId: undefined

// 4. 저장 버튼 클릭
handleSubmit(values)
  // values.rprsImgFileGrupId = undefined

  // 5. attachedFileGroupId를 null로 설정 (신규 등록)
  fileStore.setAttachedFileGroupId('notice-rprs-img-123', null)

  // 6. uploadFiles() 호출
  const result = await uploadFiles('notice-rprs-img-123')

  // 7. Request Body: { attachedFileGroupId: null, newFiles: [...] }

  // 8. 백엔드에서 신규 UUID 생성
  // result.attachedFileGroupId = "new-group-id-456"

  // 9. 공지사항 저장
  submitData.rprsImgFileGrupId = "new-group-id-456"
```

---

## API 레퍼런스

### useFileStore

#### setExistingFiles() ⭐ 신규 추가

```typescript
setExistingFiles: (
  uniqueKey: string,
  existingFiles: AttachedFile[],
  fileType: AttachedFileType
) => void
```

**사용 예시**:
```typescript
const fileStore = useFileStore.getState()

// 편집 모드에서 기존 파일 로드
if (data.rprsImgFileGrupId) {
  const response = await attachFileService.getFilesByGroupId(data.rprsImgFileGrupId)
  fileStore.setExistingFiles(rprsImgUniqueKey, response.data, 'NOTICE')
}
```

#### removeExistingFile() ⭐ 신규 추가

```typescript
removeExistingFile: (uniqueKey: string, attachedFileId: string) => void
```

**사용 예시**:
```typescript
const fileStore = useFileStore.getState()

// 기존 파일 삭제 (백엔드 API 호출 후)
await attachFileService.deleteAttachedFile(attachedFileId)
fileStore.removeExistingFile(uniqueKey, attachedFileId)
```

#### setAttachedFileGroupId()

```typescript
setAttachedFileGroupId: (
  uniqueKey: string,
  attachedFileGroupId: string | null
) => void
```

**사용 예시**:
```typescript
const fileStore = useFileStore.getState()

// 신규 등록 (null로 설정)
fileStore.setAttachedFileGroupId('notice-img-create', null)

// 기존 그룹 수정
fileStore.setAttachedFileGroupId('notice-img-123', 'existing-group-id')

// 실제 사용 (handleSubmit 내부)
if (rprsImgFileGroup && rprsImgFileGroup.files.length > 0) {
  fileStore.setAttachedFileGroupId(
    rprsImgUniqueKey,
    values.rprsImgFileGrupId || null
  )
  const uploadResult = await uploadFiles(rprsImgUniqueKey)
}
```

#### addFile()

```typescript
addFile: (
  uniqueKey: string,
  file: File,
  fileType: AttachedFileType,
  options?: {
    maxSize?: number
    allowedExtensions?: FileExtension[]
  }
) => { success: boolean; error?: string }
```

#### addFiles()

```typescript
addFiles: (
  uniqueKey: string,
  files: File[],
  fileType: AttachedFileType,
  options?: {
    maxSize?: number
    maxCount?: number
    allowedExtensions?: FileExtension[]
  }
) => { success: boolean; error?: string }
```

#### getFileGroup()

```typescript
getFileGroup: (uniqueKey: string) => FileGroup | undefined
```

#### clearFiles()

```typescript
clearFiles: (uniqueKey: string) => void
```

### uploadFiles()

```typescript
export async function uploadFiles(
  uniqueKey: string
): Promise<FileUploadResult>

interface FileUploadResult {
  success: boolean
  attachedFileGroupId?: string
  attachedFiles?: AttachedFile[]
  error?: string
}
```

**내부 동작** (⭐ 새 파일만 업로드):
1. `useFileStore.getFileGroup(uniqueKey)` 로 파일 그룹 조회
2. **기존 파일 필터링**: `files.filter(f => !f.isExisting)`
3. 새 파일만 `attachFileService.uploadFile()`로 S3 업로드 (병렬)
4. `attachFileService.saveAttachedFiles()`로 DB 저장
   - `attachedFileGroupId: fileGroup.attachedFileGroupId || null`
   - 백엔드에서 null이면 신규 생성, 있으면 기존 그룹에 추가
5. 반환된 `attachedFileGroupId`를 스토어에 업데이트

**사용 예시**:
```typescript
const result = await uploadFiles('notice-img-123')

if (result.success) {
  console.log('업로드 완료:', result.attachedFileGroupId)
  saveNotice({
    title: '공지사항',
    rprsImgFileGrupId: result.attachedFileGroupId
  })
} else {
  alert(`업로드 실패: ${result.error}`)
}
```

### attachFileService

#### getFilesByGroupId()

```typescript
getFilesByGroupId: (groupId: string) => Promise<ApiResponse<AttachedFile[]>>
```

**사용 예시**:
```typescript
const response = await attachFileService.getFilesByGroupId('group-id-123')
// response.data = [{ attachedFileId: "...", orgFileName: "...", ... }]
```

#### deleteAttachedFile()

```typescript
deleteAttachedFile: (fileId: string) => Promise<ApiResponse<void>>
```

**사용 예시**:
```typescript
await attachFileService.deleteAttachedFile('file-id-123')
```

---

## 트러블슈팅

### 1. 편집 모드에서 기존 파일이 표시되지 않음

**증상**: 수정 페이지에서 기존에 업로드한 파일이 보이지 않음

**원인**: `setExistingFiles()` 호출을 안 했거나, API 조회 실패

**해결**:
```typescript
// ❌ 잘못된 코드 (기존 방식)
if (data.rprsImgFileGrupId) {
  fileStore.fileGroups[rprsImgUniqueKey] = {
    uniqueKey: rprsImgUniqueKey,
    fileType: 'NOTICE',
    files: [],  // ❌ files가 비어있음
    attachedFileGroupId: data.rprsImgFileGrupId,
  }
}

// ✅ 올바른 코드 (새 방식)
if (data.rprsImgFileGrupId) {
  const response = await attachFileService.getFilesByGroupId(data.rprsImgFileGrupId)
  if (response.data && response.data.length > 0) {
    fileStore.setExistingFiles(rprsImgUniqueKey, response.data, 'NOTICE')
  }
}
```

### 2. 기존 파일 삭제 시 백엔드에서 삭제되지 않음

**증상**: 파일을 삭제했는데 새로고침하면 다시 나타남

**원인**: 로컬 스토어에서만 제거하고 백엔드 API 호출을 안 함

**해결**: `FormFileInput.tsx:103-131`, `FormFileMultiInput.tsx:114-158` 참고

```typescript
// ✅ 올바른 삭제 처리
const handleDelete = async () => {
  if (currentFile.isExisting) {
    // 1. 백엔드 API 호출
    await attachFileService.deleteAttachedFile(attachedFileId)

    // 2. 로컬 스토어에서 제거
    removeExistingFile(uniqueKey, attachedFileId)

    // 3. 콜백 호출
    onDeleteSuccess?.()
  } else {
    // 새 파일은 로컬에서만 제거
    removeFile(uniqueKey)
  }
}
```

### 3. 기존 파일이 있을 때 새 파일이 중복 업로드됨

**증상**: 편집 모드에서 기존 파일이 다시 업로드됨

**원인**: `uploadFiles()`에서 모든 파일을 업로드함

**해결**: `useFileUpload.ts:53-63` 참고

```typescript
// ✅ 새 파일만 필터링
const newFilesToUpload = files.filter(fileItem => !fileItem.isExisting)

if (newFilesToUpload.length === 0) {
  return {
    success: true,
    attachedFileGroupId,
    attachedFiles: [],
  }
}

// 새 파일만 업로드
const uploadResults = await Promise.all(
  newFilesToUpload.map(fileItem => attachFileService.uploadFile({ ... }))
)
```

### 4. 단일 파일에서 기존 파일이 있는데 파일찾기 버튼이 활성화됨

**증상**: FormFileInput에서 기존 파일이 표시되는데도 새 파일을 선택할 수 있음

**원인**: `disabled` prop 설정이 잘못됨

**해결**: `FormFileInput.tsx:161` 참고

```tsx
// ✅ 올바른 설정
<Button
  disabled={disabled || isExistingFile}  // ⭐ 기존 파일이 있으면 비활성화
  onClick={handleButtonClick}
>
  파일찾기
</Button>
```

### 5. 수정 시 처음 파일을 등록하는데 업로드가 안 됨

**증상**: 수정 모드에서 기존에 파일이 없었는데 처음 파일을 선택했는데 업로드가 안 됨

**원인**: `setAttachedFileGroupId()`를 호출하지 않아서 fileGroup의 `attachedFileGroupId`가 undefined로 남아있음

**해결**:
```typescript
// ❌ 잘못된 코드
const uploadResult = await uploadFiles(uniqueKey)

// ✅ 올바른 코드
fileStore.setAttachedFileGroupId(
  uniqueKey,
  values.rprsImgFileGrupId || null  // ⭐ null 처리 중요
)
const uploadResult = await uploadFiles(uniqueKey)
```

### 6. 같은 파일을 재선택할 수 없음

**증상**: 파일을 삭제하고 같은 파일을 다시 선택하면 onChange가 발생하지 않음

**원인**: `<input type="file">`의 value가 초기화되지 않음

**해결**: `FormFileInput.tsx:134`, `FormFileMultiInput.tsx:94`에 이미 구현되어 있음

```typescript
const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
  const files = Array.from(e.target.files || [])
  // ... 처리 로직

  // ✅ input value 초기화 (중요!)
  if (fileInputRef.current) {
    fileInputRef.current.value = ''
  }
}
```

### 7. 페이지 이동 시 파일이 남아있음

**증상**: 다른 페이지로 갔다가 돌아오면 이전에 선택한 파일이 남아있음

**해결**:
```typescript
useEffect(() => {
  // 신규 모드일 때는 초기화
  if (!isEditMode) {
    clearFileGroup(rprsImgUniqueKey)
    clearFileGroup(atchFileUniqueKey)
  }

  // 수정 모드일 때는 기존 데이터 로드
  if (notiId) {
    getNoticeDetailApi(parseInt(notiId))
  }

  // 컴포넌트 언마운트 시 정리
  return () => {
    clearFileGroup(rprsImgUniqueKey)
    clearFileGroup(atchFileUniqueKey)
  }
}, [notiId, rprsImgUniqueKey, atchFileUniqueKey, isEditMode])
```

### 8. uniqueKey 중복 문제

**증상**: 여러 페이지에서 같은 uniqueKey를 사용하면 파일이 섞임

**해결**:
```typescript
// ❌ 나쁜 예
const uniqueKey = 'notice-img'

// ✅ 좋은 예 (수정 모드일 때 ID 포함)
const uniqueKey = useMemo(
  () =>
    isEditMode && notiId
      ? `notice-rprs-img-${notiId}`
      : 'notice-rprs-img-create',
  [isEditMode, notiId]
)
```

### 9. 파일 검증 에러 처리

**증상**: 파일 크기나 확장자가 맞지 않아도 에러 메시지가 보이지 않음

**해결**:
```tsx
<FormFileInput
  uniqueKey={uniqueKey}
  fileType='NOTICE'
  maxSize={10}
  allowedExtensions={['jpg', 'png']}
  onError={(error) => {
    // ✅ 에러 콜백 필수
    alert(error)
    // 또는 toast 메시지
  }}
/>
```

---

## 체크리스트

새로운 파일 업로드 기능을 추가할 때 확인할 사항:

**필수 구현**:
- [ ] uniqueKey가 고유한가? (수정 모드일 때 ID 포함했는가?)
- [ ] 컴포넌트 언마운트 시 `clearFileGroup()` 호출하는가?
- [ ] handleSubmit에서 `setAttachedFileGroupId()` 호출하는가?
- [ ] `values.fileGrupId || null` 처리를 했는가?
- [ ] 수정 모드일 때 기존 파일을 `setExistingFiles()`로 로드하는가? ⭐
- [ ] `onDeleteSuccess` 콜백을 구현했는가? ⭐
- [ ] onError 콜백을 구현했는가?
- [ ] maxSize, maxCount, allowedExtensions를 설정했는가?

**단일 파일 (FormFileInput) 추가 확인**:
- [ ] 기존 파일이 있을 때 파일찾기 버튼이 비활성화되는가?
- [ ] "(기존 파일)" 라벨이 표시되는가?
- [ ] 기존 파일 삭제 시 백엔드 API를 호출하는가?
- [ ] 삭제 성공 시 formik 값을 undefined로 설정하는가?

**다중 파일 (FormFileMultiInput) 추가 확인**:
- [ ] 기존 파일에 "(기존)" 라벨이 표시되는가?
- [ ] 기존/새 파일이 하나의 리스트로 통합 표시되는가?
- [ ] 개별 삭제 버튼이 정상 작동하는가?
- [ ] 삭제 중 로딩 상태가 표시되는가?
- [ ] 모든 파일 삭제 시 formik 값을 undefined로 설정하는가?

---

## 전체 플로우 요약

### 신규 등록 플로우

```
1. 사용자 파일 선택
   → FormFileInput/FormFileMultiInput
   → useFileStore.addFile() 또는 addFiles()
   → fileGroups[uniqueKey] = {
       files: [{ file: File, isExisting: false }],
       attachedFileGroupId: undefined
     }

2. 저장 버튼 클릭
   → handleSubmit() 호출
   → values.rprsImgFileGrupId = undefined

3. setAttachedFileGroupId 호출
   → fileStore.setAttachedFileGroupId(uniqueKey, null)

4. uploadFiles 호출
   → 새 파일 필터링: files.filter(f => !f.isExisting)
   → 각 파일 S3 업로드 (attachFileService.uploadFile)
   → 파일 정보 DB 저장 (attachFileService.saveAttachedFiles)
     Request: { attachedFileGroupId: null, newFiles: [...] }
   → 백엔드에서 신규 UUID 생성
     Response: { attachedFileGroupId: "new-uuid" }

5. 본 데이터 저장
   → submitData.rprsImgFileGrupId = "new-uuid"
   → noticeService.registerNotice(submitData)
```

### 수정 - 기존 파일 유지 플로우

```
1. 기존 데이터 로드
   → getNoticeDetailApi(notiId)
   → data.rprsImgFileGrupId = "existing-group-id"

2. API로 기존 파일 목록 조회 ⭐
   → attachFileService.getFilesByGroupId("existing-group-id")
   → response.data = [{ attachedFileId: "...", orgFileName: "...", ... }]

3. fileStore에 기존 파일 로드 ⭐
   → fileStore.setExistingFiles(uniqueKey, response.data, 'NOTICE')
   → fileGroups[uniqueKey] = {
       files: [{ file: File, isExisting: true, tempAttachedFile: {...} }],
       attachedFileGroupId: "existing-group-id"
     }

4. UI에 기존 파일 표시
   → FormFileInput: "image.jpg (기존 파일) [X]"
   → 파일찾기 버튼 비활성화

5. 사용자가 파일 변경 안 함

6. 저장 버튼 클릭
   → values.rprsImgFileGrupId = "existing-group-id"

7. uploadFiles 호출
   → newFilesToUpload = files.filter(f => !f.isExisting) = [] (빈 배열)
   → 새 파일이 없으므로 기존 그룹 ID 반환
   → result = { success: true, attachedFileGroupId: "existing-group-id" }

8. 본 데이터 저장
   → submitData.rprsImgFileGrupId = "existing-group-id" (유지)
```

### 수정 - 기존 파일 삭제 후 새 파일 추가 플로우

```
1. 기존 파일 로드 (위와 동일)

2. 사용자가 기존 파일 삭제 버튼 클릭 ⭐
   → handleDelete() 호출
   → isExisting = true 확인
   → await attachFileService.deleteAttachedFile("file-1")  // 백엔드 API
   → fileStore.removeExistingFile(uniqueKey, "file-1")     // 로컬 스토어
   → onDeleteSuccess() 콜백
   → formik.setFieldValue('rprsImgFileGrupId', undefined)

3. 사용자가 새 파일 선택
   → useFileStore.addFile()
   → files = [{ file: newFile, isExisting: false }]

4. 저장 버튼 클릭
   → values.rprsImgFileGrupId = undefined (삭제되었으므로)
   → fileStore.setAttachedFileGroupId(uniqueKey, null)  // 신규 등록

5. uploadFiles 호출
   → Request: { attachedFileGroupId: null, newFiles: [...] }
   → 백엔드에서 신규 UUID 생성

6. 본 데이터 저장
   → submitData.rprsImgFileGrupId = "new-uuid"
```

### 수정 - 기존 파일 유지 + 새 파일 추가 플로우 (다중 파일)

```
1. 기존 파일 로드
   → files = [
       { isExisting: true },   // file1.pdf
       { isExisting: true }    // file2.docx
     ]

2. UI에 표시
   → - file1.pdf (기존) [X]
   → - file2.docx (기존) [X]

3. 사용자가 새 파일 추가
   → useFileStore.addFiles()
   → files = [
       { isExisting: true },   // file1.pdf
       { isExisting: true },   // file2.docx
       { isExisting: false }   // file3.xlsx (새)
     ]

4. UI에 표시
   → - file1.pdf (기존) [X]
   → - file2.docx (기존) [X]
   → - file3.xlsx [X]

5. 저장 버튼 클릭
   → values.notiAtchFileGrupId = "existing-group-id"
   → fileStore.setAttachedFileGroupId(uniqueKey, "existing-group-id")

6. uploadFiles 호출 ⭐
   → newFilesToUpload = files.filter(f => !f.isExisting) = [file3.xlsx]
   → file3.xlsx만 S3 업로드
   → Request: {
       attachedFileGroupId: "existing-group-id",
       newFiles: [file3.xlsx 정보]
     }

7. 백엔드에서 기존 그룹에 새 파일 추가
   → Response: { attachedFileGroupId: "existing-group-id" }

8. DB에 총 3개 파일 저장:
   → file1.pdf (기존, 유지)
   → file2.docx (기존, 유지)
   → file3.xlsx (신규, 추가)
```

### 수정 - 처음 파일 등록 플로우 ⭐

```
1. 기존 데이터 로드 (파일 없음)
   → data.rprsImgFileGrupId = undefined
   → rprsImgFileGrupId가 없으므로 파일 로드 스킵

2. 사용자가 처음으로 파일 선택
   → useFileStore.addFile()
   → fileStore에 자동으로 그룹 생성
   → files = [{ file: newFile, isExisting: false }]
   → attachedFileGroupId: undefined

3. 저장 버튼 클릭
   → values.rprsImgFileGrupId = undefined

4. setAttachedFileGroupId 호출 ⭐ 핵심!
   → fileStore.setAttachedFileGroupId(uniqueKey, null)
   → values.rprsImgFileGrupId || null = null

5. uploadFiles 호출
   → Request: { attachedFileGroupId: null, newFiles: [...] }
   → 백엔드에서 신규 UUID 생성
   → Response: { attachedFileGroupId: "new-uuid" }

6. 본 데이터 저장
   → submitData.rprsImgFileGrupId = "new-uuid"
   → noticeService.updateNotice(submitData)
```

---

## 참고 파일

### Frontend
- **훅**: `src/hooks/system/notice/useNoticeDetail.ts`
- **페이지**: `src/pages/system/NoticeDetail.tsx`
- **스토어**: `src/store/useFileStore.ts`
  - ⭐ `setExistingFiles()` 메서드
  - ⭐ `removeExistingFile()` 메서드
- **유틸리티**: `src/hooks/shared/useFileUpload.ts`
  - ⭐ 새 파일만 필터링 로직
- **컴포넌트**:
  - `src/components/shared/form/FormFileInput.tsx` ⭐ 기존 파일 통합
  - `src/components/shared/form/FormFileMultiInput.tsx` ⭐ 기존 파일 통합
- **서비스**: `src/core/services/shared/attachFile.service.ts`
  - ⭐ `getFilesByGroupId()` 메서드
  - ⭐ `deleteAttachedFile()` 메서드

### Backend
- **Controller**: `base-service/.../AttachedFileController.kt`
- **Service**: `base-service/.../AttachedFileService.kt`
- **UseCase**: `base-service/.../AttachedFileUseCase.kt`
- **Command**: `base-service/.../AttachedFileCommand.kt`

---

## 핵심 변경 사항 요약 (v2.0)

### ⭐ 주요 개선 사항

1. **기존 파일 통합 표시**
   - FormFileInput과 FormFileMultiInput이 기존 파일을 자동으로 표시
   - FormFileUploadList를 별도로 사용할 필요 없음
   - "기존 파일" / "새 파일 추가" 섹션 분리 제거

2. **FileItem에 isExisting 플래그 추가**
   - `isExisting: true` = 백엔드에서 로드된 파일
   - `isExisting: false` 또는 `undefined` = 새로 선택한 파일

3. **새로운 스토어 메서드**
   - `setExistingFiles()`: API로 조회한 파일 목록 로드
   - `removeExistingFile()`: 기존 파일 ID로 삭제

4. **새 파일만 업로드**
   - uploadFiles()가 `!fileItem.isExisting` 필터링
   - 기존 파일은 업로드 제외하여 성능 향상

5. **개선된 삭제 로직**
   - 기존 파일: 백엔드 API 호출 + 로컬 스토어 제거
   - 새 파일: 로컬 스토어에서만 제거
   - `onDeleteSuccess` 콜백으로 formik 값 초기화

6. **단일 파일 모드 개선**
   - 기존 파일이 있을 때 파일찾기 버튼 자동 비활성화
   - 삭제 후 즉시 새 파일 선택 가능

---

이 가이드는 **공지사항 페이지의 실제 구현**을 기반으로 작성되었으며, 기존 파일과 새 파일을 통합하여 관리하는 **v2.0 방식**을 설명합니다.

다른 도메인(계약서, 견적서, 검사 의뢰서 등)에 적용할 때도 동일한 패턴을 사용하면 됩니다.