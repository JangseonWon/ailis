import { useAuthStore } from '@store/useAuthStore'
import TestRequestKo from './TestRequestKo'
import TestRequestEn from './TestRequestEn.tsx'

export default function TestRequest() {
  const frgnAcctYn = useAuthStore((s) => s.user?.frgnAcctYn)
  return frgnAcctYn ? <TestRequestEn /> : <TestRequestKo />
}
