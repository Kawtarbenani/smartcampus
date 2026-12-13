import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Grid,
  Paper,
  Typography,
  Alert,
  Button,
  Box,
} from '@mui/material';
import DashboardLayout from '../components/DashboardLayout';
import { adminService } from '../services/adminService';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    adminService
      .getDashboardStats()
      .then(setStats)
      .catch(() => setError('Impossible de charger les statistiques administrateur.'));
  }, []);

  const kpis = stats
    ? [
        { label: 'Étudiants', value: stats.totalEtudiants, color: '#e3f2fd', path: '/admin/etudiants' },
        { label: 'Enseignants', value: stats.totalEnseignants, color: '#e8f5e9', path: '/admin/enseignants' },
        { label: 'Filières', value: stats.totalFilieres, color: '#fff3e0', path: '/admin/formations' },
        { label: 'Modules', value: stats.totalModules, color: '#f3e5f5', path: '/admin/formations' },
        { label: 'Séances planifiées', value: stats.totalSeances, color: '#e0f7fa', path: '/admin/planification' },
        { label: 'Délibérations', value: stats.totalDeliberations, color: '#fce4ec', path: '/admin/deliberations' },
      ]
    : [];

  return (
    <DashboardLayout title="Dashboard Admin">
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Grid container spacing={3} sx={{ mb: 4 }}>
        {kpis.map((kpi) => (
          <Grid item xs={12} sm={6} md={4} key={kpi.label}>
            <Paper
              sx={{ p: 3, bgcolor: kpi.color, cursor: 'pointer' }}
              onClick={() => navigate(kpi.path)}
            >
              <Typography variant="subtitle2" color="text.secondary">
                {kpi.label}
              </Typography>
              <Typography variant="h3" fontWeight="bold">
                {kpi.value}
              </Typography>
            </Paper>
          </Grid>
        ))}
      </Grid>

      <Paper sx={{ p: 3 }}>
        <Typography variant="h6" gutterBottom>
          Accès rapides
        </Typography>
        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
          <Button variant="contained" onClick={() => navigate('/admin/formations')}>
            Gérer les formations
          </Button>
          <Button variant="contained" onClick={() => navigate('/admin/etudiants')}>
            Gérer les étudiants
          </Button>
          <Button variant="contained" onClick={() => navigate('/admin/enseignants')}>
            Gérer les enseignants
          </Button>
          <Button variant="contained" onClick={() => navigate('/admin/planification')}>
            Planifier les séances
          </Button>
          <Button variant="contained" onClick={() => navigate('/admin/deliberations')}>
            Délibérations
          </Button>
        </Box>
      </Paper>
    </DashboardLayout>
  );
}