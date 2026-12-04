package dam.acdat.ud4ORM.bol1;

/*
Ejercicio 3. Registrar un producto introducido por teclado
Desarrolla un programa que solicite al usuario los siguientes datos:
- Nombre del producto.
- Precio.
- Stock.
A partir de los datos introducidos, crea un objeto Producto y almacénalo en la base de datos utilizando Hibernate.

Una vez almacenado, muestra el identificador generado y los datos del producto.

Comprueba que la información aparece correctamente en MySQL Workbench.
 */

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.util.Scanner;

public class Ejercicio3 {
    public static void main(String[] args) {

        EntityManagerFactory emf = null;
        EntityManager em = null;

        Scanner sc = new Scanner(System.in);

        try{
            emf = Persistence.createEntityManagerFactory("TiendaPU");
            em = emf.createEntityManager();

            System.out.println("Introduce el nombre del producto a añadir:");
            String nombre = sc.nextLine();

            System.out.println("Introduce el precio del producto:");
            BigDecimal precio = sc.nextBigDecimal();
            sc.nextLine();

            System.out.println("Stock:");
            int stock = sc.nextInt();

            Producto producto = new Producto(nombre, precio, stock);

            em.getTransaction().begin();

            em.persist(producto);

            em.getTransaction().commit();

            System.out.println("Identificador generado: " + producto.getId());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }finally {
            assert em != null;
            em.close();
            emf.close();
        }
    }
}
