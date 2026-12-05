import axios from 'axios';

const API_URL = 'http://localhost:8081/api/admin';

const getAuthHeaders = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const token = user.token || localStorage.getItem('token');
  return { headers: { Authorization: `Bearer ${token}` } };
};

export const planificationService = {
  getSalles: () => axios.get(`${API_URL}/salles`, getAuthHeaders()).then(r => r.data),
  createSalle: (data) => axios.post(`${API_URL}/salles`, data, getAuthHeaders()).then(r => r.data),

  getSeances: () => axios.get(`${API_URL}/seances`, getAuthHeaders()).then(r => r.data),
  createSeance: (data) => axios.post(`${API_URL}/seances`, data, getAuthHeaders()).then(r => r.data),
  deleteSeance: (id) => axios.delete(`${API_URL}/seances/${id}`, getAuthHeaders()),
};