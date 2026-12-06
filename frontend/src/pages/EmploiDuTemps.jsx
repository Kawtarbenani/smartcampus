import { useEffect, useState } from 'react';
import {
  Container, Typography, Grid, Paper, Box, Chip, Alert, Divider
} from '@mui/material';
import { emploiDuTempsService } from '../services/emploiDuTempsService';

const JOURS = [
  { index: 1, label: 'Lundi' },
  { index: 2, label: 'Mardi' },
  { index: 3, label: 'Mercredi' },
  { index: 4, label: 'Jeudi' },
  { index: 5, label: 'Vendredi' },
  { index: 6, label: 'Samedi' },
];

export default function EmploiDuTemps() {
  const [seances, setSeances] = useState([]);
  const [error, setError] = useState('');
  const user = JSON.parse(localStorage.getItem('user') || '{}');

  useEffect(() => {
    emploiDuTempsService.getMonEmploiDuTemps()
      .then(setSeances)
      .catch(() => setError("Impossible de charger l'emploi du temps (connectez-vous en tant qu'Étudiant ou Enseignant)."));
  }, []);

  const getSeancesPourJour = (dayIndex) => {
    return seances.filter(s => {
      const date = new Date(s.dateSeance + 'T00:00:00');
      return date.getDay() === dayIndex;
    });
  };

  return (
    <Container maxWidth="xl" sx={{ mt: 4, mb: 4, bgcolor: '#ffffff', color: '#000000', p: 4, borderRadius: 2, boxShadow: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4">Mon Emploi du Temps Visuel</Typography>
        {user.role && <Chip label={`Espace ${user.role}`} color="primary" />}
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Grid container spacing={2}>
        {JOURS.map(jour => {
          const seancesJour = getSeancesPourJour(jour.index);
          return (
            <Grid item xs={12} sm={6} md={4} lg={2} key={jour.index}>
              <Paper variant="outlined" sx={{ p: 2, minHeight: 320, bgcolor: '#f8fafc' }}>
                <Typography variant="h6" align="center" color="primary" gutterBottom>
                  {jour.label}
                </Typography>
                <Divider sx={{ mb: 2 }} />

                {seancesJour.length === 0 ? (
                  <Typography variant="body2" color="text.secondary" align="center" sx={{ mt: 4 }}>
                    Aucune séance
                  </Typography>
                ) : (
                  seancesJour.map(s => (
                    <Paper
                      key={s.id}
                      elevation={2}
                      sx={{
                        p: 1.5,
                        mb: 1.5,
                        borderLeft: '4px solid #1976d2',
                        bgcolor: '#ffffff'
                      }}
                    >
                      <Typography variant="caption" color="primary" fontWeight="bold">
                        {s.heureDebut?.slice(0, 5)} - {s.heureFin?.slice(0, 5)}
                      </Typography>
                      <Typography variant="subtitle2" fontWeight="bold" sx={{ mt: 0.5 }}>
                        {s.moduleCode} — {s.moduleNom}
                      </Typography>
                      <Typography variant="caption" display="block" color="text.secondary">
                        📅 {s.dateSeance}
                      </Typography>
                      <Typography variant="caption" display="block" color="text.secondary">
                        📍 {s.salleCode} ({s.salleNom})
                      </Typography>
                      <Typography variant="caption" display="block" color="text.secondary">
                        👥 Groupe : {s.groupe}
                      </Typography>
                      {user.role === 'ETUDIANT' && (
                        <Typography variant="caption" display="block" color="text.secondary">
                          👨‍🏫 {s.enseignantNomComplet}
                        </Typography>
                      )}
                    </Paper>
                  ))
                )}
              </Paper>
            </Grid>
          );
        })}
      </Grid>
    </Container>
  );
}