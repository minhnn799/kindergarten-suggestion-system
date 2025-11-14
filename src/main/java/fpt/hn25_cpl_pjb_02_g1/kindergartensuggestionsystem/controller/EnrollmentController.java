package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.EnrollmentStatus;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.EnrollmentRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.EnrollmentStatusRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EmailService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/owner")
public class EnrollmentController {
    private final EmailService emailService;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final EnrollmentStatusRepository enrollmentStatusRepository;
//    private EnrollmentService enrollmentService;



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


    @GetMapping("/parent-enrollment")
    public String getEnrollments(Model model, Principal principal) {
        String email = principal.getName();
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Lấy tất cả các enrollment của owner
        List<Enrollment> enrollments = enrollmentRepository.findBySchoolOwner(owner.getId());

        // Lọc các enrollment theo status id (3, 4, 5) - pending, approved, rejected
        List<Enrollment> filteredEnrollments = enrollments.stream()
                .filter(e -> {
                    int statusId = e.getEnrollmentStatus().getId();
                    return statusId == 3 || statusId == 4 || statusId == 5;
                })
                .toList();

        // Chuyển các enrollment đã lọc thành danh sách Map
        List<Map<String, Object>> enrollmentList = filteredEnrollments.stream().map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("enrollmentId", e.getId());
            map.put("parentName", e.getUser().getFullName());
            map.put("schoolName", e.getSchool().getSchoolDetail().getSchoolName());
            map.put("status", e.getEnrollmentStatus().getEnrollmentStatusName());
            return map;
        }).collect(Collectors.toList());

        model.addAttribute("enrollments", enrollmentList);
        return "school-owner/parent/parent-enrollment"; // Trả về trang Thymeleaf
    }


    @PostMapping("/enrollment/{id}/status")
    public String updateEnrollmentStatus(@PathVariable Integer id, @RequestParam Integer statusId, RedirectAttributes redirectAttributes) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        EnrollmentStatus status = enrollmentStatusRepository.findById(statusId)
                .orElseThrow(() -> new RuntimeException("Invalid status"));

        enrollment.setEnrollmentStatus(status);
        enrollmentRepository.save(enrollment);

        // Gửi email thông báo
        String subject, message;
        if (statusId == 4) { // Approved
            subject = "Enrollment Approved!";
            message = "Congratulations " + enrollment.getUser().getFullName() +
                    ", your enrollment at " + enrollment.getSchool().getSchoolDetail().getSchoolName() +
                    " has been approved!";
            redirectAttributes.addFlashAttribute("success", "Enrollment approved successfully!");
        } else if (statusId == 5) { // Rejected
            subject = "Enrollment Rejected";
            message = "Sorry " + enrollment.getUser().getFullName() +
                    ", your enrollment at " + enrollment.getSchool().getSchoolDetail().getSchoolName() +
                    " has been rejected.";
            redirectAttributes.addFlashAttribute("error", "Enrollment rejected.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid status.");
            return "redirect:/owner/parent-enrollment";
        }

        try {
            emailService.sendEmail(enrollment.getUser().getEmail(), subject, message);
        } catch (MessagingException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send email notification.");
        }
        String approvedMessage;
        approvedMessage = switch (statusId){
            case 4 -> "Enrollment has been Approved!";
            case 5 -> "Enrollment has been Rejected!";
            default -> "enrollment status has been updated.";
        };

        redirectAttributes.addFlashAttribute("enrollReview", approvedMessage);
        return "redirect:/owner/parent-enrollment"; // Điều hướng về trang parent-enrollment và làm mới danh sách
    }

}
