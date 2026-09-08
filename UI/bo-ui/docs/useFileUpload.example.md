# useFileUpload 훅 사용 가이드

## 개요

`useFileUpload`와 `useMultiFileUpload` 훅은 파일 업로드 관리를 위한 공통 hook입니다.
파일 선택, 검증, 업로드를 내부에서 처리하며, 상위 컴포넌트에서는 업로드 완료 후 `attachedFileGroupId`를 받아 사용합니다.

## 주요 특징

- ✅ **파일 내부 관리**: 선택된 File 객체를 hook 내부에서 보관
- ✅ **검증 자동화**: 파일 크기, 확장자 검증 자동 처리
- ✅ **업로드 분리**: `uploadFiles()` 호출 시 실제 업로드 실행
- ✅ **에러 처리**: 검증 실패 및 업로드 실패 시 에러 메시지 자동 표시
- ✅ **타입 안정성**: TypeScript로 타입 안전성 보장

---

## 1. 단일 파일 업로드: `useFileUpload`

### 기본 사용법

```tsx
import { useFileUpload } from '@hooks/shared/useFileUpload'

function MyComponent() {
  const {
    files,              // 선택된 File 객체 배열 (내부용)
    attachedFiles,      // 화면 표시용 AttachedFile 배열
    addFile,            // 파일 추가 함수
    removeFile,         // 파일 삭제 함수
    uploadFiles,        // 업로드 실행 함수
    validateFile,       // 파일 검증 함수
    clearFiles,         // 모든 파일 삭제 함수
    errorMsg,           // 에러 메시지
    isUploading,        // 업로드 중 상태
  } = useFileUpload({
    fileType: 'NOTICE',
    maxSize: 10,  // MB
    allowedExtensions: ['pdf', 'jpg', 'png'],
    onUploadError: (error) => {
      console.error('업로드 실패:', error)
    },
  })

  const handleSubmit = async () => {
    // 파일 업로드 실행
    const result = await uploadFiles()

    if (result) {
      console.log('업로드 완료!')
      console.log('첨부파일 그룹 ID:', result.attachedFileGroupId)

      // 서버에 데이터 저장 시 attachedFileGroupId 사용
      await saveNotice({
        title: '공지사항 제목',
        content: '내용',
        attachedFileGroupId: result.attachedFileGroupId,
      })
    }
  }

  return (
    <div>
      <input
        type="file"
        onChange={(e) => {
          const file = e.target.files?.[0]
          if (file) addFile(file)
        }}
      />

      {attachedFiles[0] && (
        <div>
          <p>{attachedFiles[0].orgFileName}</p>
          <button onClick={removeFile}>삭제</button>
        </div>
      )}

      {errorMsg && <p className="text-red-500">{errorMsg}</p>}

      <button onClick={handleSubmit} disabled={isUploading}>
        {isUploading ? '저장 중...' : '저장'}
      </button>
    </div>
  )
}
```

---

## 2. 다중 파일 업로드: `useMultiFileUpload`

### 기본 사용법

```tsx
import { useMultiFileUpload } from '@hooks/shared/useFileUpload'

function MyComponent() {
  const {
    files,              // 선택된 File 객체 배열 (내부용)
    attachedFiles,      // 화면 표시용 AttachedFile 배열
    addFiles,           // 파일 추가 함수
    removeFile,         // 파일 삭제 함수 (인덱스 기반)
    uploadFiles,        // 업로드 실행 함수
    validateFile,       // 파일 검증 함수
    clearFiles,         // 모든 파일 삭제 함수
    errorMsg,           // 에러 메시지
    isUploading,        // 업로드 중 상태
  } = useMultiFileUpload({
    fileType: 'NOTICE',
    maxSize: 10,
    maxCount: 5,  // 최대 5개
    allowedExtensions: ['pdf', 'jpg', 'png', 'docx'],
    onUploadError: (error) => {
      console.error('업로드 실패:', error)
    },
  })

  const handleSubmit = async () => {
    // 파일 업로드 실행
    const result = await uploadFiles()

    if (result) {
      console.log('업로드 완료!')
      console.log('첨부파일 그룹 ID:', result.attachedFileGroupId)

      // 서버에 데이터 저장
      await saveNotice({
        title: '공지사항 제목',
        content: '내용',
        attachedFileGroupId: result.attachedFileGroupId,
      })
    }
  }

  return (
    <div>
      <input
        type="file"
        multiple
        onChange={(e) => {
          const newFiles = Array.from(e.target.files || [])
          addFiles(newFiles)
        }}
      />

      {attachedFiles.map((file, index) => (
        <div key={index}>
          <p>{file.orgFileName}</p>
          <button onClick={() => removeFile(index)}>삭제</button>
        </div>
      ))}

      {errorMsg && <p className="text-red-500">{errorMsg}</p>}

      <button onClick={handleSubmit} disabled={isUploading}>
        {isUploading ? '저장 중...' : '저장'}
      </button>
    </div>
  )
}
```

