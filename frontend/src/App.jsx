import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import Formations from './pages/Formations';
import Etudiants from './pages/Etudiants';
import Enseignants from './pages/Enseignants';
import AdminDashboard from './pages/AdminDashboard';
import EnseignantDashboard from './pages/EnseignantDashboard';
import EtudiantDashboard from './pages/EtudiantDashboard';
import EtudiantFiche from './pages/EtudiantFiche';
import Planification from './pages/Planification';
import EmploiDuTemps from './pages/EmploiDuTemps';
import SaisieNotes from './pages/SaisieNotes';
import EtudiantNotes from './pages/EtudiantNotes';
import AdminDeliberations from './pages/AdminDeliberations';
import ProtectedRoute from './components/ProtectedRoute';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />

        {/* Routes Admin */}
        <Route
          path="/admin/dashboard"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/formations"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <Formations />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/etudiants"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <Etudiants />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/enseignants"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <Enseignants />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/planification"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <Planification />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/deliberations"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <AdminDeliberations />
            </ProtectedRoute>
          }
        />

        {/* Routes Enseignant */}
        <Route
          path="/enseignant/dashboard"
          element={
            <ProtectedRoute allowedRoles={['ENSEIGNANT']}>
              <EnseignantDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/enseignant/modules/:moduleId/notes"
          element={
            <ProtectedRoute allowedRoles={['ENSEIGNANT']}>
              <SaisieNotes />
            </ProtectedRoute>
          }
        />

        {/* Routes Étudiant */}
        <Route
          path="/etudiant/dashboard"
          element={
            <ProtectedRoute allowedRoles={['ETUDIANT']}>
              <EtudiantDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/etudiant/fiche"
          element={
            <ProtectedRoute allowedRoles={['ETUDIANT']}>
              <EtudiantFiche />
            </ProtectedRoute>
          }
        />
        <Route
          path="/etudiant/notes"
          element={
            <ProtectedRoute allowedRoles={['ETUDIANT']}>
              <EtudiantNotes />
            </ProtectedRoute>
          }
        />

        {/* Route partagée */}
        <Route
          path="/emploi-du-temps"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'ENSEIGNANT', 'ETUDIANT']}>
              <EmploiDuTemps />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </Router>
  );
}

export default App;