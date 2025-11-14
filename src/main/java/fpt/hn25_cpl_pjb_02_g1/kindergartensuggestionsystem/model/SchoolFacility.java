package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "school_facilities")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SchoolFacility {
    @EmbeddedId
    private SchoolFacilityId id;

    @MapsId("schoolId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "school_id", nullable = false)
    @JsonIgnore
    private School school;

    @MapsId("facilityId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "facility_id", nullable = false)
    @JsonIgnore
    private Facility facility;
}