package dam.acdat.ud4ORM.bol1;

/*
Ejercicio 1. Almacenar nuevos productos
Crea tres objetos de la clase Producto con los siguientes datos:
Nombre				Precio		Stock
Memoria USB 64GB	12,95 €		25
Altavoces Bluetooth	45,50 €		10
Cable HDMI			8,99 €		40

Almacena los tres productos utilizando el método persist().

Todos los productos deberán almacenarse dentro de una misma transacción.

Muestra por consola los identificadores generados y comprueba mediante
MySQL Workbench que los productos se han insertado correctamente.
 */

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;

public class Ejercicio1 {
    public static void main(String[] args) {

        EntityManagerFactory emf = null;
        EntityManager em = null;
        try {
            emf = Persistence.createEntityManagerFactory("TiendaPU");
            em = emf.createEntityManager();

            Producto producto = new Producto("Memoria USB 64GB", new BigDecimal("12.95"), 25);
            Producto producto1 = new Producto("Altavoces Bluetooth", new BigDecimal("45.50"), 10);
            Producto producto2 = new Producto("Cable HDMI", new BigDecimal("8.99"), 40);

            em.getTransaction().begin();

            em.persist(producto);
            em.persist(producto1);
            em.persist(producto2);

            em.getTransaction().commit();

            System.out.println("Identificadores generados: " + producto.getId() + " " + producto1.getId() + " " +producto2.getId());
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        }

    }
}
