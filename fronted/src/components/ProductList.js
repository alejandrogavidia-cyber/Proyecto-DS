import React from 'react';

function stockClase(stock) {
  if (stock === 0) return 'stock-out';
  if (stock <= 5)  return 'stock-low';
  return 'stock-ok';
}

function stockTexto(stock) {
  if (stock === 0) return '✗ Agotado';
  if (stock <= 5)  return `⚠ ${stock} uds.`;
  return `✓ ${stock} uds.`;
}

function formatPrecio(precio) {
  return new Intl.NumberFormat('es-PE', {
    style: 'currency',
    currency: 'PEN',
  }).format(precio);
}

function ProductList({ productos, loading, onEditar, onEliminar }) {
  if (loading) {
    return (
      <div className="list-card">
        <div className="loading-state">
          <div className="spinner"></div>
          <p>Cargando productos...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="list-card">
      <div className="list-header">
        <h2>Catálogo de Productos</h2>
        <span className="badge">{productos.length} productos</span>
      </div>

      {productos.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">📦</span>
          <h3>Sin productos registrados</h3>
          <p>Haz clic en "Nuevo Producto" para agregar el primero.</p>
        </div>
      ) : (
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Nombre</th>
                <th>Descripción</th>
                <th>Precio</th>
                <th>Stock</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {productos.map((p) => (
                <tr key={p.id}>
                  <td className="col-id">#{p.id}</td>
                  <td className="col-nombre">{p.nombre}</td>
                  <td className="col-descripcion" title={p.descripcion}>
                    {p.descripcion || '—'}
                  </td>
                  <td className="col-precio">{formatPrecio(p.precio)}</td>
                  <td>
                    <span className={`stock-badge ${stockClase(p.stock)}`}>
                      {stockTexto(p.stock)}
                    </span>
                  </td>
                  <td>
                    <div className="acciones">
                      <button
                        className="btn btn-warning btn-sm"
                        onClick={() => onEditar(p)}
                        title="Editar producto"
                      >
                        ✏ Editar
                      </button>
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => onEliminar(p.id, p.nombre)}
                        title="Eliminar producto"
                      >
                        🗑 Eliminar
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default ProductList;