---

## 3. FormFileInput 컴포넌트 사용법

리팩토링된 `FormFileInput` 컴포넌트는 내부적으로 `useFileUpload` 훅을 사용합니다.

### 기본 사용 (default 타입)

```tsx
import FormFileInput from '@components/shared/form/FormFileInput'

function MyPage() {
  const handleUploadSuccess = (attachedFileGroupId: string, attachedFile: AttachedFile) => {
    console.log('업로드 완료!')
    console.log('첨부파일 그룹 ID:', attachedFileGroupId)
    console.log('첨부파일 정보:', attachedFile)

    // 서버에 저장할 데이터에 포함
    saveData({
      ...formData,
      attachedFileGroupId,
    })
  }

  return (
    <FormFileInput
      fileType="NOTICE"
      maxSize={10}
      allowedExtensions={['pdf', 'jpg', 'png']}
      onUploadSuccess={handleUploadSuccess}
      onUploadError={(error) => console.error(error)}
    />
  )
}
```

### Group 타입 (업로드 버튼 포함)

```tsx
<FormFileInput
  type="group"
  fileType="NOTICE"
  maxSize={5}
  allowedExtensions={['pdf']}
  onUploadSuccess={(groupId, file) => {
    console.log('업로드 완료:', groupId)
  }}
/>
```

---

## 4. FormFileMultiInput 컴포넌트 사용법

리팩토링된 `FormFileMultiInput` 컴포넌트는 내부적으로 `useMultiFileUpload` 훅을 사용합니다.

```tsx
import FormFileMultiInput from '@components/shared/form/FormFileMultiInput'

function MyPage() {
  const handleUploadSuccess = (
    attachedFileGroupId: string,
    attachedFiles: AttachedFile[]
  ) => {
    console.log('업로드 완료!')
    console.log('첨부파일 그룹 ID:', attachedFileGroupId)
    console.log('업로드된 파일 목록:', attachedFiles)

    // 서버에 저장
    saveNotice({
      ...formData,
      attachedFileGroupId,
    })
  }

  return (
    <FormFileMultiInput
      fileType="NOTICE"
      maxSize={10}
      maxCount={5}
      allowedExtensions={['pdf', 'jpg', 'png', 'docx']}
      onUploadSuccess={handleUploadSuccess}
      onUploadError={(error) => console.error(error)}
    />
  )
}
```

---

## 5. 업로드 흐름 요약

### 기존 방식 (변경 전)
1. 파일 선택 → 즉시 업로드 또는 File 객체 Props 전달
2. 상위 컴포넌트에서 File 객체 관리
3. 업로드 로직 분산

### 새로운 방식 (변경 후)
1. **파일 선택** → Hook 내부에 File 객체 저장
2. **화면 표시** → `attachedFiles`로 임시 AttachedFile 정보 표시
3. **업로드 실행** → 필요한 시점에 `uploadFiles()` 호출
4. **결과 수신** → `attachedFileGroupId` 반환
5. **데이터 저장** → 서버에 본 데이터와 함께 `attachedFileGroupId` 저장

---

## 6. 주요 Props 및 반환값

### useFileUpload / useMultiFileUpload 옵션

| 옵션 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `fileType` | `AttachedFileType` | ✅ | 파일 타입 (NOTICE, CUST_CONTRACT 등) |
| `maxSize` | `number` | ❌ | 최대 파일 크기 (MB 단위) |
| `maxCount` | `number` | ❌ | 최대 파일 개수 (다중 파일만) |
| `allowedExtensions` | `FileExtension[]` | ❌ | 허용 확장자 목록 |
| `onUploadError` | `(error: Error) => void` | ❌ | 업로드 에러 콜백 |

