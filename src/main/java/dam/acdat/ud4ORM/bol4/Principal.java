package dam.acdat.ud4ORM.bol4;

import dam.acdat.ud4ORM.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Principal {
    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("TiendaPU");
        EntityManager em = emf.createEntityManager();

        try{

            int idTecladoMecanico = 1;

            Producto TecladoResult = cosultarCatProducto(em, idTecladoMecanico);

            if (TecladoResult != null) {
                System.out.println("Producto: " + TecladoResult.getNombre());
                System.out.println("Categoria: " + TecladoResult.getCategoria().toString());

            }else {
                System.out.println("No hay producto con ese id");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static Producto cosultarCatProducto(EntityManager em, int id){

        if (em != null && id >= 0){
            return em.find(Producto.class, id);
        } else {
            return null;
        }

    }
}
