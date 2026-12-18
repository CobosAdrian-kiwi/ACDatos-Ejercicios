package dam.acdat.ud4ORM;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table (name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name = "id_categoria")
    private Integer categoria;

    @Column (name = "nombre", nullable = false, unique = true)
    private String nombre;

    @OneToMany (mappedBy = "categoria")
    private List<Producto> productos = new ArrayList<>();


    @Override
    public String toString() {
        return nombre;
    }
}
