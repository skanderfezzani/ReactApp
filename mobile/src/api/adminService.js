import { api } from './api';

/** Routes /admin/** — réservées au rôle ADMIN. Un autre rôle reçoit 403. */

export async function getUsers(signal) {
  const { data } = await api.get('/admin/users', { signal });
  return Array.isArray(data) ? data : [];
}

export async function createUser(body) {
  const { data } = await api.post('/admin/users', body);
  return data;
}

export async function updateUser(id, body) {
  const { data } = await api.put(`/admin/users/${id}`, body);
  return data;
}

export async function deleteUser(id) {
  const { data } = await api.delete(`/admin/users/${id}`);
  return data;
}

export async function toggleUserStatus(id) {
  const { data } = await api.patch(`/admin/users/${id}/status`);
  return data;
}
