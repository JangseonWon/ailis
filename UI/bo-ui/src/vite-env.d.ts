/// <reference types="vite/client" />

declare module '*.mp4' {
  const src: string
  export default src
}

declare module '*.png' {
  const value: string
  export default value
}

interface ImportMetaEnv {
  readonly VITE_BO_GW_API_URL: string
  readonly VITE_SESSION_WARNING_TIME: string
  // 추가 환경 변수가 있다면 여기에 정의해주세요
}
