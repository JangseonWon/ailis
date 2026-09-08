# Zustand Persist localStorage 저장 문제 해결 과정

## 🚨 문제 발생

### 초기 증상
- 로그아웃 후 새로고침하면 쿠키는 사라지지만, URL 변경으로 페이지 이동 시 쿠키가 다시 생성됨
- JWT 토큰 자동 갱신으로 인해 로그아웃 상태가 유지되지 않음

### 근본 문제 발견
- `useThemeStore`에서 localStorage에 저장되지 않는 이슈 발견
- `localStorage.getItem('theme-storage')` → `null` 반환
- 하지만 `onRehydrateStorage`에서는 `state`가 존재하는 모순적 상황

## 🔍 문제 분석 과정

### 1단계: 초기 추측 (❌ 틀린 가정들)
- **React 18 Strict Mode 중복 렌더링** → 이미 비활성화되어 있었음
- **Zustand 버그** → v5.0.8은 관련 버그가 이미 수정된 버전
- **createJSONStorage 문제** → 정상적인 사용법이었음

### 2단계: persist 미들웨어 확인
```javascript
// 처음엔 undefined 반환
console.log(useThemeStore.persist) // undefined
```
- persist 미들웨어가 적용되지 않은 것으로 오해
- 타입 선언 문제로 추측

### 3단계: 디버깅을 통한 실제 상황 파악
```javascript
// 실제로는 정상 작동
console.log(useThemeStore.persist) // {setOptions: ƒ, clearStorage: ƒ, ...}
localStorage.getItem('theme-storage') // {"state":{"currentThemeTypeCode":"theme-type-02"},"version":0}
```

### 4단계: pageHistory와의 비교 분석
- **pageHistory**: 실제로 사용되어 상태 변경 발생 → localStorage 저장됨
- **theme**: 사용되지 않아 상태 변경 없음 → localStorage 저장 안됨

## 💡 핵심 원인 발견

### Zustand Persist의 동작 원리
- **localStorage 저장 시점**: 상태가 변경될 때만 (`set()` 함수 호출 시)
- **단순 store 정의나 읽기만으로는 저장되지 않음**

### 왜 pageHistory는 되고 theme는 안 됐나?
```javascript
// pageHistory (✅ 저장됨)
pageHistoryUpdate({ pageTitle, pathname }) // ← set() 호출됨

// theme (❌ 저장 안됨)
setThemeTypeCode(themeCode) // ← 아무도 호출하지 않음
```

## 🛠️ 해결 과정

### 시도 1: onRehydrateStorage에서 강제 저장
```javascript
onRehydrateStorage: () => (state) => {
  if (!state) {
    setTimeout(() => {
      useThemeStore.getState().setThemeTypeCode('theme-type-01')
    }, 0)
  }
}
```
- **문제**: onRehydrateStorage의 state는 실제 localStorage 데이터가 아님
- **결과**: 무한 루프나 예상치 못한 동작

### 시도 2: App.tsx에서 강제 초기화
```javascript
useEffect(() => {
  const { setThemeTypeCode } = useThemeStore.getState()
  setThemeTypeCode('theme-type-01')
}, [])
```
- **문제**: 매번 강제로 덮어쓰기 됨

### 최종 해결책: 조건부 초기화
```javascript
initThemeTypeCode: () => {
  // localStorage에 없을 때만 초기값 저장
  if (!localStorage.getItem('theme-storage')) {
    set({ currentThemeTypeCode: 'theme-type-01' })
  }
}
```

## ⚠️ 중요한 깨달음

### Zustand의 특성
1. **`get().currentThemeTypeCode`는 절대 null이 되지 않음**
   - persist 실패 시에도 초기값으로 fallback
   - localStorage 존재 여부 판단 불가능

2. **올바른 persist 상태 확인 방법**
   ```javascript
   // ❌ 잘못된 방법
   if (get().currentThemeTypeCode) { ... }

   // ✅ 올바른 방법
   if (!localStorage.getItem('theme-storage')) { ... }
   // 또는
   if (!useThemeStore.persist.hasHydrated()) { ... }
   ```

### Redux Persist vs Zustand Persist
- **Redux**: persist 실패 시 undefined/null 가능
- **Zustand**: 항상 초기값 보장 (타입 안전성)

## 📋 최종 구현

### 1. Store 정의
```typescript
export const useThemeStore = create(
  persist<ThemeStore>(
    (set, get) => ({
      currentThemeTypeCode: 'theme-type-01',

      setThemeTypeCode: themeCode => {
        document.documentElement.setAttribute('data-theme', themeCode)
        set({ currentThemeTypeCode: themeCode })
      },

      initThemeTypeCode: () => {
        // localStorage에 없으면 초기값으로 저장
        if (!localStorage.getItem('theme-storage')) {
          set({ currentThemeTypeCode: 'theme-type-01' })
        }
      },
    }),
    {
      name: 'theme-storage',
      storage: createJSONStorage(() => localStorage),
    }
  )
)
```

### 2. App.tsx에서 초기화
```typescript
function App() {
  const { initThemeTypeCode } = useThemeStore()

  useEffect(() => {
    initThemeTypeCode()
  }, [])

  // ...
}
```

## 🎯 교훈

1. **Zustand persist는 사용되지 않으면 저장되지 않음**
2. **상태 변경(`set()` 호출)이 있어야 localStorage에 저장됨**
3. **`get()` 메서드로는 persist 상태를 판단할 수 없음**
4. **localStorage 존재 여부는 직접 확인해야 함**
5. **디버깅 시 실제 사용 패턴을 확인하는 것이 중요함**

## 🔄 원래 문제(로그아웃)로 돌아가서

이제 Login.tsx에서 `sessionStorage.clear()` 대신 개별 삭제를 사용하여 테마 설정은 유지하면서 로그아웃 후 새로고침으로 토큰을 완전히 초기화할 수 있습니다.

```typescript
// Login.tsx
useEffect(() => {
  const hasAuthCookie = document.cookie.includes('accessToken') ||
                       document.cookie.includes('refreshToken')
  const hasSessionToken = sessionStorage.getItem('timeLeftToken')

  if (hasAuthCookie || hasSessionToken) {
    // 인증 관련 데이터만 삭제 (테마는 유지)
    sessionStorage.removeItem('timeLeftToken')
    window.location.reload()
  }
}, [])
```