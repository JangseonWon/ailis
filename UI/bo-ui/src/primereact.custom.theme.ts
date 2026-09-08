import { usePassThrough } from 'primereact/passthrough'
import Tailwind from 'primereact/passthrough/tailwind'
import { classNames } from 'primereact/utils'

const TRANSITIONS = {
  overlay: {
    timeout: 150,
    classNames: {
      enter: classNames('scale-75 opacity-0'),
      enterActive: classNames(
        '!scale-100 opacity-100 transition-opacity transition-transform duration-150 ease-in'
      ),
      exit: classNames('opacity-100'),
      exitActive: classNames(
        '!opacity-0 transition-opacity duration-150 ease-linear'
      ),
    },
  },
}

const primeCustomTheme = usePassThrough(Tailwind, {
  editor: {
    root: {
      className: classNames('w-full'),
    },
    toolbar: {
      className: classNames(
        'rounded-tl-md rounded-tr-md bg-gray-100',
        'box-border border border-gray-300 px-2 py-1 font-sans'
      ),
    },
    formats: {
      className: classNames('inline-block align-middle', 'mr-4'),
    },
    header: {
      className: classNames(
        'relative float-left inline-block h-6 align-middle text-base font-medium text-gray-700',
        'w-28',
        'border-0 text-gray-600'
      ),
    },
  },
  autocomplete: {
    root: ({ props }: any) => ({
      className: classNames('relative inline-flex w-full', {
        'cursor-not-allowed': props.disabled,
      }),
    }),
    container: {
      className: classNames(
        ' m-0 flex w-full cursor-text list-none flex-wrap items-center overflow-hidden',
        'gap-2 px-3 py-2 ',
        'appearance-none rounded-md border-gray-300 bg-white font-sans text-base text-gray-700',
        'focus:outline-offset-0'
      ),
    },
    inputToken: {
      className: classNames('py-0.375rem px-0', 'inline-flex flex-1'),
    },
    input: ({ props }: any) => ({
      root: {
        className: classNames(
          'm-0 w-full',
          'appearance-none rounded-[3px] border-dashed border-gray-250 px-[8px] pb-[7px] pt-[6px] text-gray-600 focus:border-gray-550 focus:ring-0 focus:ring-offset-0',
          { 'rounded-br-none rounded-tr-none': props.dropdown },
          {
            'border bg-white text-base leading-4 text-gray-600 focus:outline-none focus:outline-offset-0':
              !props.multiple,
            'm-0 w-full rounded-none border-0 bg-transparent p-0 text-base text-gray-600 shadow-none outline-none':
              props.multiple,
            'bg-clr-form-bg-disable text-clr-font-disable opacity-100':
              props.disabled,
            'bg-clr-form-bg-readonly': props.readOnly,
          }
        ),
      },
    }),
    token: {
      className: classNames(
        'mr-2 rounded-full bg-gray-300 px-2 py-1 text-gray-700 dark:bg-gray-700 dark:text-white/80',
        'inline-flex cursor-default items-center'
      ),
    },
    dropdownButton: {
      root: classNames('rounded-bl-none rounded-tl-none'),
    },
    panel: {
      className: classNames(
        'rounded-md border border-solid border-gray-200 bg-white text-gray-700 shadow-lg',
        'max-h-[200px] overflow-hidden',
        'dark:bg-gray-900 dark:text-white/80'
      ),
    },
    list: classNames('m-0 list-none py-3'),
    item: ({ context }: any) => ({
      className: classNames(
        'p-autocomplete-item',
        'relative cursor-pointer overflow-hidden whitespace-nowrap font-normal',
        'm-0 rounded-none border-0 p-3 transition-shadow duration-200',
        {
          'text-gray-700 hover:bg-gray-200 hover:text-gray-700 dark:text-white/80 dark:hover:bg-gray-800':
            !context.selected,
          'dark:bg-gray-800/90 bg-gray-300 text-gray-700 hover:bg-gray-200 hover:text-gray-700 dark:text-white/80 dark:text-white/80 dark:hover:bg-gray-800':
            context.focused && !context.selected,
          'bg-blue-100 text-blue-700 dark:bg-blue-400 dark:text-white/80':
            context.selected,
          'bg-blue-50 text-blue-700 dark:bg-blue-300 dark:text-white/80':
            context.selected,
        }
      ),
    }),
    itemGroup: {
      className: classNames(
        'm-0 bg-white p-3 font-bold text-gray-800',
        'dark:bg-gray-900 dark:text-white/80',
        'cursor-auto'
      ),
    },
  },
  badge: {
    root: ({ props }: any) => ({
      className: classNames(
        'inline-block rounded-full p-0 text-center',
        'font-bold text-white',
        // 뱃지 색상 정의
        {
          'bg-primary ': props.severity === null,
        },
        // 뱃지 사이즈 정의
        {
          'h-[2rem] min-w-[2rem] text-sm leading-[2rem]':
            props.size === 'large',
        }
      ),
    }),
  },
  button: {
    root: ({ props, context }: any) => ({
      className: classNames(
        'flex cursor-pointer gap-2 overflow-visible whitespace-nowrap rounded-md',
        // 버튼 포커스 정의
        // 'ring-0',
        // 버튼 사이즈 정의
        {
          'px-4 py-[5px] text-base leading-[1]': props.size === 'small',
          'px-[14px] py-[6px] text-base leading-[14px]': props.size === null,
          'px-8 py-[8px] text-lg leading-[1]': props.size === 'large',
        },
        // 버튼 색상 정의
        {
          'border border-primary bg-primary text-white hover:bg-primary':
            props.severity === null,
          'border border-tertiary bg-tertiary text-white hover:bg-tertiary':
            props.severity === 'secondary',
          'border border-gray-700 bg-gray-700 text-white hover:bg-gray-700':
            props.severity === 'info',
          'border-gray-600 bg-transparent text-gray-750':
            props.severity === 'danger',
        },
        // 버튼 아웃라인 정의
        {
          'bg-transparent hover:bg-transparent': props.outlined && !props.plain,
          'text-primary':
            props.outlined && props.severity === null && !props.plain,
          'border-secondary text-secondary':
            props.outlined && props.severity === 'secondary' && !props.plain,
          'border-gray-400 bg-gray-100 text-gray-750 hover:bg-gray-100':
            props.outlined && props.severity === 'info' && !props.plain,
          'border-gray-300 text-gray-750':
            props.outlined && props.severity === 'danger' && !props.plain,
        },
        // 버튼 disabled 정의
        {
          'pointer-events-none cursor-default border-gray-200 bg-gray-100 text-gray-300 opacity-100':
            context.disabled,
        }
      ),
    }),
    // 아이콘은 버튼 글자색을 상속한다. text-white 고정이었을 때는
    // outlined(투명 배경) 버튼에서 아이콘이 흰색이라 보이지 않았다.
    // 채워진 버튼들은 루트에 text-white 가 있어 상속 결과가 동일하다.
    icon: { className: classNames('text-2xl') },
  },
  calendar: {
    root: ({ props }: any) => ({
      className: classNames('relative inline-flex w-full max-w-full', {
        'pointer-events-none cursor-default select-none opacity-60':
          props.disabled,
      }),
    }),
    input: {
      root: ({ parent }: any) => ({
        className: classNames(
          'cn-date-input appearance-none border border-gray-250 bg-white pb-[6px] pl-[25px] pt-[5px] text-base font-bold text-gray-600 focus:border-clr-form-brd-focus focus:ring-transparent',
          {
            'rounded-[3px]': !parent.props.showIcon,
            'rounded-l-lg border-r-0': parent.props.showIcon,
          }
        ),
      }),
    },
    dropdownButton: {
      root: ({ props }: any) => ({
        className: classNames({ 'rounded-l-none': props.icon }),
      }),
    },
    panel: ({ props }: any) => ({
      className: classNames('!min-w-[250px] bg-white dark:bg-gray-900', {
        'absolute border-0 shadow-md': !props.inline,
        'inline-block overflow-x-auto rounded-lg border border-gray-300 p-2 dark:border-blue-900/40':
          props.inline,
      }),
    }),
    header: {
      className: classNames(
        'flex items-center justify-between',
        'm-0 rounded-t-lg border-b border-gray-300 bg-white p-2 font-semibold text-gray-700 dark:border-blue-900/40 dark:bg-gray-900 dark:text-white/80'
      ),
    },
    // 상단 < > 버튼
    previousButton: {
      className: classNames(
        'relative flex cursor-pointer items-center justify-center overflow-hidden',
        'h-8 w-8 rounded-full border-0 bg-transparent text-gray-600 transition-colors duration-200 ease-in-out dark:text-white/70',
        'dark:hover:bg-gray-800/80 hover:border-transparent hover:bg-gray-200 hover:text-gray-700 dark:hover:text-white/80 '
      ),
    },
    nextButton: {
      className: classNames(
        'relative flex cursor-pointer items-center justify-center overflow-hidden',
        'h-8 w-8 rounded-full border-0 bg-transparent text-gray-600 transition-colors duration-200 ease-in-out dark:text-white/70',
        'dark:hover:bg-gray-800/80 hover:border-transparent hover:bg-gray-200 hover:text-gray-700 dark:hover:text-white/80 '
      ),
    },
    title: 'leading-8 mx-auto',
    monthTitle: {
      className: classNames(
        'p-0 font-extrabold text-gray-900 transition duration-200 dark:text-white/80',
        'mr-2',
        'hover:text-primary'
      ),
    },
    yearTitle: {
      className: classNames(
        'p-0 font-extrabold text-gray-900 transition duration-200 dark:text-white/80',
        'hover:text-primary'
      ),
    },
    table: {
      className: classNames('w-full border-collapse', 'my-2'),
    },
    tableHeaderCell: 'p-2',
    weekday: 'text-sm font-bold text-gray-500',
    day: 'p-1',
    dayLabel: ({ context }: any) => ({
      className: classNames(
        'h-10 w-full rounded-[8px] border border-transparent text-base font-bold transition-shadow duration-200',
        'relative mx-auto flex items-center justify-center overflow-hidden',
        'focus:ring-0',
        {
          'cursor-default opacity-60': context.disabled,
          'cursor-pointer': !context.disabled,
        },
        {
          'bg-transprent text-gray-900 hover:bg-gray-100':
            !context.selected && !context.disabled,
          'bg-primary text-white': context.selected && !context.disabled,
        }
      ),
    }),
    monthPicker: 'my-2',
    month: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex w-1/3 cursor-pointer items-center justify-center overflow-hidden',
        'rounded-[8px] p-2 transition-shadow duration-200',
        'focus:ring-0',
        {
          'bg-transprent text-gray-900 hover:bg-gray-100':
            !context.selected && !context.disabled,
          'bg-primary text-white': context.selected && !context.disabled,
        }
      ),
    }),
    yearPicker: {
      className: classNames('my-2'),
    },
    year: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex w-1/2 cursor-pointer items-center justify-center overflow-hidden',
        'rounded-[8px] p-2 transition-shadow duration-200',
        'focus:ring-0',
        {
          'bg-transprent text-gray-900 hover:bg-gray-100':
            !context.selected && !context.disabled,
          'bg-primary text-white': context.selected && !context.disabled,
        }
      ),
    }),
    timePicker: {
      className: classNames(
        'flex items-center justify-center',
        'border-t-1 border-solid border-gray-300 p-2'
      ),
    },
    separatorContainer: 'flex items-center flex-col px-2',
    separator: 'text-xl',
    hourPicker: 'flex items-center flex-col px-2',
    minutePicker: 'flex items-center flex-col px-2',
    ampmPicker: 'flex items-center flex-col px-2',
    groupContainer: 'flex',
    group: {
      className: classNames(
        'flex-1',
        'border-l border-gray-300 pb-0 pl-0.5 pr-0.5 pt-0',
        'first:border-l-0 first:pl-0'
      ),
    },
    buttonbar: {
      className: 'gap-[15px]',
    },
    // 캘린더 확인 버튼
    todayButton: {
      root: {
        className:
          'bg-primary text-white hover:bg-primary h-[36px] rounded-[8px] w-full focus:ring-0',
      },
      label: { className: 'text-md' },
    },
    // 캘린더 취소 버튼
    clearButton: {
      root: {
        className:
          'w-full h-[36px] bg-white border-gray-300 border rounded-[8px] border-solid hover:bg-gray-100 focus:ring-0',
      },
      label: { className: 'text-gray-750 text-md' },
    },
  },
  carousel: {
    root: 'flex flex-col',
    content: 'flex flex-col overflow-auto',
    container: ({ props }: any) => ({
      className: classNames('flex', {
        'flex-row': props.orientation !== 'vertical',
        'flex-col': props.orientation === 'vertical',
      }),
    }),
    previousbutton: {
      className: classNames(
        'relative flex shrink-0 grow-0 items-center justify-center self-center overflow-hidden',
        'mx-base h-[2.8rem] w-[2.8rem] rounded-md bg-transparent bg-white text-gray-800 transition duration-200 ease-in-out'
      ),
    },
    nextbutton: {
      className: classNames(
        'relative flex shrink-0 grow-0 items-center justify-center self-center overflow-hidden',
        'mx-base h-[2.8rem] w-[2.8rem] rounded-md bg-transparent bg-white text-gray-600 transition duration-200 ease-in-out'
      ),
    },
    itemscontent: 'overflow-hidden w-full',
    itemscontainer: ({ props }: any) => ({
      className: classNames('flex ', {
        'flex-row': props.orientation !== 'vertical',
        'h-full flex-col': props.orientation === 'vertical',
      }),
    }),
    item: ({ props }: any) => ({
      className: classNames('flex shrink-0 grow', {
        'w-1/3': props.orientation !== 'vertical',
        'w-full': props.orientation === 'vertical',
      }),
    }),
    indicators: {
      className: classNames('flex flex-row flex-wrap justify-center'),
    },
    indicator: 'mr-2 mb-2',
    indicatorbutton: ({ context }: any) => ({
      className: classNames(
        'rounded-0 h-2 w-8 transition duration-200',
        'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:focus:shadow-[0_0_0_0.2rem_rgba(147,197,253,0.5)]',
        {
          'bg-gray-200 hover:bg-gray-300 dark:bg-gray-700 dark:hover:bg-gray-600':
            !context.active,
          'bg-blue-500 hover:bg-blue-600': context.active,
        }
      ),
    }),
  },
  chart: {
    root: 'relative',
  },
  checkbox: {
    root: { className: classNames('') },
    input: {
      className: classNames(
        'cursor-pointer rounded-sm border border-gray-300 text-brand-500 ring-offset-0 checked:border-brand-500 focus:ring-0 disabled:bg-gray-100 '
      ),
    },
    box: {
      className: classNames(
        'flex h-[14px] w-[14px] items-center justify-center rounded-sm rounded-sm border-gray-300 bg-brand-500 text-gray-600 focus:outline-none focus:outline-offset-0'
      ),
    },
    icon: { className: classNames('') },
  },
  chip: {
    root: {
      className: classNames(
        'inline-flex items-center',
        'gap-8 rounded-none bg-[#F2FBFF] px-[8px] text-secondary'
      ),
    },
    label: 'leading-6 my-[4.5px]',
    icon: 'leading-6 mr-2 text-[#136FAF]',
    image: {
      className: classNames('ml-[-0.75rem] mr-2 h-9 w-9', 'rounded-full'),
    },
    removeIcon: {
      className: classNames(
        'ml-2 rounded-md transition duration-200 ease-in-out',
        'cursor-pointer leading-6'
      ),
    },
  },
  datatable: {
    root: ({ props }: any) => ({
      className: classNames('relative', {
        'flex h-full flex-col':
          props.scrollable && props.scrollHeight === 'flex',
      }),
    }),
    loadingoverlay: {
      className: classNames(
        't-0 l-0 fixed h-full w-full bg-white',
        'transition duration-200',
        'z-2 absolute flex items-center justify-center'
      ),
    },
    loadingicon: classNames('h-8 w-8'),
    wrapper: ({ props }: any) => ({
      className: classNames('cn-scrollbar-custom', {
        relative: props.scrollable,
        // border-r 을 래퍼가 긋는다. 이전에는 오른쪽 선을 마지막 컬럼 셀의
        // border-r 에 의존했는데, 테이블 실폭이 래퍼보다 좁아지는 경우
        // (컬럼 리사이즈 모드, 스크롤바 거터 등) 오른쪽이 열려 보였다.
        // 셀 쪽 마지막 border-r 은 _custom.scss 에서 꺼서 이중선을 막는다.
        'border-b border-l border-r': props.showGridlines,
        'flex h-full grow flex-col':
          props.scrollable && props.scrollHeight === 'flex',
      }),
    }),
    header: ({ props, context }: any) => ({
      className: classNames(
        'border-grid-brd bg-white px-0 pb-4 font-bold text-slate-700'
        // props.showGridlines ? '' : 'border-y border-x-0'
      ),
    }),
    // table: classNames('w-full border-spacing-0'),
    table: ({ props }: any) => ({
      className: classNames(
        'w-full border-separate border-spacing-0'
        // props.scrollable ? 'mt-[-1px]' : ''
      ),
    }),
    thead: ({ props, context }: any) => ({
      className: classNames({
        'sticky top-0 z-[1] bg-grid-header-bg': context.scrollable,
      }),
    }),
    tbody: ({ props, context }: any) => ({
      className: classNames({
        'sticky z-[1]': props.frozenRow && context.scrollable,
      }),
    }),
    tfoot: ({ context }: any) => ({
      className: classNames({
        'bottom-0 z-[1] bg-slate-50': context.scrollable,
      }),
    }),
    footer: {
      className: classNames(
        'border-x-0 border-b border-t-0 border-grid-brd bg-slate-50 p-4 font-bold text-gray-700'
      ),
    },
    column: {
      headercell: ({ context, props }: any) => ({
        className: classNames(
          'border-solid border-grid-brd text-center font-bold',
          'transition duration-200',
          context?.size === 'small' && 'px-[5px] py-[5px] text-xs',
          context?.size === 'large' && 'p-5',
          context?.size !== 'small' &&
            context?.size !== 'large' &&
            'px-[8px] py-[9px]',
          context.sorted
            ? 'bg-grid-header-bg text-gray-700'
            : 'bg-grid-header-bg text-gray-700', // Sort
          {
            'sticky z-[1]': props.frozen || props.frozen === '', // Frozen Columns
            'border-r border-t': context.showGridlines,
            'space-nowrap overflow-visible bg-clip-padding': context.resizable, // Resizable
            relative: !props.frozen && context.resizable,
          },
          context.headerColumnGroup && '!bg-[#000000]',
          props.headerColumnGroup && '!bg-[#000000]'
        ),
      }),
      headercontent: classNames('flex items-center justify-center'),
      // headertitle: classNames('min-h-[28px]'),
      bodycell: ({ props, context }: any) => ({
        className: classNames(
          'cn-bodycell border-0 border-t border-solid border-grid-brd text-center font-bold',
          // 임시 말줄임
          'max-w-[500px] truncate',
          context?.size === 'small' && 'px-[5px] py-[5px] text-xs',
          context?.size === 'large' && 'p-5',
          context?.size !== 'small' &&
            context?.size !== 'large' &&
            'px-[8px] py-[9px]',
          {
            'sticky bg-inherit': props && (props.frozen || props.frozen === ''), // Frozen Columns
            'border-r': context.showGridlines,
          }
        ),
      }),
      rowtoggler: ({ context }: any) => ({
        className: classNames(
          'cn-row-toggler align-center relative inline-flex cursor-pointer select-none items-center justify-center overflow-hidden bg-transparent',
          'mr-0.5 h-8 w-8 rounded border-0',
          {
            'text-blue-700': context.selected,
            'text-gray-500': !context.selected,
          }
        ),
      }),
      footercell: ({ context }: any) => ({
        className: classNames(
          'border-0 border-grid-brd text-center font-bold',
          'bg-grid-header-bg text-gray-700',
          'transition duration-200',
          context?.size === 'small' && 'px-[5px] py-[5px] text-xs',
          context?.size === 'large' && 'p-5',
          context?.size !== 'small' &&
            context?.size !== 'large' &&
            'px-[8px] py-[9px]',
          {
            'border-t': context.showGridlines,
          }
        ),
      }),
      sorticon: ({ context }: any) => ({
        className: classNames(
          'ml-2',
          context.sorted ? 'text-blue-700' : 'text-slate-700'
        ),
      }),
      sortbadge: {
        className: classNames(
          'flex items-center justify-center align-middle',
          'ml-2 w-[1.143rem] rounded-[50%] leading-[1.143rem]',
          'bg-blue-50 text-blue-700'
        ),
      },
      columnfilter: classNames('ml-auto inline-flex items-center'),
      filteroverlay: {
        className: classNames(
          'min-w-[12.5rem] rounded-md border-0 bg-white text-gray-600'
        ),
      },
      filtermatchmodedropdown: {
        root: classNames('mb-2 min-[0px]:flex'),
      },
      filterrowitems: classNames('m-0 list-none p-0 py-3 '),
      filterrowitem: ({ context }: any) => ({
        className: classNames(
          'm-0 bg-transparent px-5 py-3',
          'transition duration-200',
          context?.highlighted
            ? 'bg-blue-100 text-blue-700'
            : 'bg-transparent text-gray-600'
        ),
      }),
      filteroperator: {
        className: classNames(
          'rounded-t-md border-b border-solid border-grid-brd bg-slate-50 px-5 py-3 text-slate-700'
        ),
      },
      filteroperatordropdown: {
        root: classNames('min-[0px]:flex'),
      },
      filterconstraint: classNames('border-b border-solid border-grid-brd p-5'),
      filteraddrule: classNames('px-5 py-3'),
      filteraddrulebutton: {
        root: classNames('w-full justify-center min-[0px]:text-sm'),
        label: classNames('flex-auto grow-0'),
        icon: classNames('mr-2'),
      },
      filterremovebutton: {
        root: classNames('ml-2'),
        label: classNames('grow-0'),
      },
      filterbuttonbar: classNames('flex items-center justify-between p-5'),
      filterclearbutton: {
        root: classNames(
          'w-auto border-blue-500 px-4 py-3 text-blue-500 min-[0px]:text-sm'
        ),
      },
      filterapplybutton: {
        root: classNames('w-auto px-4 py-3 min-[0px]:text-sm'),
      },
      filtermenubutton: ({ context }: any) => ({
        className: classNames(
          'relative ml-2 inline-flex cursor-pointer items-center justify-center overflow-hidden no-underline',
          'h-8 w-8 rounded-[50%]',
          'transition duration-200',
          'hover:bg-grid-brd/20 hover:text-slate-700', // Hover
          'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-0 focus:outline-offset-0', // Focus
          {
            'bg-blue-50 text-blue-700': context.active,
          }
        ),
      }),
      headerfilterclearbutton: ({ context }: any) => ({
        className: classNames(
          'relative inline-flex cursor-pointer items-center justify-center overflow-hidden no-underline',
          'm-0 ml-2 select-none border-none bg-transparent p-0 text-left',
          {
            invisible: !context.hidden,
          }
        ),
      }),
      columnresizer: classNames(
        'absolute right-0 top-0 m-0 block h-full w-2 cursor-col-resize border border-transparent p-0'
      ),
      rowreordericon: classNames('cursor-move'),
      roweditorinitbutton: {
        className: classNames(
          'relative inline-flex items-center justify-center overflow-hidden',
          'cursor-pointer select-none text-left',
          'h-8 w-8 rounded-[50%] border-0',
          'transition duration-200',
          'border-transparent text-slate-700',
          'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-0 focus:outline-offset-0', // Focus
          'hover:bg-grid-brd/20 hover:text-slate-700' // Hover
        ),
      },
      roweditorsavebutton: {
        className: classNames(
          'relative inline-flex items-center justify-center overflow-hidden',
          'cursor-pointer select-none text-left',
          'h-8 w-8 rounded-[50%] border-0',
          'transition duration-200',
          'border-transparent text-slate-700',
          'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-0 focus:outline-offset-0', // Focus
          'hover:bg-grid-brd/20 hover:text-slate-700' // Hover
        ),
      },
      roweditorcancelbutton: {
        className: classNames(
          'relative inline-flex items-center justify-center overflow-hidden',
          'cursor-pointer select-none text-left',
          'h-8 w-8 rounded-[50%] border-0',
          'transition duration-200',
          'border-transparent text-slate-700',
          'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-0 focus:outline-offset-0', // Focus
          'hover:bg-grid-brd/20 hover:text-slate-700' // Hover
        ),
      },
      radioButton: {
        className: classNames(
          'relative inline-flex cursor-pointer select-none align-bottom',
          'w-[14px] w-[16px]'
        ),
      },
      radioButtonInput: {
        className: classNames(
          'absolute left-0 top-0 h-full w-full select-none appearance-none',
          'z-[1] m-0 rounded-[50%] p-0 opacity-0 outline-none',
          'peer cursor-pointer'
        ),
      },
      radioButtonBox: ({ context }: any) => ({
        className: classNames(
          'flex items-center justify-center',
          'h-6 w-6 rounded-full text-gray-700 transition duration-200 ease-in-out',
          context.checked
            ? 'border-blue-500 bg-blue-500 peer-hover:border-blue-700 peer-hover:bg-blue-700 dark:border-blue-400 dark:bg-blue-400'
            : 'border-grid-brd bg-white peer-hover:border-blue-500 dark:border-blue-900/40 dark:bg-gray-900',
          {
            'focus:shadow-input-focus hover:border-blue-500 focus:outline-none focus:outline-offset-0 dark:hover:border-blue-400 dark:focus:shadow-[inset_0_0_0_0.2rem_rgba(147,197,253,0.5)]':
              !context.disabled,
            'cursor-default opacity-60': context.disabled,
          }
        ),
      }),
      radioButtonIcon: ({ context }: any) => ({
        className: classNames(
          'transform rounded-full',
          'block h-3 w-3 bg-white transition duration-200 dark:bg-gray-900',
          {
            'backface-hidden scale-10 invisible': context.checked === false,
            'visible scale-100 transform': context.checked === true,
          }
        ),
      }),
      headercheckboxwrapper: {
        className: classNames(
          'relative inline-flex cursor-pointer select-none align-bottom',
          'h-6 w-6'
        ),
      },
      headercheckbox: ({ context }: any) => ({
        className: classNames(
          'flex items-center justify-center',
          'h-6 w-6 rounded-lg text-gray-600 transition-colors duration-200',
          context.checked
            ? 'border-blue-500 bg-blue-500'
            : 'border-grid-brd bg-white',
          {
            'hover:border-blue-500 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:hover:border-blue-400 dark:focus:shadow-[inset_0_0_0_0.2rem_rgba(147,197,253,0.5)]':
              !context.disabled,
            'cursor-default opacity-60': context.disabled,
          }
        ),
      }),
      headercheckboxicon: classNames(
        'h-4 w-4 text-base text-white transition-all duration-200'
      ),
      checkboxwrapper: {
        className: classNames(
          'relative inline-flex cursor-pointer select-none align-bottom',
          'h-6 w-6'
        ),
      },
      checkbox: ({ context }: any) => ({
        className: classNames(
          'flex items-center justify-center',
          'h-6 w-6 rounded-lg border-2 text-gray-600 transition-colors duration-200',
          context.checked
            ? 'border-blue-500 bg-blue-500'
            : 'border-grid-brd bg-white',
          {
            'hover:border-blue-500 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:hover:border-blue-400 dark:focus:shadow-[inset_0_0_0_0.2rem_rgba(147,197,253,0.5)]':
              !context.disabled,
            'cursor-default opacity-60': context.disabled,
          }
        ),
      }),
      checkboxicon: classNames(
        'h-4 w-4 text-base text-white transition-all duration-200'
      ),
      transition: TRANSITIONS.overlay,
    },
    bodyrow: ({ context }: any) => ({
      className: classNames(
        context.selected
          ? 'bg-[rgba(20,85,131,0.24)] text-gray-600'
          : 'bg-white text-gray-600',
        context.stripedRows &&
          (context.index % 2 === 0
            ? 'bg-white text-gray-600'
            : 'bg-blue-50/50 text-gray-600'),
        'transition duration-200',
        'focus:outline focus:outline-0 focus:outline-offset-[-0.15rem] focus:outline-gray-200', // Focus
        {
          'cursor-pointer': context.selectable,
          'hover:bg-[rgba(20,85,131,0.24)] hover:text-gray-600':
            context.selectable && !context.selected, // Hover
        }
      ),
    }),
    rowexpansion: classNames('bg-gray-50 text-gray-600'),
    rowgroupheader: {
      className: classNames(
        'sticky z-[1]',
        'bg-white text-gray-600',
        'transition duration-200'
      ),
    },
    rowgroupfooter: {
      className: classNames(
        'sticky z-[1]',
        'bg-white text-gray-600',
        'transition duration-200'
      ),
    },
    rowgrouptoggler: {
      className: classNames(
        'm-0 cursor-pointer select-none p-0 text-left',
        'relative inline-flex items-center justify-center overflow-hidden',
        'h-8 w-8 rounded-[50%] border-0 bg-transparent text-gray-500',
        'transition duration-200',
        'dark:text-white/70' // Dark Mode
      ),
    },
    rowgrouptogglericon: classNames('inline-block h-4 w-4'),
    resizehelper: classNames(
      'absolute z-10 hidden w-px bg-blue-500 dark:bg-blue-300'
    ),
  },
  datascroller: {
    root: {
      className: classNames('border-b border-r border-grid-brd'),
    },
    content: {
      className: classNames('cn-scrollbar-custom border-0 bg-white p-0'),
    },
    grid: classNames('ml-0 mr-0 mt-0 flex flex-wrap bg-white dark:bg-gray-900'),
    header: classNames(
      'border-t border-grid-brd bg-grid-header-bg p-0 pr-[8px] font-bold text-gray-700'
    ),
  },
  dialog: {
    root: ({ state }: any) => ({
      className: classNames(
        'rounded-lg border-0 shadow-lg',
        'max-h-[90%] scale-100 transform',
        'm-0 w-[70vw]',
        'dark:border dark:border-blue-900/40',
        {
          '!left-0 !top-0 !h-screen !max-h-full !w-screen transform-none transition-none':
            state.maximized,
        }
      ),
    }),
    header: {
      className: classNames(
        'flex shrink-0 items-center justify-between',
        'rounded-tl-lg rounded-tr-lg border-b border-t-0 border-solid border-gray-200 bg-white px-8 py-4 text-gray-800'
      ),
    },
    headerTitle: 'text-xl leading-[24px]',
    headerIcons: 'flex items-center',
    closeButton: {
      className: classNames(
        'relative flex items-center justify-center overflow-hidden',
        'h-[24px] w-[24px] rounded-full border-0 bg-transparent text-gray-900 last:mr-0',
        'hover:border-transparent hover:bg-gray-200 hover:text-gray-700',
        'ring-0 focus:outline-none focus:outline-offset-0' // focus
      ),
    },
    closeButtonIcon: 'w-4 h-4 inline-block',
    content: ({ state }: any) => ({
      className: classNames(
        'overflow-y-auto',
        'bg-white p-0 pb-8 text-gray-700',
        {
          grow: state.maximized,
        }
      ),
    }),
    footer: {
      className: classNames(
        'shrink-0 ',
        'rounded-b-lg border-t-0 bg-white p-0'
      ),
    },
    mask: ({ state }: any) => ({
      className: classNames('transition duration-200', {
        'bg-black/40': state.containerVisible,
      }),
    }),
    transition: ({ props }: any) =>
      // eslint-disable-next-line no-nested-ternary
      props.position === 'top'
        ? {
            enterFromClass:
              'opacity-0 scale-75 translate-x-0 -translate-y-full translate-z-0',
            enterActiveClass: 'transition-all duration-200 ease-out',
            leaveActiveClass: 'transition-all duration-200 ease-out',
            leaveToClass:
              'opacity-0 scale-75 translate-x-0 -translate-y-full translate-z-0',
          }
        : // eslint-disable-next-line no-nested-ternary
          props.position === 'bottom'
          ? {
              enterFromClass: 'opacity-0 scale-75 translate-y-full',
              enterActiveClass: 'transition-all duration-200 ease-out',
              leaveActiveClass: 'transition-all duration-200 ease-out',
              leaveToClass:
                'opacity-0 scale-75 translate-x-0 translate-y-full translate-z-0',
            }
          : // eslint-disable-next-line no-nested-ternary
            props.position === 'left' ||
              props.position === 'top-left' ||
              props.position === 'bottom-left'
            ? {
                enterFromClass:
                  'opacity-0 scale-75 -translate-x-full translate-y-0 translate-z-0',
                enterActiveClass: 'transition-all duration-200 ease-out',
                leaveActiveClass: 'transition-all duration-200 ease-out',
                leaveToClass:
                  'opacity-0 scale-75  -translate-x-full translate-y-0 translate-z-0',
              }
            : props.position === 'right' ||
                props.position === 'top-right' ||
                props.position === 'bottom-right'
              ? {
                  enterFromClass:
                    'opacity-0 scale-75 translate-x-full translate-y-0 translate-z-0',
                  enterActiveClass: 'transition-all duration-200 ease-out',
                  leaveActiveClass: 'transition-all duration-200 ease-out',
                  leaveToClass:
                    'opacity-0 scale-75 opacity-0 scale-75 translate-x-full translate-y-0 translate-z-0',
                }
              : {
                  enterFromClass: 'opacity-0 scale-75',
                  enterActiveClass: 'transition-all duration-200 ease-out',
                  leaveActiveClass: 'transition-all duration-200 ease-out',
                  leaveToClass: 'opacity-0 scale-75',
                },
  },
  dropdown: {
    root: ({ props }: any) => ({
      className: classNames(
        'relative inline-flex cursor-pointer select-none',
        'rounded-[3px] border border-gray-250 bg-white',
        'w-full',
        // 셀렉트 포커스 정의
        'ring-0 focus:border-gray-550 focus:outline-none focus:outline-offset-0',
        // 셀렉트 disabled 정의
        {
          'pointer-events-none cursor-default bg-gray-100 opacity-100':
            props.disabled,
        }
      ),
    }),
    input: ({ props }: any) => ({
      className: classNames(
        'relative block flex flex-auto cursor-pointer overflow-hidden overflow-ellipsis whitespace-nowrap',
        'border-0 bg-transparent text-gray-600',
        'appearance-none rounded bg-transparent px-3 py-[5.5px] font-sans text-base leading-[1.5rem] transition duration-200',
        'focus:shadow-none focus:outline-none',
        { 'pr-7': props.showClear },
        // 셀렉트 인풋 disabled 정의
        {
          'text-gray-400': props.disabled,
        }
      ),
    }),
    trigger: ({ props }: any) => ({
      className: classNames(
        'flex shrink-0 items-center justify-center',
        'w-[26px] rounded-br-lg rounded-tr-lg bg-transparent text-gray-600',
        // 셀렉트 아이콘 disabled 정의
        {
          'text-gray-400': props.disabled,
        }
      ),
    }),
    wrapper: {
      className: classNames(
        'max-h-[200px] overflow-auto',
        'rounded-md border-0 bg-white text-gray-700 shadow-lg',
        'dark:bg-gray-900 dark:text-white/80'
      ),
    },
    list: 'py-3 list-none m-0',
    item: ({ context }: any) => ({
      className: classNames(
        'relative cursor-pointer overflow-hidden whitespace-nowrap font-normal',
        'm-0 rounded-none border-0  p-3 transition-shadow duration-200',
        'dark:text-white/80 dark:hover:bg-gray-800',
        'hover:bg-gray-200 hover:text-gray-700',
        {
          'text-gray-700': !context.focused && !context.selected,
          'dark:bg-gray-800/90 bg-gray-300 text-gray-700 dark:text-white/80':
            context.focused && !context.selected,
          'bg-blue-400 text-blue-700 dark:bg-blue-400 dark:text-white/80':
            context.focused && context.selected,
          'bg-blue-50 text-blue-700 dark:bg-blue-300 dark:text-white/80':
            !context.focused && context.selected,
          'pointer-events-none cursor-default select-none opacity-60':
            context.disabled,
        }
      ),
    }),
    itemgroup: {
      className: classNames(
        'm-0 bg-white p-3 font-bold text-gray-800',
        'dark:bg-gray-900 dark:text-white/80',
        'cursor-auto'
      ),
    },
    header: {
      className: classNames(
        'mt-0 rounded-tl-lg rounded-tr-lg border-b border-gray-250 bg-layout-bg p-3 text-gray-700'
      ),
    },
    filtercontainer: 'relative',
    filterinput: {
      className: classNames(
        '-mr-7 pr-7',
        'w-full',
        'appearance-none rounded-[3px] border border-gray-250 bg-white text-base leading-4 text-gray-600',
        'ring-0 focus:border-gray-550 focus:outline-none focus:outline-offset-0'
      ),
    },
    filtericon: '-mt-2.5 absolute top-1/2 w-5 h-5',
    clearicon: 'text-gray-500 right-12 -mt-2 absolute top-1/2',
    transition: TRANSITIONS.overlay,
  },
  fileupload: {
    input: 'hidden',
    buttonbar: {
      className: classNames(
        'flex flex-wrap',
        'gap-2 rounded-tl-lg rounded-tr-lg border border-b-0 border-solid border-gray-300 bg-gray-50 p-5 text-gray-700 dark:border-blue-900/40 dark:bg-gray-800 dark:text-white/80'
      ),
    },
    basicButton: {
      className: classNames(
        'rounded-md border border-blue-500 bg-blue-500 p-3 px-5 text-base text-white',
        'relative overflow-hidden'
      ),
    },
    chooseButton: {
      className: classNames(
        'rounded-md border border-blue-500 bg-blue-500 p-3 px-5 text-base text-white',
        'relative overflow-hidden'
      ),
    },
    chooseIcon: 'mr-2 inline-block',
    chooseButtonLabel: 'flex-1 font-bold',
    uploadButton: {
      icon: 'mr-2',
    },
    cancelButton: {
      icon: 'mr-2',
    },
    content: {
      className: classNames(
        'relative',
        'rounded-[8px] border-dashed border-gray-400 bg-gray-50 p-0 text-gray-700'
      ),
    },
    file: {
      className: classNames('flex flex-wrap items-center', 'gap-2'),
    },
    thumbnail: 'shrink-0',
    fileName: 'mb-2',
    fileSize: 'mr-2',
    uploadIcon: 'mr-2',
    progressbar: { root: 'hidden' },
  },
  inputswitch: {
    root: ({ props }: any) => ({
      className: classNames('relative inline-block', 'h-[14px] w-[26px]', {
        'pointer-events-none cursor-default select-none opacity-60':
          props.disabled,
      }),
    }),
    input: {
      className: classNames(
        'absolute left-0 top-0 z-10 m-0 size-full cursor-pointer appearance-none p-0 opacity-0 outline-none'
      ),
    },
    slider: ({ props }: any) => ({
      className: classNames(
        'absolute bottom-0 left-0 right-0 top-0 cursor-pointer border border-transparent',
        'rounded-2xl transition-colors duration-200',
        'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:focus:shadow-[0_0_0_0.2rem_rgba(147,197,253,0.5)]',
        "before:content-'' before:transition-duration-200 before:absolute before:right-[2.5px] before:top-1/2 before:-mt-[5px] before:h-4 before:w-4 before:rounded-full before:bg-white",
        {
          'bg-gray-250': !props.checked,
          'bg-brand-500 before:translate-x-4 before:transform': props.checked,
        }
      ),
    }),
  },
  messages: { root: 'my-0 rounded-md' },
  multiselect: {
    root: ({ props }: any) => ({
      className: classNames(
        'inline-flex cursor-pointer select-none',
        'rounded-[3px] border bg-white',
        'w-full text-clr-font',
        'border-clr-form-brd focus:border-clr-form-brd-focus',
        {
          'cursor-not-allowed bg-clr-form-bg-disable text-clr-font-disable':
            props.disabled,
        }
      ),
    }),
    labelContainer: classNames('flex flex-auto cursor-pointer overflow-hidden'),
    label: ({ props }: any) => ({
      className: classNames(
        'block cursor-pointer overflow-hidden overflow-ellipsis whitespace-nowrap',
        'px-[8px] pb-[6px] pt-[5px] text-base leading-6',
        {
          'py-[3px]':
            props.display === 'chip' &&
            props.value !== null &&
            props.value.length > 0,
        }
      ),
    }),
    token: {
      className: classNames(
        'mr-2 rounded-full bg-grid-brd px-2 py-1 text-gray-700 dark:bg-gray-700 dark:text-white/80',
        'inline-flex cursor-default items-center'
      ),
    },
    removeTokenIcon: classNames('ml-2'),
    trigger: {
      className: classNames(''),
    },
    panel: {
      className: classNames(
        'rounded-md border-0 bg-white text-gray-700 shadow-lg dark:bg-gray-900 dark:text-white/80'
      ),
    },
    header: {
      className: classNames(
        'rounded-t-lg border-b border-grid-brd bg-gray-100 p-3 text-gray-700 dark:border-blue-900/40 dark:bg-gray-800 dark:text-white/80',
        'flex items-center justify-between'
      ),
    },
    headerCheckboxContainer: {
      className: classNames(
        'relative inline-flex cursor-pointer select-none align-bottom',
        'mr-2',
        'h-6 w-6'
      ),
    },
    headerCheckbox: {
      root: ({ props }: any) => ({
        className: classNames(
          'flex items-center justify-center',
          'h-6 w-6 rounded-lg text-gray-600',
          'focus:outline-none focus:outline-offset-0'
        ),
      }),
    },
    headerCheckboxIcon:
      'w-4 h-4 transition-all duration-200 text-white text-base',
    closeButton: {
      className: classNames(
        'relative flex items-center justify-center overflow-hidden',
        'mr-2 h-8 w-8 rounded-full border-0 bg-transparent text-gray-500 transition duration-200 ease-in-out last:mr-0 dark:text-white/70',
        'dark:hover:bg-gray-800/80 hover:border-transparent hover:bg-gray-200 hover:text-gray-700 dark:hover:text-white/80 ',
        'focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:focus:shadow-[0_0_0_0.2rem_rgba(147,197,253,0.5)]'
      ),
    },
    closeIcon: classNames('inline-block h-4 w-4'),
    wrapper: {
      className: classNames(
        'max-h-[200px] overflow-auto',
        'rounded-md border-0 bg-white text-gray-700 shadow-lg',
        'dark:bg-gray-900 dark:text-white/80'
      ),
    },
    list: classNames('m-0 list-none py-3'),
    // item: ({ context }: any) => ({
    //   className: classNames(
    //     'cursor-pointer font-normal overflow-hidden relative whitespace-nowrap',
    //     'm-0 p-3 border-0  transition-shadow duration-200 rounded-none',
    //     {
    //       'text-gray-700 hover:text-gray-700 hover:bg-gray-200 dark:text-white/80 dark:hover:bg-gray-800':
    //         !context.focused && !context.selected,
    //       'bg-grid-brd text-gray-700 dark:text-white/80 dark:bg-gray-800/90 hover:text-gray-700 hover:bg-gray-200 dark:text-white/80 dark:hover:bg-gray-800':
    //         context.focused && !context.selected,
    //       'bg-blue-100 text-blue-700 dark:bg-blue-400 dark:text-white/80':
    //         context.focused && context.selected,
    //       'bg-blue-50 text-blue-700 dark:bg-blue-300 dark:text-white/80':
    //         !context.focused && context.selected,
    //     }
    //   ),
    // }),
    checkboxContainer: {
      className: classNames(
        'relative inline-flex cursor-pointer select-none align-bottom',
        'mr-2',
        'h-6 w-6'
      ),
    },
    checkbox: ({ context }: any) => ({
      className: classNames(
        'flex items-center justify-center',
        'h-6 w-6 rounded-lg border-2 text-gray-600',
        'focus:outline-none focus:outline-offset-0'
      ),
    }),
    checkboxIcon: classNames('h-4 w-4 text-base text-white'),
    itemGroup: {
      className: classNames(
        'm-0 bg-white p-3 font-bold text-gray-800',
        'dark:bg-gray-900 dark:text-white/80',
        'cursor-auto'
      ),
    },
    filterContainer: classNames('relative'),
    filterInput: {
      root: {
        className: classNames(
          '-mr-7 pr-7',
          'w-full',
          'appearance-none rounded-lg border border-grid-brd bg-white px-3 py-3 font-sans text-base text-gray-700 transition duration-200',
          'dark:border-blue-900/40 dark:bg-gray-900 dark:text-white/80 dark:hover:border-blue-300',
          'hover:border-blue-500 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:focus:shadow-[0_0_0_0.2rem_rgba(147,197,253,0.5)]'
        ),
      },
    },
    filterIcon: classNames('absolute top-1/2 -mt-2'),
    clearIcon: classNames('absolute right-12 top-1/2 -mt-2 text-gray-500'),
    transition: TRANSITIONS.overlay,
  },

  paginator: {
    root: {
      className: classNames(
        'flex flex-wrap items-center justify-center',
        'rounded-md border-0 bg-white px-4 py-2 text-gray-600'
      ),
    },
    firstpagebutton: ({ context }: any) => ({
      className: classNames(
        'user-none relative inline-flex items-center justify-center overflow-hidden leading-none',
        'm-[4px] h-[22px] min-w-[22px] rounded-md border-0 text-gray-900',
        'transition duration-200',
        {
          'pointer-events-none cursor-default opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        }
      ),
    }),
    prevpagebutton: ({ context }: any) => ({
      className: classNames(
        'user-none relative inline-flex items-center justify-center overflow-hidden leading-none',
        'm-[4px] h-[22px] min-w-[22px] rounded-md border-0 text-gray-900',
        'transition duration-200',
        {
          'pointer-events-none cursor-default opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        }
      ),
    }),
    nextpagebutton: ({ context }: any) => ({
      className: classNames(
        'user-none relative inline-flex items-center justify-center overflow-hidden leading-none',
        'm-[4px] h-[22px] min-w-[22px] rounded-md border-0 text-gray-900',
        'transition duration-200',
        {
          'pointer-events-none cursor-default opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        }
      ),
    }),
    lastpagebutton: ({ context }: any) => ({
      className: classNames(
        'user-none relative inline-flex items-center justify-center overflow-hidden leading-none',
        'm-[4px] h-[22px] min-w-[22px] rounded-md border-0 text-gray-900',
        'transition duration-200',
        {
          'pointer-events-none cursor-default opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        }
      ),
    }),
    pagebutton: ({ context }: any) => ({
      className: classNames(
        'user-none relative inline-flex items-center justify-center overflow-hidden leading-none',
        'm-[4px] h-[22px] min-w-[22px] rounded-none border border-transparent text-gray-500',
        'transition duration-200',
        'focus:shadow-[0_0_0_0.1rem_rgba(0,0,0,0.1)] focus:outline-none focus:outline-offset-0', // Focus
        {
          'bg-wight border border-gray-200 font-bold text-primary':
            context.active,
        }
      ),
    }),
    rowperpagedropdown: {
      root: ({ props, state }: any) => ({
        className: classNames(
          'user-none relative inline-flex cursor-pointer',
          'rounded-md border bg-white',
          'transition duration-200',
          'mx-2 h-12',
          {
            'border-blue-500 shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] outline-none outline-offset-0':
              state.focused && !props.disabled, // Focus
            'border-gray-300': !state.focused,
            'hover:border-blue-500': !props.disabled, // Hover
          }
        ),
      }),
      input: {
        className: classNames(
          'apperance-none m-0 rounded-md p-3 font-sans text-base text-gray-600',
          'block w-[1%] flex-auto cursor-pointer overflow-hidden text-ellipsis whitespace-nowrap border-0 pr-0',
          'focus:outline-none focus:outline-offset-0'
        ),
      },
      trigger: {
        className: classNames(
          'flex shrink-0 items-center justify-center',
          'w-12 rounded-r-md text-gray-500'
        ),
      },
      panel: {
        className: classNames(
          'rounded-md border-0 bg-white text-gray-600 shadow-[0_2px_12px_rgba(0,0,0,0.1)]'
        ),
      },
      wrapper: classNames('overflow-auto'),
      list: classNames('m-0 list-none p-0 py-3'),
      item: ({ context }: any) => ({
        className: classNames(
          'space-nowrap relative cursor-pointer overflow-hidden font-normal',
          'm-0 rounded-none border-none px-5 py-3 text-gray-600',
          'transition duration-200',
          {
            'bg-blue-50 text-blue-700 dark:bg-blue-300 dark:text-white/80':
              !context.focused && context.selected,
            'bg-blue-300/40': context.focused && context.selected,
            'bg-gray-300 text-gray-600 dark:bg-blue-900/40 dark:text-white/80':
              context.focused && !context.selected,
          }
        ),
      }),
    },
    jumptopageinput: {
      root: classNames('mx-2 inline-flex'),
      input: {
        className: classNames(
          'apperance-none m-0 rounded-md p-3 font-sans text-base text-gray-600',
          'block w-[1%] flex-auto cursor-pointer overflow-hidden text-ellipsis whitespace-nowrap border border-gray-300 pr-0',
          'focus:border-blue-300 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0',
          'm-0 max-w-[3rem] flex-auto'
        ),
      },
    },
    jumptopagedropdown: {
      root: ({ props, state }: any) => ({
        className: classNames(
          'user-none relative inline-flex cursor-pointer',
          'rounded-md border bg-white',
          'transition duration-200',
          'mx-2 h-12',
          {
            'border-blue-500 shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] outline-none outline-offset-0':
              state.focused && !props.disabled, // Focus
            'border-gray-300': !state.focused,
            'hover:border-blue-500': !props.disabled, // Hover
          }
        ),
      }),
      input: {
        className: classNames(
          'apperance-none m-0 rounded-md p-3 font-sans text-base text-gray-600',
          'block w-[1%] flex-auto cursor-pointer overflow-hidden text-ellipsis whitespace-nowrap border-0 pr-0',
          'focus:outline-none focus:outline-offset-0'
        ),
      },
      trigger: {
        className: classNames(
          'flex shrink-0 items-center justify-center',
          'w-12 rounded-r-md text-gray-500 dark:text-white'
        ),
      },
      panel: {
        className: classNames(
          'rounded-md border-0 bg-white text-gray-600 shadow-[0_2px_12px_rgba(0,0,0,0.1)]'
        ),
      },
      wrapper: classNames('overflow-auto'),
      list: classNames('m-0 list-none p-0 py-3'),
      item: ({ context }: any) => ({
        className: classNames(
          'space-nowrap relative cursor-pointer overflow-hidden font-normal',
          'm-0 rounded-none border-none px-5 py-3 text-gray-600',
          'transition duration-200',
          {
            'bg-blue-50 text-blue-700': !context.focused && context.selected,
            'bg-blue-300/40': context.focused && context.selected,
            'bg-gray-300 text-gray-600': context.focused && !context.selected,
          }
        ),
      }),
    },
  },
  radiobutton: {
    root: ({ props }: any) => ({
      className: classNames(
        'relative inline-flex cursor-pointer select-none align-bottom',
        'h-6 w-6',
        {
          'cursor-default opacity-100': props.disabled,
        }
      ),
    }),
    input: {
      className: classNames(
        'absolute left-0 top-0 z-10 m-0 size-full cursor-pointer appearance-none p-0 opacity-0 outline-none'
      ),
    },
    box: ({ props }: any) => ({
      className: classNames(
        'flex items-center justify-center',
        'h-6 w-6 rounded-full border',
        // 라디오 checked 정의
        {
          'border-gray-300 bg-white': !props.checked,
          'border-primary bg-primary': props.checked,
        },
        // 라디오 disabled 정의
        {
          'cursor-default border-gray-300 bg-gray-100 opacity-100':
            props.disabled,
        }
      ),
    }),
    icon: ({ props }: any) => ({
      className: classNames('rounded-full', 'block h-2 w-2 bg-white', {
        'backface-hidden scale-10 invisible': !props.checked,
        // 라디오 아이콘 checked 정의
        'visible scale-100': props.checked,
        // 라디오 아이콘 disabled 일때 checked 정의
        'bg-gray-300': props.checked && props.disabled,
      }),
    }),
  },
  splitter: {
    root: ({ context }: any) => ({
      className: classNames('text-gray-70 rounded-none border-0 bg-white'),
    }),
    splitterpanel: {
      root: 'grow overflow-y-auto',
    },
    gutter: ({ props }: any) => ({
      className: classNames(
        'flex shrink-0 items-center justify-center',
        'bg-gray-100 transition-all duration-200',
        {
          'cursor-col-resize': props.layout === 'horizontal',
          'cursor-row-resize': props.layout !== 'horizontal',
        }
      ),
    }),
    gutterhandler: ({ props }: any) => ({
      className: classNames('bg-gray-300 transition-all duration-200', {
        'h-7': props.layout === 'horizontal',
        'h-2 w-7': props.layout !== 'horizontal',
      }),
    }),
  },
  inputtext: {
    root: ({ props, context }: any) => ({
      className: classNames(
        'm-0 w-full',
        'appearance-none rounded-[3px] border border-gray-250 bg-white text-base leading-4 text-gray-600',
        // 인풋 포커스 정의
        {
          'ring-0 focus:border-gray-550 focus:outline-none focus:outline-offset-0':
            !context.disabled,
        },
        // 인풋 placeholder 정의
        'placeholder:text-gray-400',
        // 인풋 disabled 정의
        {
          'cursor-not-allowed bg-gray-100 text-gray-400 opacity-100':
            context.disabled,
        },
        // 인풋 readOnly 정의
        {
          'read-only:bg-gray-50 read-only:focus:border-gray-250':
            !context.disabled,
        }
        // 인풋 사이즈 정의
        // {
        //   'px-[8px] py-[8px] text-base leading-4': props.size === 'large',
        //   'px-[6px] py-[4px] leading-4 sm:text-xs': props.size === 'small',
        // }
      ),
    }),
  },
  inputtextarea: {
    root: ({ context }: any) => ({
      className: classNames(
        'm-0 w-full',
        'appearance-none rounded-[3px] border border-gray-250 bg-white p-[8px] text-base text-gray-600',
        // Textarea 포커스 정의
        {
          'ring-0 focus:border-gray-550 focus:outline-none focus:outline-offset-0':
            !context.disabled,
        },
        // Textarea disabled 정의
        {
          'cursor-not-allowed bg-gray-100 text-gray-400 opacity-100':
            context.disabled,
        }
      ),
    }),
  },
  tabview: {
    navContainer: ({ props }: any) => ({
      className: classNames('relative', {
        'overflow-hidden': props.scrollable,
      }),
    }),
    navContent: 'overflow-visible',
    previousButton: {
      className: classNames(
        '!absolute top-0 z-20 flex h-full items-center justify-center',
        'left-0',
        'w-12 rounded-none bg-white text-blue-500 shadow-md'
      ),
    },
    nextButton: {
      className: classNames(
        '!absolute top-0 z-20 flex h-full items-center justify-center',
        'right-0',
        'w-12 rounded-none bg-white text-blue-500 shadow-md'
      ),
    },
    nav: {
      className: classNames(
        'm-0 flex flex-1 list-none p-0',
        'border-b border-gray-900 bg-transparent'
      ),
    },
    panelContainer: 'p-0',
  },
  tabpanel: {
    header: ({ props }: any) => ({
      className: classNames('mr-0', {
        'user-select-none pointer-events-none cursor-default select-none opacity-60':
          props?.disabled,
      }),
    }),
    headerAction: ({ parent, context }: any) => ({
      className: classNames(
        'text-decoration-none user-select-none flex cursor-pointer select-none items-center justify-center',
        'm-0 w-[140px] px-8 py-5 font-bold transition-shadow duration-200',
        'transition-colors duration-200',
        'shadow-none focus:outline-none focus:outline-offset-0',
        'rounded-none border',
        {
          'border-layout-brd border-b-gray-900 bg-white text-gray-400 hover:text-gray-900':
            parent != null ? parent.props.activeIndex !== context.index : true,
          'z-10 border-gray-900 border-b-white bg-white text-gray-900 hover:border-gray-900 hover:border-b-white hover:text-gray-900':
            parent != null ? parent.props.activeIndex === context.index : false,
        }
      ),
      style: {
        marginTop: '-1px',
        marginLeft: '-1px',
        marginBottom: '-1px',
      },
    }),
    headerTitle: {
      className: classNames('whitespace-nowrap leading-none'),
    },
    content: {
      className: classNames('border-0 bg-white pt-8'),
    },
  },
  toast: {
    root: {
      className: classNames('w-96', 'opacity-90'),
    },
    message: ({ state, index }: any) => ({
      className: classNames('my-4 w-full rounded-md', {
        'border-0 border-l-4 border-solid border-blue-500 bg-blue-100 text-blue-700':
          state.messages[index] &&
          state.messages[index].message.severity === 'info',
        'border-0 border-l-4 border-solid border-green-500 bg-green-100 text-green-700':
          state.messages[index] &&
          state.messages[index].message.severity === 'success',
        'border-0 border-l-4 border-solid border-orange-500 bg-orange-100 text-orange-700':
          state.messages[index] &&
          state.messages[index].message.severity === 'warn',
        'border-0 border-l-4 border-solid border-red-500 bg-red-100 text-red-700':
          state.messages[index] &&
          state.messages[index].message.severity === 'error',
      }),
    }),
    content: 'flex items-center py-5 px-7',
    icon: {
      className: classNames('h-6 w-6', 'mr-2 text-lg'),
    },
    text: 'text-base font-normal flex flex-col flex-1 grow shrink ml-4',
    summary: 'font-bold block',
    detail: 'mt-1 block',
    closebutton: {
      className: classNames(
        'h-8 w-8 rounded-full bg-transparent transition duration-200 ease-in-out',
        'relative ml-auto overflow-hidden',
        'flex items-center justify-center',
        'hover:bg-white/30'
      ),
    },
    transition: {
      enterFromClass: 'opacity-0 translate-x-0 translate-y-2/4 translate-z-0',
      enterActiveClass: 'transition-transform transition-opacity duration-300',
      leaveFromClass: 'max-h-40',
      leaveActiveClass: 'transition-all duration-500 ease-in',
      leaveToClass: 'max-h-0 opacity-0 mb-0 overflow-hidden',
    },
  },
  tree: {
    root: {
      className: classNames(
        'h-full w-full',
        'rounded-none border border-solid border-grid-brd bg-white p-4 text-gray-600'
      ),
    },
    wrapper: 'overflow-auto',
    container: 'm-0 p-0 list-none overflow-auto',
    node: 'p-0 outline-none',
    content: ({ context, props }: any) => ({
      className: classNames(
        'flex items-center',
        'rounded-lg p-2 transition-shadow duration-200',
        'ring-0 focus:outline-none focus:outline-offset-0',
        { 'bg-blue-50 text-blue-600': context.selected },
        {
          'cursor-pointer select-none':
            props.selectionMode === 'single' ||
            props.selectionMode === 'multiple',
        }
      ),
    }),
    toggler: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex shrink-0 cursor-pointer select-none items-center justify-center overflow-hidden',
        'mr-2 h-8 w-8 rounded-full border-0 bg-transparent transition duration-200',
        'hover:border-transparent focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:focus:shadow-[0_0_0_0.2rem_rgba(147,197,253,0.5)]',
        {
          'dark:hover:bg-gray-800/80 text-gray-500 hover:bg-gray-200 hover:text-gray-800  dark:text-white/80 dark:hover:text-white/80':
            !context.selected,
          'text-blue-600 hover:bg-white/30': context.selected,
        }
      ),
    }),
    checkboxcontainer: 'mr-2',
    checkbox: ({ context, props }: any) => ({
      className: classNames(
        'relative inline-flex cursor-pointer select-none align-bottom',
        'h-6 w-6',
        'flex items-center justify-center',
        'h-6 w-6 rounded-lg border-2 text-base text-white transition-colors duration-200 dark:text-gray-900',
        {
          'border-gray-300 bg-white dark:border-blue-900/40 dark:bg-gray-900':
            !context.checked,
          'border-blue-500 bg-blue-500 text-white dark:border-blue-400 dark:bg-blue-400':
            context.checked,
        },
        {
          'hover:border-blue-500 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:hover:border-blue-400 dark:focus:shadow-[inset_0_0_0_0.2rem_rgba(147,197,253,0.5)]':
            !props.disabled,
          'cursor-default opacity-60': props.disabled,
        }
      ),
    }),
    nodeicon: 'mr-2 text-gray-600 dark:text-white/70',
    subgroup: {
      className: classNames('m-0 list-none', 'p-0 pl-4'),
    },
    filtercontainer: {
      className: classNames('mb-2', 'relative block w-full'),
    },
    input: {
      className: classNames(
        'm-0 w-full p-3 pr-7 text-base',
        'appearance-none rounded-lg border border-gray-300 bg-white font-sans text-gray-600 transition-colors duration-200 dark:border-blue-900/40 dark:bg-gray-900 dark:text-white/70',
        'hover:border-blue-500 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:focus:shadow-[0_0_0_0.2rem_rgba(147,197,253,0.5)]'
      ),
    },
    searchicon:
      'absolute top-1/2 -mt-2 right-3 text-gray-600 dark:hover:text-white/70',
  },
  treetable: {
    root: ({ props }: any) => ({
      className: classNames('relative', {
        'flex h-full flex-col': props.scrollHeight,
      }),
    }),
    loadingoverlay: {
      className: classNames(
        't-0 l-0 bg-gray-100/40 fixed h-full w-full',
        'transition duration-200',
        'z-2 absolute flex items-center justify-center',
        'dark:bg-gray-950/40' // Dark Mode
      ),
    },
    loadingicon: classNames('h-8 w-8'),
    header: {
      className: classNames(
        'border-grid-brd bg-white px-0 pb-4 font-bold text-slate-700',
        'dark:border-blue-900/40 dark:bg-gray-900 dark:text-white/70' // Dark Mode
      ),
    },
    scrollableHeaderBox: ({ props }: any) => ({
      className: classNames('!mr-0', {
        '!mr-[8px]': props.scrollable && props.scrollHeight,
      }),
    }),
    scrollablewrapper: ({ props }: any) => ({
      className: classNames({
        'relative overflow-auto': props.scrollable,
        'overflow-x-auto': props.resizableColumns,
        'border-b border-l': props.showGridlines,
      }),
    }),
    scrollableBody: 'cn-scrollbar-custom',
    wrapper: ({ props }: any) => ({
      className: classNames({
        'relative overflow-auto': props.scrollable,
        'overflow-x-auto': props.resizableColumns,
        'border-b border-l': props.showGridlines,
      }),
    }),
    footer: {
      className: classNames(
        'border border-x-0 border-t-0 border-grid-brd bg-slate-50 p-4 font-bold text-slate-700',
        'dark:border-blue-900/40 dark:bg-gray-900 dark:text-white/70' // Dark Mode
      ),
    },
    table: classNames('w-full table-fixed border-collapse'),
    thead: ({ props }: any) => ({
      className: classNames({
        // 'block sticky top-0 z-[1]': props.scrollable,
        'sticky top-0 z-[1]': props.scrollable,
      }),
    }),
    tbody: ({ props }: any) => ({
      className: classNames({
        // 'mt-[-1px]': props.scrollable,
      }),
    }),
    tfoot: ({ props }: any) => ({
      className: classNames({
        block: props.scrollable,
      }),
    }),
    headerrow: ({ props }: any) => ({
      className: classNames({
        // 'flex flex-nowrap w-full': props.scrollable,
        '': props.scrollable,
      }),
    }),
    row: ({ context }: any) => ({
      className: classNames(
        'transition duration-200',
        'focus:outline focus:outline-0 focus:outline-offset-[-0.15rem] focus:outline-gray-200', // Focus
        context.selected
          ? 'bg-blue-50 text-blue-700 dark:bg-blue-300 dark:text-white/80'
          : 'bg-white text-gray-600 dark:bg-gray-900 dark:text-white/80',
        {
          'hover:bg-gray-300/20 hover:text-gray-600 dark:hover:bg-gray-950':
            context.selectable && !context.selected, // Hover
          // 'flex flex-nowrap w-full': context.scrollable,
        }
      ),
    }),
    column: {
      headercell: ({ context }: any) => ({
        className: classNames(
          'border-solid border-grid-brd text-center font-bold text-gray-700',
          'bg-grid-header-bg p-4 transition duration-200',
          'dark:border-blue-900/40 dark:bg-gray-900 dark:text-white/80', // Dark Mode
          'px-4 py-[8px] text-base',
          {
            // 'bg-blue-50 text-blue-700': context.sorted,
            // 'bg-grid-header-bg': !context.sorted,
            'flex flex-1 items-center': context.scrollable,
            'flex-initial shrink-0': context.scrollable && !context.frozen,
            'sticky z-[1]': context.scrollable && context.frozen,
            'border-b border-r border-t': !context.showGridlines,
            'relative overflow-visible bg-clip-padding': !context.frozen,
          }
        ),
      }),
      bodycell: ({ context }: any) => ({
        className: classNames(
          'border-0 border-t border-solid border-grid-brd text-center font-bold',
          'p-4 transition duration-200',
          'dark:border-blue-900/40', // Dark Mode
          'px-4 py-[8px] text-base',
          {
            'cursor-pointer': context.selectable,
            // 'flex flex-1 items-center': context.scrollable,
            // 'flex-initial shrink-0': context.scrollable && !context.frozen,
            sticky: context.scrollable && context.frozen,
            'border-r': context.showGridlines,
          }
        ),
      }),
      rowtoggler: ({ context }: any) => ({
        className: classNames(
          'align-center relative inline-flex cursor-pointer select-none items-center justify-center overflow-hidden bg-transparent',
          'mr-0.5 h-8 w-8 rounded border-0',
          {
            'text-blue-700': context.selected,
            'text-gray-500': !context.selected,
          },
          'dark:text-white/70' // Dark Mode
        ),
      }),
      sorticon: ({ context }: any) => ({
        className: classNames('ml-2', {
          'text-blue-700 dark:text-white/80': context.sorted,
          'text-slate-700 dark:text-white/70': !context.sorted,
        }),
      }),
      sortbadge: {
        className: classNames(
          'ml-2 h-[1.143rem] min-w-[1.143rem] rounded-[50%] bg-blue-50 leading-[1.143rem] text-blue-700',
          'dark:bg-blue-500/40 dark:text-white/80' // Dark Mode
        ),
      },
      columnresizer: classNames(
        'absolute right-0 top-0 m-0 block h-full w-2 cursor-col-resize border border-transparent p-0'
      ),
      checkboxwrapper: {
        className: classNames(
          'relative inline-flex cursor-pointer select-none align-bottom',
          'mr-2 h-6 w-6'
        ),
      },
      checkbox: ({ context }: any) => ({
        className: classNames(
          'flex items-center justify-center',
          'h-6 w-6 rounded-lg border-2 text-gray-600 transition-colors duration-200',
          {
            'border-blue-500 bg-blue-500 dark:border-blue-400 dark:bg-blue-400':
              context.checked,
            'border-grid-brd bg-white dark:border-blue-900/40 dark:bg-gray-900':
              !context.checked,
          },
          {
            'hover:border-blue-500 focus:shadow-[0_0_0_0.2rem_rgba(191,219,254,1)] focus:outline-none focus:outline-offset-0 dark:hover:border-blue-400 dark:focus:shadow-[inset_0_0_0_0.2rem_rgba(147,197,253,0.5)]':
              !context.disabled,
          }
        ),
      }),
      checkboxicon: ({ context }: any) => ({
        className: classNames(
          'h-4 w-4 text-base transition-all duration-200 dark:text-gray-900',
          {
            'text-white': context.checked,
          }
        ),
      }),
    },
    resizehelper: classNames(
      'absolute z-10 hidden w-px bg-blue-500 dark:bg-blue-300'
    ),
  },
  selectbutton: {
    root: ({ props }: any) => ({
      className: classNames('flex flex-nowrap', {
        'pointer-events-none cursor-default select-none opacity-100':
          props.disabled,
      }),
    }),
    button: ({ context }: any) => ({
      className: classNames(
        'relative flex cursor-pointer select-none items-center overflow-hidden text-nowrap text-center align-bottom text-base',
        'px-4 py-[5.5px]',
        'border border-r-0',
        'first:rounded-l-[3px] first:rounded-br-none first:rounded-tr-none last:rounded-r-[3px] last:rounded-bl-none last:rounded-tl-none last:border-r',
        'ring-0 focus:outline-none focus:outline-offset-0',
        {
          'border-gray-250 bg-white text-gray-700': !context.selected,
          'border-gray-700 bg-gray-700 text-white': context.selected,
          'pointer-events-none cursor-default select-none opacity-60':
            context.disabled,
        }
      ),
    }),
  },
  progressspinner: {
    root: {
      className: classNames(
        'relative mx-auto inline-block h-28 w-28',
        'before:pt-full before:block'
      ),
    },
    spinner:
      'absolute top-0 bottom-0 left-0 right-0 m-auto w-full h-full transform origin-center animate-spin',
    circle: 'text-red-500 progress-spinner-circle',
  },
})

export default primeCustomTheme
