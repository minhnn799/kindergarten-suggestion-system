package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "school_type")
public class SchoolType {
    @Id
    @Column(name = "type_id", nullable = false)
    private Integer id;

    @Column(name = "type_name", nullable = false)
    private String typeName;

    public SchoolType() {

    }


    public SchoolType(Integer id, String typeName) {
        this.id = id;
        this.typeName = typeName;
    }
}