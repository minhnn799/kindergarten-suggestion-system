package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.SchoolDTO2;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.ChildReceivingService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolFacilityService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolUtilityService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator.FileValidator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator.FileValidator.getFileExtension;

@RequiredArgsConstructor
@Service
public class SchoolServiceImpl implements SchoolService {
    private static final Logger logger = LoggerFactory.getLogger(SchoolServiceImpl.class);

    private final SchoolRepository schoolRepository;
    private final AddressRepository addressRepository;
    private final AddressDetailRepository addressDetailRepository;
    private final SchoolTypeRepository schoolTypeRepository;
    private final EducationMethodRepository educationMethodRepository;
    private final SchoolStatusRepository schoolStatusRepository;
    private final UserRepository userRepository;
    private final SchoolDetailRepository schoolDetailRepository;
    private final SchoolImageRepository schoolImageRepository;
    private final ChildReceivingRepository childReceivingRepository;
    private final ChildAgeRepository childAgeRepository;
    private final CityProvinceRepository cityProvinceRepository;
    private final DistrictRepository districtRepository;
    private final WardRepository wardRepository;
    private final UtilityRepository utilityRepository;
    private final SchoolUtilityRepository schoolUtilityRepository;
    private final FacilityRepository facilityRepository;
    private final SchoolFacilityRepository schoolFacilityRepository;
    private final SchoolFacilityService schoolFacilityService;
    private final SchoolUtilityService schoolUtilityService;
    private final ChildReceivingService childReceivingService;

    @Override
    public Page<SchoolDTO2> findAllSchools(String schoolName, Integer typeId, Integer eduMethodId, Integer cityProvinceId, Integer districtId, Integer wardId, Pageable pageable) {
        return schoolRepository.findAllSchools(schoolName, typeId, eduMethodId, cityProvinceId, districtId, wardId, pageable);
    }

    @Override
    public boolean existsByEmail(String email) {
        return schoolRepository.existsBySchoolDetailEmail(email);
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        return schoolRepository.existsBySchoolDetailPhoneNumber(phoneNumber);
    }


    @Override
    public School findBySchoolId(Integer schoolId) {
        return schoolRepository.findById(schoolId).orElseThrow(() -> new RuntimeException("School not found"));
    }

    @Override
    public void updateStatus(Integer schoolId, Integer schoolStatusId) {
        var school = schoolRepository.findById(schoolId).orElseThrow(() -> new RuntimeException("School not found"));
        var schoolStatus = schoolStatusRepository.findById(schoolStatusId).orElseThrow(() -> new RuntimeException("School status not found"));
        try {
            school.setStatus(schoolStatus);
            schoolRepository.save(school);
        } catch (Exception _) {
        }
    }

    @Override
    public String generateSchoolCode(Integer cityId, Integer districtId, Integer wardId, String schoolName) {
        CityProvince city = cityProvinceRepository.findById(cityId).orElseThrow(() -> new RuntimeException("City not found"));
        // District district = districtRepository.findById(districtId).orElseThrow(() -> new RuntimeException("District not found"));
        Ward ward = wardRepository.findById(wardId).orElseThrow(() -> new RuntimeException("Ward not found"));

        String cityCode = Arrays.stream(city.getCityProvinceName().split(" "))
                .map(word -> word.substring(0, 1))
                .collect(Collectors.joining()).toUpperCase();

        String districtCode = String.valueOf(districtId);

        String wardCode = Arrays.stream(ward.getWardName().split(" "))
                .map(word -> word.substring(0, 1))
                .collect(Collectors.joining()).toUpperCase();

        Long count = schoolRepository.countByCityDistrictWard(cityId, districtId, wardId);
        String schoolNumber = String.format("%04d", count + 1);

        return String.format("%s_%s_%s_%s", cityCode, districtCode, wardCode, schoolNumber);
    }

