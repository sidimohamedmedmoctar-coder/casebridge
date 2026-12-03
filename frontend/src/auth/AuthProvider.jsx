import { useCallback, useEffect, useMemo, useState } from 'react'
import api, { CLE_TOKEN } from '../api/client.js'
import { AuthContext } from './context.js'

export function AuthProvider({ children }) {
  const [utilisateur, setUtilisateur] = useState(null)
  // S'il reste un jeton d'une session précédente, on vérifie qu'il est encore valable
  const [chargement, setChargement] = useState(() => Boolean(localStorage.getItem(CLE_TOKEN)))

  useEffect(() => {
    if (!localStorage.getItem(CLE_TOKEN)) {
      return
    }
    api
      .get('/auth/me')
      .then((res) => setUtilisateur(res.data))
      .catch(() => localStorage.removeItem(CLE_TOKEN))
      .finally(() => setChargement(false))
  }, [])

  const connecter = useCallback(async (email, motDePasse) => {
    const res = await api.post('/auth/login', { email, motDePasse })
    localStorage.setItem(CLE_TOKEN, res.data.token)
    setUtilisateur(res.data.utilisateur)
    return res.data.utilisateur
  }, [])

  const deconnecter = useCallback(() => {
    localStorage.removeItem(CLE_TOKEN)
    setUtilisateur(null)
  }, [])

  const valeur = useMemo(
    () => ({ utilisateur, chargement, connecter, deconnecter }),
    [utilisateur, chargement, connecter, deconnecter],
  )

  return <AuthContext.Provider value={valeur}>{children}</AuthContext.Provider>
}
