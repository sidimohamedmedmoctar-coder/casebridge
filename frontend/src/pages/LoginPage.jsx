import { useState } from 'react'
import { Navigate } from 'react-router-dom'
import { Alert, Box, Button, Card, CardContent, Stack, TextField, Typography } from '@mui/material'
import { messageErreur } from '../api/client.js'
import { useAuth } from '../auth/useAuth.js'
import { accueilPour } from '../constants.js'

export default function LoginPage() {
  const { utilisateur, chargement, connecter } = useAuth()
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState('')
  const [envoi, setEnvoi] = useState(false)

  // Déjà connecté (ou connexion réussie) : on va directement à la page d'accueil du rôle
  if (!chargement && utilisateur) {
    return <Navigate to={accueilPour(utilisateur.role)} replace />
  }

  const soumettre = async (event) => {
    event.preventDefault()
    setErreur('')
    setEnvoi(true)
    try {
      await connecter(email.trim(), motDePasse)
    } catch (err) {
      setErreur(messageErreur(err))
      setEnvoi(false)
    }
  }

  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1.1fr 1fr' } }}>
      <Box
        sx={{
          display: { xs: 'none', md: 'flex' },
          flexDirection: 'column',
          justifyContent: 'center',
          px: 8,
          color: 'common.white',
          background: 'linear-gradient(140deg, #1f3a5f 0%, #142a47 55%, #00695c 130%)',
        }}
      >
        <Typography variant="h3" sx={{ fontWeight: 800, mb: 2 }}>
          CaseBridge
        </Typography>
        <Typography variant="h6" sx={{ fontWeight: 400, opacity: 0.9, maxWidth: 480, mb: 4 }}>
          Gestion du recouvrement contentieux : du premier impayé jusqu'à la clôture du dossier.
        </Typography>
        <Stack spacing={1.2} sx={{ opacity: 0.85 }}>
          <Typography variant="body2">• Suivi des dossiers clients et de leurs garanties</Typography>
          <Typography variant="body2">• Phase amiable, puis transfert aux cabinets d'avocats</Typography>
          <Typography variant="body2">• Accès selon le rôle et traçabilité de chaque action</Typography>
        </Stack>
      </Box>

      <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', p: 3 }}>
        <Card variant="outlined" sx={{ width: '100%', maxWidth: 420 }}>
          <CardContent sx={{ p: 4 }}>
            <Typography variant="h5" component="h1" sx={{ fontWeight: 700, mb: 0.5 }}>
              Connexion
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              Accédez à votre espace CaseBridge.
            </Typography>
            {erreur && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {erreur}
              </Alert>
            )}
            <Box component="form" onSubmit={soumettre} noValidate>
              <Stack spacing={2}>
                <TextField
                  label="Adresse email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="username"
                  autoFocus
                  required
                  fullWidth
                />
                <TextField
                  label="Mot de passe"
                  type="password"
                  value={motDePasse}
                  onChange={(e) => setMotDePasse(e.target.value)}
                  autoComplete="current-password"
                  required
                  fullWidth
                />
                <Button type="submit" variant="contained" size="large" disabled={envoi} fullWidth>
                  {envoi ? 'Connexion…' : 'Se connecter'}
                </Button>
              </Stack>
            </Box>
          </CardContent>
        </Card>
      </Box>
    </Box>
  )
}
