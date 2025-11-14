package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class ChildReceivingId implements java.io.Serializable {
    private static final long serialVersionUID = 8251899938646802227L;
    @Column(name = "school_id", nullable = false)
    private Integer schoolId;

    @Column(name = "child_age_id", nullable = false)
    private Integer childAgeId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        ChildReceivingId entity = (ChildReceivingId) o;
        return Objects.equals(this.schoolId, entity.schoolId) &&
                Objects.equals(this.childAgeId, entity.childAgeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(schoolId, childAgeId);
    }

}