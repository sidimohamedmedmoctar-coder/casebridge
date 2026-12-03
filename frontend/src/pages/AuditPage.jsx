import { useEffect, useState } from 'react'
import {
  Alert,
  Button,
  Chip,
  MenuItem,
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
import { ACTIONS_AUDIT, ENTITES_AUDIT, formatDateHeure } from '../constants.js'

/** US-02 : journal d'audit consulté par l'Administrateur (qui a fait quoi, et quand). */
export default function AuditPage() {
  const [evenements, setEvenements] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [recherche, setRecherche] = useState('')
  const [action, setAction] = useState('')

  // Incrémenter `version` relance le chargement du journal
  const [version, setVersion] = useState(0)
  const actualiser = () => {
    setChargement(true)
    setErreur('')
    setVersion((v) => v + 1)
  }

  useEffect(() => {
    api
      .get('/audit')
      .then((reponse) => setEvenements(reponse.data))
      .catch((err) => setErreur(messageErreur(err)))
      .finally(() => setChargement(false))
  }, [version])

  const terme = recherche.trim().toLowerCase()
  const evenementsAffiches = evenements.filter(
    (e) =>
      (!action || e.action === action) &&
      (!terme ||
        e.utilisateurNom.toLowerCase().includes(terme) ||
        (e.utilisateurEmail ?? '').toLowerCase().includes(terme) ||
        (e.details ?? '').toLowerCase().includes(terme)),
  )

  return (
    <>
      <PageTitre
        titre="Journal d'audit"
        sousTitre="Les 300 dernières actions enregistrées : connexions, créations et modifications."
        actions={
          <Button variant="outlined" onClick={actualiser} disabled={chargement}>
            Actualiser
          </Button>
        }
      />
      {erreur && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {erreur}
        </Alert>
      )}

      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ mb: 2 }}>
        <TextField
          label="Rechercher (utilisateur, détails)"
          value={recherche}
          onChange={(e) => setRecherche(e.target.value)}
          size="small"
          sx={{ width: { xs: '100%', sm: 320 }, bgcolor: 'background.paper' }}
        />
        <TextField
          select
          label="Action"
          value={action}
          onChange={(e) => setAction(e.target.value)}
          size="small"
          slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
          sx={{ width: { xs: '100%', sm: 260 }, bgcolor: 'background.paper' }}
        >
          <MenuItem value="">Toutes les actions</MenuItem>
          {Object.entries(ACTIONS_AUDIT).map(([code, libelle]) => (
            <MenuItem key={code} value={code}>
              {libelle}
            </MenuItem>
          ))}
        </TextField>
      </Stack>

      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Date et heure</TableCell>
              <TableCell>Utilisateur</TableCell>
              <TableCell>Action</TableCell>
              <TableCell>Objet</TableCell>
              <TableCell>Détails</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {evenementsAffiches.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} sx={{ color: 'text.secondary', py: 4, textAlign: 'center' }}>
                  {chargement ? 'Chargement…' : 'Aucune action ne correspond aux filtres.'}
                </TableCell>
              </TableRow>
            )}
            {evenementsAffiches.map((e) => (
              <TableRow key={e.id} hover>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>{formatDateHeure(e.dateAction)}</TableCell>
                <TableCell>
                  <Typography variant="body2" sx={{ fontWeight: 600 }}>
                    {e.utilisateurNom}
                  </Typography>
                  {e.utilisateurEmail && (
                    <Typography variant="caption" color="text.secondary">
                      {e.utilisateurEmail}
                    </Typography>
                  )}
                </TableCell>
                <TableCell>
                  <Chip size="small" variant="outlined" label={ACTIONS_AUDIT[e.action] ?? e.action} />
                </TableCell>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>
                  {ENTITES_AUDIT[e.entite] ?? e.entite}
                  {e.entiteId ? ` n° ${e.entiteId}` : ''}
                </TableCell>
                <TableCell>{e.details || '—'}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </>
  )
}
