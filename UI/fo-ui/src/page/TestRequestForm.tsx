import { useAuthStore } from '@store/useAuthStore'
import TestRequestFormKo from './TestRequestFormKo'
import TestRequestFormEn from './TestRequestFormEn.tsx'

export default function TestRequestForm() {
  const frgnAcctYn = useAuthStore((s) => s.user?.frgnAcctYn)
  return frgnAcctYn ? <TestRequestFormEn /> : <TestRequestFormKo />
}
