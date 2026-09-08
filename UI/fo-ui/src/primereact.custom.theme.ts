import { usePassThrough } from 'primereact/passthrough'
import Tailwind from 'primereact/passthrough/tailwind'
import { classNames } from 'primereact/utils'

const primeCustomTheme = usePassThrough(Tailwind, {
  badge: {
    root: ({ props }: any) => ({
      className: classNames(
        'rounded-full p-0 text-center inline-block',
        'bg-blue-500 text-white font-bold',
        {
          'bg-gray-500 ': props.severity == 'secondary',
          'bg-green-500 ': props.severity == 'success',
          'bg-blue-500 ': props.severity == 'info',
          'bg-orange-500 ': props.severity == 'warning',
          'bg-purple-500 ': props.severity == 'help',
          'bg-red-500 ': props.severity == 'danger',
        },
        {
          'text-xs min-w-[1.5rem] h-[1.5rem] leading-[1.5rem]': props.size == null,
          'text-lg min-w-[2.25rem] h-[2.25rem] leading-[2.25rem]': props.size == 'large',
          'text-2xl min-w-[3rem] h-[3rem] leading-[3rem]': props.size == 'xlarge',
        },
      ),
    }),
  },
  button: {
    root: ({ props, context }: any) => ({
      className: classNames(
        'items-center justify-center cursor-pointer inline-flex overflow-hidden relative select-none text-center align-bottom',
        'transition duration-200 ease-in-out',
        'focus:outline-none focus:outline-offset-0',
        // severity
        {
          'text-white bg-blue-50 border border-blue-50 hover:bg-blue-10 hover:border-blue-10':
            !props.link &&
            props.severity === null &&
            !props.text &&
            !props.outlined &&
            !props.plain,
          'text-blue-50 hover:text-blue-10 bg-transparent border-transparent': props.link,
        },
        // severity
        {
          'text-blue-70 bg-white border border-blue-70 hover:border-blue-50 hover:text-blue-50 hover:bg-[rgba(0,56,99,0.1)]':
            props.severity === 'secondary' && !props.text && !props.outlined && !props.plain,
          'text-white bg-green-40 border border-green-40 hover:bg-green-30 hover:border-green-30':
            props.severity === 'success' && !props.text && !props.outlined && !props.plain,
          'text-white bg-gray-50 border border-gray-50 hover:bg-gray-30 hover:border-gray-30':
            props.severity === 'info' && !props.text && !props.outlined && !props.plain,
          'text-gray-40 bg-gray-150 border border-gray-100 hover:bg-gray-120':
            props.severity === 'help' && !props.text && !props.outlined && !props.plain,
          'text-gray-40 bg-white border border-gray-100 hover:bg-gray-150':
            props.severity === 'danger' && !props.text && !props.outlined && !props.plain,
        },
        { 'shadow-lg': props.raised },
        // rounded
        { rounded: !props.rounded, 'rounded-full': props.rounded },
        // text
        {
          'bg-transparent border-transparent': props.text && !props.plain,
          'text-blue-50 hover:text-blue-10':
            props.text &&
            (props.severity === null || props.severity === 'secondary') &&
            !props.plain,
          'text-gray-20 hover:text-black': props.text && props.severity === 'info' && !props.plain,
          'text-gray-80 hover:text-black': props.text && props.severity === 'help' && !props.plain,
        },
        { 'shadow-lg': props.raised && props.text },
        {
          'text-gray-500 hover:bg-gray-300/20': props.plain && props.text,
          'text-gray-500 border border-gray-500 hover:bg-gray-300/20':
            props.plain && props.outlined,
          'text-white bg-gray-500 border border-gray-500 hover:bg-gray-600 hover:border-gray-600':
            props.plain && !props.outlined && !props.text,
        },
        {
          'bg-transparent border': props.outlined && !props.plain,
          'text-blue-500 border border-blue-500 hover:bg-blue-300/20':
            props.outlined &&
            (props.severity === null || props.severity === 'info') &&
            !props.plain,
          'text-gray-500 border border-gray-500 hover:bg-gray-300/20':
            props.outlined && props.severity === 'secondary' && !props.plain,
          'text-green-500 border border-green-500 hover:bg-green-300/20':
            props.outlined && props.severity === 'success' && !props.plain,
          'text-orange-500 border border-orange-500 hover:bg-orange-300/20':
            props.outlined && props.severity === 'warning' && !props.plain,
          'text-purple-500 border border-purple-500 hover:bg-purple-300/20':
            props.outlined && props.severity === 'help' && !props.plain,
          'text-red-500 border border-red-500 hover:bg-red-300/20':
            props.outlined && props.severity === 'danger' && !props.plain,
        },
        // size
        {
          'h-[36px] text-sm': props.size === null,
          'px-3.5': props.size === null && !props.icon,
          'w-[36px]': props.size === null && props.icon,
          'text-xs h-[26px]': props.size === 'small',
          'px-2.5': props.size === 'small' && !props.icon,
          'w-[26px]': props.size === 'small' && props.icon,
          'h-[40px]': props.size === 'large',
          'px-[30px]': props.size === 'large' && !props.icon,
          'w-[40px]': props.size === 'large' && props.icon,
        },
        { 'flex-column': props.iconPos == 'top' || props.iconPos == 'bottom' },
        // disabled
        {
          'border-gray-130 bg-gray-160 text-gray-100 hover:bg-gray-160 hover:text-gray-100 hover:border-gray-130':
            context.disabled,
        },
      ),
    }),
    label: ({ props }: any) => ({
      className: classNames(
        'flex-1',
        'duration-200',
        'font-semibold',
        {
          'hover:underline': props.link,
        },
        { 'invisible w-0 hidden': props.label == null },
      ),
    }),
    icon: ({ props }: any) => ({
      className: classNames('mx-0', {
        'mr-2': props.iconPos == 'left' && props.label != null,
        'ml-2 order-1': props.iconPos == 'right' && props.label != null,
        'mb-2': props.iconPos == 'top' && props.label != null,
        'mt-2 order-2': props.iconPos == 'bottom' && props.label != null,
      }),
    }),
    loadingIcon: ({ props }: any) => ({
      className: classNames('mx-0', {
        'mr-2': props.loading && props.iconPos == 'left' && props.label != null,
        'ml-2 order-1': props.loading && props.iconPos == 'right' && props.label != null,
        'mb-2': props.loading && props.iconPos == 'top' && props.label != null,
        'mt-2 order-2': props.loading && props.iconPos == 'bottom' && props.label != null,
      }),
    }),
    badge: ({ props }: any) => ({
      className: classNames({
        'ml-2 w-4 h-4 leading-none flex items-center justify-center': props.badge,
      }),
    }),
  },
  calendar: {
    root: ({ props }: any) => ({
      className: classNames('w-full inline-flex relative', {
        'opacity-60 select-none pointer-events-none cursor-default': props.disabled,
      }),
    }),
    input: ({ props }: any) => ({
      root: {
        className: classNames(
          'cn-date-input w-full font-normal text-gray-40 bg-white px-2.5 border border-gray-110 transition-colors duration-200 appearance-none',
          'hover:border-gray-50',
          {
            rounded: !props.showIcon,
            'border-r-0 rounded-l': props.showIcon,
          },
        ),
      },
    }),
    dialog: {
      root: ({ state }: any) => ({
        className: classNames(
          'rounded-lg shadow-lg border-0',
          'max-h-[90%] transform scale-100',
          'm-0 w-[50vw]',
          {
            'transition-none transform-none !w-screen !h-screen !max-h-full !top-0 !left-0':
              state.maximized,
          },
        ),
      }),
      header: {
        className: classNames(
          'flex items-center justify-between shrink-0',
          'bg-white text-gray-800 border-t-0  rounded-tl-lg rounded-tr-lg p-6',
        ),
      },
      headerTitle: 'font-bold text-lg',
      headerIcons: 'flex items-center',
      closeButton: {
        className: classNames(
          'flex items-center justify-center overflow-hidden relative',
          'w-8 h-8 text-gray-500 border-0 bg-transparent rounded-full transition duration-200 ease-in-out mr-2 last:mr-0',
          'hover:text-gray-700 hover:border-transparent hover:bg-gray-200',
          'focus:outline-none focus:outline-offset-0', // focus
        ),
      },
      closeButtonIcon: 'w-4 h-4 inline-block',
      content: ({ state }: any) => ({
        className: classNames(
          'overflow-y-auto',
          'bg-white text-gray-700 px-6 pb-8 pt-0',
          'rounded-bl-lg rounded-br-lg',
          {
            grow: state.maximized,
          },
        ),
      }),
      footer: {
        className: classNames(
          'shrink-0 ',
          'border-t-0 bg-white text-gray-700 px-6 pb-6 text-right rounded-b-lg',
        ),
      },
      mask: ({ state }: any) => ({
        className: classNames('transition duration-200', { 'bg-black/40': state.containerVisible }),
      }),
      transition: ({ props }: any) => {
        return props.position === 'top'
          ? {
              enterFromClass: 'opacity-0 scale-75 translate-x-0 -translate-y-full translate-z-0',
              enterActiveClass: 'transition-all duration-200 ease-out',
              leaveActiveClass: 'transition-all duration-200 ease-out',
              leaveToClass: 'opacity-0 scale-75 translate-x-0 -translate-y-full translate-z-0',
            }
          : props.position === 'bottom'
            ? {
                enterFromClass: 'opacity-0 scale-75 translate-y-full',
                enterActiveClass: 'transition-all duration-200 ease-out',
                leaveActiveClass: 'transition-all duration-200 ease-out',
                leaveToClass: 'opacity-0 scale-75 translate-x-0 translate-y-full translate-z-0',
              }
            : props.position === 'left' ||
                props.position === 'top-left' ||
                props.position === 'bottom-left'
              ? {
                  enterFromClass:
                    'opacity-0 scale-75 -translate-x-full translate-y-0 translate-z-0',
                  enterActiveClass: 'transition-all duration-200 ease-out',
                  leaveActiveClass: 'transition-all duration-200 ease-out',
                  leaveToClass: 'opacity-0 scale-75  -translate-x-full translate-y-0 translate-z-0',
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
                  }
      },
    },
    dropdownButton: {
      root: ({ props }: any) => ({
        className: classNames({ 'rounded-l-none': props.icon }),
      }),
    },
    panel: ({ props }: any) => ({
      className: classNames('bg-white', 'w-auto min-w-min', {
        'shadow-md border-0 absolute': !props.inline,
        'inline-block overflow-x-auto border border-gray-300 p-2 rounded-lg': props.inline,
      }),
    }),
    header: {
      className: classNames(
        'flex items-center justify-between',
        'p-2 text-gray-700 bg-white font-semibold m-0 border-b border-gray-300 rounded-t-lg',
      ),
    },
    previousButton: {
      className: classNames(
        'flex items-center justify-center cursor-pointer overflow-hidden relative',
        'w-8 h-8 text-gray-600 border-0 bg-transparent rounded-full transition-colors duration-200 ease-in-out',
        'hover:text-gray-700 hover:border-transparent hover:bg-gray-200',
      ),
    },
    title: { className: 'leading-8 mx-auto' },
    monthTitle: {
      className: classNames(
        'text-gray-700 transition duration-200 font-semibold p-2',
        'mr-2',
        'hover:text-blue-500',
      ),
    },
    yearTitle: {
      className: classNames(
        'text-gray-700 transition duration-200 font-semibold p-2',
        'hover:text-blue-500',
      ),
    },
    nextButton: {
      className: classNames(
        'flex items-center justify-center cursor-pointer overflow-hidden relative',
        'w-8 h-8 text-gray-600 border-0 bg-transparent rounded-full transition-colors duration-200 ease-in-out',
        'hover:text-gray-700 hover:border-transparent hover:bg-gray-200',
      ),
    },
    table: {
      className: classNames('border-collapse w-full', 'my-2'),
    },
    tableHeaderCell: { className: 'p-2' },
    weekday: { className: 'text-gray-600' },
    day: { className: 'p-2' },
    dayLabel: ({ context }: any) => ({
      className: classNames(
        'w-10 h-10 rounded-full transition-shadow duration-200 border-transparent border',
        'flex items-center justify-center mx-auto overflow-hidden relative',
        'focus:outline-none focus:outline-offset-0',
        {
          'opacity-60 cursor-default': context.disabled,
          'cursor-pointer': !context.disabled,
        },
        {
          'text-gray-600 bg-transprent hover:bg-gray-200': !context.selected && !context.disabled,
          'text-blue-700 bg-blue-100 hover:bg-blue-200': context.selected && !context.disabled,
        },
      ),
    }),
    monthPicker: { className: 'my-2' },
    month: ({ context }: any) => ({
      className: classNames(
        'w-1/3 inline-flex items-center justify-center cursor-pointer overflow-hidden relative',
        'p-2 transition-shadow duration-200 rounded-lg',
        'focus:outline-none focus:outline-offset-0',
        {
          'text-gray-600 bg-transprent hover:bg-gray-200': !context.selected && !context.disabled,
          'text-blue-700 bg-blue-100 hover:bg-blue-200': context.selected && !context.disabled,
        },
      ),
    }),
    yearPicker: {
      className: classNames('my-2'),
    },
    year: ({ context }: any) => ({
      className: classNames(
        'w-1/2 inline-flex items-center justify-center cursor-pointer overflow-hidden relative',
        'p-2 transition-shadow duration-200 rounded-lg',
        'focus:outline-none focus:outline-offset-0',
        {
          'text-gray-600 bg-transprent hover:bg-gray-200': !context.selected && !context.disabled,
          'text-blue-700 bg-blue-100 hover:bg-blue-200': context.selected && !context.disabled,
        },
      ),
    }),
    timePicker: {
      className: classNames(
        'flex justify-center items-center',
        'border-t-1 border-solid border-gray-300 p-2',
      ),
    },
    separatorContainer: { className: 'flex items-center flex-col px-2' },
    separator: { className: 'text-xl' },
    hourPicker: { className: 'flex items-center flex-col px-2' },
    minutePicker: { className: 'flex items-center flex-col px-2' },
    ampmPicker: { className: 'flex items-center flex-col px-2' },
    incrementButton: {
      className: classNames(
        'flex items-center justify-center cursor-pointer overflow-hidden relative',
        'w-8 h-8 text-gray-600 border-0 bg-transparent rounded-full transition-colors duration-200 ease-in-out',
        'hover:text-gray-700 hover:border-transparent hover:bg-gray-200',
      ),
    },
    decrementButton: {
      className: classNames(
        'flex items-center justify-center cursor-pointer overflow-hidden relative',
        'w-8 h-8 text-gray-600 border-0 bg-transparent rounded-full transition-colors duration-200 ease-in-out',
        'hover:text-gray-700 hover:border-transparent hover:bg-gray-200',
      ),
    },
    groupContainer: { className: 'flex' },
    group: {
      className: classNames(
        'flex-1',
        'border-l border-gray-300 pr-0.5 pl-0.5 pt-0 pb-0',
        'first:pl-0 first:border-l-0',
      ),
    },
  },
  checkbox: {
    root: {
      className: classNames(
        'cn-checkbox cursor-pointer inline-flex relative select-none align-bottom',
        'w-5 h-5',
      ),
    },
    input: {
      className: classNames(
        'absolute appearance-none top-0 left-0 size-full p-0 m-0 opacity-0 z-10 outline-none cursor-pointer',
      ),
    },
    box: ({ props, context }: any) => ({
      className: classNames(
        'flex items-center justify-center',
        'border w-5 h-5 text-gray-600 rounded',
        {
          'border-gray-100 bg-white': !context.checked,
          'border-blue-30 bg-blue-30': context.checked,
        },
        {
          'hover:border-blue-500 focus:outline-none focus:outline-offset-0': !props.disabled,
          'cursor-default opacity-60': props.disabled,
        },
      ),
    }),
    icon: 'w-4 h-4 text-white text-base',
  },
  datatable: {
    root: ({ props }: any) => ({
      className: classNames('cn-datatable space-y-2 relative', {
        'flex flex-col h-full': props.scrollable && props.scrollHeight === 'flex',
      }),
    }),
    loadingoverlay: {
      className: classNames(
        'fixed w-full h-full t-0 l-0 bg-gray-100/40',
        'transition duration-200',
        'absolute flex items-center justify-center z-2',
      ),
    },
    loadingicon: 'w-8 h-8',
    wrapper: ({ props }: any) => ({
      className: classNames({
        relative: props.scrollable,
        'flex flex-col grow h-full': props.scrollable && props.scrollHeight === 'flex',
      }),
    }),
    header: ({ props }: any) => ({
      className: classNames(
        'bg-slate-50 text-slate-700 border-gray-300 p-4',
        props.showGridlines ? 'border-x border-t border-b-0' : 'border-y border-x-0',
      ),
    }),
    table: 'w-full border-spacing-0',
    thead: ({ context }: any) => ({
      className: classNames('border border-blue-90', {
        'bg-slate-50 top-0 z-[1]': context.scrollable,
      }),
    }),
    tbody: ({ props, context }: any) => ({
      className: classNames({
        'sticky z-[1]': props.frozenRow && context.scrollable,
      }),
    }),
    tfoot: ({ context }: any) => ({
      className: classNames({
        'bg-slate-50 bottom-0 z-[1]': context.scrollable,
      }),
    }),
    footer: {
      className: classNames(
        'bg-slate-50 text-slate-700 border-t-0 border-b border-x-0 border-gray-300 font-bold p-4',
      ),
    },
    column: {
      headercell: ({ context, props }: any) => ({
        className: classNames(
          'text-sm text-nowrap font-semibold text-blue-50 bg-blue-160 border-0 border-b border-solid border-blue-90',
          'transition duration-200',
          context?.size === 'small'
            ? 'px-2.5 h-[34px]'
            : context?.size === 'large'
              ? 'p-5'
              : 'px-2.5 h-[50px]',
          {
            'sticky z-[1]': props.frozen || props.frozen === '',
            'border-x border-y text-gray-50 border-gray-120 bg-gray-140': context?.showGridlines,
            'overflow-hidden space-nowrap border-y relative bg-clip-padding': context.resizable,
          },
        ),
      }),
      headercontent: 'flex items-center justify-center',
      bodycell: ({ props, context }: any) => ({
        className: classNames(
          'cn-body-cell truncate text-center border-0 border-b border-solid border-gray-120',
          context?.size === 'small'
            ? 'px-2.5 h-[32px]'
            : context?.size === 'large'
              ? 'p-5'
              : 'px-2.5 h-[54px]',
          {
            'sticky bg-inherit': props && (props.frozen || props.frozen === ''),
            'border-x border-y': context.showGridlines,
          },
        ),
      }),
      footercell: ({ context }: any) => ({
        className: classNames(
          'text-left border-0 border-b border-solid border-gray-300 font-bold',
          'bg-slate-50 text-slate-700',
          'transition duration-200',
          context?.size === 'small' ? 'p-2' : context?.size === 'large' ? 'p-5' : 'p-4',
          {
            'border-x border-y': context.showGridlines,
          },
        ),
      }),
      sorticon: ({ context }: any) => ({
        className: classNames('ml-2', context.sorted ? 'text-blue-700' : 'text-slate-700'),
      }),
      sortbadge: {
        className: classNames(
          'flex items-center justify-center align-middle',
          'rounded-[50%] w-[1.143rem] leading-[1.143rem] ml-2',
          'text-blue-700 bg-blue-50',
        ),
      },
      columnfilter: 'inline-flex items-center ml-auto',
      filteroverlay: {
        className: classNames('bg-white text-gray-600 border-0 rounded-md min-w-[12.5rem]'),
      },
      filtermatchmodedropdown: {
        root: 'min-[0px]:flex mb-2',
      },
      filterrowitems: 'm-0 p-0 py-3 list-none ',
      filterrowitem: ({ context }: any) => ({
        className: classNames(
          'm-0 py-3 px-5 bg-transparent',
          'transition duration-200',
          context?.highlighted ? 'text-blue-700 bg-blue-100' : 'text-gray-600 bg-transparent',
        ),
      }),
      filteroperator: {
        className: classNames(
          'px-5 py-3 border-b border-solid border-gray-300 text-slate-700 bg-slate-50 rounded-t-md',
        ),
      },
      filteroperatordropdown: {
        root: 'min-[0px]:flex',
      },
      filterconstraint: 'p-5 border-b border-solid border-gray-300',
      filteraddrule: 'py-3 px-5',
      filteraddrulebutton: {
        root: 'justify-center w-full min-[0px]:text-sm',
        label: 'flex-auto grow-0',
        icon: 'mr-2',
      },
      filterremovebutton: {
        root: 'ml-2',
        label: 'grow-0',
      },
      filterbuttonbar: 'flex items-center justify-between p-5',
      filterclearbutton: {
        root: 'w-auto min-[0px]:text-sm border-blue-500 text-blue-500 px-4 py-3',
      },
      filterapplybutton: {
        root: 'w-auto min-[0px]:text-sm px-4 py-3',
      },
      filtermenubutton: ({ context }: any) => ({
        className: classNames(
          'inline-flex justify-center items-center cursor-pointer no-underline overflow-hidden relative ml-2',
          'w-8 h-8 rounded-[50%]',
          'transition duration-200',
          'hover:text-slate-700 hover:bg-gray-300/20', // Hover
          'focus:outline-0 focus:outline-offset-0',
          {
            'bg-blue-50 text-blue-700': context.active,
          },
        ),
      }),
      headerfilterclearbutton: ({ context }: any) => ({
        className: classNames(
          'inline-flex justify-center items-center cursor-pointer no-underline overflow-hidden relative',
          'text-left bg-transparent m-0 p-0 border-none select-none ml-2',
          {
            invisible: !context.hidden,
          },
        ),
      }),
      columnresizer:
        'block absolute top-0 right-0 m-0 w-2 h-full p-0 cursor-col-resize border border-transparent',
      rowreordericon: 'cursor-move',
      roweditorinitbutton: {
        className: classNames(
          'inline-flex items-center justify-center overflow-hidden relative',
          'text-left cursor-pointer select-none',
          'w-8 h-8 border-0 rounded-[50%]',
          'transition duration-200',
          'text-slate-700 border-transparent',
          'focus:outline-0 focus:outline-offset-0',
          'hover:text-slate-700 hover:bg-gray-300/20',
        ),
      },
      roweditorsavebutton: {
        className: classNames(
          'inline-flex items-center justify-center overflow-hidden relative',
          'text-left cursor-pointer select-none',
          'w-8 h-8 border-0 rounded-[50%]',
          'transition duration-200',
          'text-slate-700 border-transparent',
          'focus:outline-0 focus:outline-offset-0',
          'hover:text-slate-700 hover:bg-gray-300/20',
        ),
      },
      roweditorcancelbutton: {
        className: classNames(
          'inline-flex items-center justify-center overflow-hidden relative',
          'text-left cursor-pointer select-none',
          'w-8 h-8 border-0 rounded-[50%]',
          'transition duration-200',
          'text-slate-700 border-transparent',
          'focus:outline-0 focus:outline-offset-0',
          'hover:text-slate-700 hover:bg-gray-300/20',
        ),
      },
    },
    bodyrow: ({ context }: any) => ({
      className: classNames(
        context.selected ? 'bg-blue-150 text-blue-70' : 'bg-white text-gray-30',
        context.stripedRows
          ? context.index % 2 === 0
            ? 'bg-white text-gray-600'
            : 'bg-blue-50/50 text-gray-600'
          : '',
        'transition duration-200',
        'text-sm font-normal',
        {
          'cursor-pointer': context.selectable,
          'hover:bg-gray-150': context.selectable && !context.selected,
        },
      ),
    }),
    rowexpansion: 'bg-white text-gray-600',
    rowgroupheader: {
      className: classNames('sticky z-[1]', 'bg-white text-gray-600', 'transition duration-200'),
    },
    rowgroupfooter: {
      className: classNames('sticky z-[1]', 'bg-white text-gray-600', 'transition duration-200'),
    },
    rowgrouptoggler: {
      className: classNames(
        'text-left m-0 p-0 cursor-pointer select-none',
        'inline-flex items-center justify-center overflow-hidden relative',
        'w-8 h-8 text-gray-500 border-0 bg-transparent rounded-[50%]',
        'transition duration-200',
      ),
    },
    rowgrouptogglericon: 'inline-block w-4 h-4',
    resizehelper: 'absolute hidden w-px z-10 bg-blue-500',
  },
  confirmdialog: {
    content: {
      className: 'rounded-none',
    },
    footer: {
      className: 'rounded-none',
    },
  },
  dialog: {
    root: ({ state }: any) => ({
      className: classNames(
        'rounded-lg shadow-lg border-0',
        'max-h-[90%] transform scale-100',
        'm-0 w-[50vw]',
        {
          'transition-none transform-none !w-screen !h-screen !max-h-full !top-0 !left-0':
            state.maximized,
        },
      ),
    }),
    header: {
      className: classNames(
        'flex items-center justify-between shrink-0',
        'bg-white text-gray-800 border-t-0 rounded-tl-lg rounded-tr-lg p-9 pb-5',
      ),
    },
    headerTitle: 'text-2xl text-black',
    headerIcons: 'flex items-center',
    closeButton: {
      className: classNames(
        'flex items-center justify-center overflow-hidden relative',
        'w-8 h-8 text-black border-0 rounded-full mr-2 last:mr-0',
        'focus:outline-none focus:outline-offset-0',
      ),
    },
    closeButtonIcon: 'w-4 h-4 inline-block',
    content: ({ state }: any) => ({
      className: classNames(
        'overflow-y-auto',
        'bg-white text-gray-700 p-9 pt-0',
        'rounded-bl-lg rounded-br-lg',
        {
          grow: state.maximized,
        },
      ),
    }),
    footer: {
      className: classNames(
        'shrink-0 ',
        'border-t-0 bg-white text-gray-700 px-6 pb-6 text-right rounded-b-lg',
      ),
    },
    mask: ({ state }: any) => ({
      className: classNames('transition duration-200', { 'bg-black/40': state.containerVisible }),
    }),
  },
  dropdown: {
    root: ({ props }: any) => ({
      className: classNames(
        'w-full cursor-pointer inline-flex relative select-none',
        'bg-white border border-gray-110 transition-colors duration-200 ease-in-out rounded',
        'hover:border-gray-50 focus:outline-none focus:outline-offset-0',
        { 'opacity-60 select-none pointer-events-none cursor-default': props.disabled },
      ),
    }),
    input: ({ props }: any) => ({
      className: classNames(
        'cursor-pointer block flex flex-auto overflow-hidden overflow-ellipsis whitespace-nowrap relative',
        'bg-transparent border-0 font-normal',
        'py-[7px] px-2.5 transition duration-200 bg-transparent rounded appearance-none',
        'focus:outline-none focus:shadow-none',
        { 'pr-7': props.showClear },
      ),
    }),
    trigger: {
      className: classNames(
        'flex items-center justify-center shrink-0',
        'bg-transparent text-gray-60 w-[38px] rounded-tr-lg rounded-br-lg',
      ),
    },
    wrapper: {
      className: classNames(
        'max-h-[200px] overflow-auto',
        'bg-white text-gray-50 border-0 rounded shadow-lg',
      ),
    },
    list: 'py-2.5 list-none m-0',
    item: ({ context }: any) => ({
      className: classNames(
        'cursor-pointer font-normal overflow-hidden relative whitespace-nowrap',
        'm-0 p-2.5 border-0 transition-shadow duration-200 rounded-none',
        'text-gray-50 hover:bg-gray-150',
        'flex gap-1 items-center',
        {
          'bg-gray-150': context.focused,
          'opacity-60 select-none pointer-events-none cursor-default': context.disabled,
        },
      ),
    }),
    itemgroup: {
      className: classNames('m-0 p-3 text-gray-800 bg-white font-bold', 'cursor-auto'),
    },
  },
  inputtext: {
    root: ({ props, context }: any) => ({
      className: classNames(
        'w-full m-0',
        'text-gray-40 font-normal bg-white border transition-colors duration-200 appearance-none rounded',
        {
          'focus:outline-none focus:outline-offset-0 focus:border-gray-50 read-only:focus:border-gray-110':
            !context.disabled,
          'hover:border-gray-50 read-only:bg-gray-150 read-only:text-gray-60 read-only:hover:border-gray-110':
            !props.invalid && !context.disabled,
          'opacity-60 select-none pointer-events-none cursor-default': context.disabled,
          'border-gray-110 placeholder:text-gray-90': !props.invalid,
        },
        {
          'py-[7px] px-2.5': !props.size || typeof props.size === 'number',
        },
      ),
    }),
  },
  inputtextarea: {
    root: ({ context }: any) => ({
      className: classNames(
        'w-full m-0',
        'text-gray-40 placeholder:text-gray-90 bg-white p-2.5 font-normal border border-gray-110 transition-colors duration-200 appearance-none rounded',
        'hover:border-gray-50 focus:outline-none focus:outline-offset-0 focus:border-gray-50',
        { 'opacity-60 select-none pointer-events-none cursor-default': context.disabled },
      ),
    }),
  },
  paginator: {
    root: {
      className: classNames('flex items-center justify-center flex-wrap', 'bg-white border-0'),
    },
    pages: {
      className: classNames('mx-8'),
    },
    firstpagebutton: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex items-center justify-center user-none overflow-hidden leading-none',
        'border-0 text-gray-60  min-w-9 h-9 rounded-md',
        'transition duration-200',
        {
          'cursor-default pointer-events-none opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        },
      ),
    }),
    prevpagebutton: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex items-center justify-center user-none overflow-hidden leading-none',
        'border-0 text-gray-60 min-w-9 h-9 rounded-md',
        'transition duration-200',
        {
          'cursor-default pointer-events-none opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        },
      ),
    }),
    nextpagebutton: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex items-center justify-center user-none overflow-hidden leading-none',
        'border-0 text-gray-60 min-w-9 h-9 rounded-md',
        'transition duration-200',
        {
          'cursor-default pointer-events-none opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        },
      ),
    }),
    lastpagebutton: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex items-center justify-center user-none overflow-hidden leading-none',
        'border-0 text-gray-60 min-w-9 h-9 rounded-md',
        'transition duration-200',
        {
          'cursor-default pointer-events-none opacity-60': context.disabled,
          'focus:outline-none focus:outline-offset-0': !context.disabled, // Focus
        },
      ),
    }),
    pagebutton: ({ context }: any) => ({
      className: classNames(
        'relative inline-flex items-center justify-center user-none overflow-hidden leading-none',
        'border border-white text-gray-60 font-normal text-sm min-w-9 h-9 rounded-full',
        'transition duration-200',
        'focus:outline-none focus:outline-offset-0', // Focus
        {
          'bg-gray-60 border-gray-40 text-white': context.active,
        },
      ),
    }),
  },
  radiobutton: {
    root: {
      className: classNames(
        'cn-radio relative inline-flex cursor-pointer select-none align-bottom',
        'w-5 h-5',
      ),
    },
    input: {
      className: classNames(
        'absolute appearance-none top-0 left-0 size-full p-0 m-0 opacity-0 z-10 outline-none cursor-pointer',
      ),
    },
    box: ({ props }: any) => ({
      className: classNames(
        'flex justify-center items-center',
        'border w-5 h-5 text-gray-700 rounded-full transition duration-200 ease-in-out',
        {
          'border-gray-100 bg-white': !props.checked,
          'border-blue-30 bg-blue-30': props.checked,
        },
        {
          'hover:border-blue-500 focus:outline-none focus:outline-offset-0': !props.disabled,
          'cursor-default opacity-60': props.disabled,
        },
      ),
    }),
    icon: ({ props }: any) => ({
      className: classNames('transform rounded-full', 'block w-2.5 h-2.5 bg-white', {
        'backface-hidden scale-10 invisible': !props.checked,
        'transform scale-100 visible': props.checked,
      }),
    }),
  },
  selectbutton: {
    root: ({ props }: any) => ({
      className: classNames('flex flex-wrap gap-[2px]', {
        'opacity-60 select-none pointer-events-none cursor-default': props.disabled,
      }),
    }),
    button: ({ context }: any) => ({
      className: classNames(
        'inline-flex cursor-pointer select-none items-center align-bottom text-center overflow-hidden relative',
        'h-[30px] px-2.5 rounded',
        'transition duration-200 border',
        'focus:outline-none focus:outline-offset-0',
        {
          'bg-white border-gray-110 text-gray-90': !context.selected,
          'bg-gray-60 border-gray-60 text-white': context.selected,
          'opacity-60 select-none pointer-events-none cursor-default': context.disabled,
        },
      ),
    }),
    label: 'font-normal text-sm',
  },
})

export default primeCustomTheme
