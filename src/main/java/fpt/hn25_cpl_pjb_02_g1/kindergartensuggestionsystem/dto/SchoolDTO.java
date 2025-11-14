package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SchoolDTO {
    private Address address;
    private CityProvince cityProvince;
    private District district;
    private Ward ward;
    private AddressDetail addressDetail;
    private ChildReceiving childReceiving;
    private School school;
    private SchoolDetail schoolDetail;
    private List<SchoolFacility> schoolFacilities;
    private SchoolStatus schoolStatus;
    private List<SchoolUtility> schoolUtility;

    private List<SchoolImage> schoolImages2;

    private List<MultipartFile> schoolImages;

    private Integer cityProvinceId;

    private Integer districtId;

    private Integer wardId;

    private String houseNumber;

    private Integer typeId;

    private Integer methodId;

    private Integer statusId;

    private String imageFolder;
    private Integer ownerId;

    private String schoolCode;

    private String schoolName;

    private String email;

    private String phoneNumber;

    private String schoolIntroduction;

    private Integer selectedChildAgeGroup;

    private Long feePerMonth;

    private List<Integer> selectedUtilityIds;

    private List<Integer> selectedFacilityIds;
}
