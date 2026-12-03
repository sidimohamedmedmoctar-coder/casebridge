import { useEffect, useState } from 'react'
import {
  Alert,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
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
} from '@mui/material'
import api, { messageErreur } from '../api/client.js'
import { useAuth } from '../auth/useAuth.js'
import PageTitre from '../components/PageTitre.jsx'
import { TYPES_CLIENT } from '../constants.js'

/** US-03 : l'Agent de recouvrement enregistre les clients débiteurs (personne physique : CIN, morale : ICE). */
export default function ClientsPage() {
  const { utilisateur } = useAuth()
  const peutGerer = utilisateur.role === 'AGENT_RECOUVREMENT'
  const [clients, setClients] = useState([])
  const [recherche, setRecherche] = useState('')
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
      .get('/clients')
      .then((reponse) => setClients(reponse.data))
      .catch((err) => setErreur(messageErreur(err)))
  }, [version])

  const ouvrir = (client) => {
    setErreurFormulaire('')
    setEdition(
      client
        ? {
            id: client.id,
            valeurs: { type: client.type, nomRaisonSociale: client.nomRaisonSociale, cinOuICE: client.cinOuICE },
          }
        : { id: null, valeurs: { type: 'PERSONNE_PHYSIQUE', nomRaisonSociale: '', cinOuICE: '' } },
    )
  }

  const changer = (champ) => (event) =>
    setEdition((courant) => ({ ...courant, valeurs: { ...courant.valeurs, [champ]: event.target.value } }))

  const enregistrer = async (event) => {
    event.preventDefault()
    const corps = {
      type: edition.valeurs.type,
      nomRaisonSociale: edition.valeurs.nomRaisonSociale.trim(),
      cinOuICE: edition.valeurs.cinOuICE.trim(),
    }
    setEnvoi(true)
    setErreurFormulaire('')
    try {
      if (edition.id) {
        await api.put(`/clients/${edition.id}`, corps)
        setSucces(`Le client ${corps.nomRaisonSociale} a été modifié.`)
      } else {
        await api.post('/clients', corps)
        setSucces(`Le client ${corps.nomRaisonSociale} a été enregistré.`)
      }
      setEdition(null)
      recharger()
    } catch (err) {
      setErreurFormulaire(messageErreur(err))
    } finally {
      setEnvoi(false)
    }
  }

  const terme = recherche.trim().toLowerCase()
  const clientsAffiches = clients.filter(
    (c) => !terme || c.nomRaisonSociale.toLowerCase().includes(terme) || c.cinOuICE.toLowerCase().includes(terme),
  )
  const valeurs = edition?.valeurs
  const estMorale = valeurs?.type === 'PERSONNE_MORALE'

  return (
    <>
      <PageTitre
        titre="Clients"
        sousTitre="Clients débiteurs de la banque (personnes physiques et morales)."
        actions={
          peutGerer && (
            <Button variant="contained" onClick={() => ouvrir(null)}>
              Nouveau client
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

      <TextField
        label="Rechercher (nom, CIN ou ICE)"
        value={recherche}
        onChange={(e) => setRecherche(e.target.value)}
        size="small"
        sx={{ mb: 2, width: { xs: '100%', sm: 360 }, bgcolor: 'background.paper' }}
      />

      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Nom / raison sociale</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>CIN / ICE</TableCell>
              <TableCell align="right">Dossiers</TableCell>
              {peutGerer && <TableCell align="right">Actions</TableCell>}
            </TableRow>
          </TableHead>
          <TableBody>
            {clientsAffiches.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} sx={{ color: 'text.secondary', py: 4, textAlign: 'center' }}>
                  {clients.length === 0 ? 'Aucun client enregistré.' : 'Aucun client ne correspond à la recherche.'}
                </TableCell>
              </TableRow>
            )}
            {clientsAffiches.map((c) => (
              <TableRow key={c.id} hover>
                <TableCell sx={{ fontWeight: 600 }}>{c.nomRaisonSociale}</TableCell>
                <TableCell>{TYPES_CLIENT[c.type]}</TableCell>
                <TableCell sx={{ fontFamily: 'monospace' }}>{c.cinOuICE}</TableCell>
                <TableCell align="right">{c.nombreDossiers}</TableCell>
                {peutGerer && (
                  <TableCell align="right">
                    <Button size="small" onClick={() => ouvrir(c)}>
                      Modifier
                    </Button>
                  </TableCell>
                )}
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={Boolean(edition)} onClose={() => setEdition(null)} fullWidth maxWidth="sm">
        {valeurs && (
          <form onSubmit={enregistrer} noValidate>
            <DialogTitle>{edition.id ? 'Modifier le client' : 'Nouveau client'}</DialogTitle>
            <DialogContent>
              <Stack spacing={2} sx={{ pt: 1 }}>
                {erreurFormulaire && <Alert severity="error">{erreurFormulaire}</Alert>}
                <TextField select label="Type de client" value={valeurs.type} onChange={changer('type')}>
                  {Object.entries(TYPES_CLIENT).map(([code, libelle]) => (
                    <MenuItem key={code} value={code}>
                      {libelle}
                    </MenuItem>
                  ))}
                </TextField>
                <TextField
                  label={estMorale ? 'Raison sociale' : 'Nom complet'}
                  value={valeurs.nomRaisonSociale}
                  onChange={changer('nomRaisonSociale')}
                  required
                  autoFocus
                />
                <TextField
                  label={estMorale ? 'ICE' : 'CIN'}
                  value={valeurs.cinOuICE}
                  onChange={changer('cinOuICE')}
                  required
                  helperText={
                    estMorale
                      ? 'Identifiant commun de l’entreprise : 15 chiffres.'
                      : '1 ou 2 lettres suivies de 1 à 7 chiffres (ex. : BE123456).'
                  }
                />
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
