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
public class SchoolUtilityId implements java.io.Serializable {
    private static final long serialVersionUID = 3704994828302786028L;
    @Column(name = "school_id", nullable = false)
    private Integer schoolId;

    @Column(name = "utility_id", nullable = false)
    private Integer utilityId;

    public SchoolUtilityId() {

    }

    public SchoolUtilityId(Integer id, Integer utilityId) {
        this.schoolId = id;
        this.utilityId = utilityId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        SchoolUtilityId entity = (SchoolUtilityId) o;
        return Objects.equals(this.utilityId, entity.utilityId) &&
                Objects.equals(this.schoolId, entity.schoolId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(utilityId, schoolId);
    }

}