### 반환값

| 필드 | 타입 | 설명 |
|------|------|------|
| `files` | `File[]` | 선택된 원본 File 객체 배열 (내부용) |
| `attachedFiles` | `AttachedFile[]` | 화면 표시용 첨부파일 정보 |
| `addFile(s)` | `Function` | 파일 추가 함수 |
| `removeFile` | `Function` | 파일 삭제 함수 |
| `uploadFiles` | `() => Promise<AttachedFileResponse | null>` | 업로드 실행 함수 |
| `validateFile` | `(file: File) => string | null` | 파일 검증 함수 |
| `clearFiles` | `Function` | 모든 파일 삭제 |
| `errorMsg` | `string` | 에러 메시지 |
| `isUploading` | `boolean` | 업로드 중 상태 |

---

## 7. 실전 예제: 공지사항 작성

```tsx
import { useState } from 'react'
import { useMultiFileUpload } from '@hooks/shared/useFileUpload'
import { Formik, Form } from 'formik'

function NoticeCreatePage() {
  const {
    attachedFiles,
    addFiles,
    removeFile,
    uploadFiles,
    errorMsg,
    isUploading,
  } = useMultiFileUpload({
    fileType: 'NOTICE',
    maxSize: 10,
    maxCount: 5,
    allowedExtensions: ['pdf', 'jpg', 'png', 'docx'],
  })

  const handleSubmit = async (values: any) => {
    try {
      // 1. 파일이 있으면 먼저 업로드
      let attachedFileGroupId = ''
      if (attachedFiles.length > 0) {
        const uploadResult = await uploadFiles()
        if (!uploadResult) {
          alert('파일 업로드에 실패했습니다.')
          return
        }
        attachedFileGroupId = uploadResult.attachedFileGroupId
      }

      // 2. 공지사항 저장
      await noticeService.createNotice({
        title: values.title,
        content: values.content,
        attachedFileGroupId,
      })

      alert('공지사항이 등록되었습니다.')
      navigate('/notices')
    } catch (error) {
      console.error('저장 실패:', error)
    }
  }

  return (
    <Formik initialValues={{}} onSubmit={handleSubmit}>
      <Form>
        <input name="title" placeholder="제목" />
        <textarea name="content" placeholder="내용" />

        {/* 파일 첨부 영역 */}
        <div>
          <h3>파일 첨부</h3>
          <input
            type="file"
            multiple
            onChange={(e) => {
              const files = Array.from(e.target.files || [])
              addFiles(files)
              e.target.value = ''
            }}
          />

          {attachedFiles.map((file, index) => (
            <div key={index}>
              <span>{file.orgFileName}</span>
              <button type="button" onClick={() => removeFile(index)}>
                삭제
              </button>
            </div>
          ))}

          {errorMsg && <p className="text-red-500">{errorMsg}</p>}
        </div>

        <button type="submit" disabled={isUploading}>
          {isUploading ? '저장 중...' : '저장'}
        </button>
      </Form>
    </Formik>
  )
}
```

---

## 8. 마이그레이션 가이드

### 기존 코드 (변경 전)

```tsx
// ❌ 기존 방식
<FormFileInput
  value={attachedFile}
  onChange={setAttachedFile}
  autoUpload={true}
  fileType="NOTICE"
/>
```

### 새로운 코드 (변경 후)

```tsx
// ✅ 새로운 방식
<FormFileInput
  fileType="NOTICE"
  onUploadSuccess={(groupId, file) => {
    // 업로드 완료 후 처리
    setAttachedFileGroupId(groupId)
  }}
/>
```

---

## 9. 주의사항

1. **업로드 타이밍**: `uploadFiles()`는 명시적으로 호출해야 실제 업로드가 진행됩니다.
2. **파일 객체 접근**: 내부 `files` 배열은 직접 사용하지 말고 `attachedFiles`를 사용하세요.
3. **에러 처리**: `onUploadError` 콜백을 반드시 구현하여 에러를 처리하세요.
4. **타입 지정**: `fileType`은 백엔드와 협의된 값만 사용하세요.
5. **GroupID 저장**: 업로드 성공 후 반환된 `attachedFileGroupId`를 반드시 서버에 저장해야 합니다.

---

## 10. 문의

추가 문의사항은 개발팀에 문의하세요.