    @Override
    public School addSchool(SchoolDTO schoolDTO, List<MultipartFile> images) {
        logger.info("Received schoolDTO in service: {}", schoolDTO);
        logger.info("cityProvinceId: {}", schoolDTO.getCityProvinceId());
        logger.info("districtId: {}", schoolDTO.getDistrictId());
        logger.info("wardId: {}", schoolDTO.getWardId());
        logger.info("schoolName: {}", schoolDTO.getSchoolName());
        logger.info("email: {}", schoolDTO.getEmail());
        logger.info("phoneNumber: {}", schoolDTO.getPhoneNumber());
        logger.info("typeId: {}", schoolDTO.getTypeId());
        logger.info("methodId: {}", schoolDTO.getMethodId());
        logger.info("statusId: {}", schoolDTO.getStatusId());
        logger.info("selectedChildAgeGroup: {}", schoolDTO.getSelectedChildAgeGroup());
        logger.info("feePerMonth: {}", schoolDTO.getFeePerMonth());
        logger.info("selectedUtilityIds: {}", schoolDTO.getSelectedUtilityIds());
        logger.info("selectedFacilityIds: {}", schoolDTO.getSelectedFacilityIds());
        logger.info("imageFolder: {}", images);
        for (MultipartFile multipartFile : images) {
            System.out.println(multipartFile.getOriginalFilename());
        }
        // Collect missing fields
        List<String> missingFields = new ArrayList<>();

        if (schoolDTO.getCityProvinceId() == null) missingFields.add("cityProvinceId");
        if (schoolDTO.getDistrictId() == null) missingFields.add("districtId");
        if (schoolDTO.getWardId() == null) missingFields.add("wardId");
        if (schoolDTO.getTypeId() == null) missingFields.add("typeId");
        if (schoolDTO.getMethodId() == null) missingFields.add("methodId");
        if (schoolDTO.getStatusId() == null) missingFields.add("statusId");
        if (schoolDTO.getSelectedChildAgeGroup() == null) missingFields.add("selectedChildAgeGroup");
        if (schoolDTO.getFeePerMonth() == null) missingFields.add("feePerMonth");

        // If any required field is missing, throw an error with details
        if (!missingFields.isEmpty()) {
            logger.error("Missing required fields: {}", missingFields);
            throw new IllegalArgumentException("Missing required fields: " + String.join(", ", missingFields));
        }

        logger.info("Fetching cityProvince with ID: {}", schoolDTO.getCityProvinceId());
        CityProvince city = cityProvinceRepository.findById(schoolDTO.getCityProvinceId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid cityProvinceId: " + schoolDTO.getCityProvinceId()));

        logger.info("Fetching district with ID: {}", schoolDTO.getDistrictId());
        District district = districtRepository.findById(schoolDTO.getDistrictId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid districtId: " + schoolDTO.getDistrictId()));

        logger.info("Fetching ward with ID: {}", schoolDTO.getWardId());
        Ward ward = wardRepository.findById(schoolDTO.getWardId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid wardId: " + schoolDTO.getWardId()));

        logger.info("Fetching schoolType with ID: {}", schoolDTO.getTypeId());
        SchoolType schoolType = schoolTypeRepository.findById(schoolDTO.getTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid typeId: " + schoolDTO.getTypeId()));

        logger.info("Fetching educationMethod with ID: {}", schoolDTO.getMethodId());
        EducationMethod educationMethod = educationMethodRepository.findById(schoolDTO.getMethodId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid methodId: " + schoolDTO.getMethodId()));

//        // Get user (school owner) information
//        logger.info("Fetching authenticated user with ID: {}", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
//        Integer userId = (Integer) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        User owner = userRepository.findById(userId)
//                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        // For testing purposes, you could directly set the owner as a default user, for example:
        User owner = userRepository.findById(schoolDTO.getOwnerId()) // Hardcoded valid user ID
                .orElseThrow(() -> new IllegalArgumentException("Invalid ownerId: " + schoolDTO.getOwnerId()));

        // Create and Save Address
        Address address = new Address();
        address.setCityProvinceId(city.getId());
        address.setDistrictId(district.getId());
        address.setWardId(ward.getId());
        Address savedAddress = addressRepository.save(address);

        // Fix: Remove manual ID assignment in AddressDetail
        AddressDetail addressDetail = new AddressDetail();
        addressDetail.setAddress(savedAddress);  // ✅ Just set the address object
        addressDetail.setHouseNum(schoolDTO.getHouseNumber());
        addressDetailRepository.save(addressDetail);

        // Set the statusId based on the passed status (either 1 for "Saved" or 2 for "Submitted")
        SchoolStatus schoolStatus = schoolStatusRepository.findById(schoolDTO.getStatusId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid statusId: " + schoolDTO.getStatusId()));

        // Create and Save School
        School school = new School();
        school.setAddress(savedAddress);
        school.setType(schoolType);
        school.setMethod(educationMethod);
        school.setStatus(schoolStatus);
        school.setOwner(owner);
        school.setImageFolder(schoolDTO.getImageFolder());

        // Save School First to Generate ID
        School savedSchool = schoolRepository.save(school);

        // Generate School Code
        String schoolCode = generateSchoolCode(schoolDTO.getCityProvinceId(), schoolDTO.getDistrictId(), schoolDTO.getWardId(), schoolDTO.getSchoolName());

        // Create and Save SchoolDetail (AFTER SSchool is saved)
        SchoolDetail schoolDetail = new SchoolDetail();
        schoolDetail.setSchool(savedSchool);  // et School reference
        schoolDetail.setSchoolCode(schoolCode);
        schoolDetail.setSchoolName(schoolDTO.getSchoolName());
        schoolDetail.setEmail(schoolDTO.getEmail());
        schoolDetail.setPhoneNumber(schoolDTO.getPhoneNumber());
        schoolDetail.setSchoolIntroduction(schoolDTO.getSchoolIntroduction());

        // Save AFTER school to ensure School ID is set
        schoolDetailRepository.save(schoolDetail);

        // Save Child Age Groups and Fees
        ChildAge selectedAge = childAgeRepository.findById(schoolDTO.getSelectedChildAgeGroup())
                .orElseThrow(() -> new IllegalArgumentException("Invalid selectedChildAgeGroup: " + schoolDTO.getSelectedChildAgeGroup()));

        // Create composite key
        ChildReceivingId childReceivingId = new ChildReceivingId(savedSchool.getId(), selectedAge.getId());

        ChildReceiving childReceiving = new ChildReceiving();
        childReceiving.setId(childReceivingId);
        childReceiving.setSchool(savedSchool);
        childReceiving.setChildAge(selectedAge);
        childReceiving.setFeeRange(schoolDTO.getFeePerMonth());

        childReceivingRepository.save(childReceiving);

        // Add utilities for the school
        if (schoolDTO.getSelectedUtilityIds() != null && !schoolDTO.getSelectedUtilityIds().isEmpty()) {
            for (Integer utilityId : schoolDTO.getSelectedUtilityIds()) {
                Utility utility = utilityRepository.findById(utilityId)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid utilityId: " + utilityId));

                // Create the relationship between the school and utility
                SchoolUtilityId schoolUtilityId = new SchoolUtilityId(savedSchool.getId(), utility.getId());
                SchoolUtility schoolUtility = new SchoolUtility();
                schoolUtility.setId(schoolUtilityId);
                schoolUtility.setSchool(savedSchool);
                schoolUtility.setUtility(utility);
                schoolUtilityRepository.save(schoolUtility);
            }
        }

        // Add facilities for the school
        if (schoolDTO.getSelectedFacilityIds() != null && !schoolDTO.getSelectedFacilityIds().isEmpty()) {
            for (Integer facilityId : schoolDTO.getSelectedFacilityIds()) {
                Facility facility = facilityRepository.findById(facilityId)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid facilityId: " + facilityId));

                // Create the relationship between the school and facility
                SchoolFacilityId schoolFacilityId = new SchoolFacilityId(savedSchool.getId(), facility.getId());
                SchoolFacility schoolFacility = new SchoolFacility();
                schoolFacility.setId(schoolFacilityId);
                schoolFacility.setSchool(savedSchool);
                schoolFacility.setFacility(facility);
                schoolFacilityRepository.save(schoolFacility);
            }

        }

        // Update the path to save the images outside of the resources folder
        String schoolFolderPath = System.getProperty("user.dir") + "/uploads/schools/school_" + savedSchool.getId();

//        Log the folder path to make sure it's correct
//        logger.info("Final image folder path: " + schoolFolderPath);

// Ensure the directory exists
        File schoolFolder = new File(schoolFolderPath);
        if (!schoolFolder.exists()) {
            var _ = schoolFolder.mkdirs();  // Create the folder if it does not exist
        }

        if (!images.isEmpty()) {
            int index = 1;
            for (MultipartFile image : images) {
                // Validate the image (assuming you have a validator)
                logger.info("📷 Received file: {}, Size: {}", image.getOriginalFilename(), image.getSize());
                FileValidator.validateImage(image);

                // Get the file extension and generate a unique name for the image
                String extension = getFileExtension(Objects.requireNonNull(image.getOriginalFilename()));
                String imageName = "imageschool_" + savedSchool.getId() + "_" + index + "." + extension;

                // Log the image name and path for debugging
                logger.info("Generated image name: " + imageName);
                logger.info("Saving image to path: " + schoolFolderPath);

                // Define the full path where the image will be saved
                Path imagePath = Paths.get(schoolFolderPath, imageName);

                try {
                    // Save the image to the file system
                    Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
                    logger.info("✅ Image successfully saved: " + imagePath);
                } catch (IOException e) {
                    logger.error("Error saving image: " + e.getMessage(), e);
                    throw new RuntimeException("Error saving image file", e);  // Handle the error appropriately
                }

                // Construct the image URL
                String imageUrl = "/uploads/schools/school_" + savedSchool.getId() + "/" + imageName;
                logger.info("Generated image URL: " + imageUrl);  // Log the URL

                // Remove any extra characters that might be present (such as quotes or spaces)
                imageUrl = imageUrl.replace("\"", "").trim(); // Clean the URL string if needed

                // Save the image URL to the database
                SchoolImage schoolImage = new SchoolImage();
                schoolImage.setSchool(savedSchool);
                schoolImage.setImageUrl(imageUrl);
                schoolImage.setIsMain(index == 1); // Mark the first image as the main image (optional)

                System.out.println(schoolImage);
                // Save the image URL to the database
                schoolImageRepository.save(schoolImage);

                index++; // Increment the index for the next image

            }
        }

        return savedSchool;
    }

    @Override
    @Transactional
    public void updateSchool(Integer schoolId, SchoolDTO schoolDTO, List<MultipartFile> images) {
        logger.info("Received schoolUpdateDTO in service: {}", schoolDTO);

        // Validate the required fields from the SchoolDTO
        List<String> missingFields = new ArrayList<>();
        if (schoolDTO.getCityProvinceId() == null) missingFields.add("cityProvinceId");
        if (schoolDTO.getDistrictId() == null) missingFields.add("districtId");
        if (schoolDTO.getWardId() == null) missingFields.add("wardId");
        if (schoolDTO.getTypeId() == null) missingFields.add("typeId");
        if (schoolDTO.getMethodId() == null) missingFields.add("methodId");
        if (schoolDTO.getStatusId() == null) missingFields.add("statusId");
        if (schoolDTO.getSelectedChildAgeGroup() == null) missingFields.add("selectedChildAgeGroup");
        if (schoolDTO.getFeePerMonth() == null) missingFields.add("feePerMonth");

        // If any required field is missing, throw an error with details
        if (!missingFields.isEmpty()) {
            logger.error("Missing required fields: {}", missingFields);
            throw new IllegalArgumentException("Missing required fields: " + String.join(", ", missingFields));
        }

        // Retrieve existing entities
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new IllegalArgumentException("School not found with id: " + schoolId));
        SchoolDetail schoolDetail = schoolDetailRepository.findById(schoolId)
                .orElseThrow(() -> new IllegalArgumentException("SchoolDetail not found for school id: " + schoolId));
        Address address = school.getAddress(); // Get existing address associated with the school
        AddressDetail addressDetail = address.getAddressDetail();

        // Fetch related entities based on the IDs from DTO
        CityProvince city = cityProvinceRepository.findById(schoolDTO.getCityProvinceId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid cityProvinceId: " + schoolDTO.getCityProvinceId()));
        District district = districtRepository.findById(schoolDTO.getDistrictId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid districtId: " + schoolDTO.getDistrictId()));
        Ward ward = wardRepository.findById(schoolDTO.getWardId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid wardId: " + schoolDTO.getWardId()));
        SchoolType schoolType = schoolTypeRepository.findById(schoolDTO.getTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid typeId: " + schoolDTO.getTypeId()));
        EducationMethod educationMethod = educationMethodRepository.findById(schoolDTO.getMethodId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid methodId: " + schoolDTO.getMethodId()));
        SchoolStatus schoolStatus = schoolStatusRepository.findById(schoolDTO.getStatusId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid statusId: " + schoolDTO.getStatusId()));
//        ChildAge selectedAge = childAgeRepository.findById(schoolDTO.getSelectedChildAgeGroup())
//                .orElseThrow(() -> new IllegalArgumentException("Invalid selectedChildAgeGroup: " + schoolDTO.getSelectedChildAgeGroup()));


        System.out.println("DEBUG: Email in Service - " + schoolDetail.getEmail());
        // Update Address if necessary (assuming it's possible to change the address)
        address.setCityProvinceId(city.getId());
        address.setDistrictId(district.getId());
        address.setWardId(ward.getId());
        Address savedAddress = addressRepository.save(address); // Save updated address

        // Update Address Detail
        addressDetail.setAddress(savedAddress);  // ✅ Just set the address object
        addressDetail.setHouseNum(schoolDTO.getHouseNumber());
        addressDetailRepository.save(addressDetail);

        // Update School entity with new data
        school.setAddress(savedAddress);
        school.setType(schoolType);
        school.setMethod(educationMethod);
        school.setStatus(schoolStatus);

        // Save the updated school (just saving School here will also save the association)
        School savedSchool = schoolRepository.save(school);

        // Update SchoolDetail (this assumes you want to update details like schoolName, email, etc.)
        schoolDetail.setSchoolName(schoolDTO.getSchoolName());
        schoolDetail.setPhoneNumber(schoolDTO.getPhoneNumber());
        schoolDetail.setEmail(schoolDTO.getEmail());
        schoolDetail.setSchoolIntroduction(schoolDTO.getSchoolIntroduction());
        schoolDetailRepository.save(schoolDetail);

        if (schoolDTO.getFeePerMonth() != null && schoolDTO.getSelectedChildAgeGroup() != null) {

            childReceivingRepository.removeSchoolUtilityBySchoolId(savedSchool.getId());

            ChildAge childAge = childAgeRepository.findChildAgeById(schoolDTO.getSelectedChildAgeGroup());

            ChildReceiving childReceiving = new ChildReceiving();

            ChildReceivingId childReceivingId = new ChildReceivingId(savedSchool.getId(), childAge.getId());
            childReceiving.setId(childReceivingId);

            childReceiving.setSchool(savedSchool);
            childReceiving.setChildAge(childAge);
            childReceiving.setFeeRange(schoolDTO.getFeePerMonth());

            // Save the updated ChildReceiving
            childReceivingService.saveChildReceiving(childReceiving);
            schoolDTO.setChildReceiving(childReceiving);
            System.out.println("Updated child receiving with new child age and fee: " + childReceiving);
        }

        // Populate schoolDTO with updated values to return
        schoolDTO.setSchool(savedSchool);  // Set the updated school
        schoolDTO.setSchoolDetail(schoolDetail);  // Set the updated schoolDetail
        schoolDTO.setCityProvince(city);  // Set the related cityProvince
        schoolDTO.setDistrict(district);  // Set the related district
        schoolDTO.setWard(ward);  // Set the related ward
        schoolDTO.setAddressDetail(addressDetail);


        System.out.println("Facility old: " + savedSchool.getSchoolFacilities());
        // Update SchoolFacilities
        if (schoolDTO.getSelectedFacilityIds() != null && !schoolDTO.getSelectedFacilityIds().isEmpty()) {
            // Remove old facilities
            schoolFacilityRepository.removeSchoolFacilitiesBySchoolId(savedSchool.getId());

            System.out.println("Facility new: " + savedSchool.getSchoolFacilities());
            List<Facility> facilities = facilityRepository.findByIdIn(schoolDTO.getSelectedFacilityIds());

            List<SchoolFacility> schoolFacilities = new ArrayList<>();
            // Add new facilities
            for (Facility facility : facilities) {
                SchoolFacility schoolFacility = new SchoolFacility();

                // Create the relationship between the school and the facility
                SchoolFacilityId schoolFacilityid = new SchoolFacilityId(school.getId(), facility.getId());
                schoolFacility.setId(schoolFacilityid);

                schoolFacility.setSchool(savedSchool);
                schoolFacility.setFacility(facility);

                schoolFacilities.add(schoolFacility);

            }
            System.out.println("Facility updated: " + schoolFacilities);
            schoolFacilityService.saveAllSchoolFacilities(schoolFacilities);
            schoolDTO.setSchoolFacilities(schoolFacilities);
            System.out.println("FaciDTO: " + schoolDTO.getSchoolFacilities());
        }

        // Update SchoolUtilities
        if (schoolDTO.getSelectedUtilityIds() != null && !schoolDTO.getSelectedUtilityIds().isEmpty()) {
            // Remove old utilities
            schoolUtilityRepository.removeSchoolUtilityBySchoolId(savedSchool.getId());

            List<Utility> utilities = utilityRepository.findByIdIn(schoolDTO.getSelectedUtilityIds());

            List<SchoolUtility> schoolUtilities = new ArrayList<>();
            // Add new utilites
            for (Utility utility : utilities) {
                SchoolUtility schoolUtility = new SchoolUtility();

                // Create the relationship between the school and the utility
                SchoolUtilityId schoolUtilityid = new SchoolUtilityId(school.getId(), utility.getId());
                schoolUtility.setId(schoolUtilityid);

                schoolUtility.setSchool(savedSchool);
                schoolUtility.setUtility(utility);

                schoolUtilities.add(schoolUtility);

            }
            schoolUtilityService.saveAllSchoolUtilities(schoolUtilities);
            System.out.println("UtiDTO: " + schoolDTO.getSchoolUtility());

        }

        // Handle file uploads (if any) and associate images with the updated school
        if (images != null && !images.isEmpty()) {
            String schoolFolderPath = System.getProperty("user.dir") + "/uploads/schools/school_" + savedSchool.getId();
            File schoolFolder = new File(schoolFolderPath);
            if (!schoolFolder.exists()) {
                try {
                    Files.createDirectories(Paths.get(schoolFolderPath));  // Create the folder if it does not exist
                } catch (IOException e) {
                    // Handle the exception, for example, by logging the error or printing a message
//                    e.printStackTrace();  // Or log the error if preferred
                }
            }


            File[] existingImages = schoolFolder.listFiles((_, name) -> name.startsWith("imageschool_" + savedSchool.getId()));
            if (existingImages != null) {
                for (File imageFile : existingImages) {
                    var _ = imageFile.delete();  // Delete the old images
                }
            }

            //Delete image
            List<SchoolImage> oldImages = schoolImageRepository.findBySchool_Id(savedSchool.getId());
            schoolImageRepository.deleteAll(oldImages);

            int index = 1;

            for (MultipartFile image : images) {
                // Validate and save each image
                FileValidator.validateImage(image);  // Ensure valid image type (JPEG, PNG, etc.)

                String extension = getFileExtension(Objects.requireNonNull(image.getOriginalFilename()));
                String imageName = "imageschool_" + savedSchool.getId() + "_" + index + "." + extension;
                Path imagePath = Paths.get(schoolFolderPath, imageName);

                try {
                    // Save the image to the file system
                    Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

                    String imageUrl = "/uploads/schools/school_" + savedSchool.getId() + "/" + imageName;

                    // Save the image URL in the database
                    SchoolImage schoolImage = new SchoolImage();
                    schoolImage.setSchool(savedSchool);
                    schoolImage.setImageUrl(imageUrl);
                    schoolImage.setIsMain(index == 1);  // Mark the first image as the main image
                    schoolImageRepository.save(schoolImage);

                    index++;  // Increment index for the next image
                } catch (IOException e) {
                    logger.error("Error saving image: {}", e.getMessage(), e);
                    throw new RuntimeException("Error saving image file", e);
                }
            }
        }

    }

    @Override
    public School getSchool(Integer schoolId) {
        return schoolRepository.findById(schoolId).orElseThrow(() -> new RuntimeException("School not found"));
    }

    @Override
    public School findById(Integer id) {
        return schoolRepository.findById(id).orElseThrow(() -> new RuntimeException("School not found"));
    }

    @Override
    public List<School> getSchoolsOwnedByUser(String currentUser) {
        return schoolRepository.findSchoolsByOwner_Email(currentUser);
    }

    @Override
    public Page<SchoolDTO2> findAllByOwner_Id
            (String schoolName,
             Integer typeId,
             Integer eduMethodId,
             Integer cityProvinceId,
             Integer districtId,
             Integer wardId,
             Integer ownerId,
             Pageable pageable) {
        return schoolRepository.findAllByOwner_Id(schoolName,
                typeId,
                eduMethodId,
                cityProvinceId,
                districtId,
                wardId,
                ownerId,
                pageable);
    }
}
