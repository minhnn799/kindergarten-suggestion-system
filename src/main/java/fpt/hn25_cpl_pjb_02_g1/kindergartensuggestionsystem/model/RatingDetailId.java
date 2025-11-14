package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serial;
import java.util.Objects;

@Getter
@Setter
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class RatingDetailId implements java.io.Serializable {
    @Serial
    private static final long serialVersionUID = 7853203058438021608L;

    @NotNull
    @Column(name = "rating_id", nullable = false)
    private Long ratingId;

    @NotNull
    @Column(name = "property_id", nullable = false)
    private Long propertyId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        RatingDetailId entity = (RatingDetailId) o;
        return Objects.equals(this.ratingId, entity.ratingId) &&
                Objects.equals(this.propertyId, entity.propertyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ratingId, propertyId);
    }

}