package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.CreateRatingDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.RatingDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Address;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.ImageRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RatingDetailRepo;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RatingRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolDetailRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/public/school")
public class SchoolDetailController {
    private final CityProvinceService cityProvinceService;
    private final DistrictService districtService;
    private final RatingRepository ratingRepository;
    private final SchoolDetailRepository schoolDetailRepository;
    private final ImageRepository imageRepository;
    private final RatingPropertyService ratingPropertyService;
    private final RatingService ratingService;
    private final RatingDetailRepo ratingDetailRepo;
    private final RatingDetailService ratingDetailService;
    private final UserService userService;
    private final EnrollmentService enrollmentService;

    @GetMapping("/{id}")
    public String getSchoolDetail(@PathVariable Long id,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  Authentication authentication,
                                  Model model
    ) {
        SchoolDetail schoolDetail = schoolDetailRepository.findById(Math.toIntExact(id)).orElse(null);

        Long ratingCount = ratingRepository.countRatingsBySchoolId(id);
//        List<Rating> ratings = ratingRepository.findAllFeedbacksBySchoolId(id); // Lấy tất cả feedback

//        double avgRating = ratings.stream()
//                .mapToInt(Rating::getRatingValue)
//                .average()
//                .orElse(0.0);
        var intSchoolId = Math.toIntExact(id);

        var email = authentication.getName();
        var user = userService.findUserByEmail(email);

        var userEnroll = enrollmentService.findByUser_IdAndSchool_Id(user.getId(), intSchoolId);
        var userRating = ratingService.findByUser_IdAndSchool_Id(user.getId(), intSchoolId);

        var canRate = ((userEnroll != null && userEnroll.getEnrollmentStatus().getId() == 4)
                && userRating == null);


        var ratings = ratingService.findAllBySchool_IdAndStatusOrderByCreatedAtDesc(intSchoolId, true, PageRequest.of(page, size));

        var avgSum = 0d;
        for (var rating : ratings) {
            avgSum += rating.getAvg();
        }

        avgSum /= ratings.getTotalElements();

        var averages = new double[5];

        for (byte i = 0; i < 5; i++) {
            var sum = 0;
//            var ratingDetails = new ArrayList<RatingDetail>();
            for (var rating : ratings) {
                var ratingDetail = ratingDetailRepo
                        .findByRating_IdAndProperty_Id(rating.getId(), (long) (i + 1));
//                ratingDetails.add(ratingDetail);
                sum += ratingDetail.getValue();
            }
            var avg = (double) sum / ratings.getTotalElements();
            averages[i] = avg;
        }

        var ratingDTOs = new ArrayList<RatingDTO>();
        for (Rating rating : ratings) {
            var ratingDetails = ratingDetailService.findAllByRating_Id(rating.getId());
            ratingDTOs.add(new RatingDTO(rating, ratingDetails));
        }

        // Lấy danh sách 3 ảnh đầu tiên của trường
        List<String> imageUrls = imageRepository.findImagesBySchoolId(id, PageRequest.of(0, 3));
        // Debug kiểm tra dữ liệu ảnh
        System.out.println("Fetching images for school ID: " + id);
        if (imageUrls.isEmpty()) {
            System.out.println("No images found for school ID: " + id);
        } else {
            for (String imageUrl : imageUrls) {
                System.out.println("Image URL: " + imageUrl);
            }
        }

        if (schoolDetail != null && schoolDetail.getSchool() != null) {
            Address address = schoolDetail.getSchool().getAddress();
            if (address != null && address.getAddressDetail() != null) {
                System.out.println("House Number: " + address.getAddressDetail().getHouseNum());
            } else {
                System.out.println("Address or AddressDetail is NULL");
            }
        }
        var hiddenRatingsCount = ratingService.countBySchool_IdAndStatus(intSchoolId, false);
        model.addAttribute("hiddenRatingsCount", hiddenRatingsCount);

        model.addAttribute("ratingDTOs", ratingDTOs);
        model.addAttribute("avgRating", avgSum);
        model.addAttribute("schoolDetail", schoolDetail);
        model.addAttribute("ratingCount", ratingCount);
        model.addAttribute("imageUrls", imageUrls);

        model.addAttribute("CreateRatingDTO", new CreateRatingDTO());
        model.addAttribute("ratingProperties", ratingPropertyService.findAll());
        model.addAttribute("averages", averages);
        model.addAttribute("canRate", canRate);

        return "school-public-detail";
    }

    @GetMapping("/")
    public String listSchools(Model model,
                              @RequestParam(required = false) Long cityProvinceId,
                              @RequestParam(required = false) Long districtId,
                              @PageableDefault(size = 3) Pageable pageable) {  // Default phân trang với 10 kết quả/trang
        model.addAttribute("cityProvinces", cityProvinceService.findAll());
        model.addAttribute("districts", districtId != null ? districtService.findByCityProvinceId(Math.toIntExact(cityProvinceId)) : null);
        model.addAttribute("school", schoolDetailRepository.findSchoolsByLocation(cityProvinceId, districtId, pageable, 5));
        return "school/school-list";
    }

}
