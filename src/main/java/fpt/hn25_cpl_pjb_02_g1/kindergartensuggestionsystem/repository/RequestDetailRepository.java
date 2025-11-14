package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CounsellingRequest;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RequestDetailRepository extends JpaRepository<RequestDetail, Integer> {
    @Query("SELECT rd FROM RequestDetail rd JOIN FETCH rd.counsellingRequest cr WHERE cr.school.id = :schoolId")
    List<RequestDetail> findBySchoolId(@Param("schoolId") Integer schoolId);

    @Query("SELECT rd FROM RequestDetail rd " +
            "JOIN rd.counsellingRequest cr " +
            "JOIN cr.requestStatus rs " +
            "WHERE rd.email = :email " +
            "ORDER BY rs.id DESC, cr.id DESC")
    List<RequestDetail> findByEmailOrderByRequestStatusIdDescAndRequestIdDesc(@Param("email") String email);

    @Query("SELECT rd FROM RequestDetail rd " +
            "JOIN rd.counsellingRequest cr " +
            "JOIN cr.requestStatus rs " +
            "WHERE rd.email = :email " +
            "ORDER BY rs.id DESC, cr.id DESC")
    Page<RequestDetail> findByEmailOrderByRequestStatusIdDescAndRequestIdDesc(@Param("email") String email, Pageable pageable);



    RequestDetail findByCounsellingRequest(CounsellingRequest request);

    List<RequestDetail> findByEmail(String email);
}
