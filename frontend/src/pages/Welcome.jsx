import { useNavigate } from 'react-router-dom';
import { Box, Typography, Button } from '@mui/material';
import logoImg from '../assets/LOGO.png';
import campusImg from '../assets/ensam-campus.jpeg';
import { PRIMARY_MAIN, BG_DEFAULT, BORDER_LIGHT, TEXT_SECONDARY } from '../theme';

export default function Welcome() {
  const navigate = useNavigate();

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: BG_DEFAULT, display: 'flex', flexDirection: 'column' }}>
      {/* Header minimaliste */}
      <Box
        sx={{
          bgcolor: '#FFFFFF',
          borderBottom: `1px solid ${BORDER_LIGHT}`,
          px: { xs: 2.5, sm: 6 },
          py: 1.5,
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
        }}
      >
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
          <Box
            component="img"
            src={logoImg}
            alt="SmartCampus"
            sx={{ height: 44, objectFit: 'contain', mixBlendMode: 'multiply' }}
          />
          <Typography variant="h6" fontWeight={700} color={PRIMARY_MAIN}>
            SmartCampus
          </Typography>
        </Box>

        <Button
          variant="contained"
          onClick={() => navigate('/login')}
          sx={{
            bgcolor: PRIMARY_MAIN,
            '&:hover': { bgcolor: '#00523C' },
            borderRadius: 5,
            px: 3,
          }}
        >
          Se connecter
        </Button>
      </Box>

      {/* Contenu principal */}
      <Box
        sx={{
          maxWidth: 1180,
          width: '100%',
          mx: 'auto',
          flexGrow: 1,
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'center',
          px: { xs: 2, sm: 4 },
          py: 4,
        }}
      >
        {/* Hero immersif */}
        <Box
          sx={{
            position: 'relative',
            borderRadius: 4,
            overflow: 'hidden',
            minHeight: { xs: 380, md: 460 },
            display: 'flex',
            alignItems: 'flex-end',
            border: `1px solid ${BORDER_LIGHT}`,
            boxShadow: '0 20px 50px rgba(15, 23, 42, 0.12)',
          }}
        >
          <Box
            component="img"
            src={campusImg}
            alt="SmartCampus"
            sx={{
              position: 'absolute',
              inset: 0,
              width: '100%',
              height: '100%',
              objectFit: 'cover',
              objectPosition: 'center',
            }}
          />

          <Box
            sx={{
              position: 'absolute',
              inset: 0,
              background: 'linear-gradient(180deg, rgba(15,23,42,0.10) 0%, rgba(0,45,33,0.90) 100%)',
            }}
          />

          <Box sx={{ position: 'relative', zIndex: 1, p: { xs: 3, sm: 6 }, maxWidth: 680 }}>
            <Typography
              variant="overline"
              sx={{ color: '#A7F3D0', fontWeight: 700, letterSpacing: 2, fontSize: 13 }}
            >
              PORTAIL UNIVERSITAIRE
            </Typography>
            <Typography
              variant="h3"
              sx={{ color: '#FFFFFF', fontWeight: 800, mt: 1, mb: 2, lineHeight: 1.15 }}
            >
              Votre vie académique, centralisée et simplifiée.
            </Typography>
            <Typography sx={{ color: 'rgba(255,255,255,0.9)', mb: 4, fontSize: 16, lineHeight: 1.6 }}>
              Emplois du temps visuels, suivi des modules, délibérations semestrielles et relevés de notes officiels en un seul espace.
            </Typography>

            <Button
              variant="contained"
              size="large"
              onClick={() => navigate('/login')}
              sx={{
                bgcolor: '#FFFFFF',
                color: PRIMARY_MAIN,
                fontWeight: 700,
                px: 4,
                py: 1.4,
                borderRadius: 5,
                '&:hover': { bgcolor: '#ECFDF5' },
              }}
            >
              Accéder à mon espace →
            </Button>
          </Box>
        </Box>

        {/* 3 cartes en vert clair bien écartées (sans répétition) */}
        <Box
          sx={{
            display: 'grid',
            gridTemplateColumns: { xs: '1fr', md: 'repeat(3, 1fr)' },
            gap: 3,
            mt: 4,
          }}
        >
          {[
            { title: 'Espace Étudiant', desc: 'Notes, Emploi du temps & Relevé PDF' },
            { title: 'Espace Enseignant', desc: 'Modules assignés & Saisie des notes' },
            { title: 'Administration', desc: 'Formations, Planification & Délibérations' },
          ].map((item) => (
            <Box
              key={item.title}
              sx={{
                bgcolor: '#ECFDF5',
                border: '1px solid #A7F3D0',
                borderRadius: 3,
                p: 3,
              }}
            >
              <Typography variant="h6" fontWeight={700} color={PRIMARY_MAIN} sx={{ fontSize: 19 }}>
                {item.title}
              </Typography>
              <Typography variant="body1" color="#065F46" sx={{ mt: 1, fontSize: 15, fontWeight: 500 }}>
                {item.desc}
              </Typography>
            </Box>
          ))}
        </Box>
      </Box>

      <Box sx={{ textAlign: 'center', py: 2, borderTop: `1px solid ${BORDER_LIGHT}`, bgcolor: '#FFFFFF' }}>
        <Typography variant="caption" color={TEXT_SECONDARY}>
          © 2026 SmartCampus • Portail Universitaire
        </Typography>
      </Box>
    </Box>
  );
}