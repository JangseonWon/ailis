import { Button } from 'primereact/button'

export default function SearchBtns() {
  return (
    <div className='flex items-center gap-2.5'>
      <Button severity='success' size='large'>
        조회
      </Button>
      <Button icon='pi pi-replay' severity='danger' size='large' />
    </div>
  )
}
