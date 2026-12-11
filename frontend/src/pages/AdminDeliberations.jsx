import { useEffect, useState } from 'react';
import {
  Container, Typography, Box, TextField, MenuItem, Button,
  Table, TableBody, TableCell, TableHead, TableRow, Chip, Alert
} from '@mui/material';
import { formationService } from '../services/formationService';
import { deliberationService } from '../services/deliberationService';

export default function AdminDeliberations() {
  const [semestres, setSemestres] = useState([]);
  const [semestreId, setSemestreId] = useState('');
  const [deliberations, setDeliberations] = useState([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    formationService.getSemestres()
      .then(data => {
        setSemestres(data);
        if (data.length > 0) setSemestreId(data[0].id);
      })
      .catch(() => setError('Erreur lors du chargement des semestres.'));
  }, []);

  const loadDeliberations = (id) => {
    if (!id) return;
    setError('');
    deliberationService.getBySemestre(id)
      .then(setDeliberations)
      .catch(() => setError('Erreur lors du chargement des délibérations.'));
  };

  useEffect(() => {
    loadDeliberations(semestreId);
  }, [semestreId]);

  const handleValider = async () => {
    setError('');
    setMessage('');
    try {
      const res = await deliberationService.validerSemestre(semestreId);
      setDeliberations(res);
      setMessage('Les résultats du semestre ont été validés officiellement !');
    } catch {
      setError('Impossible de valider ce semestre (aucune délibération trouvée ?).');
    }
  };

  const toutValide = deliberations.length > 0 && deliberations.every(d => d.validee);

  return (
    <Container sx={{ mt: 4, mb: 4, bgcolor: '#ffffff', color: '#000000', p: 4, borderRadius: 2, boxShadow: 3 }}>
      <Typography variant="h4" gutterBottom>Validation des Délibérations (Semestre)</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {message && <Alert severity="success" sx={{ mb: 2 }}>{message}</Alert>}

      <Box sx={{ display: 'flex', gap: 2, mb: 3, alignItems: 'center' }}>
        <TextField
          select
          label="Sélectionner un Semestre"
          sx={{ minWidth: 260 }}
          value={semestreId}
          onChange={e => { setSemestreId(e.target.value); setMessage(''); }}
        >
          {semestres.map(s => (
            <MenuItem key={s.id} value={s.id}>
              {s.code} — {s.libelle} ({s.anneeUniversitaire})
            </MenuItem>
          ))}
        </TextField>

        <Button
          variant="contained"
          color="success"
          disabled={deliberations.length === 0 || toutValide}
          onClick={handleValider}
        >
          {toutValide ? 'Semestre déjà validé' : 'Valider les résultats du semestre'}
        </Button>
      </Box>

      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Matricule</TableCell>
            <TableCell>Étudiant</TableCell>
            <TableCell>Filière</TableCell>
            <TableCell>Moyenne Générale</TableCell>
            <TableCell>Décision</TableCell>
            <TableCell>État Validation</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {deliberations.length === 0 ? (
            <TableRow>
              <TableCell colSpan={6} align="center">Aucune délibération calculée pour ce semestre.</TableCell>
            </TableRow>
          ) : (
            deliberations.map(d => (
              <TableRow key={d.id}>
                <TableCell>{d.etudiantMatricule}</TableCell>
                <TableCell>{d.etudiantNomComplet}</TableCell>
                <TableCell>{d.filiereCode}</TableCell>
                <TableCell><strong>{d.moyenneGenerale} / 20</strong></TableCell>
                <TableCell>
                  <Chip label={d.statut} color={d.statut === 'ADMIS' ? 'success' : 'warning'} size="small" />
                </TableCell>
                <TableCell>
                  <Chip
                    label={d.validee ? 'Validé' : 'En attente'}
                    color={d.validee ? 'primary' : 'default'}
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