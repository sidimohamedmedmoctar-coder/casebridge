import { useEffect, useState } from 'react'
import { Link as RouterLink } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Link,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material'
import api, { messageErreur } from '../api/client.js'
import PageTitre from '../components/PageTitre.jsx'
import { formatDate, formatDateHeure, formatMontant, somme } from '../constants.js'

function Indicateur({ libelle, valeur }) {
  return (
    <Card variant="outlined" sx={{ flex: 1 }}>
      <CardContent>
        <Typography variant="body2" color="text.secondary">
          {libelle}
        </Typography>
        <Typography variant="h6" sx={{ fontWeight: 700 }}>
          {valeur}
        </Typography>
      </CardContent>
    </Card>
  )
}

/** US-12 : file des paiements saisis par les agents, que le Contrôleur financier valide ou refuse. */
export default function PaiementsPage() {
  const [paiements, setPaiements] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [succes, setSucces] = useState('')
  const [validation, setValidation] = useState(null)
  const [refus, setRefus] = useState(null)
  const [erreurFormulaire, setErreurFormulaire] = useState('')
  const [envoi, setEnvoi] = useState(false)

  // Incrémenter `version` relance le chargement de la file (après une validation ou un refus)
  const [version, setVersion] = useState(0)
  const recharger = () => setVersion((v) => v + 1)

  useEffect(() => {
    api
      .get('/paiements/en-attente')
      .then((reponse) => setPaiements(reponse.data))
      .catch((err) => setErreur(messageErreur(err)))
      .finally(() => setChargement(false))
  }, [version])

  const fermer = () => {
    setValidation(null)
    setRefus(null)
    setErreurFormulaire('')
  }

  const valider = async () => {
    setEnvoi(true)
    setErreurFormulaire('')
    try {
      const reponse = await api.put(`/paiements/${validation.id}/validation`)
      setSucces(
        `Paiement de ${formatMontant(reponse.data.montant)} validé. Reste à recouvrer du dossier ${
          reponse.data.numeroDossier
        } : ${formatMontant(reponse.data.resteARecouvrer)}.`,
      )
      fermer()
      recharger()
    } catch (err) {
      setErreurFormulaire(messageErreur(err))
    } finally {
      setEnvoi(false)
    }
  }

  const refuser = async (event) => {
    event.preventDefault()
    setEnvoi(true)
    setErreurFormulaire('')
    try {
      await api.post(`/paiements/${refus.paiement.id}/refus`, { motif: refus.motif.trim() || null })
      setSucces(
        `Paiement de ${formatMontant(refus.paiement.montant)} refusé (dossier ${refus.paiement.numeroDossier}). L'agent peut saisir le bon montant.`,
      )
      fermer()
      recharger()
    } catch (err) {
      setErreurFormulaire(messageErreur(err))
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <>
      <PageTitre
        titre="Paiements à valider"
        sousTitre="Principe des 4 yeux : un paiement saisi par un agent ne diminue le reste à recouvrer qu'après votre validation."
      />
      {erreur && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {erreur}
        </Alert>
      )}
      {succes && (
        <Alert severity="success" sx={{ mb: 2 }} onClose={() => setSucces('')}>
          {succes}
        </Alert>
      )}

      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ mb: 3 }}>
        <Indicateur libelle="Paiements en attente" valeur={paiements.length} />
        <Indicateur libelle="Montant en attente" valeur={formatMontant(somme(paiements, 'montant'))} />
      </Stack>

      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Saisi le</TableCell>
              <TableCell>Dossier</TableCell>
              <TableCell>Client</TableCell>
              <TableCell>Payé le</TableCell>
              <TableCell align="right">Montant</TableCell>
              <TableCell>Saisi par</TableCell>
              <TableCell align="right">Reste à recouvrer</TableCell>
              <TableCell align="right">Contrôle</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {paiements.length === 0 && (
              <TableRow>
                <TableCell colSpan={8} sx={{ color: 'text.secondary', py: 4, textAlign: 'center' }}>
                  {chargement ? 'Chargement…' : 'Aucun paiement en attente de validation.'}
                </TableCell>
              </TableRow>
            )}
            {paiements.map((p) => (
              <TableRow key={p.id} hover>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>{formatDateHeure(p.dateSaisie)}</TableCell>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>
                  <Link component={RouterLink} to={`/dossiers/${p.dossierId}`} sx={{ fontWeight: 700 }}>
                    {p.numeroDossier}
                  </Link>
                </TableCell>
                <TableCell>{p.clientNom}</TableCell>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>{formatDate(p.datePaiement)}</TableCell>
                <TableCell align="right" sx={{ whiteSpace: 'nowrap', fontWeight: 700 }}>
                  {formatMontant(p.montant)}
                </TableCell>
                <TableCell>{p.saisiParNom}</TableCell>
                <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                  {formatMontant(p.resteARecouvrer)}
                </TableCell>
                <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                  <Button size="small" variant="contained" onClick={() => setValidation(p)} sx={{ mr: 1 }}>
                    Valider
                  </Button>
                  <Button size="small" color="error" onClick={() => setRefus({ paiement: p, motif: '' })}>
                    Refuser
                  </Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={Boolean(validation)} onClose={fermer} fullWidth maxWidth="sm">
        {validation && (
          <>
            <DialogTitle>Valider ce paiement ?</DialogTitle>
            <DialogContent>
              <Stack spacing={2} sx={{ pt: 1 }}>
                {erreurFormulaire && <Alert severity="error">{erreurFormulaire}</Alert>}
                <Typography variant="body2">
                  Dossier <strong>{validation.numeroDossier}</strong> ({validation.clientNom}) : paiement de{' '}
                  <strong>{formatMontant(validation.montant)}</strong> reçu le {formatDate(validation.datePaiement)},
                  saisi par {validation.saisiParNom}.
                </Typography>
                <Typography variant="body2">
                  Après validation, le reste à recouvrer passera de {formatMontant(validation.resteARecouvrer)} à{' '}
                  <strong>
                    {formatMontant(Number(validation.resteARecouvrer) - Number(validation.montant))}
                  </strong>
                  .
                </Typography>
              </Stack>
            </DialogContent>
            <DialogActions sx={{ px: 3, pb: 2 }}>
              <Button onClick={fermer}>Annuler</Button>
              <Button variant="contained" onClick={valider} disabled={envoi}>
                Valider le paiement
              </Button>
            </DialogActions>
          </>
        )}
      </Dialog>

      <Dialog open={Boolean(refus)} onClose={fermer} fullWidth maxWidth="sm">
        {refus && (
          <form onSubmit={refuser} noValidate>
            <DialogTitle>Refuser ce paiement</DialogTitle>
            <DialogContent>
              <Stack spacing={2} sx={{ pt: 1 }}>
                {erreurFormulaire && <Alert severity="error">{erreurFormulaire}</Alert>}
                <Typography variant="body2">
                  Dossier <strong>{refus.paiement.numeroDossier}</strong> : {formatMontant(refus.paiement.montant)}{' '}
                  saisis par {refus.paiement.saisiParNom}.
                </Typography>
                <TextField
                  label="Motif du refus"
                  value={refus.motif}
                  onChange={(e) => setRefus((r) => ({ ...r, motif: e.target.value }))}
                  required
                  autoFocus
                  multiline
                  minRows={2}
                  helperText="Ex. : montant différent du relevé bancaire, paiement introuvable…"
                />
                <Box sx={{ color: 'text.secondary', typography: 'body2' }}>
                  Le paiement est retiré du dossier sans modifier le solde. Le refus et son motif restent dans le
                  journal d'audit.
                </Box>
              </Stack>
            </DialogContent>
            <DialogActions sx={{ px: 3, pb: 2 }}>
              <Button onClick={fermer}>Annuler</Button>
              <Button type="submit" variant="contained" color="error" disabled={envoi}>
                Refuser le paiement
              </Button>
            </DialogActions>
          </form>
        )}
      </Dialog>
    </>
  )
}
