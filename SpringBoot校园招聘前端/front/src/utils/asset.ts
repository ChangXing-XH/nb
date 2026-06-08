export const resolveAssetUrl = (url?: string) => {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  if (!url.startsWith('/')) return url
  if (import.meta.env.DEV) {
    return `http://localhost:8080${url}`
  }
  return url
}
