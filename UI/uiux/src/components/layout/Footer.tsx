export default function Footer() {
  return (
    <footer className='bg-gray-40 py-4'>
      <div className='mx-auto max-w-[1440px]'>
        {/* 상단 영역 */}
        <address className='not-italic'>
          <div className='flex justify-between'>
            {/* 회사정보 영역 */}
            <p className='flex gap-x-4 text-sm font-normal text-gray-140'>
              <span>경기도 용인시 기흥구 아형로30번길 107(보정동)</span>
              <span>Tel. 031-280-9900</span>
              <span>Fax. 031-260-9087</span>
            </p>
            {/* 우측 영역 */}
            <nav>
              <ul className='flex items-center gap-2 text-xs'>
                <li>
                  <a href='/' className='font-semibold text-gray-130 transition'>
                    개인정보 처리방침
                  </a>
                </li>
                <li className='h-[8px] w-[1px] bg-[#D9D9D9]' />
                <li>
                  <a href='/' className='font-normal text-gray-100 transition'>
                    이메일무단수집거부
                  </a>
                </li>
              </ul>
            </nav>
          </div>
        </address>
        {/* 하단 Copyright 영역 */}
        <p className='mt-2 text-xs font-normal text-gray-100'>
          Copyright © 2025 GC Genome. All rights reserved.
        </p>
      </div>
    </footer>
  )
}
