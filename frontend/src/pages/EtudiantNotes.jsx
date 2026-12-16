import { useEffect, useState } from 'react';
import {
  Container, Typography, Grid, Paper, Table, TableBody,
  TableCell, TableHead, TableRow, Alert, Chip, Box, Button
} from '@mui/material';
import { etudiantService } from '../services/etudiantService';

export default function EtudiantNotes() {
  const [notes, setNotes] = useState([]);
  const [deliberations, setDeliberations] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      etudiantService.getMesNotes(),
      etudiantService.getMesDeliberations()
    ])
      .then(([notesData, delibData]) => {
        setNotes(notesData);
        setDeliberations(delibData);
      })
      .catch(() => setError("Impossible de charger vos notes (connectez-vous avec un compte Étudiant)."));
  }, []);

  return (
    <Container sx={{ mt: 4, mb: 4, bgcolor: '#ffffff', color: '#000000', p: 4, borderRadius: 2, boxShadow: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
        <Typography variant="h4">Mes Notes et Résultats</Typography>
        <Button
          variant="contained"
          onClick={() => etudiantService.downloadRelevePdf().catch(() => setError('Erreur lors du téléchargement du PDF.'))}
        >
          Télécharger mon relevé PDF
        </Button>
      </Box>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      {/* Résumé des Délibérations par Semestre */}
      <Typography variant="h6" sx={{ mt: 2, mb: 1 }}>Résultats Semestriels (Délibérations)</Typography>
      {deliberations.length === 0 ? (
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Aucune délibération disponible pour le moment.
        </Typography>
      ) : (
        <Grid container spacing={2} sx={{ mb: 4 }}>
          {deliberations.map(d => (
            <Grid item xs={12} sm={6} md={4} key={d.id}>
              <Paper variant="outlined" sx={{ p: 2.5, bgcolor: '#f8fafc' }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1 }}>
                  <Typography variant="subtitle1" fontWeight="bold">
                    {d.semestreCode} — {d.semestreLibelle}
                  </Typography>
                  <Chip
                    label={d.statut}
                    color={d.statut === 'ADMIS' ? 'success' : 'warning'}
                    size="small"
                  />
                </Box>
                <Typography variant="body2" color="text.secondary">
                  Année : {d.anneeUniversitaire}
                </Typography>
                <Typography variant="h5" color="primary" sx={{ mt: 1 }}>
                  Moyenne : {d.moyenneGenerale} / 20
                </Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      )}

      {/* Tableau détaillé des Notes par Module */}
      <Typography variant="h6" sx={{ mb: 1 }}>Détail des Notes par Module</Typography>
      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Code</TableCell>
            <TableCell>Module</TableCell>
            <TableCell>Crédits</TableCell>
            <TableCell>Note CC (40%)</TableCell>
            <TableCell>Note Examen (60%)</TableCell>
            <TableCell>Moyenne</TableCell>
            <TableCell>Décision</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {notes.length === 0 ? (
            <TableRow>
              <TableCell colSpan={7} align="center">Aucune note saisie pour le moment.</TableCell>
            </TableRow>
          ) : (
            notes.map(n => (
              <TableRow key={n.id}>
                <TableCell><Chip label={n.moduleCode} size="small" /></TableCell>
                <TableCell>{n.moduleNom}</TableCell>
                <TableCell>{n.credits}</TableCell>
                <TableCell>{n.noteCc} / 20</TableCell>
                <TableCell>{n.noteExamen} / 20</TableCell>
                <TableCell><strong>{n.moyenneModule} / 20</strong></TableCell>
                <TableCell>
                  <Chip
                    label={n.moyenneModule >= 10 ? 'Validé' : 'Non validé'}
                    color={n.moyenneModule >= 10 ? 'success' : 'error'}
                    size="small"
                  />
                </TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </Container>
  );
}