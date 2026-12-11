import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import Formations from './pages/Formations';
import Etudiants from './pages/Etudiants';
import Enseignants from './pages/Enseignants';
import EnseignantDashboard from './pages/EnseignantDashboard';
import EtudiantFiche from './pages/EtudiantFiche';
import Planification from './pages/Planification';
import EmploiDuTemps from './pages/EmploiDuTemps';
import SaisieNotes from './pages/SaisieNotes';
import EtudiantNotes from './pages/EtudiantNotes';
import AdminDeliberations from './pages/AdminDeliberations';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        {/* Redirection automatique de la racine / vers /login */}
        <Route path="/admin/formations" element={<Formations />} />
        <Route path="/admin/etudiants" element={<Etudiants />} />
        <Route path="/admin/enseignants" element={<Enseignants />} />
        <Route path="/enseignant/dashboard" element={<EnseignantDashboard />} />
        <Route path="/etudiant/fiche" element={<EtudiantFiche />} />
        <Route path="/emploi-du-temps" element={<EmploiDuTemps />} />
	      <Route path="/admin/planification" element={<Planification />} />
        <Route path="/enseignant/modules/:moduleId/notes" element={<SaisieNotes />} />
        <Route path="/etudiant/notes" element={<EtudiantNotes />} />
        <Route path="/admin/deliberations" element={<AdminDeliberations />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </Router>
  );
}

export default App;