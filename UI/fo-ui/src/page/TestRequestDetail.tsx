import { useAuthStore } from '@store/useAuthStore'
import TestRequestDetailKo from './TestRequestDetailKo'
import TestRequestDetailEn from './TestRequestDetailEn.tsx'

export default function TestRequestDetail() {
  const frgnAcctYn = useAuthStore((s) => s.user?.frgnAcctYn)
  return frgnAcctYn ? <TestRequestDetailEn /> : <TestRequestDetailKo />
}
