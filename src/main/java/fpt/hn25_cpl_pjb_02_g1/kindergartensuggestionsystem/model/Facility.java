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
@Table(name = "facilities")
public class Facility {
    @Id
    @Column(name = "facility_id", nullable = false)
    private Integer id;

    @Column(name = "facility_name", nullable = false)
    private String facilityName;

    public Facility() {

    }

    public Facility(Integer facilityId) {
        this.id = facilityId;
    }

}