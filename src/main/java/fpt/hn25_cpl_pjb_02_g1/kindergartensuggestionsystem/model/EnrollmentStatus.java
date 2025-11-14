package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "enrollment_status")
public class EnrollmentStatus {
    @Id
    @Column(name = "enrollment_status_id")
    private Integer id;


    @NotNull
    @Column(name = "enrollment_status_name")
    private String enrollmentStatusName;
}