import { useEffect, useRef, useState } from 'react'
import { classNames } from 'primereact/utils'
import { useTranslation } from 'react-i18next'
import { useAiAssistantStore } from '@/store/useAiAssistantStore'
import { useAuthStore } from '@/store/useAuthStore'
import aiAssistantService from '@/core/services/aiAssistant.service'

export default function AiAssistantPanel() {
  const { t } = useTranslation('component/AiAssistantPanel')
  const { isOpen, messages, isLoading, close, addMessage, setLoading } = useAiAssistantStore()
  const { user } = useAuthStore()
  const [input, setInput] = useState('')
  const messagesEndRef = useRef<HTMLDivElement>(null)
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    if (isOpen) {
      setTimeout(() => inputRef.current?.focus(), 300)
    }
  }, [isOpen])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, isLoading])

  const handleSend = async (text?: string) => {
    const message = (text ?? input).trim()
    if (!message || isLoading) return

    setInput('')
    addMessage({ role: 'user', content: message })
    setLoading(true)

    try {
      const userContext = user
        ? {
            frgnAcctYn: user.frgnAcctYn,
            excelReqProcCd: user.excelReqProcCd,
            custNm: user.custNm,
            useLangCd: user.useLangCd,
            natnCd: user.natnCd,
            spcmPickupMethodCd: user.spcmPickupMethodCd,
          }
        : undefined
      const res = await aiAssistantService.chat({ message, history: messages, userContext })
      addMessage({ role: 'assistant', content: res.data.answer })
    } catch {
      addMessage({
        role: 'assistant',
        content: t('errorMessage'),
      })
    } finally {
      setLoading(false)
    }
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSend()
    }
  }

  return (
    <div
      className={classNames(
        'fixed right-0 top-0 z-40 flex h-full w-[440px] flex-col bg-white shadow-[-4px_0_24px_rgba(0,0,0,0.12)] transition-transform duration-300',
        isOpen ? 'translate-x-0' : 'translate-x-full',
      )}
    >
      {/* 헤더 */}
      <div className='flex items-center justify-between border-b border-gray-110 px-5 py-4'>
        <div className='flex items-center gap-2'>
          <span className='flex h-8 w-8 items-center justify-center rounded-full bg-[#00609F]'>
            <i className='pi pi-comment text-[14px] text-white' />
          </span>
          <div>
            <p className='text-[15px] font-semibold text-gray-800'>{t('title')}</p>
            <p className='text-[11px] text-gray-400'>{t('subtitle')}</p>
          </div>
        </div>
        <button
          className='flex h-8 w-8 items-center justify-center rounded-full hover:bg-gray-100'
          type='button'
          onClick={close}
        >
          <i className='pi pi-times text-[14px] text-gray-500' />
        </button>
      </div>

      {/* 메시지 영역 */}
      <div className='flex-1 overflow-y-auto px-4 py-4'>
        {messages.length === 0 ? (
          <div className='flex h-full flex-col items-center justify-center gap-4'>
            <div className='flex h-16 w-16 items-center justify-center rounded-full bg-blue-50'>
              <i className='pi pi-comment text-[28px] text-[#00609F]' />
            </div>
            <p className='text-center text-[13px] text-gray-400'>
              {user ? (
                <>
                  <span className='text-[14px] font-semibold text-gray-600'>
                    {user.custNm} {user.loginNm}
                    {t('greeting.suffix')}
                  </span>
                  <br />
                  <span>{t('greeting.guide')}</span>
                </>
              ) : (
                t('emptyGuide')
                  .split('\n')
                  .map((line, i) => (
                    <span key={i}>
                      {line}
                      {i === 0 && <br />}
                    </span>
                  ))
              )}
            </p>
            <div className='mt-2 flex w-full flex-col gap-2'>
              {(t('suggestions', { returnObjects: true }) as string[]).map((msg) => (
                <button
                  key={msg}
                  className='rounded-lg border border-gray-200 px-4 py-2.5 text-left text-[13px] text-gray-600 hover:bg-gray-50'
                  type='button'
                  onClick={() => handleSend(msg)}
                >
                  {msg}
                </button>
              ))}
            </div>
          </div>
        ) : (
          <div className='flex flex-col gap-3'>
            {messages.map((msg, idx) => (
              <div
                key={idx}
                className={classNames(
                  'flex',
                  msg.role === 'user' ? 'justify-end' : 'justify-start',
                )}
              >
                {msg.role === 'assistant' && (
                  <span className='mr-2 mt-1 flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full bg-[#00609F]'>
                    <i className='pi pi-comment text-[10px] text-white' />
                  </span>
                )}
                <div
                  className={classNames(
                    'max-w-[78%] rounded-2xl px-4 py-2.5 text-[13px] leading-relaxed',
                    msg.role === 'user'
                      ? 'rounded-tr-sm bg-[#00609F] text-white'
                      : 'rounded-tl-sm bg-gray-100 text-gray-800',
                  )}
                >
                  {msg.content}
                </div>
              </div>
            ))}
            {isLoading && (
              <div className='flex justify-start'>
                <span className='mr-2 mt-1 flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full bg-[#00609F]'>
                  <i className='pi pi-comment text-[10px] text-white' />
                </span>
                <div className='flex items-center gap-1 rounded-2xl rounded-tl-sm bg-gray-100 px-4 py-3'>
                  <span className='h-2 w-2 animate-bounce rounded-full bg-gray-400 [animation-delay:0ms]' />
                  <span className='h-2 w-2 animate-bounce rounded-full bg-gray-400 [animation-delay:150ms]' />
                  <span className='h-2 w-2 animate-bounce rounded-full bg-gray-400 [animation-delay:300ms]' />
                </div>
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>
        )}
      </div>

      {/* 입력 영역 */}
      <div className='border-t border-gray-110 px-4 py-3'>
        <div className='flex items-center gap-2 rounded-full border border-gray-200 bg-gray-50 px-4 py-2'>
          <input
            ref={inputRef}
            className='flex-1 bg-transparent text-[13px] text-white outline-none placeholder:text-gray-300'
            disabled={isLoading}
            maxLength={500}
            placeholder={t('placeholder')}
            type='text'
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={handleKeyDown}
          />
          <button
            className={classNames(
              'flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-full transition-colors',
              input.trim() && !isLoading
                ? 'bg-[#00609F] text-white hover:bg-[#004f82]'
                : 'bg-gray-200 text-gray-400',
            )}
            disabled={!input.trim() || isLoading}
            type='button'
            onClick={() => handleSend()}
          >
            <i className='pi pi-send text-[12px]' />
          </button>
        </div>
        <p className='mt-1.5 text-center text-[11px] text-gray-300'>{t('disclaimer')}</p>
      </div>
    </div>
  )
}
