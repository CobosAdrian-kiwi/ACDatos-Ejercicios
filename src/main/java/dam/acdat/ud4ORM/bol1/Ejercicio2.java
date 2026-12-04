package dam.acdat.ud4ORM.bol1;

/*
Ejercicio 2. Recuperar un producto
Implementa un método con la siguiente cabecera:
public static void mostrarProducto(
    EntityManager em, int idProducto
)

El método deberá recuperar el producto cuyo identificador se recibe como parámetro y mostrar todos sus datos por consola.

Si el producto no existe, deberá mostrar un mensaje informativo.

Realiza las siguientes comprobaciones:
- Recuperar un producto con identificador 1.
- Recuperar un producto con identificador 3.
- Intentar recuperar un producto con identificador 9999.
 */

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Scanner;

public class Ejercicio2 {

    public static void main(String[] args) {
        EntityManagerFactory emf = null;
        EntityManager em = null;

        Scanner sc = new Scanner(System.in);

        try {
            emf = Persistence.createEntityManagerFactory("TiendaPU");
            em = emf.createEntityManager();

            int idUsu = -2;

            while (idUsu != -1) {
                System.out.println("Introduce un id a buscar (-1 para salir)");
                idUsu = sc.nextInt();

                if(idUsu != -1){
                    mostrarProducto(em, idUsu);
                }
            }


        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        }finally {
            assert em != null;
            em.close();
            emf.close();
        }
    }

    public static void mostrarProducto(EntityManager em, int idProducto){
        if (em != null){
            Producto producto = em.find(Producto.class, idProducto);
            if (producto != null){
                System.out.println(producto.toString());
            }else{
                System.out.println("No hay un producto con ese identificador");
            }
        }
    }

}
