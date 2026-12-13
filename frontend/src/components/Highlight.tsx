import { splitMatches } from './splitMatches'

export function Highlight({ text, query }: Readonly<{ text: string; query: string }>) {
  return splitMatches(text, query).map((part) =>
    part.match ? (
      <mark key={part.start} className="rounded-sm bg-amber-100 text-inherit">{part.text}</mark>
    ) : (
      <span key={part.start}>{part.text}</span>
    ),
  )
}
