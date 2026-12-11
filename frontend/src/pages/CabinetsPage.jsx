import { useEffect, useState } from 'react'
import {
  Alert,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
} from '@mui/material'
import api, { messageErreur } from '../api/client.js'
import { useAuth } from '../auth/useAuth.js'
import PageTitre from '../components/PageTitre.jsx'

/** US-16 : référentiel des cabinets d'avocats partenaires (géré par l'Administrateur). */
export default function CabinetsPage() {
  const { utilisateur } = useAuth()
  const peutGerer = utilisateur.role === 'ADMIN'
  const [cabinets, setCabinets] = useState([])
  const [erreur, setErreur] = useState('')
  const [succes, setSucces] = useState('')
  const [edition, setEdition] = useState(null)
  const [erreurFormulaire, setErreurFormulaire] = useState('')
  const [envoi, setEnvoi] = useState(false)

  // Incrémenter `version` relance le chargement de la liste (après un ajout, une modification…)
  const [version, setVersion] = useState(0)
  const recharger = () => setVersion((v) => v + 1)

  useEffect(() => {
    api
      .get('/cabinets')
      .then((reponse) => setCabinets(reponse.data))
      .catch((err) => setErreur(messageErreur(err)))
  }, [version])

  const ouvrir = (cabinet) => {
    setErreurFormulaire('')
    setEdition(
      cabinet
        ? { id: cabinet.id, valeurs: { nomCabinet: cabinet.nomCabinet, ville: cabinet.ville } }
        : { id: null, valeurs: { nomCabinet: '', ville: '' } },
    )
  }

  const changer = (champ) => (event) =>
    setEdition((courant) => ({ ...courant, valeurs: { ...courant.valeurs, [champ]: event.target.value } }))

  const enregistrer = async (event) => {
    event.preventDefault()
    const corps = { nomCabinet: edition.valeurs.nomCabinet.trim(), ville: edition.valeurs.ville.trim() }
    setEnvoi(true)
    setErreurFormulaire('')
    try {
      if (edition.id) {
        await api.put(`/cabinets/${edition.id}`, corps)
        setSucces(`Le cabinet « ${corps.nomCabinet} » a été modifié.`)
      } else {
        await api.post('/cabinets', corps)
        setSucces(`Le cabinet « ${corps.nomCabinet} » a été ajouté.`)
      }
      setEdition(null)
      recharger()
    } catch (err) {
      setErreurFormulaire(messageErreur(err))
    } finally {
      setEnvoi(false)
    }
  }

  const supprimer = async (cabinet) => {
    if (!window.confirm(`Supprimer le cabinet « ${cabinet.nomCabinet} » ?`)) {
      return
    }
    setErreur('')
    try {
      await api.delete(`/cabinets/${cabinet.id}`)
      setSucces(`Le cabinet « ${cabinet.nomCabinet} » a été supprimé.`)
      recharger()
    } catch (err) {
      setErreur(messageErreur(err))
    }
  }

  return (
    <>
      <PageTitre
        titre="Cabinets d'avocats"
        sousTitre="Cabinets partenaires auxquels les dossiers sont transférés en phase contentieuse."
        actions={
          peutGerer && (
            <Button variant="contained" onClick={() => ouvrir(null)}>
              Nouveau cabinet
            </Button>
          )
        }
      />
      {erreur && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setErreur('')}>
          {erreur}
        </Alert>
      )}
      {succes && (
        <Alert severity="success" sx={{ mb: 2 }} onClose={() => setSucces('')}>
          {succes}
        </Alert>
      )}

      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Cabinet</TableCell>
              <TableCell>Ville</TableCell>
              <TableCell align="right">Avocats</TableCell>
              <TableCell align="right">Dossiers transférés</TableCell>
              {peutGerer && <TableCell align="right">Actions</TableCell>}
            </TableRow>
          </TableHead>
          <TableBody>
            {cabinets.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} sx={{ color: 'text.secondary', py: 4, textAlign: 'center' }}>
                  Aucun cabinet enregistré.
                </TableCell>
              </TableRow>
            )}
            {cabinets.map((c) => (
              <TableRow key={c.id} hover>
                <TableCell sx={{ fontWeight: 600 }}>{c.nomCabinet}</TableCell>
                <TableCell>{c.ville}</TableCell>
                <TableCell align="right">{c.nombreAvocats}</TableCell>
                <TableCell align="right">{c.nombreDossiers}</TableCell>
                {peutGerer && (
                  <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                    <Button size="small" onClick={() => ouvrir(c)}>
                      Modifier
                    </Button>
                    <Button size="small" color="error" onClick={() => supprimer(c)}>
                      Supprimer
                    </Button>
                  </TableCell>
                )}
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={Boolean(edition)} onClose={() => setEdition(null)} fullWidth maxWidth="sm">
        {edition && (
          <form onSubmit={enregistrer} noValidate>
            <DialogTitle>{edition.id ? 'Modifier le cabinet' : 'Nouveau cabinet'}</DialogTitle>
            <DialogContent>
              <Stack spacing={2} sx={{ pt: 1 }}>
                {erreurFormulaire && <Alert severity="error">{erreurFormulaire}</Alert>}
                <TextField
                  label="Nom du cabinet"
                  value={edition.valeurs.nomCabinet}
                  onChange={changer('nomCabinet')}
                  required
                  autoFocus
                />
                <TextField label="Ville" value={edition.valeurs.ville} onChange={changer('ville')} required />
              </Stack>
            </DialogContent>
            <DialogActions sx={{ px: 3, pb: 2 }}>
              <Button onClick={() => setEdition(null)}>Annuler</Button>
              <Button type="submit" variant="contained" disabled={envoi}>
                Enregistrer
              </Button>
            </DialogActions>
          </form>
        )}
      </Dialog>
    </>
  )
}
