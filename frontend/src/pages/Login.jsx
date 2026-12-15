import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box, TextField, Button, Typography, Alert, CircularProgress
} from '@mui/material';
import { authService } from '../services/authService';
import logoImg from '../assets/LOGO.png';
import campusImg from '../assets/ensam-campus.jpeg';
import { PRIMARY_MAIN, TEXT_PRIMARY, TEXT_SECONDARY, BORDER_LIGHT } from '../theme';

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
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: '#FFFFFF' }}>
      {/* Colonne gauche : Petit Logo + Formulaire */}
      <Box
        sx={{
          width: { xs: '100%', md: '380px' },
          flexShrink: 0,
          p: { xs: 3, sm: 4 },
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          borderRight: { md: `1px solid ${BORDER_LIGHT}` },
        }}
      >
        {/* Petit Logo SmartCampus sans carré gris */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
          <Box
            component="img"
            src={logoImg}
            alt="SmartCampus"
            sx={{
              height: 56,
              width: 56,
              objectFit: 'contain',
              mixBlendMode: 'multiply',
            }}
          />
          <Box>
            <Typography variant="h6" fontWeight={700} color={PRIMARY_MAIN} lineHeight={1.1}>
              SmartCampus
            </Typography>
            <Typography variant="caption" color={TEXT_SECONDARY}>
              Portail Universitaire
            </Typography>
          </Box>
        </Box>

        {/* Formulaire */}
        <Box component="form" onSubmit={handleSubmit} sx={{ my: 4 }}>
          <Typography variant="h4" fontWeight={700} color={TEXT_PRIMARY} gutterBottom>
            Bienvenue
          </Typography>
          <Typography variant="body2" color={TEXT_SECONDARY} sx={{ mb: 3 }}>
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

        {/* Pied de page */}
        <Typography variant="caption" color={TEXT_SECONDARY}>
          © 2026 SmartCampus • Portail Universitaire
        </Typography>
      </Box>

      {/* Colonne droite : Grande photo d'à côté en plein écran */}
      <Box
        sx={{
          flexGrow: 1,
          display: { xs: 'none', md: 'block' },
          height: '100vh',
          overflow: 'hidden',
        }}
      >
        <Box
          component="img"
          src={campusImg}
          alt="Campus SmartCampus"
          sx={{
            width: '100%',
            height: '100%',
            objectFit: 'cover',
            objectPosition: 'left center',
            display: 'block',
          }}
        />
      </Box>
    </Box>
  );
}