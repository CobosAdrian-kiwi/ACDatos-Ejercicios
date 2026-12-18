package dam.acdat.ud4ORM;

import jakarta.persistence.*;

@Entity
@Table (name = "fichas_tecnicas")
public class FichaTecnica {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name = "id_ficha_tecnica")
    private Integer id_ficha_tecnica;

    @Column (name = "fabricante", nullable = false)
    private String fabricante;

    @Column (name = "modelo", nullable = false)
    private String modelo;

    @Column (name = "descripcion")
    private String descripcion;

}
