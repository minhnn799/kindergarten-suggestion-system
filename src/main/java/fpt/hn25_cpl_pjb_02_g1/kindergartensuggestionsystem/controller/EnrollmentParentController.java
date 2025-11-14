package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EmailService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EnrollmentService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/my-enrollments")
@RequiredArgsConstructor
public class EnrollmentParentController {
    private final EnrollmentService enrollmentService;
    private final ImageRepository imageRepository;
    private final EmailService emailService;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final EnrollmentStatusRepository enrollmentStatusRepository;
//    private EnrollmentService enrollmentService;

    @GetMapping("/list")
    public String listEnrollments(@RequestParam(defaultValue = "1") int page, Model model) {
        int pageSize = 5;
        Page<Enrollment> enrollmentPage = enrollmentService.getAllEnrollmentsForCurrentUser(page, pageSize);

        int totalPages = enrollmentPage.getTotalPages();
//        int enrollmentCount = enrollments.size();

        List<Enrollment> enrollments = enrollmentPage.getContent();

        if (enrollments.isEmpty()) {
            model.addAttribute("noEnrollmentsMessage", "You have not enrolled in any school yet!");
        }

        Map<Integer, SchoolDetail> schoolDetails = enrollmentService.getSchoolForEnrollments(enrollments);
        Map<Integer, Rating> ratings = enrollmentService.getRatingForEnrollments(enrollments);



        // Calculate and add average ratings for each school
        Map<Integer, Double> averageRatings = new HashMap<>();
        for (Enrollment enrollment : enrollments) {
            Integer schoolId = enrollment.getSchool().getId();
            if (!averageRatings.containsKey(schoolId)) {
                Double avgRating = enrollmentService.getAverageRatingForSchool(schoolId);
                averageRatings.put(schoolId, avgRating);
            }
        }

        for (Map.Entry<Integer, SchoolDetail> entry : schoolDetails.entrySet()) {
            SchoolDetail schoolDetail = entry.getValue();

            if (schoolDetail != null) {
                // Fetch the main image URL for the school
                String imageUrl = imageRepository.findMainImageBySchoolId(Long.valueOf(schoolDetail.getId()));

                // Set the image URL (or a default one if not found)
                schoolDetail.setImagePath(imageUrl != null ? imageUrl : "/default-image.jpg");
            }
        }

        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("schoolDetails", schoolDetails);
        model.addAttribute("ratings", ratings);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", page);


        return "web/my-school";
    }

    @DeleteMapping("/unenroll-parent")
    public ResponseEntity<?> unenroll(@RequestBody Map<String, Integer> request, Principal principal) {
        Integer schoolId = request.get("schoolId");

        // Lấy user từ session (Spring Security)
        String email = principal.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Gọi phương thức để xóa bản ghi từ database
        enrollmentRepository.unenroll(schoolId, user.getId());

        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/enroll-parent")
    public ResponseEntity<?> enroll(@RequestBody Map<String, Integer> request, Principal principal) {
        Integer schoolId = request.get("schoolId");

        // Lấy user từ session (Spring Security hoặc một phương thức khác)
        String email = principal.getName(); // Giả sử bạn dùng Spring Security
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Kiểm tra trạng thái của trường
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found"));

        // Kiểm tra nếu trường không ở trạng thái "Published"
        if (!school.getStatus().getStatusName().equals("Published")) {
            return ResponseEntity.status(400).body(Map.of("error", "You can only enroll in schools that are published. Please reload the website!"));
        }

        // Kiểm tra xem enrollment đã tồn tại chưa
        Enrollment enrollment = enrollmentRepository.findByUserAndSchool(user, schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found")));

        // Nếu enrollment đã tồn tại và đang ở trạng thái 'enroll' (enrollment_status_id = 1)
        if (enrollment != null && enrollment.getEnrollmentStatus().getId() == 1) {
            // Lấy trạng thái 'pending' (enrollment_status_id = 3)
            EnrollmentStatus status = enrollmentStatusRepository.findById(3)
                    .orElseThrow(() -> new RuntimeException("Default status not found"));

            // Cập nhật trạng thái của enrollment
            enrollment.setEnrollmentStatus(status);
            enrollmentRepository.save(enrollment); // Lưu lại với trạng thái mới
            // Gửi email thông báo cho owner khi trạng thái được cập nhật
//            School school = enrollment.getSchool();  // Lấy trường từ enrollment
            String ownerEmail = school.getOwner().getEmail();
            String subject = "New Enrollment Request";
            String message = "Dear " + school.getOwner().getFullName() + ",\n\n"
                    + "A new parent has enrolled in your school: " + school.getSchoolDetail().getSchoolName() + ".\n"
                    + "Parent Name: " + user.getFullName() + "\n"
                    + "Email: " + user.getEmail() + "\n\n"
                    + "Please check your system for more details.\n\n"
                    + "http://localhost:8080/kss/owner/parent-enrollment";

            try {
                emailService.sendEmail(ownerEmail, subject, message);
            } catch (MessagingException e) {
                return ResponseEntity.status(500).body(Map.of("error", "Failed to send email notification."));
            }
        } else {
            // Nếu enrollment chưa tồn tại, tạo mới như trước
//            School school = schoolRepository.findById(schoolId)
//                    .orElseThrow(() -> new RuntimeException("School not found"));

            EnrollmentStatus status = enrollmentStatusRepository.findById(3)
                    .orElseThrow(() -> new RuntimeException("Default status not found"));

            Enrollment newEnrollment = new Enrollment();
            newEnrollment.setUser(user);
            newEnrollment.setSchool(school);
            newEnrollment.setEnrollmentStatus(status);

            enrollmentRepository.save(newEnrollment);

            // Gửi email thông báo cho owner
            String ownerEmail = school.getOwner().getEmail();
            String subject = "New Enrollment Request";
            String message = "Dear " + school.getOwner().getFullName() + ",\n\n"
                    + "A new parent has enrolled in your school: " + school.getSchoolDetail().getSchoolName() + ".\n"
                    + "Parent Name: " + user.getFullName() + "\n"
                    + "Email: " + user.getEmail() + "\n\n"
                    + "Please check your system for more details.\n\n"
                    + "http://localhost:8080/kss/owner/parent-enrollment";

            try {
                emailService.sendEmail(ownerEmail, subject, message);
            } catch (MessagingException e) {
                return ResponseEntity.status(500).body(Map.of("error", "Failed to send email notification."));
            }
        }

        return ResponseEntity.ok(Map.of("success", true));
    }
}
