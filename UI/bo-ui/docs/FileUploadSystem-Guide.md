# 파일 첨부 시스템 가이드

## 목차
1. [시스템 개요](#시스템-개요)
2. [핵심 아키텍처](#핵심-아키텍처)
3. [주요 컴포넌트](#주요-컴포넌트)
4. [파일 처리 흐름](#파일-처리-흐름)
5. [실전 예제: NoticeDetail](#실전-예제-noticedetail)
6. [사용 가이드](#사용-가이드)
7. [트러블슈팅](#트러블슈팅)

---

## 시스템 개요

### 설계 철학

Bo-ui의 파일 첨부 시스템은 **Zustand 기반 전역 상태 관리**를 통해 파일 업로드를 **선언적**으로 관리하고, **업로드 시점을 완전히 제어**할 수 있도록 설계되었습니다.

### 핵심 특징

✅ **지연 업로드**: 파일 선택과 실제 업로드를 분리
✅ **지연 삭제**: 기존 파일 삭제를 submit 시점까지 지연
✅ **트랜잭션 일관성**: 삭제 → 업로드 → 저장을 하나의 흐름으로 처리
✅ **uniqueKey 기반**: 여러 파일 그룹을 독립적으로 관리
✅ **증분 업로드**: 기존 파일 유지하면서 새 파일만 추가 가능

---

## 핵심 아키텍처

### 전체 구조도

```
┌─────────────────────────────────────────────────────────────┐
│                    파일 첨부 시스템                            │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────┐         ┌──────────────┐                  │
│  │ 파일 선택 UI  │────────▶│ Zustand Store │                  │
│  │ (컴포넌트)    │         │  (임시 저장)  │                  │
│  └──────────────┘         └──────────────┘                  │
│         │                         │                          │
│         │ 삭제 버튼 클릭            │                          │
│         ▼                         │                          │
│  ┌──────────────┐                │                          │
│  │ markAsDeleted │◀───────────────┘                          │
│  │ (삭제 예정)   │                                           │
│  └──────────────┘                                           │
│         │                                                    │
│         │ Submit 시점                                        │
│         ▼                                                    │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐  │
│  │ deleteFiles  │───▶│ uploadFiles  │───▶│   API 저장   │  │
│  │ (실제 삭제)   │    │ (업로드)      │    │              │  │
│  └──────────────┘    └──────────────┘    └──────────────┘  │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

### 파일 저장소 구조

```typescript
// Zustand 스토어 구조
{
  fileGroups: {
    "notice-123": {                    // uniqueKey
      uniqueKey: "notice-123",
      fileType: "NOTICE",
      files: [FileItem[]],             // 현재 파일 목록
      deletedFileIds: ["file-1"],      // 삭제 예정 파일 ID
      attachedFileGroupId: "group-1",  // 업로드 완료 후 그룹 ID
      maxSize: 10,                     // 최대 크기 (MB)
      maxCount: 10,                    // 최대 개수
      allowedExtensions: ["jpg", "png"]
    },
    "notice-456": { ... }
  }
}
```

---

## 주요 컴포넌트

### 1. useFileStore (Zustand 스토어)

**위치**: `src/store/useFileStore.ts`

#### 주요 상태

```typescript
interface FileStoreState {
  fileGroups: Record<string, FileGroup>  // uniqueKey로 구분

  // 파일 추가
  addFile(uniqueKey, file, fileType, options)
  addFiles(uniqueKey, files, fileType, options)

  // 파일 삭제
  removeFile(uniqueKey, index?)

  // 기존 파일 관리
  setExistingFiles(uniqueKey, existingFiles, fileType)
  markFileAsDeleted(uniqueKey, attachedFileId)  // 삭제 예정

  // 업로드 관리
  updateUploadedFiles(uniqueKey, attachedFileGroupId, uploadedFiles)
  setAttachedFileGroupId(uniqueKey, attachedFileGroupId)

  // 조회
  getFileGroup(uniqueKey)
  getDeletedFileIds(uniqueKey)
  clearDeletedFileIds(uniqueKey)

  // 초기화
  clearFiles(uniqueKey)
  reset()
}
```

#### FileItem 구조

```typescript
interface FileItem {
  file: File                          // 실제 File 객체
  fileType: AttachedFileType         // 파일 타입 (NOTICE, CONTRACT 등)
  tempAttachedFile: AttachedFile     // 화면 표시용 임시 정보
  uploadedAttachedFile?: AttachedFile // 업로드 완료 후 실제 정보
  isExisting?: boolean               // 기존 파일 여부
}
```

### 2. useFileUpload (유틸리티 함수)

**위치**: `src/hooks/shared/useFileUpload.ts`

#### uploadFiles()

```typescript
/**
 * Zustand 스토어에 저장된 파일들을 업로드
 *
 * @param uniqueKey - 파일 그룹 식별자
 * @returns 업로드 결과 (attachedFileGroupId 포함)
 */
async function uploadFiles(uniqueKey: string): Promise<FileUploadResult>
```

**동작 순서**:
1. 새 파일만 필터링 (`isExisting: false`)
2. 병렬 업로드 (`Promise.all`)
3. 첨부파일 정보 DB 저장
4. Zustand 스토어 업데이트
5. `attachedFileGroupId` 반환

#### deleteFiles()

```typescript
/**
 * 삭제 예정으로 마킹된 파일들을 실제로 삭제
 *
 * @param uniqueKey - 파일 그룹 식별자
 * @returns 삭제 결과 (성공 여부, 삭제 개수)
 */
async function deleteFiles(uniqueKey: string): Promise<DeleteResult>
```

**동작 순서**:
1. `deletedFileIds` 목록 조회
2. 병렬 삭제 (`Promise.all`)
3. 삭제 성공 시 `deletedFileIds` 초기화

#### 보조 함수

```typescript
// 첨부파일 그룹 ID 조회
function getAttachedFileGroupId(uniqueKey: string): string | undefined

// 파일 목록 조회
function getFileItems(uniqueKey: string): FileItem[]

// 파일 그룹 삭제
function clearFileGroup(uniqueKey: string): void
```

### 3. FormFileInput (단일 파일 컴포넌트)

**위치**: `src/components/shared/form/FormFileInput.tsx`

#### Props

```typescript
interface Props {
  uniqueKey: string                    // 필수! 파일 그룹 식별자
  fileType: AttachedFileType          // 파일 타입 (NOTICE, CONTRACT 등)
  maxSize?: number                     // 최대 크기 (MB)
  allowedExtensions?: FileExtension[]  // 허용 확장자
  disabled?: boolean
  onFileChange?: (file: File | null) => void
  onError?: (error: string) => void
}
```

#### 주요 동작

- **파일 선택**: Zustand 스토어에 저장 (업로드 X)
- **삭제 버튼**:
  - 기존 파일 → `markFileAsDeleted()` 호출 (즉시 삭제 X)
  - 새 파일 → 로컬에서만 제거
- **검증**: 크기, 확장자 자동 검증

### 4. FormFileMultiInput (다중 파일 컴포넌트)

**위치**: `src/components/shared/form/FormFileMultiInput.tsx`

#### Props

```typescript
interface Props {
  uniqueKey: string                    // 필수!
  fileType: AttachedFileType
  maxSize?: number
  maxCount?: number                    // 최대 파일 개수 (기본 10개)
  allowedExtensions?: FileExtension[]
  disabled?: boolean
  onFileChange?: (files: File[]) => void
  onError?: (error: string) => void
}
```

#### 특징

- 여러 파일 동시 선택 가능
- 파일 목록 UI 자동 표시 (파일명, 크기, 삭제 버튼)
- 개별 파일 삭제 가능
- 최대 개수 제한 기능

---

## 파일 처리 흐름

### 1. 파일 선택 단계

```typescript
// 1) 컴포넌트에서 파일 선택
<FormFileInput
  uniqueKey={rprsImgUniqueKey}
  fileType="NOTICE"
  maxSize={5}
  allowedExtensions={['jpg', 'png']}
  onFileChange={(file) => {
    console.log('파일 선택됨:', file?.name)
  }}
/>

// 2) 내부 동작
const handleFileChange = (e) => {
  const file = e.target.files?.[0]

  // Zustand 스토어에 저장 (업로드 X)
  const result = addFile(uniqueKey, file, fileType, options)

  if (result.success) {
    onFileChange?.(file)
  } else {
    onError?.(result.error)  // 검증 실패
  }
}
```

### 2. 기존 파일 로드 (수정 모드)

```typescript
// useEffect에서 기존 파일 로드
useEffect(() => {
  if (isEditMode && noticeId) {
    const loadExistingFiles = async () => {
      // 1. 공지사항 데이터 조회
      const notice = await getNoticeDetail(noticeId)

      // 2. 첨부파일 그룹 ID로 파일 목록 조회
      if (notice.rprsImgFileGrupId) {
        const files = await getFilesByGroupId(notice.rprsImgFileGrupId)

        // 3. Zustand 스토어에 기존 파일 설정
        fileStore.setExistingFiles(
          rprsImgUniqueKey,
          files,
          'NOTICE'
        )
      }
    }

    loadExistingFiles()
  }
}, [isEditMode, noticeId])
```

### 3. 기존 파일 삭제 (마킹)

```typescript
// 삭제 버튼 클릭 시
const handleDelete = () => {
  if (isExistingFile) {
    const attachedFileId = currentFile.tempAttachedFile.attachedFileId

    // 즉시 삭제하지 않고 마킹만
    markFileAsDeleted(uniqueKey, attachedFileId)

    // UI에서 숨김 (files 배열에서 제거)
    // 실제 삭제는 submit 시점에 수행
  } else {
    // 새로 선택한 파일은 로컬에서만 제거
    removeFile(uniqueKey)
  }
}
```

### 4. Submit 시 일괄 처리

```typescript
const handleSubmit = async (values) => {
  try {
    // 1. 삭제 예정 파일 삭제
    const deleteResult = await deleteFiles(rprsImgUniqueKey)
    if (!deleteResult.success) {
      alert(`파일 삭제 실패: ${deleteResult.error}`)
      return
    }

    // 2. 새 파일 업로드
    const uploadResult = await uploadFiles(rprsImgUniqueKey)
    if (!uploadResult.success) {
      alert(`파일 업로드 실패: ${uploadResult.error}`)
      return
    }

    // 3. 공지사항 저장
    await saveNotice({
      ...values,
      rprsImgFileGrupId: uploadResult.attachedFileGroupId
    })

    alert('저장되었습니다.')
  } catch (error) {
    console.error(error)
    alert('저장 실패')
  }
}
```

---

## 실전 예제: NoticeDetail

### 전체 구조

**파일**: `src/hooks/system/notice/useNoticeDetail.ts`

### 1. uniqueKey 생성

```typescript
export const useNoticeDetail = () => {
  const { notiId } = useParams<{ notiId: string }>()
  const isEditMode = useMemo(() => !!notiId, [notiId])

  // uniqueKey 생성 (신규 vs 수정)
  const rprsImgUniqueKey = useMemo(
    () =>
      isEditMode && notiId
        ? `notice-rprs-img-${notiId}`        // 수정: notice-rprs-img-123
        : 'notice-rprs-img-create',          // 신규: notice-rprs-img-create
    [isEditMode, notiId]
  )

  const atchFileUniqueKey = useMemo(
    () =>
      isEditMode && notiId
        ? `notice-atch-file-${notiId}`       // 수정: notice-atch-file-123
        : 'notice-atch-file-create',         // 신규: notice-atch-file-create
    [isEditMode, notiId]
  )

  // ...
}
```

### 2. 기존 파일 로드

```typescript
const { callApi: getNoticeDetailApi } = useApi({
  api: noticeService.getNoticeDetail,
  onSuccess: async (data) => {
    formik.setValues(data)

    // 수정 모드일 때 기존 파일 목록 로드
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

      // 첨부파일 로드 (동일한 패턴)
      if (data.notiAtchFileGrupId) {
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
      }
    }
  },
})
```

### 3. handleSubmit 구현

```typescript
const handleSubmit = async (values: NoticeRegisterCommand) => {
  try {
    let rprsImgFileGrupId = values.rprsImgFileGrupId
    let notiAtchFileGrupId = values.notiAtchFileGrupId

    const fileStore = useFileStore.getState()

    // ========================================
    // 1단계: 삭제 예정 파일 삭제
    // ========================================
    const deleteRprsImgResult = await deleteFiles(rprsImgUniqueKey)
    if (!deleteRprsImgResult.success) {
      alert(`대표이미지 삭제 실패: ${deleteRprsImgResult.error}`)
      return
    }

    const deleteAtchFileResult = await deleteFiles(atchFileUniqueKey)
    if (!deleteAtchFileResult.success) {
      alert(`첨부파일 삭제 실패: ${deleteAtchFileResult.error}`)
      return
    }

    // ========================================
    // 2단계: 대표이미지 업로드
    // ========================================
    const rprsImgFileGroup = fileStore.getFileGroup(rprsImgUniqueKey)
    if (rprsImgFileGroup && rprsImgFileGroup.files.length > 0) {
      // 기존 그룹 ID 설정 (증분 업로드)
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

    // ========================================
    // 3단계: 첨부파일 업로드
    // ========================================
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

    // ========================================
    // 4단계: 공지사항 데이터 저장
    // ========================================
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
```

### 4. 컴포넌트 사용

**파일**: `src/pages/system/NoticeDetail.tsx`

```tsx
export default function NoticeDetail() {
  const {
    formik,
    isEditMode,
    rprsImgUniqueKey,    // 훅에서 제공
    atchFileUniqueKey,   // 훅에서 제공
  } = useNoticeDetail()

  return (
    <form onSubmit={formik.handleSubmit}>
      {/* 대표이미지 */}
      <FormFileInput
        uniqueKey={rprsImgUniqueKey}
        fileType="NOTICE"
        maxSize={5}
        allowedExtensions={['jpg', 'png', 'gif']}
        onFileChange={(file) => {
          console.log('대표이미지 선택:', file?.name)
        }}
      />

      {/* 첨부파일 */}
      <FormFileMultiInput
        uniqueKey={atchFileUniqueKey}
        fileType="NOTICE"
        maxSize={10}
        maxCount={5}
        onFileChange={(files) => {
          console.log(`${files.length}개 파일 선택됨`)
        }}
      />

      <button type="submit">저장</button>
    </form>
  )
}
```

### 5. 정리 (Cleanup)

```typescript
useEffect(() => {
  // 신규 생성 모드일 때는 파일 그룹 초기화
  if (!isEditMode) {
    clearFileGroup(rprsImgUniqueKey)
    clearFileGroup(atchFileUniqueKey)
  }

  // 수정 모드일 때는 기존 데이터 로드
  if (notiId) {
    getNoticeDetailApi(parseInt(notiId))
  }

  // 컴포넌트 언마운트 시 파일 그룹 정리
  return () => {
    clearFileGroup(rprsImgUniqueKey)
    clearFileGroup(atchFileUniqueKey)
  }
}, [notiId, rprsImgUniqueKey, atchFileUniqueKey, isEditMode])
```

---

## 사용 가이드

### Step 1: uniqueKey 정의

```typescript
// 훅 또는 컴포넌트 내부에서
const uniqueKey = useMemo(() => {
  if (isEditMode && id) {
    return `entity-file-${id}`     // 수정: entity-file-123
  }
  return 'entity-file-create'      // 신규: entity-file-create
}, [isEditMode, id])
```

**uniqueKey 네이밍 규칙**:
- 신규: `{entity}-{purpose}-create`
- 수정: `{entity}-{purpose}-${id}`
- 복수 그룹: `{entity}-${id}-{purpose}`

### Step 2: 컴포넌트 배치

```tsx
// 단일 파일
<FormFileInput
  uniqueKey={uniqueKey}
  fileType="CONTRACT"
  maxSize={10}
  allowedExtensions={['pdf', 'docx']}
  onFileChange={(file) => console.log(file)}
  onError={(error) => alert(error)}
/>

// 다중 파일
<FormFileMultiInput
  uniqueKey={uniqueKey}
  fileType="CONTRACT"
  maxSize={5}
  maxCount={10}
  onFileChange={(files) => console.log(files)}
/>
```

### Step 3: 기존 파일 로드 (수정 모드)

```typescript
useEffect(() => {
  if (isEditMode && entityId) {
    const loadFiles = async () => {
      const entity = await getEntity(entityId)

      if (entity.attachedFileGroupId) {
        const files = await getFilesByGroupId(entity.attachedFileGroupId)

        useFileStore.getState().setExistingFiles(
          uniqueKey,
          files,
          'CONTRACT'
        )
      }
    }

    loadFiles()
  }
}, [isEditMode, entityId, uniqueKey])
```

### Step 4: Submit 구현

```typescript
const handleSubmit = async (values) => {
  try {
    // 1. 삭제 예정 파일 삭제
    const deleteResult = await deleteFiles(uniqueKey)
    if (!deleteResult.success) {
      alert(`파일 삭제 실패: ${deleteResult.error}`)
      return
    }

    // 2. 새 파일 업로드
    let attachedFileGroupId = values.attachedFileGroupId

    const fileGroup = useFileStore.getState().getFileGroup(uniqueKey)
    if (fileGroup && fileGroup.files.length > 0) {
      // 기존 그룹 ID 설정 (증분 업로드)
      useFileStore.getState().setAttachedFileGroupId(
        uniqueKey,
        values.attachedFileGroupId || null
      )

      const uploadResult = await uploadFiles(uniqueKey)
      if (!uploadResult.success) {
        alert(`파일 업로드 실패: ${uploadResult.error}`)
        return
      }

      attachedFileGroupId = uploadResult.attachedFileGroupId
    }

    // 3. 엔티티 저장
    await saveEntity({
      ...values,
      attachedFileGroupId
    })

    alert('저장되었습니다.')
  } catch (error) {
    alert('저장 실패')
  }
}
```

### Step 5: Cleanup

```typescript
useEffect(() => {
  // 신규 생성 시 초기화
  if (!isEditMode) {
    clearFileGroup(uniqueKey)
  }

  // 언마운트 시 정리
  return () => {
    clearFileGroup(uniqueKey)
  }
}, [uniqueKey, isEditMode])
```

---

## 트러블슈팅

### Q1. 파일이 업로드되지 않습니다.

**원인**:
- `uploadFiles()` 호출 전에 `setAttachedFileGroupId()` 미호출
- uniqueKey가 잘못됨

**해결**:
```typescript
// setAttachedFileGroupId() 먼저 호출
fileStore.setAttachedFileGroupId(uniqueKey, existingGroupId || null)
const result = await uploadFiles(uniqueKey)
```

### Q2. 기존 파일이 표시되지 않습니다.

**원인**: `setExistingFiles()` 미호출

**해결**:
```typescript
// 수정 모드에서 기존 파일 로드 필수
if (entity.attachedFileGroupId) {
  const files = await getFilesByGroupId(entity.attachedFileGroupId)
  fileStore.setExistingFiles(uniqueKey, files, 'CONTRACT')
}
```

### Q3. 삭제한 파일이 다시 나타납니다.

**원인**:
- submit 시 `deleteFiles()` 미호출
- 또는 삭제 실패 시 에러 처리 누락

**해결**:
```typescript
// submit 시 삭제 먼저 처리
const deleteResult = await deleteFiles(uniqueKey)
if (!deleteResult.success) {
  alert(`삭제 실패: ${deleteResult.error}`)
  return  // 중단!
}
```

### Q4. uniqueKey가 겹쳐서 파일이 섞입니다.

**원인**: uniqueKey 생성 로직 오류

**해결**:
```typescript
// ID를 포함시켜 고유하게 만들기
const uniqueKey = useMemo(
  () => isEditMode && id ? `entity-file-${id}` : 'entity-file-create',
  [isEditMode, id]
)
```

### Q5. 파일 선택 후 초기화되지 않습니다.

**원인**: 컴포넌트 언마운트 시 cleanup 누락

**해결**:
```typescript
useEffect(() => {
  return () => {
    clearFileGroup(uniqueKey)  // cleanup 필수!
  }
}, [uniqueKey])
```

---

## 체크리스트

### 구현 전 확인사항

- [ ] uniqueKey 네이밍 규칙 확인
- [ ] 파일 타입(FileType) 정의 확인
- [ ] 최대 크기, 허용 확장자 정책 확인

### 구현 중 확인사항

- [ ] FormFileInput/FormFileMultiInput에 uniqueKey 전달
- [ ] 수정 모드에서 setExistingFiles() 호출
- [ ] submit 시 deleteFiles() → uploadFiles() 순서 준수
- [ ] setAttachedFileGroupId() 호출 (증분 업로드)

### 구현 후 확인사항

- [ ] 신규 생성 → 파일 업로드 → 저장 테스트
- [ ] 수정 → 기존 파일 삭제 → 저장 테스트
- [ ] 수정 → 새 파일 추가 → 저장 테스트 (증분 업로드)
- [ ] 취소 시 파일 변경사항 무효화 테스트
- [ ] 컴포넌트 언마운트 시 cleanup 동작 확인

---

## 참고 자료

### 관련 파일

- `src/store/useFileStore.ts` - Zustand 파일 스토어
- `src/hooks/shared/useFileUpload.ts` - 업로드/삭제 유틸리티
- `src/components/shared/form/FormFileInput.tsx` - 단일 파일 컴포넌트
- `src/components/shared/form/FormFileMultiInput.tsx` - 다중 파일 컴포넌트
- `src/hooks/system/notice/useNoticeDetail.ts` - NoticeDetail 예제
- `docs/useFileUpload.migration.md` - 마이그레이션 가이드

### 추가 문서

- `docs/hook-guide.md` - 커스텀 훅 사용 가이드
- `docs/component-guide.md` - 공통 컴포넌트 가이드

---

**작성일**: 2025-12-17
**버전**: 1.0.0
**작성자**: Claude Code