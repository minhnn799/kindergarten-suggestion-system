package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.GetRatingDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolSearchDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl.EduMethodServiceImpl;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility.TokenUtil;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/school")
public class AdminSchoolController {
    private static final String IMAGE_DIRECTORY = System.getProperty("user.dir") + "/uploads/schools/";
    private static final Logger logger = LoggerFactory.getLogger(AdminSchoolController.class);

    private final TokenUtil tokenUtil;

    private final RatingDetailService ratingDetailService;
    private final SchoolService schoolService;
    private final EmailService emailService;
    private final SchoolTypeService schoolTypeService;
    private final EduMethodServiceImpl eduMethodService;
    private final ChildAgeService childAgeService;
    private final CityProvinceService cityProvinceService;
    private final DistrictService districtService;
    private final WardService wardService;
    private final SchoolDetailService schoolDetailService;
    private final AddressDetailService addressDetailService;
    private final ChildReceivingService childReceivingService;
    private final SchoolFacilityService schoolFacilityService;
    private final SchoolUtilityService schoolUtilityService;
    private final SchoolImageService schoolImageService;
    private final RatingService ratingService;

    @GetMapping("/types")
    @ResponseBody
    public List<SchoolType> getAllSchoolTypes() {
        return schoolTypeService.findAll();
    }

    @GetMapping("/methods")
    @ResponseBody
    public List<EducationMethod> getAllEducationMethods() {
        return eduMethodService.findAll();
    }

    @GetMapping("/child-ages")
    @ResponseBody
    public List<ChildAge> getAllChileAges() {
        return childAgeService.findAll();
    }

    // 1. Get All Cities
    @GetMapping("/cities")
    @ResponseBody
    public List<CityProvince> getAllCities() {
        return cityProvinceService.findAll();
    }

    // 2. Get Districts by City ID
    @GetMapping("/districts/{cityId}")
    @ResponseBody
    public List<District> getDistrictsByCity(@PathVariable Integer cityId) {
        return districtService.findByCityProvinceId(cityId);
    }

    // 3. Get Wards by District ID
    @GetMapping("/wards/{districtId}")
    @ResponseBody
    public List<Ward> getWardsByDistrict(@PathVariable Integer districtId) {
        return wardService.findByDistrictId(districtId);
    }

    @GetMapping({"/", "/list"})
    public String viewSchool(Model model,
                             @RequestParam(required = false) String approved,
                             @RequestParam(required = false) String info,
                             @RequestParam(required = false) String successMessage,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size
    ) {
        if (approved != null) {
            model.addAttribute("approved", approved); // Add to model if the query parameter exists
        }
        if (info != null) {
            model.addAttribute("info", info); // Add to model if the query parameter exists
        }
        if (successMessage != null) {
            model.addAttribute("successMessage", successMessage); // Add to model if the query parameter exists
        }

        if (page < 0) {
            page = 0;
        }
        if (size < 0) {
            size = 10;
        }

        var schools = schoolService.findAllSchools(
                null,
                null,
                null,
                null,
                null,
                null,
                PageRequest.of(page, size));

        model.addAttribute("schoolTypes", schoolTypeService.findAll());

        model.addAttribute("eduMethods", eduMethodService.findAll());

        model.addAttribute("cityProvinces", cityProvinceService.findAll());

//        model.addAttribute("districts",  districtRepository.findAll());

//        model.addAttribute("wards", wardRepository.findAll());

        model.addAttribute("schools", schools);

        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", schools.getTotalPages());

        model.addAttribute("school", new SchoolSearchDTO(null, null, null, null, null, null));
        return "admin/school/school-list";
    }

    @PostMapping("/list")
    public String searchSchool(Model model,
                               @ModelAttribute("school") SchoolSearchDTO school,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size
    ) {

        if (page < 0) {
            page = 0;
        }
        if (size < 0) {
            size = 10;
        }

        var schools = schoolService.findAllSchools(
                school.schoolName(),
                school.typeId(),
                school.eduMethodId(),
                school.cityProvinceId(),
                school.districtId(),
                school.wardId(),
                PageRequest.of(page, size));

        model.addAttribute("cityProvinces", cityProvinceService.findAll());

        if (school.cityProvinceId() != null) {
            model.addAttribute("districts", districtService.findByCityProvinceId(school.cityProvinceId()));

            model.addAttribute("wards", wardService.findByDistrictId(school.districtId()));
        } else {
            model.addAttribute("districts", districtService.findAll());

            model.addAttribute("wards", wardService.findAll());
        }

        model.addAttribute("eduMethods", eduMethodService.findAll());

        model.addAttribute("schoolTypes", schoolTypeService.findAll());

        model.addAttribute("schools", schools);

        model.addAttribute("schoolName", school.schoolName());
        model.addAttribute("typeId", school.typeId());
        model.addAttribute("eduMethodId", school.eduMethodId());
        model.addAttribute("cityProvinceId", school.cityProvinceId());
        model.addAttribute("districtId", school.districtId());
        model.addAttribute("wardId", school.wardId());
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", schools.getTotalPages());

        return "admin/school/school-list";
    }

