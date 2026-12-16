import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box, TextField, Button, Typography, Alert, CircularProgress, Link
} from '@mui/material';
import { authService } from '../services/authService';
import logoImg from '../assets/LOGO.png';
import campusImg from '../assets/ensam-campus.jpeg';
import { PRIMARY_MAIN, TEXT_PRIMARY, TEXT_SECONDARY } from '../theme';

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const data = await authService.login(email, password);
      localStorage.setItem('user', JSON.stringify(data));
      localStorage.setItem('token', data.token);

      if (data.role === 'ADMIN') navigate('/admin/etudiants');
      else if (data.role === 'ENSEIGNANT') navigate('/enseignant/dashboard');
      else navigate('/etudiant/fiche');
    } catch {
      setError('Identifiants incorrects.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box
      sx={{
        minHeight: '100vh',
        bgcolor: '#F8FAFC',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        p: { xs: 1.5, sm: 3 },
      }}
    >
      <Box
        sx={{
          display: 'flex',
          flexDirection: 'row',
          width: '100%',
          maxWidth: 960,
          minHeight: 580,
          bgcolor: '#FFFFFF',
          borderRadius: 3,
          border: '1px solid #E2E8F0',
          overflow: 'hidden',
          boxShadow: '0 10px 30px rgba(15, 23, 42, 0.06)',
        }}
      >
        {/* Moitié gauche (50%) */}
        <Box
          sx={{
            flex: 1,
            minWidth: 0,
            p: { xs: 2.5, sm: 5 },
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'space-between',
          }}
        >
          {/* Lien discret tout en haut à gauche + Logo centré */}
          <Box>
            <Link
              component="button"
              type="button"
              underline="hover"
              onClick={() => navigate('/')}
              sx={{
                color: TEXT_SECONDARY,
                fontSize: 13,
                fontWeight: 500,
                display: 'inline-block',
                mb: 2,
                '&:hover': { color: PRIMARY_MAIN },
              }}
            >
              ← Accueil
            </Link>

            <Box sx={{ display: 'flex', justifyContent: 'center' }}>
              <Box
                component="img"
                src={logoImg}
                alt="SmartCampus"
                onClick={() => navigate('/')}
                sx={{ height: 90, objectFit: 'contain', mixBlendMode: 'multiply', cursor: 'pointer' }}
              />
            </Box>
          </Box>

          {/* Formulaire */}
          <Box component="form" onSubmit={handleSubmit} sx={{ my: 2 }}>
            <Typography variant="h4" fontWeight={700} color={TEXT_PRIMARY} align="center" gutterBottom>
              Bienvenue
            </Typography>
            <Typography variant="body2" color={TEXT_SECONDARY} align="center" sx={{ mb: 2 }}>
              Connectez-vous à votre portail universitaire
            </Typography>

            {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

            <TextField
              label="Adresse Email"
              type="email"
              fullWidth
              required
              margin="normal"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="prenom.nom@smartcampus.tn"
            />

            <TextField
              label="Mot de passe"
              type="password"
              fullWidth
              required
              margin="normal"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />

            <Button
              type="submit"
              variant="contained"
              fullWidth
              size="large"
              disabled={loading}
              sx={{ mt: 3, py: 1.4, bgcolor: PRIMARY_MAIN, '&:hover': { bgcolor: '#00523C' } }}
            >
              {loading ? <CircularProgress size={24} color="inherit" /> : 'Se connecter'}
            </Button>
          </Box>

          <Typography variant="caption" color={TEXT_SECONDARY} align="center">
            © 2026 SmartCampus • Portail Universitaire
          </Typography>
        </Box>

        {/* Moitié droite (50%) : Image */}
        <Box sx={{ flex: 1, minWidth: 0 }}>
          <Box
            component="img"
            src={campusImg}
            alt="Campus SmartCampus"
            sx={{
              width: '100%',
              height: '100%',
              objectFit: 'cover',
              objectPosition: 'center',
              display: 'block',
            }}
          />
        </Box>
      </Box>
    </Box>
  );
}