import { useEffect, useState } from 'react';
import {
  Container, Typography, Paper, Grid, Avatar, Box, Chip, Alert, Divider
} from '@mui/material';
import { etudiantService } from '../services/etudiantService';

export default function EtudiantFiche() {
  const [fiche, setFiche] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    etudiantService.getMaFiche()
      .then(setFiche)
      .catch(() => setError('Impossible de charger votre fiche (connectez-vous avec un compte Étudiant).'));
  }, []);

  if (error) {
    return (
      <Container sx={{ mt: 4 }}>
        <Alert severity="error">{error}</Alert>
      </Container>
    );
  }

  if (!fiche) {
    return (
      <Container sx={{ mt: 4 }}>
        <Typography>Chargement de votre fiche...</Typography>
      </Container>
    );
  }

  const initiales = `${fiche.prenom?.[0] || ''}${fiche.nom?.[0] || ''}`.toUpperCase();

  return (
    <Container maxWidth="md" sx={{ mt: 4, mb: 4 }}>
      <Paper sx={{ p: 4, bgcolor: '#ffffff', color: '#000000', borderRadius: 2, boxShadow: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 3, mb: 3 }}>
          <Avatar sx={{ width: 72, height: 72, bgcolor: 'primary.main', fontSize: 28 }}>
            {initiales}
          </Avatar>
          <Box>
            <Typography variant="h4">{fiche.prenom} {fiche.nom}</Typography>
            <Chip label={`Matricule : ${fiche.matricule}`} color="primary" size="small" sx={{ mt: 1 }} />
          </Box>
        </Box>

        <Divider sx={{ mb: 3 }} />

        <Grid container spacing={3}>
          <Grid item xs={12} sm={6}>
            <Typography variant="caption" color="text.secondary">Adresse Email</Typography>
            <Typography variant="body1" fontWeight="medium">{fiche.email}</Typography>
          </Grid>
          <Grid item xs={12} sm={6}>
            <Typography variant="caption" color="text.secondary">Année d'études</Typography>
            <Typography variant="body1" fontWeight="medium">{fiche.annee}ème année</Typography>
          </Grid>
          <Grid item xs={12} sm={6}>
            <Typography variant="caption" color="text.secondary">Filière</Typography>
            <Typography variant="body1" fontWeight="medium">
              {fiche.filiereCode ? `${fiche.filiereCode} — ${fiche.filiereNom}` : 'Non affectée'}
            </Typography>
          </Grid>
        </Grid>
      </Paper>
    </Container>
  );
}