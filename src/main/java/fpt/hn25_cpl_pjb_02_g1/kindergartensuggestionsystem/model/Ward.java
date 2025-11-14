package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ward", schema = "KindergartenDB", indexes = {
        @Index(name = "district_id", columnList = "district_id")
})
public class Ward {
    @Id
    @Column(name = "ward_id", nullable = false)
    private Integer id;

    @Column(name = "ward_name", nullable = false)
    private String wardName;

    @Column(name = "district_id")
    private Integer districtId;

}