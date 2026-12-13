import { useEffect, useState } from 'react'
import { customersApi } from '../api/customersApi'
import type { Customer, Page, Result } from '../api/types'

interface LoadedPage {
  key: string
  result: Result<Page<Customer>>
}

export function useCustomerPage(search: string, page: number, pageSize: number, reloadToken: number) {
  const [loaded, setLoaded] = useState<LoadedPage | null>(null)
  const key = JSON.stringify([search, page, pageSize, reloadToken])

  useEffect(() => {
    const controller = new AbortController()
    customersApi.list(search, page, pageSize, controller.signal).then((result) => {
      if (!controller.signal.aborted) setLoaded({ key, result })
    })
    return () => controller.abort()
  }, [key, search, page, pageSize])

  return { result: loaded?.result ?? null, loading: loaded?.key !== key }
}
