package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
@SessionAttributes("searchedSchools")
public class HomeController {
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CityProvinceRepository cityProvinceRepository;
    private final SchoolDetailRepository schoolDetailRepository;
    private final RatingRepository ratingRepository;
    private final DistrictRepository districtRepository;
    private final ImageRepository imageRepository;

    @GetMapping({"/", "/home", "/index"})
    public String home(Model model) {
        List<Rating> topFeedbacks = ratingRepository.findTopFeedbacks(PageRequest.of(0, 4));
        List<CityProvince> cityProvinces = cityProvinceRepository.findAll();
        List<District> districts = districtRepository.findAll(); // Lấy danh sách tất cả quận/huyện

        model.addAttribute("cityProvinces", cityProvinces);
        model.addAttribute("districts", districts);
        model.addAttribute("topFeedbacks", topFeedbacks);

        return "home";
    }

    @GetMapping("/search-schools")
    public String searchSchools(@RequestParam(value = "name", required = false, defaultValue = "") String name,
                                @RequestParam(value = "cityProvinceId", required = false) Integer cityProvinceId,
//                                @RequestParam(value = "districtId", required = false) Integer districtId,
                                @RequestParam(defaultValue = "0") int page,
                                Model model) {

        int pageSize = 3;
        Pageable pageable = PageRequest.of(page, pageSize);

        // Tìm kiếm theo tên
        Page<SchoolDetail> schoolPage = schoolDetailRepository
                .findBySchoolNameContainingIgnoreCaseAndSchool_Status_Id(name,5, pageable);
        // Gán ảnh chính cho mỗi trường

        schoolPage.getContent().forEach(school -> {
            String imageUrl = imageRepository.findMainImageBySchoolId(Long.valueOf(school.getId()));
            school.setImagePath(imageUrl != null ? imageUrl : "/default-image.jpg"); // Đặt ảnh mặc định nếu không có ảnh chính
        });

        // Giữ lại cityProvinceId và districtId
        List<CityProvince> cityProvinces = cityProvinceRepository.findAll();
        List<District> districts = new ArrayList<>();

        if (cityProvinceId == null && !schoolPage.isEmpty()) {
            // Nếu cityProvinceId chưa có, lấy từ kết quả đầu tiên của danh sách tìm kiếm
            cityProvinceId = schoolPage.getContent().getFirst().getSchool().getAddress().getCityProvinceId();

        }

        if (cityProvinceId != null) {
            districts = districtRepository.findByCityProvinceId(cityProvinceId);
        }

        String searchType = !name.isEmpty() ? "name" : "address";
        // Lấy userId từ Spring Security hoặc tham số request
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();  // Hoặc lấy userId từ tham số request
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Integer userId = user.getId();

        // Lấy danh sách trường đã đăng ký
        List<Integer> enrolledSchoolIds = enrollmentRepository.findSchoolIdsByUserId(userId);

        // Truyền vào model
        model.addAttribute("enrolledSchools", enrolledSchoolIds);

        model.addAttribute("schools", schoolPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", schoolPage.getTotalPages());
        model.addAttribute("totalSchools", schoolPage.getTotalElements());

        // Giữ lại cityProvinces, districts, name, cityProvinceId, districtId trong model để truyền vào Thymeleaf
        model.addAttribute("cityProvinces", cityProvinces);
        model.addAttribute("districts", districts);
        model.addAttribute("searchType", searchType);
        model.addAttribute("name", name);  // Giữ lại tên tìm kiếm trong model
        model.addAttribute("searchedSchools", true);
        model.addAttribute("totalElements", schoolPage.getTotalElements());
        return "web/school-search";
    }


    /**
     * Tìm kiếm theo địa chỉ
     */
    @GetMapping("/schools-by-address")
    public String searchSchoolsByAddress(
            @RequestParam("cityProvinceId") Integer cityProvinceId,
            @RequestParam(value = "districtId", required = false) Integer districtId,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        int pageSize = 3;
        Pageable pageable = PageRequest.of(page, pageSize);

        Page<SchoolDetail> schoolPage;

        if (districtId != null) {
            schoolPage = schoolDetailRepository.findBySchool_Address_CityProvinceIdAndSchool_Address_DistrictIdAndSchool_Status_Id(cityProvinceId, districtId,5, pageable );
        } else {
            schoolPage = schoolDetailRepository.findBySchool_Address_CityProvinceIdAndSchool_Status_Id(cityProvinceId,5,pageable);
        }
        schoolPage.getContent().forEach(school -> {
            String imageUrl = imageRepository.findMainImageBySchoolId(Long.valueOf(school.getId()));
            school.setImagePath(imageUrl != null ? imageUrl : "/default-image.jpg"); // Đặt ảnh mặc định nếu không có ảnh chính
        });


        List<CityProvince> cityProvinces = cityProvinceRepository.findAll();
        List<District> districts = districtRepository.findByCityProvinceId(cityProvinceId);
        // Lấy userId từ Spring Security hoặc tham số request
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();  // Hoặc lấy userId từ tham số request
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Integer userId = user.getId();

        // Lấy danh sách trường đã đăng ký
        List<Integer> enrolledSchoolIds = enrollmentRepository.findSchoolIdsByUserId(userId);

        // Truyền vào model
        model.addAttribute("enrolledSchools", enrolledSchoolIds);


        model.addAttribute("schools", schoolPage.getContent());
        model.addAttribute("cityProvinces", cityProvinces);
        model.addAttribute("districts", districts);
        model.addAttribute("selectedCityProvinceId", cityProvinceId);
        model.addAttribute("selectedDistrictId", districtId);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", schoolPage.getTotalPages());
        model.addAttribute("searchType", "address");
        model.addAttribute("searchedSchools", true);
        model.addAttribute("totalElements", schoolPage.getTotalElements());
        return "web/school-search";
    }

    @GetMapping("/list-all")
    public String listAllSchools (
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        int pageSize = 3;
        Pageable pageable = PageRequest.of(page, pageSize);

        Page<SchoolDetail> schoolPage = schoolDetailRepository.findBySchool_Status_Id(5, pageable);

        List<CityProvince> cityProvinces = cityProvinceRepository.findAll();
        schoolPage.getContent().forEach(school -> {
            String imageUrl = imageRepository.findMainImageBySchoolId(Long.valueOf(school.getId()));
            school.setImagePath(imageUrl != null ? imageUrl : "/default-image.jpg"); // Đặt ảnh mặc định nếu không có ảnh chính
        });
        // Lấy userId từ Spring Security hoặc tham số request
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();  // Hoặc lấy userId từ tham số request
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Integer userId = user.getId();

        // Lấy danh sách trường đã đăng ký
        List<Integer> enrolledSchoolIds = enrollmentRepository.findSchoolIdsByUserId(userId);

        // Truyền vào model
        model.addAttribute("enrolledSchools", enrolledSchoolIds);


        model.addAttribute("schools", schoolPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", schoolPage.getTotalPages());
        model.addAttribute("totalSchools", schoolPage.getTotalElements());
        model.addAttribute("cityProvinces", cityProvinces);
        model.addAttribute("districts", new ArrayList<>()); // Không có district ban đầu
        model.addAttribute("searchType", "all"); // Xác định là danh sách toàn bộ trường
        model.addAttribute("searchedSchools", true);
        model.addAttribute("totalElements", schoolPage.getTotalElements());

        return "web/school-search";
    }
}
