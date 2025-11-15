package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolDetailRepository extends JpaRepository<SchoolDetail, Integer> {
    @Query("SELECT sd FROM SchoolDetail sd " +
            "JOIN School s ON sd.school.id = s.id " +
            "JOIN Address a ON s.address.id = a.id " +
            "WHERE a.cityProvinceId = :cityProvinceId " +
            "AND (:districtId IS NULL OR a.districtId = :districtId)" +
            "AND s.status.id = :statusId")
    Page<SchoolDetail> findSchoolsByLocation(@Param("cityProvinceId") Long cityProvinceId,
                                             @Param("districtId") Long districtId,
                                             Pageable pageable,
                                             @Param("statusId") int statusId);


    Page<SchoolDetail> findBySchoolNameContainingIgnoreCaseAndSchool_Status_Id(String name, int statusId, Pageable pageable);


    Page<SchoolDetail> findBySchool_Address_CityProvinceIdAndSchool_Address_DistrictIdAndSchool_Status_Id(
            Integer cityProvinceId, Integer districtId, int statusId, Pageable pageable);

    Page<SchoolDetail> findBySchool_Address_CityProvinceIdAndSchool_Status_Id(
            Integer cityProvinceId, int statusId, Pageable pageable);

    Page<SchoolDetail> findBySchool_Status_Id(Integer statusId, Pageable pageable);


    Optional<SchoolDetail> findBySchool_Id(Long schoolId);


}
