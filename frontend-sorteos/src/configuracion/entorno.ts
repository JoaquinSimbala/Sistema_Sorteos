const URL_LOCAL_BACKEND = 'http://localhost:8080'
const URL_LOCAL_RENIEC = 'https://dniruc.apisperu.com/api/v1'

export const URL_API_BACKEND = (import.meta.env.VITE_API_URL ?? URL_LOCAL_BACKEND).trim()
export const URL_API_RENIEC = (import.meta.env.VITE_RENIEC_API_URL ?? URL_LOCAL_RENIEC).trim()
export const TOKEN_API_RENIEC = (import.meta.env.VITE_RENIEC_API_TOKEN ?? 'TOKEN_TEMPORAL').trim()