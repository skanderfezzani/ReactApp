import { api } from './api';
import { publicUser } from '../utils/format';

function sanitizeDocument(doc) {
  if (!doc) return doc;
  return { ...doc, uploadedBy: publicUser(doc.uploadedBy) };
}

export async function getDocuments(moduleName, signal) {
  const params = moduleName ? { module: moduleName } : undefined;
  const { data } = await api.get('/documents', { params, signal });
  return Array.isArray(data) ? data.map(sanitizeDocument) : [];
}

export async function createDocument(body) {
  const { data } = await api.post('/documents', body);
  return sanitizeDocument(data);
}
