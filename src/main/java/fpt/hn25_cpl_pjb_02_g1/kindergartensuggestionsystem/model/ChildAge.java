package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "child_age")
public class ChildAge {
    @Id
    @Column(name = "child_age_id", nullable = false)
    private Integer id;

    @Column(name = "child_age_range", nullable = false, length = 50)
    private String childAgeRange;


}