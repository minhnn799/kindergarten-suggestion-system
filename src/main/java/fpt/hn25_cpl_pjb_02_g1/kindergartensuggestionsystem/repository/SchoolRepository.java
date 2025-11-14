package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO2;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolRepository extends JpaRepository<School, Integer> {
    @Query("SELECT COUNT(s) FROM School s WHERE s.address.cityProvinceId = :cityId AND s.address.districtId = :districtId AND s.address.wardId = :wardId")
    Long countByCityDistrictWard(Integer cityId, Integer districtId, Integer wardId);

    @Query(value = """
            SELECT
                s.school_id AS schoolId,
                sd.school_name AS schoolName,
                sd.phone_number AS phoneNumber,
                sd.email AS email,
                CONCAT_WS(', ', cp.city_province_name, d.district_name, w.ward_name, ad.house_num) AS fullAddress,
                sd.created_at AS createdAt,
                ss.status_name AS statusName
            FROM school s
            INNER JOIN school_detail sd ON s.school_id = sd.school_id
            INNER JOIN school_type st ON s.type_id = st.type_id
            INNER JOIN address a ON s.address_id = a.address_id
            INNER JOIN city_province cp ON a.city_province_id = cp.city_province_id
            INNER JOIN district d ON a.district_id = d.district_id
            INNER JOIN ward w ON a.ward_id = w.ward_id
            INNER JOIN address_detail ad ON s.address_id = ad.address_id
            INNER JOIN education_methods em ON s.method_id = em.method_id
            INNER JOIN school_status ss ON s.status_id = ss.status_id
            WHERE (:schoolName IS NULL OR LOWER(sd.school_name) LIKE LOWER(CONCAT('%', :schoolName, '%')))
            AND (:typeId IS NULL OR s.type_id = :typeId)
            AND (:eduMethodId IS NULL OR s.method_id = :eduMethodId)
            AND (:cityProvinceId IS NULL OR a.city_province_id = :cityProvinceId)
            AND (:districtId IS NULL OR a.district_id = :districtId)
            AND (:wardId IS NULL OR a.ward_id = :wardId)
            ORDER BY s.school_id""",
            nativeQuery = true)
    Page<SchoolDTO2> findAllSchools(
            @Param("schoolName") String schoolName,
            @Param("typeId") Integer typeId,
            @Param("eduMethodId") Integer eduMethodId,
            @Param("cityProvinceId") Integer cityProvinceId,
            @Param("districtId") Integer districtId,
            @Param("wardId") Integer wardId,
            Pageable pageable
    );

    boolean existsBySchoolDetailEmail(String email);

    boolean existsBySchoolDetailPhoneNumber(String phoneNumber);

    List<School> findByOwner(User schoolOwner);

    List<School> findSchoolsByOwner_Email(@NotNull String ownerEmail);


//    School findBySchoolId(Integer schoolId);

//    Page<School> findAllByOwner_Email(@NotNull String ownerEmail, Pageable pageable);

    @Query(value = """
            SELECT
                s.school_id AS schoolId,
                sd.school_name AS schoolName,
                sd.phone_number AS phoneNumber,
                sd.email AS email,
                CONCAT_WS(', ', cp.city_province_name, d.district_name, w.ward_name, ad.house_num) AS fullAddress,
                sd.created_at AS createdAt,
                ss.status_name AS statusName
            FROM school s
            INNER JOIN school_detail sd ON s.school_id = sd.school_id
            INNER JOIN school_type st ON s.type_id = st.type_id
            INNER JOIN address a ON s.address_id = a.address_id
            INNER JOIN city_province cp ON a.city_province_id = cp.city_province_id
            INNER JOIN district d ON a.district_id = d.district_id
            INNER JOIN ward w ON a.ward_id = w.ward_id
            INNER JOIN address_detail ad ON s.address_id = ad.address_id
            INNER JOIN education_methods em ON s.method_id = em.method_id
            INNER JOIN school_status ss ON s.status_id = ss.status_id
            WHERE (:schoolName IS NULL OR LOWER(sd.school_name) LIKE LOWER(CONCAT('%', :schoolName, '%')))
            AND (:typeId IS NULL OR s.type_id = :typeId)
            AND (:eduMethodId IS NULL OR s.method_id = :eduMethodId)
            AND (:cityProvinceId IS NULL OR a.city_province_id = :cityProvinceId)
            AND (:districtId IS NULL OR a.district_id = :districtId)
            AND (:wardId IS NULL OR a.ward_id = :wardId)
            AND (:ownerId IS NULL OR s.owner_id = :ownerId)
            ORDER BY s.school_id""",
            nativeQuery = true)
    Page<SchoolDTO2> findAllByOwner_Id(
            @Param("schoolName") String schoolName,
            @Param("typeId") Integer typeId,
            @Param("eduMethodId") Integer eduMethodId,
            @Param("cityProvinceId") Integer cityProvinceId,
            @Param("districtId") Integer districtId,
            @Param("wardId") Integer wardId,
            @Param("ownerId") Integer ownerId,
            Pageable pageable
    );
    @Query("SELECT s FROM School s JOIN FETCH s.schoolDetail " +
            "WHERE s.status.id = :statusId AND s.id NOT IN " +
            "(SELECT e.school.id FROM Enrollment e WHERE e.user.id = :userId)")
    List<School> findAvailableSchools(@Param("userId") Integer userId,
                                      @Param("statusId") Integer statusId);





}

