package dam.acdat.ud4ORM.bol3;

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PrincipalS3 {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("TiendaPU");
        EntityManager em = emf.createEntityManager();

        try {
            //Insercion
            Producto producto = new Producto("Impresora laser", new BigDecimal("129.95"), 10);

            em.getTransaction().begin();
            em.persist(producto);
            em.getTransaction().commit();

            System.out.println("Producto insertado correctamente.");
            System.out.println("ID generado: " + producto.getId());

            //Insertar varios productos
            Producto p1 = new Producto("Microfono USB", new BigDecimal("39.95"), 12);
            Producto p2 = new Producto("Alfombrilla gaming", new BigDecimal("14.95"), 25);
            Producto p3 = new Producto("Hub USB", new BigDecimal("19.95"), 15);

            em.getTransaction().begin();
            em.persist(p1);
            em.persist(p2);
            em.persist(p3);
            em.getTransaction().commit();

            //Búsqueda
            Producto producto2 = em.find(Producto.class, 1);

            if (producto2 != null) {
                System.out.println(producto2);
            } else {
                System.out.println("El producto no existe.");
            }

            //Modificacion de objeto gestionado
            em.getTransaction().begin();

            Producto producto4 = em.find(Producto.class, 1);
            if (producto4 != null) {
                producto4.setPrecio(new BigDecimal("54.95"));
                em.getTransaction().commit();
                System.out.println("Precio actualizado.");
            } else {
                em.getTransaction().rollback();
                System.out.println("El producto no existe.");
            }

            //Modificacion de objeto separado
            Producto producto5 = em.find(Producto.class, 1);
            if (producto5 != null) {
                em.detach(producto5);

                producto5.setPrecio(new BigDecimal("45.95"));

                em.getTransaction().begin();

                Producto productoGestionado = em.merge(producto5);

                em.getTransaction().commit();
            }

            //Eliminación de objeto
            em.getTransaction().begin();
            Producto producto6 = em.find(Producto.class, 5);
            if (producto6 != null) {
                em.remove(producto6);
                em.getTransaction().commit();
            }

            //Eliminación de objeto separado
            Producto producto7 = em.find(Producto.class, 4);
            if (producto7 != null) {
                em.detach(producto7);
                em.getTransaction().begin();
                Producto gestionado = em.merge(producto7);
                em.remove(gestionado);
                em.getTransaction().commit();
            }

            //Estructura de transacción
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();

                // Operaciones sobre las entidades

                tx.commit();
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error: " + e.getMessage());
            }

            //Ejemplo: Queremos incrementar en cinco unidades el stock de dos productos. Si alguno de ellos no existe, no debe modificarse ninguno.
            EntityTransaction tx2 = em.getTransaction();
            try {
                tx2.begin();
                Producto p4 = em.find(Producto.class, 1);
                if (p4 == null) {
                    throw new IllegalArgumentException("El primer producto no existe.");
                }
                p4.setStock(p4.getStock() + 5);
                Producto p5 = em.find(Producto.class, 2);
                if (p5 == null) {
                    throw new IllegalArgumentException("El segundo producto no existe.");
                }
                p5.setStock(p5.getStock() + 5);
                tx2.commit();
                System.out.println("Productos actualizados correctamente.");
            } catch (Exception e) {
                if (tx2.isActive()) {
                    tx2.rollback();
                }
                System.out.println("Operacion cancelada: " + e.getMessage());
            }

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Error: " + e.getMessage());
        } finally {
            em.close();
            emf.close();
        }
    }
}