    @GetMapping("/{schoolId}")
    public String viewSchoolDetail(@PathVariable Integer schoolId, Model model) {

        var school = schoolService.findBySchoolId(schoolId);

        SchoolDTO schoolDTO = new SchoolDTO();
        schoolDTO.setSchool(school);
        schoolDTO.setSchoolDetail(schoolDetailService.findById(school.getId()));
        schoolDTO.setCityProvince(cityProvinceService.findById(school.getAddress().getCityProvinceId()));
        schoolDTO.setDistrict(districtService.findById(school.getAddress().getDistrictId()));
        schoolDTO.setWard(wardService.findById(school.getAddress().getWardId()));
        schoolDTO.setAddressDetail(addressDetailService.findById(school.getAddress().getId()));
        schoolDTO.setChildReceiving(childReceivingService.findBySchool_Id((school.getId())));

        // Set the lists of facilities and utilities
        schoolDTO.setSchoolFacilities(schoolFacilityService.findAllBySchool_Id(school.getId()));
        schoolDTO.setSchoolUtility(schoolUtilityService.findAllBySchool_Id(school.getId()));
        schoolDTO.setSchoolImages2(schoolImageService.findBySchool_Id(school.getId()));

        // Extract Facility IDs and set them in selectedFacilityIds
        List<Integer> selectedFacilityIds = schoolDTO.getSchoolFacilities().stream()
                .map(facility -> facility.getId().getFacilityId())  // Assuming `getId()` returns the ID of the facility
                .collect(Collectors.toList());
        schoolDTO.setSelectedFacilityIds(selectedFacilityIds);

        // Extract Utility IDs and set them in selectedUtilityIds
        List<Integer> selectedUtilityIds = schoolDTO.getSchoolUtility().stream()
                .map(utility -> utility.getId().getUtilityId())  // Assuming `getId()` returns the ID of the utility
                .collect(Collectors.toList());
        schoolDTO.setSelectedUtilityIds(selectedUtilityIds);

        System.out.println("get     " + schoolDTO.getSelectedUtilityIds());
        System.out.println("get     " + schoolDTO.getSelectedFacilityIds());
        model.addAttribute("schoolDTO", schoolDTO);

        return "admin/school/school-detail";
    }

    @GetMapping("/{schoolId}/change-status")
    public String deleteSchool(@PathVariable Integer schoolId, RedirectAttributes redirectAttributes) throws MessagingException {
        var school = schoolService.findBySchoolId(schoolId);

        var statusId = school.getStatus().getId();

        String message;
        switch (statusId) {
            case 5 -> {
                schoolService.updateStatus(schoolId, 7);
                message = "The school has been unpublished by admin successfully.";
            }
            case 1, 2, 3, 4, 6, 7 -> {
                schoolService.updateStatus(schoolId, 5);
                message = "The school has been published successfully.";
            }
            default -> message = "Status change operation completed.";
        }

        emailService.sendLink(
                school.getOwner().getEmail(),
                "School " + school.getSchoolDetail().getSchoolName() + " status",
                "http://localhost:8080/kss/owner/school/" + schoolId
        );

        redirectAttributes.addFlashAttribute("changeStatusMessage", message);
        return "redirect:/admin/school/list";
    }

    @GetMapping("/review")
    public String reviewSchool(Model model,
                               @RequestParam String token,
                               RedirectAttributes redirectAttributes
    ) {
        Integer schoolId = tokenUtil.validateToken(token);
        if (schoolId == null) {
            return "error"; // Invalid or expired token
        }

        School school = schoolService.findBySchoolId(schoolId);
        if (school == null) {
            return "error";
        }

        if (school.getStatus().getId() != 1
                && school.getStatus().getId() != 2
        ) {
            redirectAttributes.addAttribute("approved",
                    "School has been approved already!");
            return "redirect:list";
        }

        SchoolDTO schoolDTO = new SchoolDTO();
        schoolDTO.setSchool(school);
        schoolDTO.setSchoolDetail(schoolDetailService.findById(school.getId()));
        schoolDTO.setCityProvince(cityProvinceService.findById(school.getAddress().getCityProvinceId()));
        schoolDTO.setDistrict(districtService.findById(school.getAddress().getDistrictId()));
        schoolDTO.setWard(wardService.findById(school.getAddress().getWardId()));
        schoolDTO.setAddressDetail(addressDetailService.findById(school.getAddress().getId()));
        schoolDTO.setChildReceiving(childReceivingService.findBySchool_Id((school.getId())));
        schoolDTO.setSchoolFacilities(schoolFacilityService.findAllBySchool_Id(school.getId()));
        schoolDTO.setSchoolUtility(schoolUtilityService.findAllBySchool_Id(school.getId()));
        schoolDTO.setSchoolImages2(schoolImageService.findBySchool_Id(school.getId()));

        model.addAttribute("token", token);
        model.addAttribute("schoolDTO", schoolDTO);

        return "admin/school/school-review"; // Loads the review page
    }

