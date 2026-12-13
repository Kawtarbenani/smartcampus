import axios from 'axios';

const API_URL = 'http://localhost:8081/api/admin';

const getAuthHeaders = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const token = user.token || localStorage.getItem('token');
  return { headers: { Authorization: `Bearer ${token}` } };
};

export const adminService = {
  getDashboardStats: () =>
    axios.get(`${API_URL}/dashboard`, getAuthHeaders()).then((r) => r.data),
};