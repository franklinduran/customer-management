import { useState } from 'react'
import { useCustomerPage } from './useCustomerPage'
import { useDebouncedValue } from './useDebouncedValue'

export function useCustomerBrowser(pageSize: number) {
  const [search, setSearch] = useState('')
  const query = useDebouncedValue(search.trim())

  const [position, setPosition] = useState({ search: '', page: 0 })
  const page = position.search === query ? position.page : 0
  const setPage = (newPage: number) => setPosition({ search: query, page: newPage })

  const [reloadToken, setReloadToken] = useState(0)
  const reload = () => setReloadToken((token) => token + 1)

  const { result, loading } = useCustomerPage(query, page, pageSize, reloadToken)

  return {
    search,
    setSearch,
    query,
    setPage,
    result,
    loading,
    searching: loading || search.trim() !== query,
    reload,
  }
}
