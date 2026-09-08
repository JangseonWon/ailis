import { usePageDraftStore } from '@store/usePageDraftStore'
import { useCallback, useMemo } from 'react'
import { useLocation, useParams } from 'react-router-dom'

export type PageNavigationMode = 'history-tab' | 'menu' | 'direct'

export interface PageDraftContext {
  pathname: string
  params: Record<string, string | undefined>
  navigationMode: PageNavigationMode
}

interface BuildDraftKeyParams {
  pathname: string
  params?: Record<string, string | undefined>
  scope?: string
}

interface UsePageDraftOptions {
  version: number
  scope?: string
  maxAgeMs?: number
  shouldRestore?: (context: PageDraftContext) => boolean
}

const normalizeParams = (params?: Record<string, string | undefined>) => {
  return Object.entries(params ?? {})
    .filter(([, value]) => value !== undefined && value !== '')
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([key, value]) => `${key}:${value}`)
}

export const buildPageDraftKey = ({
  pathname,
  params,
  scope,
}: BuildDraftKeyParams) => {
  const normalizedParams = normalizeParams(params)
  return ['page-draft', scope ?? pathname, ...normalizedParams].join('|')
}

export const getNavigationMode = (state: unknown): PageNavigationMode => {
  const navigationMode =
    typeof state === 'object' && state !== null && 'navigationMode' in state
      ? (state as { navigationMode?: string }).navigationMode
      : undefined

  if (navigationMode === 'history-tab' || navigationMode === 'menu') {
    return navigationMode
  }

  return 'direct'
}

export const usePageDraft = <T,>({
  version,
  scope,
  maxAgeMs,
  shouldRestore,
}: UsePageDraftOptions) => {
  const location = useLocation()
  const params = useParams()
  const saveDraftStore = usePageDraftStore(state => state.saveDraft)
  const loadDraftStore = usePageDraftStore(state => state.loadDraft)
  const clearDraftStore = usePageDraftStore(state => state.clearDraft)

  const navigationMode = useMemo(
    () => getNavigationMode(location.state),
    [location.state]
  )

  const context = useMemo<PageDraftContext>(
    () => ({
      pathname: location.pathname,
      params,
      navigationMode,
    }),
    [location.pathname, navigationMode, params]
  )

  const draftKey = useMemo(
    () =>
      buildPageDraftKey({
        pathname: location.pathname,
        params,
        scope,
      }),
    [location.pathname, params, scope]
  )

  const canRestore = shouldRestore
    ? shouldRestore(context)
    : navigationMode === 'history-tab'

  const getDraft = useCallback((): T | null => {
    if (!canRestore) {
      return null
    }

    const draft = loadDraftStore<T>(draftKey)
    if (!draft) {
      return null
    }

    if (draft.version !== version) {
      return null
    }

    if (maxAgeMs && Date.now() - draft.updatedAt > maxAgeMs) {
      return null
    }

    return draft.data
  }, [canRestore, draftKey, loadDraftStore, maxAgeMs, version])

  const saveDraft = useCallback(
    (data: T) => {
      saveDraftStore(draftKey, {
        version,
        updatedAt: Date.now(),
        data,
      })
    },
    [draftKey, saveDraftStore, version]
  )

  const clearDraft = useCallback(() => {
    clearDraftStore(draftKey)
  }, [clearDraftStore, draftKey])

  return {
    draftKey,
    navigationMode,
    canRestore,
    getDraft,
    saveDraft,
    clearDraft,
  }
}
