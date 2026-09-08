import tw from 'tailwind-styled-components'

// tw List
export const TwCntsBox = tw.div`mb-10`
export const TwCntsCon = tw.div`mt-4 border-[1px] border-t-black p-4 `
export const TwCntsTitle = tw.h4`inline-block text-md font-extrabold leading-5 text-gray-800`
export const TwCntsSubTitle = tw.h5`relative inline-block pl-2`
export const TwCntsSubject = tw.div`mb-2 font-bold`
export const TwCntsDescUl = tw.ul`mb-10 mt-5 w-full bg-slate-200 p-4`
export const TwCntsDescLi = tw.li`relative pl-4 before:absolute before:left-0 before:top-0 before:content-[':']`
export const TwCntsDescLiDash = tw.li`relative pl-4 before:absolute before:left-0 before:top-0 before:content-['-']`
export const TwCntsDescLiEx = tw.li`relative pl-8 text-brand-600 before:absolute before:left-0 before:top-0 before:content-['ex>']`
export const TwPageLayoutWrap = tw.div`flex flex-wrap space-y-4 xl:flex-nowrap xl:space-x-8 xl:space-y-0`
export const TwPageLayoutLeft = tw.div`w-full`
export const TwPageLayoutCenter = tw.div`w-full`
export const TwPageLayoutRight = tw.div`w-full`
export const TwDivLine = tw.div`!mt-[20px] border-b-[4px] border-t-[2px] border-b-layout-divider border-t-layout-brd`
export const TwPgContentInner = tw.div`relative space-y-4 px-dft-pd`
export const TwBoxDtDdFullInner = tw.div`space-y-2`
export const TwDlgBodyInner = tw.div`space-y-4 px-8 pt-8`
export const TwDlgCnt = tw.div`space-y-[5px]`
export const TwDropdownHeaderWrap = tw.div`cn-dropdown-header relative flex w-auto items-center`
export const TwDropdownInlineWrap = tw.div`cn-dropdown-inline relative flex h-full w-[300px] items-center border-r`
export const TwSelectedCntsTypeWrap = tw.div`h-[calc(100dvh-51px-47px-70px)] space-y-2.5 overflow-y-auto p-[1.25rem]`
export const TwBtnDivider = tw.div`flex items-center gap-[8px] before:inline-block before:h-[16px] before:w-[1px] before:bg-gray-250 before:content-[""]`
export const TwFormDivider = tw.div`inline-block h-[18px] w-[1px] bg-gray-500`
export const TwFormSlider = tw.div`inline-block h-[18px] w-[1px] rotate-[20deg] bg-gray-500`
export const TwTabsContentWrap = tw.div`space-y-dft-pd pb-dft-pd`
export const TwTabsContentInner = tw.div`relative space-y-4 px-dft-pd`
export const TwSearchConditionToggleWrap = tw.div`absolute bottom-[4px] right-8`
export const TwAcctCntsBox = tw.div`space-y-8`
export const TwAcctTitleBox = tw.div`space-y-4 py-12 text-center`
export const TwAcctTitle = tw.h3`text-3xl font-bold text-gray-800`
export const TwAcctBtnsBox = tw.div`mt-16 flex gap-x-sm`
export const TwListDot = tw.li`relative ml-[18px] flex before:absolute before:-left-[11px] before:top-[7px] before:block before:h-[4px] before:w-[4px] before:rounded-full before:bg-gray-600`
export const TwDivLineThin = tw.div`h-[1px] w-full bg-layout-brd`
export const TwGridBox = tw.div`min-w-0 space-y-4`

export default {
  TwCntsBox,
  TwCntsCon,
  TwCntsTitle,
  TwCntsSubTitle,
  TwCntsSubject,
  TwCntsDescUl,
  TwCntsDescLi,
  TwCntsDescLiDash,
  TwCntsDescLiEx,
  TwPageLayoutWrap,
  TwPageLayoutLeft,
  TwPageLayoutCenter,
  TwPageLayoutRight,
  TwGridBox,
  TwDivLine,
  TwPgContentInner,
  TwBoxDtDdFullInner,
  TwDlgBodyInner,
  TwDlgCnt,
  TwDropdownInlineWrap,
  TwSelectedCntsTypeWrap,
  TwBtnDivider,
  TwFormDivider,
  TwFormSlider,
  TwTabsContentWrap,
  TwTabsContentInner,
  TwDivLineThin,
  TwSearchConditionToggleWrap,
}
