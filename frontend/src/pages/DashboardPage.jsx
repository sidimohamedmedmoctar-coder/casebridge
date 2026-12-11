import { useEffect, useState } from 'react'
import { Alert, Box, Card, CardContent, CircularProgress, Grid, Typography } from '@mui/material'
import api, { messageErreur } from '../api/client.js'
import PageTitre from '../components/PageTitre.jsx'
import { formatMontant } from '../constants.js'

export default function DashboardPage() {
  const [stats, setStats] = useState({
    totalDossiers: 0,
    dossiersContentieux: 0,
    montantTotalRecouvre: 0,
    dossiersClotures: 0,
  })
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api
      .get('/dashboard/stats')
      .then((reponse) =>
        setStats({
          totalDossiers: reponse.data.totalDossiers ?? reponse.data.nombreDossiers ?? 0,
          dossiersContentieux: reponse.data.dossiersContentieux ?? reponse.data.nombreContentieux ?? 0,
          montantTotalRecouvre: reponse.data.montantTotalRecouvre ?? reponse.data.montantRecouvre ?? 0,
          dossiersClotures: reponse.data.dossiersClotures ?? reponse.data.nombreClotures ?? 0,
        }),
      )
      .catch((err) => setErreur(messageErreur(err)))
      .finally(() => setChargement(false))
  }, [])

  const cartes = [
    { titre: 'Dossiers totaux', valeur: stats.totalDossiers, icone: '📁' },
    { titre: 'Dossiers en contentieux', valeur: stats.dossiersContentieux, icone: '⚖️' },
    { titre: 'Montant total recouvré', valeur: formatMontant(stats.montantTotalRecouvre), icone: '💰' },
    { titre: 'Dossiers clôturés', valeur: stats.dossiersClotures, icone: '✅' },
  ]

  return (
    <>
      <PageTitre
        titre="Tableau de bord Admin"
        sousTitre="Synthèse des dossiers et des performances de recouvrement."
      />
      {erreur && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {erreur}
        </Alert>
      )}
      {chargement ? (
        <Box sx={{ display: 'grid', placeItems: 'center', py: 8 }}>
          <CircularProgress />
        </Box>
      ) : (
        <Grid container spacing={2}>
          {cartes.map((carte) => (
            <Grid key={carte.titre} size={{ xs: 12, sm: 6, md: 3 }}>
              <Card variant="outlined" sx={{ height: '100%' }}>
                <CardContent>
                  <Typography sx={{ fontSize: 30, mb: 1 }} aria-hidden="true">
                    {carte.icone}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {carte.titre}
                  </Typography>
                  <Typography variant="h5" sx={{ mt: 0.5, fontWeight: 800 }}>
                    {carte.valeur}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </>
  )
}
