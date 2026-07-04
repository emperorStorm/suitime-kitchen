export function formatDateKey(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function monthDays(date = new Date()) {
  const first = new Date(date.getFullYear(), date.getMonth(), 1)
  const total = new Date(date.getFullYear(), date.getMonth() + 1, 0).getDate()
  const prefix = Array.from({ length: first.getDay() }, () => null)
  const days = Array.from({ length: total }, (_, index) => {
    const value = new Date(date.getFullYear(), date.getMonth(), index + 1)
    return { day: index + 1, date: formatDateKey(value) }
  })
  return prefix.concat(days)
}
