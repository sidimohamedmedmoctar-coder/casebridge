import { Box, Typography } from '@mui/material'

/** Titre de page, avec un sous-titre et des boutons d'action facultatifs à droite. */
export default function PageTitre({ titre, sousTitre, actions }) {
  return (
    <Box
      sx={{
        display: 'flex',
        flexDirection: { xs: 'column', sm: 'row' },
        alignItems: { xs: 'flex-start', sm: 'center' },
        gap: 2,
        mb: 3,
      }}
    >
      <Box sx={{ flexGrow: 1 }}>
        <Typography variant="h5" component="h1" sx={{ fontWeight: 700 }}>
          {titre}
        </Typography>
        {sousTitre && (
          <Typography variant="body2" color="text.secondary">
            {sousTitre}
          </Typography>
        )}
      </Box>
      {actions && <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, flexWrap: 'wrap' }}>{actions}</Box>}
    </Box>
  )
}
