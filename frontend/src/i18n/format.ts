const dateFormat = new Intl.DateTimeFormat('es-DO', { dateStyle: 'long' })

export const formatDate = (iso: string) => dateFormat.format(new Date(iso))
