import axios from 'axios'

export const CLE_TOKEN = 'casebridge.token'

/** Client HTTP de l'API : ajoute le jeton JWT à chaque requête. */
const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(CLE_TOKEN)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Jeton expiré ou invalide : retour à la page de connexion
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const estConnexion = error.config?.url?.includes('/auth/login')
    if (error.response?.status === 401 && !estConnexion) {
      localStorage.removeItem(CLE_TOKEN)
      if (window.location.pathname !== '/login') {
        window.location.assign('/login')
      }
    }
    return Promise.reject(error)
  },
)

/** Message lisible à partir d'une erreur renvoyée par l'API. */
export function messageErreur(error) {
  const data = error.response?.data
  if (data?.erreurs) {
    return Object.values(data.erreurs).join(' · ')
  }
  if (data?.message) {
    return data.message
  }
  if (error.response?.status === 403) {
    return "Vous n'avez pas les droits pour cette action."
  }
  if (!error.response) {
    return 'Serveur injoignable : vérifiez que le backend est démarré.'
  }
  return 'Une erreur est survenue.'
}

export default api
