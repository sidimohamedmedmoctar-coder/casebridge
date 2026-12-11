import { Chip, Typography } from '@mui/material'
import { decrireTimer } from '../constants.js'

/** Indicateur du timer de la phase amiable (US-06) : vert dans les temps, rouge en retard. */
export default function TimerChip({ timer, size = 'small' }) {
  const info = decrireTimer(timer)
  if (!info) {
    return (
      <Typography variant="body2" color="text.secondary" component="span">
        —
      </Typography>
    )
  }
  return (
    <Chip
      size={size}
      label={info.libelle}
      color={info.couleur}
      variant={info.couleur === 'error' ? 'filled' : 'outlined'}
      sx={{ fontWeight: 600 }}
    />
  )
}
