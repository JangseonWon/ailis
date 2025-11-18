# Web Publishing Guide

---

## 개요

이 문서는 퍼블리싱 작업 인수자를 대상으로 작성되었으며, 소스 코드 유지보수 시에 따라야 할 규칙을 기술합니다.

---

## 목차

**1. Project Info**

**2. IDE Setup**

**3. Folder Structure**

**4. Code Rule**

**5. Reference**

---

## 1. Project Info

| Title           | Contents                                                                |
|-----------------|-------------------------------------------------------------------------|
| Project Name    | GC지놈 Back Office Site 구축                                                |
| Web Type        | PC                                                                      |
| Node.js version | v.22.19.0                                                               |
| Web Framework   | [React.js(CRA)](https://ko.legacy.reactjs.org/)                         |
| Package Manage  | [NPM](https://www.npmjs.com/)                                           |
| Style Framework | [Tailwindcss](https://tailwindcss.com/), [Sass](https://sass-lang.com/) |
| Browser         | Chrome, Edge, Whale, 기타                                                 |
| 기준 해상도          | PC : 1280px ~                                                           |

### UI Library List

- base : Prime-react 라이브러리 ([https://primereact.org/](https://primereact.org/))
- modal : Prime-react
  라이브러리 ([https://primereact.org/dialog/](https://flowbite-react.com/docs/components/modal))
- data grid : Prime-react 라이브러리 (https://primereact.org/datatable/)

## 2. IDE Setup

### local 환경에서 실행하는 방법

- git Url 에서 소스를 clone 후 IDE tool 로 프로젝트 열기
- cmd 화면에서 `npm install` 으로 package.json 파일 install
- 퍼블결과물 확인
    - cmd 화면에서 `npm run start` 으로 서버 실행
    - 브라우저에서 localhost:포트번호 url 입력 후 화면 확인  (ex. `http://localhost:3000`)
- 퍼블컴포넌트 확인
    - cmd 화면에서 `npm run storybook` 으로 서버 실행
    - 브라우저에서 localhost:포트번호 url 입력 후 화면 확인  (ex. `http://localhost:6006`)

### Intelli J 환경설절

- 파일 | 설정 | 언어 및 프레임워크 | JavaScript | 코드 품질 도구 | ESLint

  ![unnamed.png](https://blog.kakaocdn.net/dn/rlKcG/btsHLyIdnwp/FJtBOADiIFOHK4U46I6tr0/img.png)

- 파일 | 설정 | 언어 및 프레임워크 | JavaScript | Prettier

  ![unnamed_2.png](https://blog.kakaocdn.net/dn/o16ga/btsHNw3aPNl/nNog6WKIDhMM7J1yVFTq61/img.png)

- 파일 | 설정 | 도구 | 저장 시 액션

  ![unnamed_3.png](https://blog.kakaocdn.net/dn/lMXXJ/btsHML0SnSD/nDT1qNTkfyphP2CTjplxK0/img.png)

---

# 3. Folder Structure

### React-CLI 폴더구조

- **📁.storybook** : storybook 관련 설정 폴더
- **📁public** : assets(image, font 등) 관련 폴더, base URL(/) 접근 가능
- **📁src** : 사이트 소스 root 로 사용되는 폴더, (@/)접근 가능
    - **📁assets** : 사이트에서 사용하는 image, font 등 관련 폴더
        - **📁fonts** : 사이트에서 사용되는 폰트 관리
        - **📁images** : jpg, png 등의 이미지 파일 관리
        - **📁scss** : style 파일 관리
            - **📃**style.scss : src/app/main.tsx에서 import하여 전체 적용
    - **📁components** : containers component 구성의 모듈이 되는 UI 최소 단위의 component
    - **📁core** : core 관리를 위한 폴더
    - **📁hooks**: hook 관리를 위한 폴더
    - **📁layouts**: layout 관리를 위한 폴더
    - **📁pages** : 사이트 페이지 관리를 위한 폴더
    - **📁router** : router 관리를 위한 폴더
    - **📁store**: state 관리를 위한 폴더
    - **📁stories** : storybook 관련 파일
    - **📁utils** : 사이트 전반적으로 사용되는 기능, 코드 관리
- **📃**.eslintrc.json
- **📃**.gitignore
- **📃**.prettierrc.json
- **📃**package.json
- **📃**postcss.config.js
- **📃**README.md
- **📃**tailwind.config.ts
- **📃**tsconfig.json
- **📃**vite.config.ts

---

## 4. Code Rule

### 네이밍

- ID 선택자는 개발작업을 위해 퍼블리싱 작업에서는 기입하지 않는다. (단, label 등의 for 속성을 위해서는 퍼블리셔 임의로 작성할 수 있다.)
- Class 선택자
    - 보통 tailwind 사용으로 특별한 네이밍 작업이 필요하지 않지만, 특별히 className 이 필요한 경우는 tailwind class명과 구분하기 위해 [cn-] 접두어를 사용한다.
- Component 명 작성이 추후 변경될 수 있는 숫자, 위치, 색상 등의 단어를 사용하지 않는다.

### 표기법

| 구분                     | 표기법        | 예제                              |
|------------------------|------------|---------------------------------|
| folder                 | 소문자영문      | layout, hooks, pages            |
| file                   | snakeCase  | logo_header.png                 |
| component file         | PascalCase | Header.tsx, Nav.tsx, Footer.tsx |
| ID selector            | PascalCase | Header, Contents                |
| Class selector         | kebabCase  | btn-brand-500, btn-secondary    |
| script Variable        | camelCase  | isUsed, isToggle                |
| script type, interface | PascalCase | TempDt, ColumPros               |

### HTML Code (feat. JSX)

- 용도에 맞는 HTML Tag 및 Attr 를 사용
- 텍스트 단락을 표현할 때 P 태그 사용
- layout을 위한 block 속성 때문에 P 태그 사용하지 않도록 주의
- heading 태그는 레벨 순서를 지켜서 작성
- 주석의 시작과 끝을 알 수 있도록 <!— 내용 —> 와 <!— // 내용 —> 를 반드시 작성한다. (띄어쓰기 주의)
- 이미지 파일 import 할 때 img 접두어 사용
- ApiDataTable, ApiTreeTable Component는 스타일, 마크업이 비슷하므로, 두개 동시에 수정

### Sass Code

- 모든 속성은 영문 소문자로만 작성
- lint 사용
- 문자열은 세미콜론 사용

### Tailwindcss Code

- 가능한 적은 수의 유틸리티 클래스 사용
- tailwind.config.js 파일에서 tailwindcss 에서 사용할 변수 정의할 때 변수명을 의미적으로 이름 짓기
- class 나열 시 알파벳 순으로 재정렬하는 lint 사용

---

## 5. Reference

### Framework

- [React.js](https://react.dev/)
- [Tailwindcss](https://tailwindcss.com/)
- [Prime-React](https://primereact.org/)
- [Storybook](https://storybook.js.org/)

### Node Package

- [eslint](https://eslint.org/)
- [axios](https://axios-http.com/kr/docs/intro)
- [reduxjs](https://redux.js.org/)
- [dayjs](https://www.npmjs.com/package/dayjs)
- [clsx](https://www.npmjs.com/package/clsx)
- [react-icons](https://react-icons.github.io/react-icons/)
- [style-components](https://styled-components.com/)
- [react-big-calendar](https://jquense.github.io/react-big-calendar/examples/?path=/story/about-big-calendar--page)

---
