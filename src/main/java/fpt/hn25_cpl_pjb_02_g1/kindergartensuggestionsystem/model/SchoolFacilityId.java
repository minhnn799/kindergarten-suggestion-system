package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.util.Objects;

@Getter
@Setter
@Embeddable
public class SchoolFacilityId implements java.io.Serializable {
    private static final long serialVersionUID = 5462819894997492988L;
    @Column(name = "school_id", nullable = false)
    private Integer schoolId;

    @Column(name = "facility_id", nullable = false)
    private Integer facilityId;

    public SchoolFacilityId() {

    }

    public SchoolFacilityId(Integer id, Integer facilityId) {
        this.schoolId = id;
        this.facilityId = facilityId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        SchoolFacilityId entity = (SchoolFacilityId) o;
        return Objects.equals(this.facilityId, entity.facilityId) &&
                Objects.equals(this.schoolId, entity.schoolId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(facilityId, schoolId);
    }

}