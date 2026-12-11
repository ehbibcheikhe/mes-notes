package mr.fst.mesnotes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Matiere {

    @Id
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 80)
    private String intitule;

    @Column(nullable = false)
    private int coefficient;

    protected Matiere() {
    }

    public Matiere(Long id, String code, String intitule, int coefficient) {
        this.id = id;
        this.code = code;
        this.intitule = intitule;
        this.coefficient = coefficient;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getIntitule() {
        return intitule;
    }

    public int getCoefficient() {
        return coefficient;
    }
}
