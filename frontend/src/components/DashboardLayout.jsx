import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import {
  AppBar,
  Box,
  Button,
  Drawer,
  List,
  ListItemButton,
  ListItemText,
  Toolbar,
  Typography,
  Chip,
} from '@mui/material';
import LogoutIcon from '@mui/icons-material/Logout';
import { authService } from '../services/authService';

const DRAWER_WIDTH = 240;

const MENUS_BY_ROLE = {
  ADMIN: [
    { label: 'Tableau de bord', path: '/admin/dashboard' },
    { label: 'Formations', path: '/admin/formations' },
    { label: 'Étudiants', path: '/admin/etudiants' },
    { label: 'Enseignants', path: '/admin/enseignants' },
    { label: 'Planification', path: '/admin/planification' },
    { label: 'Délibérations', path: '/admin/deliberations' },
  ],
  ENSEIGNANT: [
    { label: 'Tableau de bord', path: '/enseignant/dashboard' },
    { label: 'Emploi du temps', path: '/emploi-du-temps' },
  ],
  ETUDIANT: [
    { label: 'Tableau de bord', path: '/etudiant/dashboard' },
    { label: 'Ma fiche', path: '/etudiant/fiche' },
    { label: 'Mes notes', path: '/etudiant/notes' },
    { label: 'Emploi du temps', path: '/emploi-du-temps' },
  ],
};

export default function DashboardLayout({ title, children }) {
  const navigate = useNavigate();
  const location = useLocation();
  const user = authService.getCurrentUser() || {};
  const menuItems = MENUS_BY_ROLE[user.role] || [];

  const handleLogout = () => {
    authService.logout();
    navigate('/login');
  };

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: '#f5f6fa' }}>
      <AppBar position="fixed" sx={{ zIndex: (theme) => theme.zIndex.drawer + 1 }}>
        <Toolbar sx={{ justifyContent: 'space-between' }}>
          <Typography variant="h6" noWrap fontWeight="bold">
            SmartCampus — {title}
          </Typography>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <Typography variant="body2">{user.email}</Typography>
            <Chip label={user.role} color="secondary" size="small" />
            <Button
              color="inherit"
              startIcon={<LogoutIcon />}
              onClick={handleLogout}
            >
              Déconnexion
            </Button>
          </Box>
        </Toolbar>
      </AppBar>

      <Drawer
        variant="permanent"
        sx={{
          width: DRAWER_WIDTH,
          flexShrink: 0,
          '& .MuiDrawer-paper': { width: DRAWER_WIDTH, boxSizing: 'border-box' },
        }}
      >
        <Toolbar />
        <List>
          {menuItems.map((item) => (
            <ListItemButton
              key={item.path}
              selected={location.pathname === item.path}
              onClick={() => navigate(item.path)}
            >
              <ListItemText primary={item.label} />
            </ListItemButton>
          ))}
        </List>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
        <Toolbar />
        {children}
      </Box>
    </Box>
  );
}