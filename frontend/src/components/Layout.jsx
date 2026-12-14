import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import {
  Box, Drawer, AppBar, Toolbar, Typography, List, ListItemButton,
  ListItemText, Button, Avatar, Divider, Chip
} from '@mui/material';
import { PRIMARY_MAIN, BG_DEFAULT, BORDER_LIGHT, TEXT_PRIMARY, TEXT_SECONDARY } from '../theme';

const DRAWER_WIDTH = 240;

const MENUS_PAR_ROLE = {
  ADMIN: [
    { label: 'Formations (Filières / Modules)', path: '/admin/formations' },
    { label: 'Étudiants', path: '/admin/etudiants' },
    { label: 'Enseignants & Affectations', path: '/admin/enseignants' },
    { label: 'Délibérations', path: '/admin/deliberations' },
  ],
  ENSEIGNANT: [
    { label: 'Mes Modules (Dashboard)', path: '/enseignant/dashboard' },
    { label: 'Mon Emploi du Temps', path: '/emploi-du-temps' },
  ],
  ETUDIANT: [
    { label: 'Ma Fiche Étudiant', path: '/etudiant/fiche' },
    { label: 'Mon Emploi du Temps', path: '/emploi-du-temps' },
    { label: 'Mes Notes & Résultats', path: '/etudiant/notes' },
  ],
};

export default function Layout() {
  const navigate = useNavigate();
  const location = useLocation();
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const menus = MENUS_PAR_ROLE[user.role] || [];

  const handleLogout = () => {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    navigate('/login');
  };

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: BG_DEFAULT }}>
      {/* Barre latérale fixe */}
      <Drawer
        variant="permanent"
        sx={{
          width: DRAWER_WIDTH,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            width: DRAWER_WIDTH,
            boxSizing: 'border-box',
            bgcolor: '#FFFFFF',
            borderRight: `1px solid ${BORDER_LIGHT}`,
            borderTop: 'none',
            borderBottom: 'none',
            borderLeft: 'none',
          },
        }}
      >
        <Box sx={{ p: 2.5, display: 'flex', alignItems: 'center', gap: 1.5 }}>
          <Avatar sx={{ bgcolor: PRIMARY_MAIN, width: 36, height: 36, fontSize: 16, fontWeight: 700 }}>
            SC
          </Avatar>
          <Box>
            <Typography variant="subtitle1" fontWeight={700} color={PRIMARY_MAIN} lineHeight={1.1}>
              SmartCampus
            </Typography>
            <Typography variant="caption" color={TEXT_SECONDARY}>
              ENSAM Meknès
            </Typography>
          </Box>
        </Box>

        <Divider />

        <List sx={{ px: 1.5, py: 2, flexGrow: 1 }}>
          {menus.map((item) => {
            const active = location.pathname === item.path;
            return (
              <ListItemButton
                key={item.path}
                onClick={() => navigate(item.path)}
                sx={{
                  borderRadius: 2,
                  mb: 0.5,
                  bgcolor: active ? '#ECFDF5' : 'transparent',
                  color: active ? PRIMARY_MAIN : TEXT_PRIMARY,
                  borderLeft: active ? `4px solid ${PRIMARY_MAIN}` : '4px solid transparent',
                  '&:hover': { bgcolor: '#F1F5F9' },
                }}
              >
                <ListItemText
                  primary={item.label}
                  primaryTypographyProps={{ fontSize: 14, fontWeight: active ? 700 : 500 }}
                />
              </ListItemButton>
            );
          })}
        </List>

        <Divider />
        <Box sx={{ p: 2 }}>
          <Button variant="outlined" color="error" fullWidth onClick={handleLogout}>
            Déconnexion
          </Button>
        </Box>
      </Drawer>

      {/* Zone principale (Topbar + Contenu de la page) */}
      <Box sx={{ flexGrow: 1, display: 'flex', flexDirection: 'column' }}>
        <AppBar
          position="static"
          elevation={0}
          sx={{
            bgcolor: '#FFFFFF',
            color: TEXT_PRIMARY,
            borderBottom: `1px solid ${BORDER_LIGHT}`,
            borderTop: 'none',
            borderLeft: 'none',
            borderRight: 'none',
          }}
        >
          <Toolbar sx={{ justifyContent: 'space-between' }}>
            <Typography variant="subtitle2" color={TEXT_SECONDARY}>
              Portail Universitaire SmartCampus
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
              {user.email && (
                <Typography variant="body2" color={TEXT_SECONDARY}>
                  {user.email}
                </Typography>
              )}
              {user.role && (
                <Chip
                  label={user.role}
                  size="small"
                  sx={{ bgcolor: '#ECFDF5', color: PRIMARY_MAIN, fontWeight: 700 }}
                />
              )}
            </Box>
          </Toolbar>
        </AppBar>

        {/* Ici s'affiche automatiquement la page active */}
        <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
          <Outlet />
        </Box>
      </Box>
    </Box>
  );
}