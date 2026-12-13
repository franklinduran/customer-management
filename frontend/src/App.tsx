import { messages } from './i18n/messages'
import { CustomersPage } from './pages/CustomersPage'

export function App() {
  return (
    <>
      <header className="border-b border-zinc-200 bg-white">
        <div className="mx-auto flex h-14 max-w-4xl items-center gap-3 px-4 sm:px-6">
          <span aria-hidden="true" className="grid size-7 place-items-center rounded-lg bg-indigo-600 shadow-sm">
            <span className="size-3 rounded-full border-2 border-white" />
          </span>
          <span className="text-sm font-semibold tracking-tight">{messages.app.brand}</span>
          <span className="h-4 w-px bg-zinc-200" aria-hidden="true" />
          <span className="text-sm text-zinc-500">{messages.app.subtitle}</span>
        </div>
      </header>
      <main className="mx-auto max-w-4xl px-4 py-8 sm:px-6 sm:py-10">
        <CustomersPage />
      </main>
    </>
  )
}
