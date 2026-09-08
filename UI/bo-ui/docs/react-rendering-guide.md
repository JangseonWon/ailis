# React 렌더링 완벽 가이드

## 목차
1. [가상 DOM (Virtual DOM)](#1-가상-dom-virtual-dom)
2. [React 렌더링 과정](#2-react-렌더링-과정)
3. [컴포넌트 생명주기와 렌더링](#3-컴포넌트-생명주기와-렌더링)
4. [리렌더링 트리거 조건](#4-리렌더링-트리거-조건)
5. [성능 최적화 기법](#5-성능-최적화-기법)
6. [실제 사례와 안티패턴](#6-실제-사례와-안티패턴)

---

## 1. 가상 DOM (Virtual DOM)

### 1.1 가상 DOM이란?

가상 DOM은 **실제 DOM의 메모리 내 표현**으로, JavaScript 객체 형태로 구성됩니다.

```javascript
// 실제 DOM
<div className="container">
  <h1>Hello World</h1>
</div>

// 가상 DOM (JavaScript 객체)
{
  type: 'div',
  props: { className: 'container' },
  children: [
    {
      type: 'h1',
      props: {},
      children: ['Hello World']
    }
  ]
}
```

### 1.2 가상 DOM의 장점

1. **성능 향상**: 메모리에서 빠른 연산 수행
2. **배치 업데이트**: 여러 변경사항을 한 번에 처리
3. **효율적인 비교**: Diffing 알고리즘으로 최소한의 변경만 적용
4. **예측 가능한 렌더링**: 선언적 프로그래밍 패러다임

### 1.3 Diffing 알고리즘

React는 두 가상 DOM 트리를 비교하여 차이점을 찾습니다:

```javascript
// 이전 가상 DOM
{
  type: 'div',
  children: [
    { type: 'span', children: ['Hello'] },
    { type: 'span', children: ['World'] }
  ]
}

// 새로운 가상 DOM
{
  type: 'div',
  children: [
    { type: 'span', children: ['Hello'] },
    { type: 'span', children: ['React'] }, // 변경됨
    { type: 'span', children: ['World'] }  // 새로 추가됨
  ]
}

// 결과: 두 번째 span의 텍스트만 변경하고, 세 번째 span 추가
```

---

## 2. React 렌더링 과정

### 2.1 렌더링 단계 (Render Phase)

```mermaid
graph LR
    A[State 변경] --> B[컴포넌트 함수 실행]
    B --> C[새로운 가상 DOM 생성]
    C --> D[Diffing 알고리즘]
    D --> E[변경사항 식별]
```

```typescript
function MyComponent({ count }: { count: number }) {
  // 1. 컴포넌트 함수 실행
  console.log('컴포넌트 렌더링:', count)

  // 2. 새로운 가상 DOM 반환
  return (
    <div>
      <h1>Count: {count}</h1>
      <button>Click me</button>
    </div>
  )
}
```

### 2.2 커밋 단계 (Commit Phase)

```mermaid
graph LR
    A[DOM 변경사항 적용] --> B[useLayoutEffect 실행]
    B --> C[화면 페인트]
    C --> D[useEffect 실행]
```

```typescript
function MyComponent() {
  useLayoutEffect(() => {
    // DOM 변경 후, 화면 페인트 전 실행
    console.log('useLayoutEffect')
  })

  useEffect(() => {
    // 화면 페인트 후 실행
    console.log('useEffect')
  })

  return <div>Hello</div>
}
```

---

## 3. 컴포넌트 생명주기와 렌더링

### 3.1 함수형 컴포넌트의 생명주기

```typescript
function MyComponent({ prop }: { prop: string }) {
  const [state, setState] = useState(0)

  // 1. 컴포넌트 마운트 시
  useEffect(() => {
    console.log('컴포넌트 마운트됨')
    return () => {
      console.log('컴포넌트 언마운트됨') // 6. 언마운트 시
    }
  }, [])

  // 2. state나 props 변경 시
  useEffect(() => {
    console.log('state 또는 prop 변경됨:', state, prop)
  }, [state, prop])

  // 3. 매 렌더링마다
  useEffect(() => {
    console.log('매 렌더링마다 실행')
  })

  // 4. 컴포넌트 함수 실행 (렌더링)
  console.log('컴포넌트 렌더링 중...')

  return (
    <div onClick={() => setState(prev => prev + 1)}>
      {prop}: {state}
    </div>
  )
}
```

### 3.2 렌더링 순서

```typescript
function Parent() {
  const [count, setCount] = useState(0)
  console.log('1. Parent 렌더링')

  return (
    <div>
      <Child1 count={count} />
      <Child2 count={count} />
      <button onClick={() => setCount(c => c + 1)}>증가</button>
    </div>
  )
}

function Child1({ count }: { count: number }) {
  console.log('2. Child1 렌더링')
  return <div>Child1: {count}</div>
}

function Child2({ count }: { count: number }) {
  console.log('3. Child2 렌더링')
  return <div>Child2: {count}</div>
}

// 실행 순서: Parent → Child1 → Child2
```

---

## 4. 리렌더링 트리거 조건

### 4.1 상태(State) 변경

```typescript
function Counter() {
  const [count, setCount] = useState(0)

  const handleClick = () => {
    setCount(count + 1) // 리렌더링 발생
  }

  const handleSameValue = () => {
    setCount(0) // 값이 같으면 리렌더링 안 됨 (React 18+)
  }

  return (
    <div onClick={handleClick}>
      Count: {count}
    </div>
  )
}
```

### 4.2 Props 변경

```typescript
function Parent() {
  const [name, setName] = useState('React')

  return (
    <Child name={name} /> // name이 변경되면 Child 리렌더링
  )
}

function Child({ name }: { name: string }) {
  return <div>Hello {name}</div>
}
```

### 4.3 부모 컴포넌트 리렌더링

```typescript
function Parent() {
  const [count, setCount] = useState(0)

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>증가</button>
      <Child /> {/* count와 무관하지만 부모가 리렌더링되면 같이 리렌더링 */}
    </div>
  )
}

function Child() {
  console.log('Child 리렌더링 - 부모 때문에!')
  return <div>자식 컴포넌트</div>
}
```

### 4.4 Context 값 변경

```typescript
const ThemeContext = createContext('light')

function App() {
  const [theme, setTheme] = useState('light')

  return (
    <ThemeContext.Provider value={theme}>
      <Child /> {/* theme 변경 시 리렌더링 */}
    </ThemeContext.Provider>
  )
}

function Child() {
  const theme = useContext(ThemeContext)
  return <div>Theme: {theme}</div>
}
```

---

## 5. 성능 최적화 기법

### 5.1 React.memo

```typescript
// 최적화 전
function ExpensiveChild({ name }: { name: string }) {
  console.log('ExpensiveChild 렌더링')
  return <div>Hello {name}</div>
}

// 최적화 후
const OptimizedChild = React.memo(function OptimizedChild({ name }: { name: string }) {
  console.log('OptimizedChild 렌더링')
  return <div>Hello {name}</div>
})

function Parent() {
  const [count, setCount] = useState(0)

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>증가: {count}</button>
      <ExpensiveChild name="React" /> {/* 매번 리렌더링 */}
      <OptimizedChild name="React" /> {/* props가 같으면 리렌더링 안 됨 */}
    </div>
  )
}
```

### 5.2 useMemo

```typescript
function ExpensiveComponent({ items }: { items: string[] }) {
  // 최적화 전: 매번 계산
  const expensiveValue = items.reduce((acc, item) => acc + item.length, 0)

  // 최적화 후: items가 변경될 때만 계산
  const memoizedValue = useMemo(() => {
    console.log('비싼 계산 실행!')
    return items.reduce((acc, item) => acc + item.length, 0)
  }, [items])

  return <div>Total length: {memoizedValue}</div>
}
```

### 5.3 useCallback

```typescript
function Parent() {
  const [count, setCount] = useState(0)
  const [name, setName] = useState('React')

  // 최적화 전: 매번 새로운 함수 생성
  const handleClick = () => {
    console.log('Clicked!')
  }

  // 최적화 후: 의존성이 변경될 때만 새로운 함수 생성
  const memoizedHandleClick = useCallback(() => {
    console.log('Clicked!')
  }, []) // 의존성 없음

  const handleNameClick = useCallback(() => {
    console.log('Name:', name)
  }, [name]) // name이 변경될 때만 새로운 함수 생성

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>Count: {count}</button>
      <OptimizedChild onClick={memoizedHandleClick} />
    </div>
  )
}

const OptimizedChild = React.memo(({ onClick }: { onClick: () => void }) => {
  console.log('OptimizedChild 렌더링')
  return <button onClick={onClick}>클릭</button>
})
```

### 5.4 함수 참조 vs 함수 호출 (메모리 관점)

**핵심 개념**: 함수를 호출하는 것과 함수 자체를 전달하는 것은 완전히 다릅니다.

```typescript
// 모듈 레벨에서 한 번만 생성되는 함수
export const customEmptyMessage = (text?: string) => (
  <div className="empty-message">
    {text || '데이터가 없습니다'}
  </div>
)
```

#### 5.4.1 함수 호출 방식 (❌ 안티패턴)

```typescript
function BadComponent() {
  const [count, setCount] = useState(0)

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>Count: {count}</button>
      <DataTable
        emptyMessage={customEmptyMessage()} // ❌ 매번 함수 실행
        config={{ theme: 'dark' }}          // ❌ 매번 새로운 객체
        items={[1, 2, 3]}                   // ❌ 매번 새로운 배열
      />
    </div>
  )
}

// 메모리 관점에서 매 렌더링마다:
// render 1: emptyMessage = JSX객체@0x001, config = 객체@0x010, items = 배열@0x020
// render 2: emptyMessage = JSX객체@0x002, config = 객체@0x011, items = 배열@0x021
// render 3: emptyMessage = JSX객체@0x003, config = 객체@0x012, items = 배열@0x022
// → 매번 새로운 메모리 주소, 불필요한 리렌더링 발생
```

#### 5.4.2 함수 참조 방식 (✅ 최적화된 패턴)

```typescript
function GoodComponent() {
  const [count, setCount] = useState(0)

  // 안정적인 참조 생성
  const config = useMemo(() => ({ theme: 'dark' }), [])
  const items = useMemo(() => [1, 2, 3], [])

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>Count: {count}</button>
      <DataTable
        emptyMessage={customEmptyMessage} // ✅ 함수 참조 전달
        config={config}                   // ✅ 안정적인 객체 참조
        items={items}                     // ✅ 안정적인 배열 참조
      />
    </div>
  )
}

// 메모리 관점에서 매 렌더링마다:
// render 1: emptyMessage = 함수@0x100, config = 객체@0x200, items = 배열@0x300
// render 2: emptyMessage = 함수@0x100, config = 객체@0x200, items = 배열@0x300
// render 3: emptyMessage = 함수@0x100, config = 객체@0x200, items = 배열@0x300
// → 동일한 메모리 주소, 불필요한 리렌더링 방지
```

#### 5.4.3 실제 동작 차이

```typescript
// 함수 호출 방식의 문제점
function ProblematicExample() {
  console.log('컴포넌트 렌더링 시작')

  // 매번 실행됨
  const result1 = customEmptyMessage()  // JSX 객체 생성
  const result2 = customEmptyMessage()  // 또 다른 JSX 객체 생성

  console.log('같은 함수지만 결과가 다름:', result1 === result2) // false

  return (
    <DataTable emptyMessage={result1} />
  )
}

// 함수 참조 방식의 장점
function OptimizedExample() {
  console.log('컴포넌트 렌더링 시작')

  // 함수 참조만 전달 (실행 안 됨)
  const funcRef1 = customEmptyMessage
  const funcRef2 = customEmptyMessage

  console.log('같은 함수 참조:', funcRef1 === funcRef2) // true

  return (
    <DataTable
      emptyMessage={funcRef1} // DataTable 내부에서 필요시 호출
    />
  )
}
```

#### 5.4.4 메모리 사용량 비교

```typescript
// React DevTools Performance 프로파일링 결과 시뮬레이션

// ❌ 함수 호출 방식
// Heap 사용량: 매 렌더링마다 +50KB (JSX 객체들)
// GC 빈도: 높음 (불필요한 객체 생성으로 인한)
// 렌더링 시간: 5ms → 8ms (props 비교 + 객체 생성)

// ✅ 함수 참조 방식
// Heap 사용량: 안정적 (기존 참조 재사용)
// GC 빈도: 낮음 (불필요한 객체 생성 없음)
// 렌더링 시간: 5ms → 5ms (props 비교만)
```

#### 5.4.5 실제 프로젝트 적용

```typescript
// 현재 프로젝트의 올바른 사용 예시
function User() {
  const {
    // ... 다른 상태들
    topBtns, // useMemo로 메모이제이션된 배열
  } = useUserManagement()

  return (
    <ApiDataTableSWR
      // ✅ 함수 참조 전달 - 올바른 패턴
      emptyMessage={customEmptyMessage}

      // ✅ 메모이제이션된 객체 - 올바른 패턴
      topBtns={topBtns}

      // ❌ 만약 이렇게 했다면 안티패턴
      // emptyMessage={customEmptyMessage()}
      // topBtns={[{ key: 'add', action: handleAdd }]}
    />
  )
}
```

### 5.4 올바른 의존성 배열

```typescript
function UserProfile({ userId }: { userId: string }) {
  const [user, setUser] = useState(null)

  // ❌ 잘못된 의존성 - 무한 루프 위험
  useEffect(() => {
    fetchUser(userId).then(setUser)
  }, [user]) // user가 변경되면 다시 fetch하고, 또 변경되고...

  // ✅ 올바른 의존성
  useEffect(() => {
    fetchUser(userId).then(setUser)
  }, [userId]) // userId가 변경될 때만 fetch

  // ✅ 의존성이 없는 경우
  useEffect(() => {
    const timer = setInterval(() => {
      console.log('매 초마다 실행')
    }, 1000)

    return () => clearInterval(timer)
  }, []) // 마운트 시에만 실행

  return <div>{user?.name}</div>
}
```

---

## 6. 실제 사례와 안티패턴

### 6.1 안티패턴: 매번 새로운 객체/배열 생성

```typescript
// ❌ 안티패턴
function BadComponent() {
  const [count, setCount] = useState(0)

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>Count: {count}</button>
      <ExpensiveChild
        config={{ theme: 'dark', size: 'large' }} // 매번 새로운 객체
        items={['a', 'b', 'c']} // 매번 새로운 배열
      />
    </div>
  )
}

// ✅ 개선된 버전
function GoodComponent() {
  const [count, setCount] = useState(0)

  // 컴포넌트 외부로 이동하거나 useMemo 사용
  const config = useMemo(() => ({ theme: 'dark', size: 'large' }), [])
  const items = useMemo(() => ['a', 'b', 'c'], [])

  return (
    <div>
      <button onClick={() => setCount(c => c + 1)}>Count: {count}</button>
      <ExpensiveChild config={config} items={items} />
    </div>
  )
}
```

### 6.2 안티패턴: 인라인 함수

```typescript
// ❌ 안티패턴
function TodoList({ todos }: { todos: Todo[] }) {
  return (
    <div>
      {todos.map(todo => (
        <TodoItem
          key={todo.id}
          todo={todo}
          onToggle={() => toggleTodo(todo.id)} // 매번 새로운 함수
        />
      ))}
    </div>
  )
}

// ✅ 개선된 버전 1: useCallback 사용
function TodoList({ todos }: { todos: Todo[] }) {
  const handleToggle = useCallback((id: string) => {
    toggleTodo(id)
  }, [])

  return (
    <div>
      {todos.map(todo => (
        <TodoItem
          key={todo.id}
          todo={todo}
          onToggle={handleToggle}
        />
      ))}
    </div>
  )
}

// ✅ 개선된 버전 2: 컴포넌트 분리
function TodoList({ todos }: { todos: Todo[] }) {
  return (
    <div>
      {todos.map(todo => (
        <TodoItemWrapper key={todo.id} todo={todo} />
      ))}
    </div>
  )
}

function TodoItemWrapper({ todo }: { todo: Todo }) {
  const handleToggle = useCallback(() => {
    toggleTodo(todo.id)
  }, [todo.id])

  return <TodoItem todo={todo} onToggle={handleToggle} />
}
```

### 6.3 실제 프로젝트 적용 사례

```typescript
// 현재 프로젝트의 useUserManagement 훅 최적화 예시
export const useUserManagement = () => {
  const { pageTitle } = usePageManagement('사용자 관리')
  const navigate = useNavigate()
  const [searchParam, setSearchParam] = useState<UserSearchParam>(initialSearchValues)

  // ✅ 올바른 메모이제이션
  const searchTypeOptions = useMemo(() => [
    { name: SearchType.ALL, code: '전체' },
    { name: SearchType.USER_NAME, code: '사용자명' },
    { name: SearchType.EMAIL, code: '이메일' },
    { name: SearchType.DEPT_CODE, code: '부서코드' },
  ], [])

  const dtColumns: ColumnProps[] = useMemo(() => [
    // 컬럼 정의...
  ], [])

  // ✅ 안정적인 함수 참조
  const handleNavigateToDetail = useCallback(() => {
    navigate(`/system/UserDetail`)
  }, [navigate])

  // ✅ topBtns 메모이제이션
  const topBtns: FormBtn[] = useMemo(() => [
    {
      key: 'add',
      action: handleNavigateToDetail,
    },
  ], [handleNavigateToDetail])

  return {
    pageTitle,
    searchParam,
    searchTypeOptions,
    dtColumns,
    topBtns,
    handleNavigateToDetail,
    // ...
  }
}
```

### 6.4 디버깅 팁

```typescript
// React DevTools Profiler 사용
function DebugComponent({ name }: { name: string }) {
  // 렌더링 추적
  const renderCount = useRef(0)
  renderCount.current++

  console.log(`${name} 렌더링 횟수:`, renderCount.current)

  // 왜 리렌더링되는지 추적
  const prevProps = useRef({ name })
  useEffect(() => {
    if (prevProps.current.name !== name) {
      console.log(`${name} props 변경:`, prevProps.current.name, '→', name)
    }
    prevProps.current = { name }
  })

  return <div>{name}</div>
}
```

---

## 핵심 정리

1. **가상 DOM**은 실제 DOM의 메모리 표현으로 성능 향상을 위해 사용
2. **렌더링**은 컴포넌트 함수 실행 → 가상 DOM 생성 → Diffing → DOM 업데이트 과정
3. **리렌더링 트리거**: State 변경, Props 변경, 부모 리렌더링, Context 변경
4. **최적화 기법**: React.memo, useMemo, useCallback, 올바른 의존성 배열
5. **안티패턴 피하기**: 인라인 객체/배열/함수 생성 금지

올바른 렌더링 이해와 최적화를 통해 성능이 뛰어난 React 애플리케이션을 구축할 수 있습니다.