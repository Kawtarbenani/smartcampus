import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Container, Typography, Grid, Paper, Table, TableBody,
  TableCell, TableHead, TableRow, Alert, Chip, Button, Box
} from '@mui/material';
import { enseignantService } from '../services/enseignantService';
import { emploiDuTempsService } from '../services/emploiDuTempsService';

export default function EnseignantDashboard() {
  const [modules, setModules] = useState([]);
  const [seances, setSeances] = useState([]);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([
      enseignantService.getMesModules(),
      emploiDuTempsService.getMonEmploiDuTemps().catch(() => [])
    ])
      .then(([mods, sncs]) => {
        setModules(mods);
        setSeances(sncs);
      })
      .catch(() => setError('Impossible de charger vos modules assignés.'));
  }, []);

  const totalHeures = modules.reduce((sum, m) => sum + (m.volumeHoraire || 0), 0);
  const totalCredits = modules.reduce((sum, m) => sum + (m.credits || 0), 0);

  return (
    <Container maxWidth="lg" sx={{ bgcolor: '#ffffff', p: 4, borderRadius: 2 }}>
      <Typography variant="h4" gutterBottom>
        Tableau de bord — Mes Modules Assignés
      </Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      {/* 3 Cartes récapitulatives */}
      <Grid container spacing={2} sx={{ mb: 4 }}>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2.5, bgcolor: '#ECFDF5', textAlign: 'center' }}>
            <Typography variant="subtitle2" color="text.secondary">Modules assignés</Typography>
            <Typography variant="h4" color="primary">{modules.length}</Typography>
          </Paper>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2.5, bgcolor: '#F8FAFC', textAlign: 'center' }}>
            <Typography variant="subtitle2" color="text.secondary">Volume horaire total</Typography>
            <Typography variant="h4">{totalHeures} h</Typography>
          </Paper>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2.5, bgcolor: '#F8FAFC', textAlign: 'center' }}>
            <Typography variant="subtitle2" color="text.secondary">Total crédits</Typography>
            <Typography variant="h4">{totalCredits}</Typography>
          </Paper>
        </Grid>
      </Grid>

      {/* Tableau des modules */}
      <Typography variant="h6" sx={{ mb: 1.5 }}>Mes Modules Assignés</Typography>
      <Table sx={{ mb: 4 }}>
        <TableHead>
          <TableRow>
            <TableCell>Code</TableCell>
            <TableCell>Module</TableCell>
            <TableCell>Filière</TableCell>
            <TableCell>Semestre</TableCell>
            <TableCell>Crédits</TableCell>
            <TableCell>Volume Horaire</TableCell>
            <TableCell>Année</TableCell>
            <TableCell align="right">Actions</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {modules.length === 0 ? (
            <TableRow>
              <TableCell colSpan={8} align="center">Aucun module assigné pour le moment.</TableCell>
            </TableRow>
          ) : (
            modules.map((m) => (
              <TableRow key={`${m.moduleId}-${m.anneeUniversitaire}`}>
                <TableCell><Chip label={m.code} color="primary" size="small" /></TableCell>
                <TableCell>{m.nom}</TableCell>
                <TableCell>{m.filiereCode} - {m.filiereNom}</TableCell>
                <TableCell>{m.semestreCode}</TableCell>
                <TableCell>{m.credits}</TableCell>
                <TableCell>{m.volumeHoraire} h</TableCell>
                <TableCell>{m.anneeUniversitaire}</TableCell>
                <TableCell align="right">
                  <Button
                    variant="contained"
                    size="small"
                    onClick={() => navigate(`/enseignant/notes/${m.moduleId}`)}
                  >
                    Saisir les notes
                  </Button>
                </TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>

      {/* Prochaines séances */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1.5 }}>
        <Typography variant="h6">Prochaines séances</Typography>
        <Button size="small" onClick={() => navigate('/emploi-du-temps')}>
          Voir tout l'emploi du temps
        </Button>
      </Box>
      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Date</TableCell>
            <TableCell>Horaire</TableCell>
            <TableCell>Module</TableCell>
            <TableCell>Salle</TableCell>
            <TableCell>Groupe</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {seances.length === 0 ? (
            <TableRow>
              <TableCell colSpan={5} align="center">Aucune séance planifiée pour le moment.</TableCell>
            </TableRow>
          ) : (
            seances.slice(0, 5).map((s) => (
              <TableRow key={s.id}>
                <TableCell>{s.dateSeance}</TableCell>
                <TableCell>{s.heureDebut?.slice(0, 5)} - {s.heureFin?.slice(0, 5)}</TableCell>
                <TableCell>{s.moduleCode} — {s.moduleNom}</TableCell>
                <TableCell>{s.salleCode}</TableCell>
                <TableCell>{s.groupe}</TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </Container>
  );
}