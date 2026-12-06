import axios from 'axios';

export const emploiDuTempsService = {
  getMonEmploiDuTemps: () => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    const token = user.token || localStorage.getItem('token');
    const role = user.role;

    const url = role === 'ENSEIGNANT'
      ? 'http://localhost:8081/api/enseignant/emploi-du-temps'
      : 'http://localhost:8081/api/etudiant/emploi-du-temps';

    return axios.get(url, {
      headers: { Authorization: `Bearer ${token}` }
    }).then(r => r.data);
  }
};