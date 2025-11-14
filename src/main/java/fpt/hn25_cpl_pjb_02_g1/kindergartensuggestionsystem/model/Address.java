package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Data
@Table(name = "address", schema = "KindergartenDB", indexes = {
        @Index(name = "city_province_id", columnList = "city_province_id"),
        @Index(name = "district_id", columnList = "district_id"),
        @Index(name = "ward_id", columnList = "ward_id")
})
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id", nullable = false)
    private Integer id;


    @Column(name = "city_province_id", nullable = false)
    private Integer cityProvinceId;


    @Column(name = "district_id", nullable = false)
    private Integer districtId;

    @Column(name = "ward_id", nullable = false)
    private Integer wardId;


    @OneToOne(mappedBy = "address", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private AddressDetail addressDetail;


}