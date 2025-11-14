package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.GetRatingDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolSearchDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl.EduMethodServiceImpl;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility.TokenUtil;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/owner/school")
public class SchoolOwnerController {
    private final TokenUtil tokenUtil;

    private final RatingDetailService ratingDetailService;
    private final SchoolService schoolService;
    private final UserService userService;
    private final EmailService emailService;
    private final SchoolTypeService schoolTypeService;
    private final EduMethodServiceImpl eduMethodService;
    private final ChildAgeService childAgeService;
    private final CityProvinceService cityProvinceService;
    private final DistrictService districtService;
    private final WardService wardService;
    private final FacilityService facilityService;
    private final UtilityService utilityService;
    private final SchoolDetailService schoolDetailService;
    private final AddressDetailService addressDetailService;
    private final ChildReceivingService childReceivingService;
    private final SchoolFacilityService schoolFacilityService;
    private final SchoolUtilityService schoolUtilityService;
    private final SchoolImageService schoolImageService;
    private final AddressService addressService;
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

    @GetMapping("/add")
    public String showAddSchoolForm(Model model) {
        model.addAttribute("schoolDTO", new SchoolDTO()); // Pass an empty DTO to the form
        return "school-owner/school/add-school"; // Returns the Thymeleaf template
    }

    @PostMapping(value = "/add")
    public String addSchool(@Valid @ModelAttribute SchoolDTO schoolDTO,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {

        // Validate School Name
        if (schoolDTO.getSchoolName() == null || schoolDTO.getSchoolName().trim().isEmpty()) {
            bindingResult.rejectValue("schoolName", "schoolName.required", "School Name is required.");
        }

        // Validate School Type
        if (schoolDTO.getTypeId() == null || schoolDTO.getTypeId() == 0) {
            bindingResult.rejectValue("typeId", "typeId.required", "School Type is required.");
        }

        // Validate Email
        if (schoolDTO.getEmail() == null || schoolDTO.getEmail().trim().isEmpty()) {
            bindingResult.rejectValue("email", "email.required", "Email is required.");
        } else if (!schoolDTO.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            bindingResult.rejectValue("email", "email.invalid", "Invalid email format.");
        } else {
            // Check if email already exists in the database
            if (schoolService.existsByEmail(schoolDTO.getEmail())) {
                bindingResult.rejectValue("email", "email.exists", "This email is already in use by another school.");
            }
        }

        // Validate Phone Number
        if (schoolDTO.getPhoneNumber() == null || schoolDTO.getPhoneNumber().trim().isEmpty()) {
            bindingResult.rejectValue("phoneNumber", "phoneNumber.required", "Phone number is required.");
        } else if (!schoolDTO.getPhoneNumber().matches("^[0-9]{10}$")) { // Assumes 10 digits phone number
            bindingResult.rejectValue("phoneNumber", "phoneNumber.invalid", "Invalid phone number.");
        } else {
            // Check if phone number already exists in the database
            if (schoolService.existsByPhoneNumber(schoolDTO.getPhoneNumber())) {
                bindingResult.rejectValue("phoneNumber", "phoneNumber.exists", "This phone number is already in use by another school.");
            }
        }

        // Validate Address (City/Province)
        if (schoolDTO.getCityProvinceId() == null || schoolDTO.getCityProvinceId() == 0) {
            bindingResult.rejectValue("cityProvinceId", "cityProvinceId.required", "City/Province is required.");
        }

        // Validate Address (District)
        if (schoolDTO.getDistrictId() == null || schoolDTO.getDistrictId() == 0) {
            bindingResult.rejectValue("districtId", "districtId.required", "District is required.");
        }

        // Validate Address (Ward)
        if (schoolDTO.getWardId() == null || schoolDTO.getWardId() == 0) {
            bindingResult.rejectValue("wardId", "wardId.required", "Ward is required.");
        }

        // Validate House Number
        if (schoolDTO.getHouseNumber() == null || schoolDTO.getHouseNumber().trim().isEmpty()) {
            bindingResult.rejectValue("houseNumber", "houseNumber.required", "Specific address (house number) is required.");
        }

        // Validate School Introduction
        if (schoolDTO.getSchoolIntroduction() == null || schoolDTO.getSchoolIntroduction().trim().isEmpty()) {
            bindingResult.rejectValue("schoolIntroduction", "schoolIntroduction.required", "School Introduction is required.");
        }

        // Validate Education Method
        if (schoolDTO.getMethodId() == null || schoolDTO.getMethodId() == 0) {
            bindingResult.rejectValue("methodId", "methodId.required", "Education Method is required.");
        }

        // Validate Child Age Group
        if (schoolDTO.getSelectedChildAgeGroup() == null || schoolDTO.getSelectedChildAgeGroup() == 0) {
            bindingResult.rejectValue("selectedChildAgeGroup", "selectedChildAgeGroup.required", "Child-receiving age group is required.");
        }

        // Validate Fee
        if (schoolDTO.getFeePerMonth() == null || schoolDTO.getFeePerMonth() <= 0) {
            bindingResult.rejectValue("feePerMonth", "feePerMonth.required", "Fee per month is required and must be positive.");
        } else if (schoolDTO.getFeePerMonth() > 999999999) {
            bindingResult.rejectValue("feePerMonth", "feePerMonth.invalid", "Fee per month can not exceed 999,999,999.");
        }

        // Validate Facilities
        if (schoolDTO.getSelectedFacilityIds() == null || schoolDTO.getSelectedFacilityIds().isEmpty()) {
            bindingResult.rejectValue("selectedFacilityIds", "selectedFacilityIds.required", "At least one facility must be selected.");
        }

        // Validate Utilities
        if (schoolDTO.getSelectedUtilityIds() == null || schoolDTO.getSelectedUtilityIds().isEmpty()) {
            bindingResult.rejectValue("selectedUtilityIds", "selectedUtilityIds.required", "At least one utility must be selected.");
        }

        List<MultipartFile> images = schoolDTO.getSchoolImages();
        if (images == null || images.isEmpty() || images.stream().allMatch(MultipartFile::isEmpty)) {
            bindingResult.rejectValue("schoolImages", "images.required", "At least one image must be uploaded.");
        }

        assert images != null;
        if (images.size() > 5) {
            bindingResult.rejectValue("schoolImages", "images.exceeded", "Can't have more than 5 images");
        }

        // If there are validation errors, return the form view with errors
        if (bindingResult.hasErrors()) {
            model.addAttribute("statusId", schoolDTO.getStatusId() != null ? schoolDTO.getStatusId() : 1);
            model.addAttribute("validationErrors", bindingResult.getAllErrors());

            // 🔥 Bổ sung lại các dropdown (để hiển thị giá trị cũ)
            model.addAttribute("schoolTypes", schoolTypeService.findAll());
            model.addAttribute("eduMethods", eduMethodService.findAll());
            model.addAttribute("childAges", childAgeService.findAll());
            model.addAttribute("facilities", facilityService.findAll());
            model.addAttribute("utilities", utilityService.findAll());
            model.addAttribute("cityProvinces", cityProvinceService.findAll());
            model.addAttribute("districts", districtService.findByCityProvinceId(schoolDTO.getCityProvinceId()));
            model.addAttribute("wards", wardService.findByDistrictId(schoolDTO.getDistrictId()));
            model.addAttribute("schoolDTO", schoolDTO);
            return "school-owner/school/add-school"; // Stay on the same page with validation errors
        }
        // === AUTHENTICATION (AFTER VALIDATION) ===
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        User user = userService.findByEmail(email);
        Integer ownerId = user.getId();

        // === SETUP AND SAVE ===
        schoolDTO.setOwnerId(ownerId);

        Integer status = (schoolDTO.getStatusId() != null && schoolDTO.getStatusId() == 2) ? 2 : 1;
        schoolDTO.setStatusId(status);

        try {
            var school = schoolService.addSchool(schoolDTO, images);
            var admins = userService.findAdmins();

            for (var admin : admins) {
                var email_admin = admin.getEmail();
                String subject = "New School need confirmation";
                String token = tokenUtil.generateToken(school.getId());
                String reviewLink = "http://localhost:8080/kss/admin/school/review?token=" + token;
                emailService.sendLink2(email_admin, subject, reviewLink);
            }

            model.addAttribute("successMessage", "School added successfully!");
            redirectAttributes.addFlashAttribute("schoolAdded", true);
            return "redirect:/owner/school/list";

        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Error: " + ex.getMessage());
            return "school-owner/school/add-school";
        }
    }

    @GetMapping({"/", "/list"})
    public String viewSchool(Model model,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Authentication authentication
    ) {
        if (page < 0) {
            page = 0;
        }
        if (size < 0) {
            size = 10;
        }

        var user = userService.findByEmail(authentication.getName());

        var schools = schoolService.findAllByOwner_Id(
                null,
                null,
                null,
                null,
                null,
                null,
                user.getId(),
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
        return "school-owner/school/school-list";
    }

    @PostMapping("/list")
    public String searchSchool(Model model,
                               @ModelAttribute("school") SchoolSearchDTO school,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Authentication authentication
    ) {
        if (page < 0) {
            page = 0;
        }
        if (size < 0) {
            size = 10;
        }

        var user = userService.findByEmail(authentication.getName());
        var schools = schoolService.findAllByOwner_Id(
                school.schoolName(),
                school.typeId(),
                school.eduMethodId(),
                school.cityProvinceId(),
                school.districtId(),
                school.wardId(),
                user.getId(),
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

        return "school-owner/school/school-list";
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

        return "school-owner/school/school-private-detail";
    }

    // Edit School
    @GetMapping("/{schoolId}/edit")
    public String editSchool(@PathVariable Integer schoolId, Model model) {
        var school = schoolService.getSchool(schoolId);
        var schoolDetail = schoolDetailService.findById(schoolId);
        var addressDetail = addressDetailService.findById(school.getAddress().getId());
        var educationMethod = eduMethodService.findById(school.getMethod().getId());
        var schoolType = schoolTypeService.findById(school.getType().getId());
        var address = addressService.findById(school.getAddress().getId());
        var childReceiving = childReceivingService.findBySchool_Id(schoolId);

        SchoolDTO schoolDTO = new SchoolDTO();
        schoolDTO.setSchoolDetail(schoolDetail);
        schoolDTO.setSchool(school);
        schoolDTO.setSchoolDetail(schoolDetail);
        schoolDTO.setPhoneNumber(schoolDetail.getPhoneNumber());
        schoolDTO.setHouseNumber(addressDetail.getHouseNum());
        schoolDTO.setEmail(schoolDetail.getEmail());
        schoolDTO.setSchoolIntroduction(schoolDetail.getSchoolIntroduction());
        schoolDTO.setSchoolName(schoolDetail.getSchoolName());
        schoolDTO.setTypeId(schoolType.getId());
        schoolDTO.setMethodId(educationMethod.getId());
        schoolDTO.setCityProvinceId(address.getCityProvinceId());
        schoolDTO.setDistrictId(address.getDistrictId());
        schoolDTO.setWardId(address.getWardId());
        schoolDTO.setSelectedChildAgeGroup(childReceiving.getChildAge().getId());
        schoolDTO.setFeePerMonth(childReceiving.getFeeRange());

        schoolDTO.setCityProvince(cityProvinceService.findById(school.getAddress().getCityProvinceId()));
        schoolDTO.setDistrict(districtService.findById(school.getAddress().getDistrictId()));
        schoolDTO.setWard(wardService.findById(school.getAddress().getWardId()));
        schoolDTO.setAddressDetail(addressDetailService.findById(school.getAddress().getId()));
        schoolDTO.setChildReceiving(childReceivingService.findBySchool_Id((school.getId())));
        schoolDTO.getSchool().setOwner(school.getOwner());

        // Set the lists of facilities and utilities
        schoolDTO.setSchoolFacilities(schoolFacilityService.findAllBySchool_Id(school.getId()));
        schoolDTO.setSchoolUtility(schoolUtilityService.findAllBySchool_Id(school.getId()));
        schoolDTO.setSchoolImages2(schoolImageService.findBySchool_Id(school.getId()));
        // Set feePerMonth in SchoolDTO based on childReceiving.feeRange
        if (school.getChildReceivings() != null && !school.getChildReceivings().isEmpty()) {
            ChildReceiving firstChildReceiving = school.getChildReceivings().getFirst(); // Get the first ChildReceiving
            schoolDTO.setFeePerMonth(firstChildReceiving.getFeeRange()); // Set feeRange to feePerMonth
        }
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

        System.out.println(schoolDTO.getSchool().getId());
        System.out.println(schoolDTO.getSchool().getOwner().getId());
        System.out.println(schoolDTO.getSchool().getOwner().getEmail());
        System.out.println(schoolDTO.getEmail());

        model.addAttribute("schoolDTO", schoolDTO);
        model.addAttribute("cityProvinces", cityProvinceService.findAll());
        model.addAttribute("districts", districtService.findByCityProvinceId(schoolDTO.getCityProvince().getId()));
        model.addAttribute("wards", wardService.findByDistrictId(schoolDTO.getDistrict().getId()));
        model.addAttribute("eduMethods", eduMethodService.findAll());
        model.addAttribute("schoolTypes", schoolTypeService.findAll());
        model.addAttribute("childAges", childAgeService.findAll());
        model.addAttribute("schoolDetail", schoolDetailService.findById(schoolDTO.getSchool().getId()));

        return "school-owner/school/edit-school";
    }

    @PostMapping("/{schoolId}/edit")
    public String updateSchool(@PathVariable Integer schoolId,
                               @RequestParam("schoolImages") List<MultipartFile> files,
                               @Valid @ModelAttribute SchoolDTO schoolDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model
    ) {

        School existingSchool = schoolService.findById(schoolId);

        // Validate School Name
        if (schoolDTO.getSchoolName() == null || schoolDTO.getSchoolName().trim().isEmpty()) {
            bindingResult.rejectValue("schoolName", "schoolName.required", "School Name is required.");
        }

        // Validate School Type
        if (schoolDTO.getTypeId() == null || schoolDTO.getTypeId() == 0) {
            bindingResult.rejectValue("typeId", "typeId.required", "School Type is required.");
        }

        // Validate Email
        if (schoolDTO.getEmail() != null && !schoolDTO.getEmail().equals(existingSchool.getSchoolDetail().getEmail())) {
            if (schoolService.existsByEmail(schoolDTO.getEmail())) {
                bindingResult.rejectValue("email", "email.exists", "This email is already in use by another school.");
            }
        }

        // Validate Phone Number
        if (!schoolDTO.getPhoneNumber().matches("^[0-9]{10}$")) { // Assumes 10 digits phone number
            bindingResult.rejectValue("phoneNumber", "phoneNumber.invalid", "Invalid phone number.");
        } else if (!schoolDTO.getPhoneNumber().equals(existingSchool.getSchoolDetail().getPhoneNumber())) {
            if (schoolService.existsByPhoneNumber(schoolDTO.getPhoneNumber())) {
                bindingResult.rejectValue("phoneNumber", "phoneNumber.exists", "This phone number is already in use by another school.");
            }
        }

        // Validate Address (City/Province)
        if (schoolDTO.getCityProvinceId() == null || schoolDTO.getCityProvinceId() == 0) {
            bindingResult.rejectValue("cityProvinceId", "cityProvinceId.required", "City/Province is required.");
        }

        // Validate Address (District)
        if (schoolDTO.getDistrictId() == null || schoolDTO.getDistrictId() == 0) {
            bindingResult.rejectValue("districtId", "districtId.required", "District is required.");
        }

        // Validate Address (Ward)
        if (schoolDTO.getWardId() == null || schoolDTO.getWardId() == 0) {
            bindingResult.rejectValue("wardId", "wardId.required", "Ward is required.");
        }

        // Validate House Number
        if (schoolDTO.getHouseNumber() == null || schoolDTO.getHouseNumber().trim().isEmpty()) {
            bindingResult.rejectValue("houseNumber", "houseNumber.required", "Specific address (house number) is required.");
        }

        // Validate School Introduction
        if (schoolDTO.getSchoolIntroduction() == null || schoolDTO.getSchoolIntroduction().trim().isEmpty()) {
            bindingResult.rejectValue("schoolIntroduction", "schoolIntroduction.required", "School Introduction is required.");
        }

        // Validate Education Method
        if (schoolDTO.getMethodId() == null || schoolDTO.getMethodId() == 0) {
            bindingResult.rejectValue("methodId", "methodId.required", "Education Method is required.");
        }

        // Validate Child Age Group
        if (schoolDTO.getSelectedChildAgeGroup() == null || schoolDTO.getSelectedChildAgeGroup() == 0) {
            bindingResult.rejectValue("selectedChildAgeGroup", "selectedChildAgeGroup.required", "Child-receiving age group is required.");
        }

        // Validate Fee
        if (schoolDTO.getFeePerMonth() == null || schoolDTO.getFeePerMonth() <= 0) {
            bindingResult.rejectValue("feePerMonth", "feePerMonth.required", "Fee per month is required and must be positive.");
        }  else if (schoolDTO.getFeePerMonth() > 999999999) {
            bindingResult.rejectValue("feePerMonth", "feePerMonth.invalid", "Fee per month can not exceed 999,999,999.");
        }

        // Validate Facilities
        if (schoolDTO.getSelectedFacilityIds() == null || schoolDTO.getSelectedFacilityIds().isEmpty()) {
            bindingResult.rejectValue("selectedFacilityIds", "selectedFacilityIds.required", "At least one facility must be selected.");
        }

        // Validate Utilities
        if (schoolDTO.getSelectedUtilityIds() == null || schoolDTO.getSelectedUtilityIds().isEmpty()) {
            bindingResult.rejectValue("selectedUtilityIds", "selectedUtilityIds.required", "At least one utility must be selected.");
        }

        List<MultipartFile> images = schoolDTO.getSchoolImages();
        if (images == null || images.isEmpty() || images.stream().allMatch(MultipartFile::isEmpty)) {
            bindingResult.rejectValue("schoolImages", "images.required", "At least one image must be uploaded.");
        }

        assert images != null;
        if (images.size() > 5) {
            bindingResult.rejectValue("schoolImages", "images.exceeded", "Can't have more than 5 images");
        }

        // If there are validation errors, return the form view with errors
        if (bindingResult.hasErrors()) {
            model.addAttribute("validationErrors", bindingResult.getAllErrors());

            // 🔥 Bổ sung lại các dropdown (để hiển thị giá trị cũ)
            model.addAttribute("schoolDTO", schoolDTO);

            model.addAttribute("schoolTypes", schoolTypeService.findAll());
            model.addAttribute("eduMethods", eduMethodService.findAll());
            model.addAttribute("childAges", childAgeService.findAll());
            model.addAttribute("facilities", facilityService.findAll());
            model.addAttribute("utilities", utilityService.findAll());
            model.addAttribute("cityProvinces", cityProvinceService.findAll());
            model.addAttribute("districts", districtService.findByCityProvinceId(schoolDTO.getCityProvinceId()));
            model.addAttribute("wards", wardService.findByDistrictId(schoolDTO.getDistrictId()));
            return "school-owner/school/edit-school"; // Stay on the same page with validation errors
        }
//        System.out.println("DEBUG: schoolDTO in POST mapping: " + schoolDTO);
//
//        System.out.println("DEBUG: schoolDTO - " + schoolDTO);

        var token = tokenUtil.generateToken(schoolId);
        var reviewLink = "http://localhost:8080/kss/admin/school/review?token=" + token;


        var subject = "A school has been edited. Please review";
        var content = """
                     <html>
                     <body style="font-family: Arial, sans-serif; text-align: center; padding: 20px;">
                         <h2 style="color: #2C3E50;">Review Edited School</h2>
                         <p>Click the button below to submit your review:</p>
                         <a href="%s" target="_blank"
                            style="display: inline-block; background-color: #3498DB; color: #fff; padding: 10px 20px;
                                   text-decoration: none; border-radius: 5px; font-size: 16px;">
                             Review School
                         </a>
                         <p style="margin-top: 15px; font-size: 12px; color: #7F8C8D;">
                             If the button does not work, <a href="%s" target="_blank">click here</a>.
                         </p>
                     </body>
                     </html>
                    """.formatted(reviewLink, reviewLink);

        var admins = userService.findAdmins();

        try {
            for (var admin : admins) {
                var email = admin.getEmail();
                emailService.sendEmail(email, subject, content, true);
            }
        } catch (RuntimeException | MessagingException e) {
            throw new RuntimeException(e);
        }


        schoolService.updateSchool(schoolId, schoolDTO, files);
        redirectAttributes.addFlashAttribute("schoolEdited", true);
        return "redirect:/owner/school/list"; // Redirect to the view page after successful update
    }

    @PostMapping("/{schoolId}/change-status")
    public String deleteSchool(@PathVariable Integer schoolId, RedirectAttributes redirectAttributes) {
        var school = schoolService.findBySchoolId(schoolId);

        var statusId = school.getStatus().getId();

        String message;
        switch (statusId) {
            case 5 -> {
                schoolService.updateStatus(schoolId, 6);
                message = "The school has been unpublished successfully.";
            }
            case 3, 6 -> {
                schoolService.updateStatus(schoolId, 5);
                message = "The school has been published successfully.";
            }
            default -> message = "Status change operation completed.";
        }

        redirectAttributes.addFlashAttribute("changeStatusMessage", message);
        return "redirect:/owner/school/list";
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

        return "school-owner/school/school-rating";
    }
}
