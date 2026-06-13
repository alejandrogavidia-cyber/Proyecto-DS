import React, { useState, useEffect, useCallback } from 'react';
import ProductList from './components/ProductList';
import ProductForm from './components/ProductForm';
import {
  getProductos,
  createProducto,
  updateProducto,
  deleteProducto,
} from './services/api';
import './App.css';

function App() {
  const [productos, setProductos] = useState([]);
  const [productoSeleccionado, setProductoSeleccionado] = useState(null);
  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  const [loading, setLoading] = useState(false);
  const [alerta, setAlerta] = useState(null);

  const mostrarAlerta = (mensaje, tipo = 'success') => {
    setAlerta({ mensaje, tipo });
    setTimeout(() => setAlerta(null), 4000);
  };

  const cargarProductos = useCallback(async () => {
    setLoading(true);
    try {
      const data = await getProductos();
      setProductos(data);
    } catch (err) {
      mostrarAlerta('Error al cargar los productos. Verifica que el backend esté corriendo.', 'error');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    cargarProductos();
  }, [cargarProductos]);

  const handleNuevo = () => {
    setProductoSeleccionado(null);
    setMostrarFormulario(true);
  };

  const handleEditar = (producto) => {
    setProductoSeleccionado(producto);
    setMostrarFormulario(true);
  };

  const handleCancelar = () => {
    setProductoSeleccionado(null);
    setMostrarFormulario(false);
  };

  const handleGuardar = async (formData) => {
    try {
      if (productoSeleccionado) {
        await updateProducto(productoSeleccionado.id, formData);
        mostrarAlerta(`Producto "${formData.nombre}" actualizado correctamente.`);
      } else {
        await createProducto(formData);
        mostrarAlerta(`Producto "${formData.nombre}" creado correctamente.`);
      }
      setMostrarFormulario(false);
      setProductoSeleccionado(null);
      cargarProductos();
    } catch (err) {
      const mensaje =
        err.response?.data?.message ||
        err.response?.data?.errores
          ? Object.values(err.response.data.errores || {}).join(', ')
          : 'Error al guardar el producto.';
      mostrarAlerta(mensaje, 'error');
    }
  };

  const handleEliminar = async (id, nombre) => {
    if (!window.confirm(`¿Seguro que deseas eliminar "${nombre}"?`)) return;
    try {
      await deleteProducto(id);
      mostrarAlerta(`Producto "${nombre}" eliminado correctamente.`);
      cargarProductos();
    } catch (err) {
      mostrarAlerta(err.response?.data?.message || 'Error al eliminar el producto.', 'error');
    }
  };

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-content">
          <div className="header-brand">
            <span className="header-icon">⚡</span>
            <div>
              <h1>Vertex Electronics</h1>
              <p>Gestión de Componentes Electrónicos</p>
            </div>
          </div>
          <button className="btn btn-primary" onClick={handleNuevo}>
            + Nuevo Producto
          </button>
        </div>
      </header>

      <main className="app-main">
        {alerta && (
          <div className={`alerta alerta-${alerta.tipo}`}>
            <span>{alerta.tipo === 'success' ? '✓' : '✗'}</span>
            {alerta.mensaje}
          </div>
        )}

        {mostrarFormulario && (
          <ProductForm
            producto={productoSeleccionado}
            onGuardar={handleGuardar}
            onCancelar={handleCancelar}
          />
        )}

        <ProductList
          productos={productos}
          loading={loading}
          onEditar={handleEditar}
          onEliminar={handleEliminar}
        />
      </main>

      <footer className="app-footer">
        <p>© 2024 Vertex Electronics · Componentes para estudiantes y universidades</p>
      </footer>
    </div>
  );
}

export default App;