    @PostMapping("/review")
    public String reviewSchool(@RequestParam String token,
                               @RequestParam String action,
                               RedirectAttributes redirectAttributes
    ) {
        Integer schoolId = tokenUtil.validateToken(token);
        if (schoolId == null) {
            return "redirect:list";
        }

        String message;
        int status = switch (action) {
            case "approve" -> 3; // Approved
            case "reject" -> 4; // Rejected
            default -> 0;
        };

        schoolService.updateStatus(schoolId, status);

        var school = schoolService.findBySchoolId(schoolId);
        var email = school.getOwner().getEmail();

        String subject = "School " + school.getSchoolDetail().getSchoolName() + " status";

        // ✅ Generate the school detail link
        String schoolDetailLink = "http://localhost:8080/kss/owner/school/" + schoolId;

        // ✅ Create an HTML-formatted email message
        String text = "<p>School <strong>" + school.getSchoolDetail().getSchoolName() + "</strong> has been ";
        text += switch (status) {
            case 3 -> "approved.";
            case 4 -> "rejected.";
            default -> "updated.";
        };
        text += "</p><p>You can check the details <a href=\"" + schoolDetailLink + "\">here</a>.</p>";

        try {
            emailService.sendEmail(email, subject, text, true); // Send email as HTML
        } catch (MessagingException e) {
            logger.info(e.getMessage());
        }

        message = switch (status) {
            case 3 -> "The school has been approved successfully.";
            case 4 -> "The school has been rejected successfully.";
            default -> "The school status has been updated.";
        };


        redirectAttributes.addAttribute("info", "Email sent with details.");
        redirectAttributes.addFlashAttribute("schoolReview", message);

        return "redirect:list";
    }

    @PostMapping("/{schoolId}/change-status")
    public String reviewSchool(@PathVariable Integer schoolId) throws MessagingException {
        var school = schoolService.findBySchoolId(schoolId);

        int status = school.getStatus().getId();

        switch (status) {
            case 5 -> schoolService.updateStatus(schoolId, 7);
            case 1, 2, 3, 4, 6, 7 -> schoolService.updateStatus(schoolId, 5);
        }

        emailService.sendLink(
                school.getOwner().getEmail(),
                "School " + school.getSchoolDetail().getSchoolName() + " status",
                "http://localhost:8080/kss/owner/school/" + schoolId
        );

        return "redirect:" + schoolId;
    }

    @GetMapping("/{schoolId}/image/{imageName}")
    public ResponseEntity<FileSystemResource> getImage(@PathVariable Long schoolId,
                                                       @PathVariable String imageName
    ) {
        //Construct the full file path based on the school ID and image name
        File imageFile = new File(IMAGE_DIRECTORY + "school_" + schoolId + "/" + imageName);

        //Check if the file exists
        if (!imageFile.exists()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        //Return the file with a proper header to indicate it's an image
        FileSystemResource fileSystemResource = new FileSystemResource(imageFile);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + imageName + "\"");

        return new ResponseEntity<>(fileSystemResource, headers, HttpStatus.OK);
    }

    @GetMapping("/{schoolId}/ratings")
    public String getRatings(@PathVariable int schoolId,
                             @RequestParam(required = false) LocalDate after,
                             @RequestParam(required = false) LocalDate before,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Model model
    ) {
        var ratings = ratingService.findAllBySchool_IdBetweenCreatedAt
                (schoolId, after, before, PageRequest.of(page, size));

        var ratingDTOs = ratings.map(rating -> {
            var ratingDetails = ratingDetailService.findAllByRating_Id(rating.getId());
            return new GetRatingDTO(
                    rating.getUser().getFullName(),
                    rating.getUser().getEmail(),
                    rating.getAvg(),
                    rating.getFeedback(),
                    rating.getCreatedAt(),
                    rating.getCreatedAt(),
                    ratingDetails
            );
        });

        model.addAttribute("ratingDTOs", ratingDTOs);

        return "admin/school/school-ratings";
    }
}
