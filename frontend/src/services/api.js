import axios from 'axios';

const BASE_URL = 'http://localhost:8080/library-management-system/api';

const api = axios.create({ baseURL: BASE_URL });

// Auth
export const login = (email, password) =>
  api.post('/login', { email, password });

export const register = (data) =>
  api.post('/register', data);

// Books
export const getBooks = (search = '') =>
  api.get(`/books${search ? `?search=${search}` : ''}`);

export const addBook = (book) =>
  api.post('/books', book);

export const updateBook = (book) =>
  api.put('/books', book);

export const deleteBook = (id) =>
  api.delete(`/books/${id}`);

// Members
export const getMembers = () =>
  api.get('/members');

export const deleteMember = (id) =>
  api.delete(`/members/${id}`);

// Borrow
export const getAllRecords = () =>
  api.get('/borrow');

export const getMyRecords = (userId) =>
  api.get(`/borrow?userId=${userId}`);

export const getOverdueRecords = () =>
  api.get('/borrow/overdue');

export const borrowBook = (userId, bookId) =>
  api.post('/borrow', { userId, bookId });

export const returnBook = (recordId) =>
  api.put('/borrow', { recordId });
