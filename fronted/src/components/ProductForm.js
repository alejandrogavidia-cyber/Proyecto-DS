import React, { useState, useEffect } from 'react';

const VACIO = { nombre: '', descripcion: '', precio: '', stock: '' };

function ProductForm({ producto, onGuardar, onCancelar }) {
  const [form, setForm] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    if (producto) {
      setForm({
        nombre: producto.nombre || '',
        descripcion: producto.descripcion || '',
        precio: producto.precio ?? '',
        stock: producto.stock ?? '',
      });
    } else {
      setForm(VACIO);
    }
    setErrores({});
  }, [producto]);

  const validar = () => {
    const e = {};
    if (!form.nombre.trim()) {
      e.nombre = 'El nombre es obligatorio.';
    }
    if (!form.descripcion.trim()) {
      e.descripcion = 'La descripción es obligatoria.';
    }
    const precio = parseFloat(form.precio);
    if (form.precio === '' || isNaN(precio)) {
      e.precio = 'El precio es obligatorio.';
    } else if (precio <= 0) {
      e.precio = 'El precio debe ser mayor a 0.';
    }
    const stock = parseInt(form.stock, 10);
    if (form.stock === '' || isNaN(stock)) {
      e.stock = 'El stock es obligatorio.';
    } else if (stock < 0) {
      e.stock = 'El stock no puede ser negativo.';
    }
    return e;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    if (errores[name]) {
      setErrores((prev) => ({ ...prev, [name]: undefined }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const e2 = validar();
    if (Object.keys(e2).length > 0) {
      setErrores(e2);
      return;
    }
    setEnviando(true);
    try {
      await onGuardar({
        nombre: form.nombre.trim(),
        descripcion: form.descripcion.trim(),
        precio: parseFloat(form.precio),
        stock: parseInt(form.stock, 10),
      });
    } finally {
      setEnviando(false);
    }
  };

  const esEdicion = Boolean(producto);

  return (
    <div className="form-card">
      <div className="form-header">
        <h2>{esEdicion ? `✏ Editar: ${producto.nombre}` : '+ Nuevo Producto'}</h2>
        <button className="btn btn-secondary btn-sm" onClick={onCancelar}>
          ✕ Cerrar
        </button>
      </div>

      <div className="form-body">
        <form onSubmit={handleSubmit} noValidate>
          <div className="form-grid">
            {/* Nombre */}
            <div className="form-group">
              <label htmlFor="nombre">Nombre *</label>
              <input
                id="nombre"
                name="nombre"
                type="text"
                placeholder="Ej: Arduino Uno R3"
                value={form.nombre}
                onChange={handleChange}
                className={errores.nombre ? 'input-error' : ''}
                maxLength={100}
              />
              {errores.nombre && <span className="error-msg">{errores.nombre}</span>}
            </div>

            {/* Precio */}
            <div className="form-group">
              <label htmlFor="precio">Precio (S/) *</label>
              <input
                id="precio"
                name="precio"
                type="number"
                placeholder="Ej: 45.90"
                value={form.precio}
                onChange={handleChange}
                className={errores.precio ? 'input-error' : ''}
                min="0.01"
                step="0.01"
              />
              {errores.precio && <span className="error-msg">{errores.precio}</span>}
            </div>

            {/* Descripción */}
            <div className="form-group full-width">
              <label htmlFor="descripcion">Descripción *</label>
              <textarea
                id="descripcion"
                name="descripcion"
                placeholder="Ej: Microcontrolador para proyectos de electrónica y prototipado"
                value={form.descripcion}
                onChange={handleChange}
                className={errores.descripcion ? 'input-error' : ''}
                rows={3}
              />
              {errores.descripcion && <span className="error-msg">{errores.descripcion}</span>}
            </div>

            {/* Stock */}
            <div className="form-group">
              <label htmlFor="stock">Stock (unidades) *</label>
              <input
                id="stock"
                name="stock"
                type="number"
                placeholder="Ej: 50"
                value={form.stock}
                onChange={handleChange}
                className={errores.stock ? 'input-error' : ''}
                min="0"
                step="1"
              />
              {errores.stock && <span className="error-msg">{errores.stock}</span>}
            </div>
          </div>

          <div className="form-actions">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={onCancelar}
              disabled={enviando}
            >
              Cancelar
            </button>
            <button
              type="submit"
              className="btn btn-success"
              disabled={enviando}
            >
              {enviando ? 'Guardando...' : esEdicion ? '✓ Actualizar' : '✓ Crear Producto'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default ProductForm;
