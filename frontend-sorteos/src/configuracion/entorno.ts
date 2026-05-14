const URL_LOCAL_BACKEND = 'http://localhost:8080'

export const URL_API_BACKEND = (import.meta.env.VITE_API_URL ?? URL_LOCAL_BACKEND).trim()