import { api } from './api';
import { publicUser } from '../utils/format';

function sanitizeDocument(doc) {
  if (!doc) return doc;
  return { ...doc, uploadedBy: publicUser(doc.uploadedBy) };
}

export async function getDocuments(signal) {
  const { data } = await api.get('/documents', { signal });
  return Array.isArray(data) ? data.map(sanitizeDocument) : [];
}

export async function createDocument(body) {
  const { data } = await api.post('/documents', body);
  return sanitizeDocument(data);
}
