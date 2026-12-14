package dam.acdat.ud4ORM.bol3;

/*
Ejercicio 1. Registrar un producto
Implementa el método:
public static void insertarProducto(
        EntityManager em, String nombre,
        BigDecimal precio, int stock)


El método deberá crear un objeto Producto, almacenarlo en la base de datos y mostrar el identificador generado.

Antes de realizar la inserción, comprueba que el precio y el stock no sean negativos.

Gestiona correctamente la transacción y las posibles excepciones.

Realiza las siguientes pruebas:
Nombre				Precio		Stock	Resultado esperado
Router WiFi			69,95 €		10		Inserción correcta.
Adaptador Bluetooth	12,95 €		20		Inserción correcta.
Cable de red		-5,00 €		15		Operación rechazada.
Tarjeta de sonido	35,00 €		-3		Operación rechazada.
 */

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.util.Scanner;

public class Ejercicio1 {
    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("TiendaPU");
        EntityManager em = emf.createEntityManager();

        Scanner sc = new Scanner(System.in);

        try {

            System.out.println("Insertar nombre: ");
            String nombre = sc.nextLine();

            System.out.println("Insertar precio");
            BigDecimal precio = new BigDecimal(sc.nextDouble());
            sc.nextLine();

            System.out.println("Insertar stock");
            int stock = sc.nextInt();
            sc.nextLine();

            insertarProducto(em, nombre, precio, stock);


        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static void insertarProducto(EntityManager em, String nombre, BigDecimal precio, int stock){

        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0 || stock < 0) {
            System.err.println("Operación rechazada: el precio y el stock no pueden ser negativos.");
            return;
        }else{
            Producto producto = new Producto(nombre, precio, stock);

            em.getTransaction().begin();
            em.persist(producto);
            em.getTransaction().commit();

            System.out.println("Producto insertado correctamente.");
            System.out.println("ID generado: " + producto.getId());
        }

    }
}
