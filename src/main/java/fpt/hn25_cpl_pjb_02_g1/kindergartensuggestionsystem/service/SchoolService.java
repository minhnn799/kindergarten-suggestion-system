package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO2;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public interface SchoolService {
    School addSchool(SchoolDTO schoolDTO, List<MultipartFile> images) throws IOException;

    String generateSchoolCode(Integer cityProvinceId, Integer districtId, Integer wardId, String schoolName);

    School findBySchoolId(Integer schoolId);

    //    boolean updateStatus(Integer schoolId, Integer schoolStatusId);
    void updateStatus(Integer schoolId, Integer schoolStatusId);

    Page<SchoolDTO2> findAllSchools(String schoolName, Integer typeId, Integer eduMethodId,
                                    Integer cityProvinceId, Integer districtId,
                                    Integer wardId, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    //    SchoolDTO updateSchool(Integer schoolId, SchoolDTO schoolDTO, List<MultipartFile> images);
    void updateSchool(Integer schoolId, SchoolDTO schoolDTO, List<MultipartFile> images);

    School getSchool(Integer schoolId);

    School findById(Integer id);

    List<School> getSchoolsOwnedByUser(String currentUser);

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
}
