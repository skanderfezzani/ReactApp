import { api } from './api';
import { publicUser } from '../utils/format';

function sanitizePost(post) {
  if (!post) return post;
  return {
    ...post,
    author: publicUser(post.author),
    comments: Array.isArray(post.comments) ? post.comments.map(sanitizeComment) : [],
  };
}

function sanitizeComment(comment) {
  if (!comment) return comment;
  return { ...comment, author: publicUser(comment.author) };
}

export async function getPosts(signal) {
  const { data } = await api.get('/posts', { signal });
  return Array.isArray(data) ? data.map(sanitizePost) : [];
}

export async function createPost(body) {
  const { data } = await api.post('/posts', body);
  return sanitizePost(data);
}

export async function addComment(postId, content) {
  const { data } = await api.post(`/posts/${postId}/comments`, { content });
  return sanitizeComment(data);
}

export async function deletePost(postId) {
  const { data } = await api.delete(`/posts/${postId}`);
  return data;
}

export async function deleteComment(commentId) {
  const { data } = await api.delete(`/posts/comments/${commentId}`);
  return data;
}
