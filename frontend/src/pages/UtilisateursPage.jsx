import { useEffect, useState } from 'react'
import {
  Alert,
  Button,
  Chip,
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
import { ROLES } from '../constants.js'

const FORMULAIRE_VIDE = { nom: '', email: '', role: 'AGENT_RECOUVREMENT', cabinetId: '', motDePasse: '' }

/** US-01 : l'Administrateur crée les comptes, attribue les rôles et active ou désactive les accès. */
export default function UtilisateursPage() {
  const { utilisateur: moi } = useAuth()
  const [utilisateurs, setUtilisateurs] = useState([])
  const [cabinets, setCabinets] = useState([])
  const [erreur, setErreur] = useState('')
  const [succes, setSucces] = useState('')
  // null = fenêtre fermée ; { id, valeurs } = création (id null) ou modification
  const [edition, setEdition] = useState(null)
  const [erreurFormulaire, setErreurFormulaire] = useState('')
  const [envoi, setEnvoi] = useState(false)

  // Incrémenter `version` relance le chargement de la liste (après un ajout, une modification…)
  const [version, setVersion] = useState(0)
  const recharger = () => setVersion((v) => v + 1)

  useEffect(() => {
    Promise.all([api.get('/utilisateurs'), api.get('/cabinets')])
      .then(([reponseUtilisateurs, reponseCabinets]) => {
        setUtilisateurs(reponseUtilisateurs.data)
        setCabinets(reponseCabinets.data)
      })
      .catch((err) => setErreur(messageErreur(err)))
  }, [version])

  const ouvrir = (utilisateur) => {
    setErreurFormulaire('')
    setEdition(
      utilisateur
        ? {
            id: utilisateur.id,
            valeurs: {
              nom: utilisateur.nom,
              email: utilisateur.email,
              role: utilisateur.role,
              cabinetId: utilisateur.cabinetId ?? '',
              motDePasse: '',
            },
          }
        : { id: null, valeurs: FORMULAIRE_VIDE },
    )
  }

  const changer = (champ) => (event) =>
    setEdition((courant) => ({ ...courant, valeurs: { ...courant.valeurs, [champ]: event.target.value } }))

  const enregistrer = async (event) => {
    event.preventDefault()
    const { id, valeurs } = edition
    const corps = {
      nom: valeurs.nom.trim(),
      email: valeurs.email.trim(),
      role: valeurs.role,
      cabinetId: valeurs.role === 'AVOCAT' && valeurs.cabinetId !== '' ? Number(valeurs.cabinetId) : null,
      // Vide en modification = on garde le mot de passe actuel
      motDePasse: valeurs.motDePasse === '' ? null : valeurs.motDePasse,
    }
    setEnvoi(true)
    setErreurFormulaire('')
    try {
      if (id) {
        await api.put(`/utilisateurs/${id}`, corps)
        setSucces(`Le compte de ${corps.nom} a été modifié.`)
      } else {
        await api.post('/utilisateurs', corps)
        setSucces(`Le compte de ${corps.nom} a été créé.`)
      }
      setEdition(null)
      recharger()
    } catch (err) {
      setErreurFormulaire(messageErreur(err))
    } finally {
      setEnvoi(false)
    }
  }

  const basculerActivation = async (utilisateur) => {
    setErreur('')
    try {
      await api.put(`/utilisateurs/${utilisateur.id}/activation`, { actif: !utilisateur.actif })
      setSucces(`Le compte de ${utilisateur.nom} a été ${utilisateur.actif ? 'désactivé' : 'activé'}.`)
      recharger()
    } catch (err) {
      setErreur(messageErreur(err))
    }
  }

  const valeurs = edition?.valeurs
  const estMoi = edition?.id === moi.id

  return (
    <>
      <PageTitre
        titre="Utilisateurs"
        sousTitre="Comptes d'accès et rôles (les comptes ne sont jamais supprimés : on les désactive)."
        actions={
          <Button variant="contained" onClick={() => ouvrir(null)}>
            Nouvel utilisateur
          </Button>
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
              <TableCell>Nom</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Rôle</TableCell>
              <TableCell>Cabinet</TableCell>
              <TableCell>Statut</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {utilisateurs.map((u) => (
              <TableRow key={u.id} hover>
                <TableCell sx={{ fontWeight: 600 }}>{u.nom}</TableCell>
                <TableCell>{u.email}</TableCell>
                <TableCell>{ROLES[u.role]}</TableCell>
                <TableCell>{u.cabinetNom ?? '—'}</TableCell>
                <TableCell>
                  <Chip
                    size="small"
                    label={u.actif ? 'Actif' : 'Désactivé'}
                    color={u.actif ? 'success' : 'default'}
                    variant={u.actif ? 'filled' : 'outlined'}
                  />
                </TableCell>
                <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                  <Button size="small" onClick={() => ouvrir(u)}>
                    Modifier
                  </Button>
                  {u.id !== moi.id && (
                    <Button
                      size="small"
                      color={u.actif ? 'error' : 'success'}
                      onClick={() => basculerActivation(u)}
                    >
                      {u.actif ? 'Désactiver' : 'Activer'}
                    </Button>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={Boolean(edition)} onClose={() => setEdition(null)} fullWidth maxWidth="sm">
        {valeurs && (
          <form onSubmit={enregistrer} noValidate>
            <DialogTitle>{edition.id ? "Modifier l'utilisateur" : 'Nouvel utilisateur'}</DialogTitle>
            <DialogContent>
              <Stack spacing={2} sx={{ pt: 1 }}>
                {erreurFormulaire && <Alert severity="error">{erreurFormulaire}</Alert>}
                <TextField label="Nom complet" value={valeurs.nom} onChange={changer('nom')} required autoFocus />
                <TextField label="Email" type="email" value={valeurs.email} onChange={changer('email')} required />
                <TextField
                  select
                  label="Rôle"
                  value={valeurs.role}
                  onChange={changer('role')}
                  disabled={estMoi}
                  helperText={estMoi ? 'Vous ne pouvez pas modifier votre propre rôle.' : ' '}
                >
                  {Object.entries(ROLES).map(([code, libelle]) => (
                    <MenuItem key={code} value={code}>
                      {libelle}
                    </MenuItem>
                  ))}
                </TextField>
                {valeurs.role === 'AVOCAT' && (
                  <TextField
                    select
                    label="Cabinet d'avocats"
                    value={valeurs.cabinetId}
                    onChange={changer('cabinetId')}
                    required
                    helperText={cabinets.length === 0 ? "Créez d'abord un cabinet d'avocats." : ' '}
                  >
                    {cabinets.map((c) => (
                      <MenuItem key={c.id} value={c.id}>
                        {c.nomCabinet} – {c.ville}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
                <TextField
                  label={edition.id ? 'Nouveau mot de passe' : 'Mot de passe'}
                  type="password"
                  value={valeurs.motDePasse}
                  onChange={changer('motDePasse')}
                  required={!edition.id}
                  autoComplete="new-password"
                  helperText={
                    edition.id
                      ? 'Laisser vide pour conserver le mot de passe actuel (8 caractères minimum sinon).'
                      : '8 caractères minimum.'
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
