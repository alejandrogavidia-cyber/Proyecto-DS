import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api/productos';

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

export const getProductos = async () => {
  const { data } = await api.get('/');
  return data;
};

export const getProductoById = async (id) => {
  const { data } = await api.get(`/${id}`);
  return data;
};

export const createProducto = async (producto) => {
  const { data } = await api.post('/', producto);
  return data;
};

export const updateProducto = async (id, producto) => {
  const { data } = await api.put(`/${id}`, producto);
  return data;
};

export const deleteProducto = async (id) => {
  await api.delete(`/${id}`);
};
