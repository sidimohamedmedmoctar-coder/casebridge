import {
  Card,
  CardContent,
  Chip,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material'
import { TYPES_FRAIS, formatDateHeure, formatMontant, somme } from '../../constants.js'

/** Frais générés par la procédure : lettres et huissier à la charge du client, honoraires payés par la banque. */
export default function FraisDossier({ frais }) {
  const fraisClient = somme(
    frais.filter((f) => f.chargeClient),
    'montant',
  )
  const fraisBanque = somme(
    frais.filter((f) => !f.chargeClient),
    'montant',
  )

  return (
    <Card variant="outlined" sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="h6" sx={{ fontWeight: 700, mb: 1 }}>
          Frais et honoraires
        </Typography>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Date</TableCell>
                <TableCell>Type</TableCell>
                <TableCell align="right">Montant</TableCell>
                <TableCell>Payé par</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {frais.length === 0 && (
                <TableRow>
                  <TableCell colSpan={4} sx={{ color: 'text.secondary', py: 3, textAlign: 'center' }}>
                    Aucun frais : les relances et le transfert au cabinet en génèrent automatiquement.
                  </TableCell>
                </TableRow>
              )}
              {frais.map((f) => (
                <TableRow key={f.id}>
                  <TableCell sx={{ whiteSpace: 'nowrap' }}>{formatDateHeure(f.dateFrais)}</TableCell>
                  <TableCell>{TYPES_FRAIS[f.typeFrais] ?? f.typeFrais}</TableCell>
                  <TableCell align="right" sx={{ whiteSpace: 'nowrap', fontWeight: 600 }}>
                    {formatMontant(f.montant)}
                  </TableCell>
                  <TableCell>
                    <Chip
                      size="small"
                      variant="outlined"
                      label={f.chargeClient ? 'Client' : 'Banque'}
                      color={f.chargeClient ? 'primary' : 'secondary'}
                    />
                  </TableCell>
                </TableRow>
              ))}
              {frais.length > 0 && (
                <>
                  <TableRow>
                    <TableCell colSpan={2} sx={{ fontWeight: 700 }}>
                      Total à la charge du client
                    </TableCell>
                    <TableCell align="right" sx={{ fontWeight: 700, whiteSpace: 'nowrap' }}>
                      {formatMontant(fraisClient)}
                    </TableCell>
                    <TableCell />
                  </TableRow>
                  {fraisBanque > 0 && (
                    <TableRow>
                      <TableCell colSpan={2} sx={{ fontWeight: 700 }}>
                        Total à la charge de la banque
                      </TableCell>
                      <TableCell align="right" sx={{ fontWeight: 700, whiteSpace: 'nowrap' }}>
                        {formatMontant(fraisBanque)}
                      </TableCell>
                      <TableCell />
                    </TableRow>
                  )}
                </>
              )}
            </TableBody>
          </Table>
        </TableContainer>
      </CardContent>
    </Card>
  )
}
