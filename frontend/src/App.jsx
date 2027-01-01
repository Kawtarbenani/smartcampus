import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ThemeProvider, CssBaseline } from '@mui/material';
import theme from './theme';
import Layout from './components/Layout';

import Welcome from './pages/Welcome';
import Login from './pages/Login';
import Formations from './pages/Formations';
import Etudiants from './pages/Etudiants';
import Enseignants from './pages/Enseignants';
import AdminDeliberations from './pages/AdminDeliberations';
import EnseignantDashboard from './pages/EnseignantDashboard';
import SaisieNotes from './pages/SaisieNotes';
import EtudiantFiche from './pages/EtudiantFiche';
import EtudiantNotes from './pages/EtudiantNotes';
import EmploiDuTemps from './pages/EmploiDuTemps';
import Planification from './pages/Planification';

export default function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Router>
        <Routes>
          {/* Page Login sans sidebar */}
          <Route path="/" element={<Welcome />} />
          <Route path="/login" element={<Login />} />

          {/* Toutes les autres pages AVEC la sidebar et le header */}
          <Route element={<Layout />}>
            <Route path="/admin/formations" element={<Formations />} />
            <Route path="/admin/etudiants" element={<Etudiants />} />
            <Route path="/admin/enseignants" element={<Enseignants />} />
            <Route path="/admin/planification" element={<Planification />} />
            <Route path="/admin/deliberations" element={<AdminDeliberations />} />
            <Route path="/enseignant/dashboard" element={<EnseignantDashboard />} />
            <Route path="/enseignant/notes" element={<SaisieNotes />} />
            <Route path="/enseignant/notes/:moduleId" element={<SaisieNotes />} />
            <Route path="/etudiant/fiche" element={<EtudiantFiche />} />
            <Route path="/etudiant/notes" element={<EtudiantNotes />} />
            <Route path="/emploi-du-temps" element={<EmploiDuTemps />} />
            <Route path="*" element={<Navigate to="/" />} />
          </Route>

          <Route path="*" element={<Navigate to="/login" />} />
        </Routes>
      </Router>
    </ThemeProvider>
  );
}