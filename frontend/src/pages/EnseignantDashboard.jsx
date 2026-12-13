import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Typography,
  Grid,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Alert,
  Chip,
  Button,
  Box,
} from '@mui/material';
import DashboardLayout from '../components/DashboardLayout';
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
      emploiDuTempsService.getMonEmploiDuTemps(),
    ])
      .then(([mods, edt]) => {
        setModules(mods);
        setSeances(edt.slice(0, 5));
      })
      .catch(() =>
        setError('Impossible de charger vos modules assignés (connectez-vous en tant que Enseignant).')
      );
  }, []);

  const totalHeures = modules.reduce((sum, m) => sum + (m.volumeHoraire || 0), 0);
  const totalCredits = modules.reduce((sum, m) => sum + (m.credits || 0), 0);

  return (
    <DashboardLayout title="Dashboard Enseignant">
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Grid container spacing={2} sx={{ mb: 3 }}>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2, bgcolor: '#e3f2fd' }}>
            <Typography variant="subtitle2">Modules assignés</Typography>
            <Typography variant="h4">{modules.length}</Typography>
          </Paper>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2, bgcolor: '#e8f5e9' }}>
            <Typography variant="subtitle2">Volume horaire total</Typography>
            <Typography variant="h4">{totalHeures} h</Typography>
          </Paper>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2, bgcolor: '#fff3e0' }}>
            <Typography variant="subtitle2">Total crédits</Typography>
            <Typography variant="h4">{totalCredits}</Typography>
          </Paper>
        </Grid>
      </Grid>

      <Paper sx={{ p: 3, mb: 3 }}>
        <Typography variant="h6" gutterBottom>
          Mes Modules Assignés
        </Typography>
        <Table>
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
                <TableCell colSpan={8} align="center">
                  Aucun module assigné pour le moment.
                </TableCell>
              </TableRow>
            ) : (
              modules.map((m) => (
                <TableRow key={`${m.moduleId}-${m.anneeUniversitaire}`}>
                  <TableCell>
                    <Chip label={m.code} color="primary" size="small" />
                  </TableCell>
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
                      onClick={() => navigate(`/enseignant/modules/${m.moduleId}/notes`)}
                    >
                      Saisir les notes
                    </Button>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </Paper>

      <Paper sx={{ p: 3 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
          <Typography variant="h6">Prochaines séances</Typography>
          <Button size="small" onClick={() => navigate('/emploi-du-temps')}>
            Voir tout l&apos;emploi du temps
          </Button>
        </Box>
        <Table size="small">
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
                <TableCell colSpan={5} align="center">
                  Aucune séance planifiée pour le moment.
                </TableCell>
              </TableRow>
            ) : (
              seances.map((s) => (
                <TableRow key={s.id}>
                  <TableCell>{s.dateSeance}</TableCell>
                  <TableCell>{s.heureDebut} - {s.heureFin}</TableCell>
                  <TableCell>{s.moduleNom}</TableCell>
                  <TableCell>{s.salleNom}</TableCell>
                  <TableCell>{s.groupe}</TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </Paper>
    </DashboardLayout>
  );
}