export interface TextPart {
  text: string
  match: boolean
  start: number
}

const escapeRegExp = (value: string) => value.replaceAll(/[.*+?^${}()|[\]\\]/g, String.raw`\$&`)

export function splitMatches(text: string, query: string): TextPart[] {
  const needle = query.trim()
  if (!needle || !text) return text ? [{ text, match: false, start: 0 }] : []

  const pattern = new RegExp(`(${escapeRegExp(needle)})`, 'gi')
  let start = 0
  return text
    .split(pattern)
    .filter(Boolean)
    .map((part) => {
      const textPart = { text: part, match: part.toLowerCase() === needle.toLowerCase(), start }
      start += part.length
      return textPart
    })
}
