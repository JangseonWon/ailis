import { Button } from 'primereact/button'
import { useTranslation } from 'react-i18next'

interface SearchBtnsProps {
  onReset?: () => void
  onSearch?: () => void
}

export default function SearchBtns({ onReset, onSearch }: SearchBtnsProps) {
  const { t } = useTranslation('component/SearchBtns')
  return (
    <div className='flex items-center gap-2.5'>
      <Button
        className='!border-[#5492BD] !bg-[#5492BD] !text-white hover:!bg-[#5492BD]'
        size='large'
        onClick={onSearch}
      >
        {t('search')}
      </Button>
      <Button icon='pi pi-replay' severity='danger' size='large' onClick={onReset} />
    </div>
  )
}
