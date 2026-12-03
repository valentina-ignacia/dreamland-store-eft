DreamLand Store

- Integrantes: Liset Tejada - Valentina Mora

- Nombre del negocio y  descripción:
  DreamLand Store: Tienda especializada en la venta de videojuegos físicos y consolas de distintas marcas y plataformas. El negocio necesita una aplicación de escritorio para administrar sus productos, controlar sus existencias, registrar proveedores y calcular automáticamente los precios de venta. La aplicación permitirá registrar, buscar, modificar y eliminar productos, manteniendo toda la información en una base de datos MySQL.

- Elemento principal, datos comúnes y subtipos:
  Principal: Producto
  Datos comúnes: código - nombre - marca - costo de compra - stock
  Tipo 1: Videojuegos: plataforma - género
  Tipo 2: Consola Tipo de consola (sobremesa - portatil -  híbrida) - Almacenamiento

- Valor calculado y regla de cálculo: El valor calculado será el precio de venta del producto, obtenido a partir de su costo de compra.
  Videojuego: costo de compra más un recargo del 30 %.
  Consola: costo de compra más un recargo del 20 %.
  Cada clase implementará su propia versión del método calcularPrecioVenta().

- Comportamiento común y tipos que lo comparten: Interfaz: Grantizable, establecerá el método obtenerMesesGarantia().
  Videojuego: 6 meses de garantía.
  Consola: 12 meses de garantía.

- Entidad relacionada y sus datos: Proveedor: entidad encargada de suministrar los productos a la tienda. Un proveedor podrá tener varios videojuegos o consolas asociadas
  Atributos:
  ID del proveedor (generado automáticamente).
  Nombre de la empresa (obligatorio).
  Teléfono de contacto (9 dígitos).
  Correo electrónico (formato válido).

- Identificador único: 
  Videojuegos: VID-0001 (Ejemplo: VID-0025)
  Consolas: CON-0001 (Ejemplo: CON-0142)

 - Valores del estadon en orden: 
  Disponible
  Sin stock
  Descontinuado

- Variantes asignadas por el docente:

  - Capacidad por tipo
  Cada tipo admite una cantidad máxima de productos, sin contar aquellos que se encuentren en el último estado   (Descontinuado).
  Videojuegos: máximo 100 productos.
  Consolas: máximo 30 productos.
  Si se supera la capacidad establecida, el sistema rechazará el registro e informará el motivo.

  - Estado visible en la tabla
    Cada fila de la tabla principal tendrá un estilo visual diferente según el estado del producto:
    Disponible
    Sin stock
    Descontinuado

  

