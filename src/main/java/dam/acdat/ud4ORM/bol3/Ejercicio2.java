package dam.acdat.ud4ORM.bol3;

/*
Ejercicio 2. Consultar y modificar un producto
Implementa los siguientes métodos:
public static void mostrarProducto(
        EntityManager em, int id)


public static void actualizarPrecio(
        EntityManager em, int id, BigDecimal nuevoPrecio)


El primer método deberá mostrar todos los datos del producto cuyo identificador se recibe como parámetro.

El segundo deberá recuperar el producto y modificar su precio.

Requisitos:
- Comprobar que el producto existe.
- No permitir precios negativos.
- Mostrar el precio anterior y el nuevo.
- Utilizar el mecanismo de Dirty Checking.
- Gestionar correctamente la transacción.
Realiza una prueba con un producto existente, otra con un identificador inexistente y otra con un precio negativo.

 */

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;

public class Ejercicio2 {
    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("TiendaPU");
        EntityManager em = emf.createEntityManager();

        int id = 1;
        BigDecimal nuevo_precio = new BigDecimal("-10.16");

        actualizarPrecio(em, id, nuevo_precio);

    }

    public static void mostrarProducto(EntityManager em, int id){
        Producto producto = em.find(Producto.class, id);
        if (producto != null) {
            System.out.println(producto );
        } else {
            System.out.println("El producto no existe.");
        }
    }

    public static void actualizarPrecio(EntityManager em, int id, BigDecimal nuevoPrecio) {
        EntityTransaction tx = em.getTransaction();
        try {
            if (nuevoPrecio.compareTo(BigDecimal.ZERO) > 0) {
                tx.begin();

                // 1. Al hacer find(), el objeto entra en estado Managed (Hibernate lo vigila)
                Producto producto = em.find(Producto.class, id);

                if (producto == null) {
                    throw new Exception("Producto no encontrado");
                }

                mostrarProducto(em, id);

                // 2. Modificas el atributo directamente (SIN detach y SIN merge)
                producto.setPrecio(nuevoPrecio);

                // 3. Al hacer commit(), el dirty checking detecta el cambio y lanza el UPDATE solo
                tx.commit();
                System.out.println("Precio actualizado por dirty checking.");
                mostrarProducto(em, id);

            }else {
                throw new Exception("Precio menor que 0");
            }

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error: " + e.getMessage());
        }
    }
}
