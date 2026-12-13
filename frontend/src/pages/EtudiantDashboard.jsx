import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Grid,
  Paper,
  Typography,
  Alert,
  Button,
  Table,
  TableHead,
  TableRow,
  TableCell,
  TableBody,
  Box,
  Chip,
} from '@mui/material';
import DashboardLayout from '../components/DashboardLayout';
import { etudiantService } from '../services/etudiantService';
import { emploiDuTempsService } from '../services/emploiDuTempsService';

export default function EtudiantDashboard() {
  const [fiche, setFiche] = useState(null);
  const [notes, setNotes] = useState([]);
  const [deliberations, setDeliberations] = useState([]);
  const [seances, setSeances] = useState([]);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([
      etudiantService.getMaFiche(),
      etudiantService.getMesNotes(),
      etudiantService.getMesDeliberations(),
      emploiDuTempsService.getMonEmploiDuTemps(),
    ])
      .then(([f, n, d, edt]) => {
        setFiche(f);
        setNotes(n);
        setDeliberations(d);
        setSeances(edt.slice(0, 5));
      })
      .catch(() => setError('Impossible de charger votre tableau de bord étudiant.'));
  }, []);

  const derniereDelib = deliberations[0];

  return (
    <DashboardLayout title="Dashboard Étudiant">
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      {fiche && (
        <Paper sx={{ p: 3, mb: 3 }}>
          <Typography variant="h5" fontWeight="bold">
            Bienvenue, {fiche.prenom} {fiche.nom}
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Matricule : {fiche.matricule} | Filière : {fiche.filiereNom} ({fiche.filiereCode}) | Année : {fiche.annee}
          </Typography>
        </Paper>
      )}

      <Grid container spacing={2} sx={{ mb: 3 }}>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2, bgcolor: '#e3f2fd' }}>
            <Typography variant="subtitle2">Notes publiées</Typography>
            <Typography variant="h4">{notes.length}</Typography>
          </Paper>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2, bgcolor: '#e8f5e9' }}>
            <Typography variant="subtitle2">Prochaines séances</Typography>
            <Typography variant="h4">{seances.length}</Typography>
          </Paper>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Paper sx={{ p: 2, bgcolor: '#fff3e0' }}>
            <Typography variant="subtitle2">Dernière délibération</Typography>
            <Typography variant="h5">
              {derniereDelib ? `${derniereDelib.statut} (${derniereDelib.moyenneGenerale ?? '-'})` : 'En attente'}
            </Typography>
          </Paper>
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <Paper sx={{ p: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2 }}>
              <Typography variant="h6">Dernières notes</Typography>
              <Button size="small" onClick={() => navigate('/etudiant/notes')}>
                Voir toutes mes notes
              </Button>
            </Box>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Module</TableCell>
                  <TableCell>CC</TableCell>
                  <TableCell>Examen</TableCell>
                  <TableCell>Moyenne</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {notes.slice(0, 5).map((n) => (
                  <TableRow key={n.id}>
                    <TableCell>{n.moduleNom}</TableCell>
                    <TableCell>{n.noteCc ?? '-'}</TableCell>
                    <TableCell>{n.noteExamen ?? '-'}</TableCell>
                    <TableCell>
                      <Chip label={n.moyenneModule ?? '-'} size="small" color="primary" />
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Paper>
        </Grid>

        <Grid item xs={12} md={6}>
          <Paper sx={{ p: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2 }}>
              <Typography variant="h6">Emploi du temps (aperçu)</Typography>
              <Button size="small" onClick={() => navigate('/emploi-du-temps')}>
                Voir tout
              </Button>
            </Box>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Date</TableCell>
                  <TableCell>Horaire</TableCell>
                  <TableCell>Module</TableCell>
                  <TableCell>Salle</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {seances.map((s) => (
                  <TableRow key={s.id}>
                    <TableCell>{s.dateSeance}</TableCell>
                    <TableCell>{s.heureDebut} - {s.heureFin}</TableCell>
                    <TableCell>{s.moduleNom}</TableCell>
                    <TableCell>{s.salleNom}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Paper>
        </Grid>
      </Grid>
    </DashboardLayout>
  );
}