import type { ReactNode } from 'react'

export function FormCard({ title, children }: Readonly<{ title: string; children: ReactNode }>) {
  return (
    <section className="overflow-hidden rounded-xl bg-white shadow-md ring-1 ring-indigo-200">
      <h3 className="border-b border-indigo-100 bg-indigo-50/70 px-5 py-3.5 text-sm font-semibold text-indigo-950 sm:px-6">
        {title}
      </h3>
      <div className="p-5 sm:p-6">{children}</div>
    </section>
  )
}
