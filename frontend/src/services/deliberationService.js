import axios from 'axios';

const API_URL = 'http://localhost:8081/api/admin/deliberations';

const getAuthHeaders = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const token = user.token || localStorage.getItem('token');
  return { headers: { Authorization: `Bearer ${token}` } };
};

export const deliberationService = {
  getBySemestre: (semestreId) =>
    axios.get(`${API_URL}/semestre/${semestreId}`, getAuthHeaders()).then(r => r.data),

  validerSemestre: (semestreId) =>
    axios.post(`${API_URL}/semestre/${semestreId}/valider`, {}, getAuthHeaders()).then(r => r.data),
};