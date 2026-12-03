import { Chip } from '@mui/material'
import { STATUTS_DOSSIER } from '../constants.js'

/** Pastille colorée du statut d'un dossier. */
export default function StatutChip({ statut, size = 'small' }) {
  const info = STATUTS_DOSSIER[statut] ?? { label: statut, color: 'default' }
  return <Chip size={size} label={info.label} color={info.color} sx={{ fontWeight: 600 }} />
}
