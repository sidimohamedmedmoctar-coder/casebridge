import { createTheme } from '@mui/material/styles'
import { frFR } from '@mui/material/locale'

/** Charte graphique de CaseBridge : bleu marine (confiance, banque) et vert d'eau. */
const theme = createTheme(
  {
    palette: {
      primary: { main: '#1f3a5f' },
      secondary: { main: '#00897b' },
      background: { default: '#f4f6f9' },
    },
    typography: {
      fontFamily: '"Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif',
    },
    shape: { borderRadius: 8 },
  },
  // Textes internes des composants MUI en français (« Fermer », « Aucune option »…)
  frFR,
)

export default theme
