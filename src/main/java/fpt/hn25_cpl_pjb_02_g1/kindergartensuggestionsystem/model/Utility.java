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
@Table(name = "utilities")
public class Utility {
    @Id
    @Column(name = "utility_id", nullable = false)
    private Integer id;

    @Column(name = "utility_name", nullable = false)
    private String utilityName;

    public Utility() {

    }

    public Utility(Integer utilityId) {
        this.id = utilityId;
    }

}