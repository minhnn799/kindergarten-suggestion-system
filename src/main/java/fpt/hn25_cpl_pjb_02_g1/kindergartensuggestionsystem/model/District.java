package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "district", schema = "KindergartenDB", indexes = {
        @Index(name = "city_province_id", columnList = "city_province_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class District {
    @Id
    @Column(name = "district_id", nullable = false)
    private Integer id;

    @Column(name = "district_name", nullable = false)
    private String districtName;

    @Column(name = "city_province_id")
    private Integer cityProvinceId;

}
