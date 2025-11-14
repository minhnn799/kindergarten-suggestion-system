package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "city_province", schema = "KindergartenDB")
public class CityProvince {
    @Id
    @Column(name = "city_province_id", nullable = false)
    private Integer id;

    @Column(name = "city_province_name", nullable = false)
    private String cityProvinceName;

}