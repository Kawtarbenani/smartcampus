import axios from 'axios';

const ADMIN_API_URL = 'http://localhost:8081/api/admin/etudiants';
const ETUDIANT_API_URL = 'http://localhost:8081/api/etudiant';

const getAuthHeaders = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const token = user.token || localStorage.getItem('token');
  return { headers: { Authorization: `Bearer ${token}` } };
};

export const etudiantService = {
  // --- Espace Admin ---
  getAll: (search = '', filiereId = '') =>
    axios.get(ADMIN_API_URL, {
      ...getAuthHeaders(),
      params: {
        search: search || undefined,
        filiereId: filiereId || undefined,
      },
    }).then(r => r.data),

  create: (data) =>
    axios.post(ADMIN_API_URL, data, getAuthHeaders()).then(r => r.data),

  update: (id, data) =>
    axios.put(`${ADMIN_API_URL}/${id}`, data, getAuthHeaders()).then(r => r.data),

  remove: (id) =>
    axios.delete(`${ADMIN_API_URL}/${id}`, getAuthHeaders()),

  // --- Espace Étudiant ---
  getMaFiche: () =>
    axios.get(`${ETUDIANT_API_URL}/fiche`, getAuthHeaders()).then(r => r.data),

  getMesNotes: () =>
    axios.get(`${ETUDIANT_API_URL}/notes`, getAuthHeaders()).then(r => r.data),

  getMesDeliberations: () =>
    axios.get(`${ETUDIANT_API_URL}/deliberations`, getAuthHeaders()).then(r => r.data),

  downloadRelevePdf: async () => {
    const res = await axios.get(`${ETUDIANT_API_URL}/releve-notes/pdf`, {
      ...getAuthHeaders(),
      responseType: 'blob',
    });
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'releve_notes.pdf');
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};