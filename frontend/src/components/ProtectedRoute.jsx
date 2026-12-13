import React from 'react';
import { Navigate } from 'react-router-dom';
import { authService } from '../services/authService';

const ROLE_HOME = {
  ADMIN: '/admin/dashboard',
  ENSEIGNANT: '/enseignant/dashboard',
  ETUDIANT: '/etudiant/dashboard',
};

export default function ProtectedRoute({ children, allowedRoles }) {
  const user = authService.getCurrentUser();

  if (!user || !user.token) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to={ROLE_HOME[user.role] || '/login'} replace />;
  }

  return children;
}