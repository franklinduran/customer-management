import { useState, type ReactNode } from 'react'

interface CollapsibleProps {
  open: boolean
  children: ReactNode
}

export function Collapsible({ open, children }: Readonly<CollapsibleProps>) {
  const [mounted, setMounted] = useState(open)
  if (open && !mounted) setMounted(true)

  return (
    <div
      inert={!open}
      onTransitionEnd={(event) => {
        if (event.target === event.currentTarget && !open) setMounted(false)
      }}
      className={`grid transition-[grid-template-rows,opacity] duration-300 ease-out motion-reduce:transition-none ${
        open ? 'grid-rows-[1fr] opacity-100' : 'grid-rows-[0fr] opacity-0'
      }`}
    >
      <div className="min-h-0 overflow-hidden">{mounted && children}</div>
    </div>
  )
}
