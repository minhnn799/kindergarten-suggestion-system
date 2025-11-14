package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EmailService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EnrollmentService;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentStatusRepo enrollmentStatusRepository;
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final SchoolDetailRepository schoolDetailRepository;
    private final RatingRepository ratingRepository;
    private final EmailService emailService;
    private final EnrollmentRepo enrollmentRepo;

    @Override
    @Transactional
    public boolean enrollParent(Integer parentId, Integer schoolId) {
        Optional<Enrollment> existingEnrollment = enrollmentRepository.findByUser_IdAndSchool_Id(parentId, schoolId);

        if (existingEnrollment.isPresent()) {
            return false; // Parent đã đăng ký trường này rồi
        }

        User user = userRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found"));
        EnrollmentStatus enrolledStatus = enrollmentStatusRepository.findById(1)
                .orElseThrow(() -> new RuntimeException("Enrollment status not found"));

        Enrollment newEnrollment = new Enrollment();
        newEnrollment.setUser(user);
        newEnrollment.setSchool(school);
        newEnrollment.setEnrollmentStatus(enrolledStatus);

        enrollmentRepository.save(newEnrollment);

        // Gửi email xác nhận enrollment
        String subject = "Enrollment Confirmation";
        String content = "Dear " + user.getFullName() + ",\n"
                + "Your administrator added " + school.getSchoolDetail().getSchoolName() + "\n"
                + "You need to go to web to confirm or go" + "\n"
                + "http://localhost:8080/kss/my-enrollments/list" + "\n"
                + "Best regards" + ",\n"
                + "Kindergarten Suggestion System Team";


        try {
            emailService.sendEmail(user.getEmail(), subject, content);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send enrollment confirmation email", e);
        }

        return true;
    }


    @Override
    @Transactional
    public boolean unenrollParent(Integer parentId, Integer schoolId) {
        int deletedRows = enrollmentRepository.deleteByUserIdAndSchoolId(parentId, schoolId);

        if (deletedRows > 0) {
            User user = userRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            School school = schoolRepository.findById(schoolId)
                    .orElseThrow(() -> new RuntimeException("School not found"));

            // Gửi email thông báo unenroll
            String subject = "Unenrollment Confirmation";
            String content = "Dear " + user.getFullName() + ",\n\n"
                    + "Your admin has unenrolled you from " + school.getSchoolDetail().getSchoolName() + ".\n"
                    + "If this was a mistake, please re-enroll in the system." + "\n"
                    + "We are so sorry about that!" + "\n\n"
                    + "Best regards," + "\n"
                    + "Kindergarten Suggestion System Team";

            try {
                emailService.sendEmail(user.getEmail(), subject, content);
            } catch (MessagingException e) {
                throw new RuntimeException("Failed to send unenrollment confirmation email", e);
            }

            return true;
        }
        return false;
    }

    @Override
    public List<Enrollment> getAllEnrollmentsForCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String currentEmail;
        if (principal instanceof UserDetails) {
            currentEmail = ((UserDetails) principal).getUsername(); // Giả sử email được lưu trong username
        } else {
            currentEmail = principal.toString();
        }

        User currentUser = userRepository.findUserByEmail(currentEmail);

        return enrollmentRepository.findByUserIdOrderByIdDesc(currentUser.getId());
    }

    @Override
    public Map<Integer, SchoolDetail> getSchoolForEnrollments(List<Enrollment> enrollments) {
        Map<Integer, SchoolDetail> schoolMap = new HashMap<>();

        for (Enrollment enrollment : enrollments) {
            if (enrollment != null && enrollment.getSchool() != null) {
                Integer schoolId = enrollment.getSchool().getId();

                schoolDetailRepository.findById(schoolId)
                        .ifPresent(schoolDetail -> schoolMap.put(schoolId, schoolDetail));

            }
        }
        return schoolMap;
    }

    @Override
    public Map<Integer, Rating> getRatingForEnrollments(List<Enrollment> enrollments) {
        Map<Integer, Rating> ratingMap = new HashMap<>();

        for (Enrollment enrollment : enrollments) {
            if (enrollment != null && enrollment.getSchool() != null) {
                Integer schoolId = enrollment.getSchool().getId();

                Rating rating = ratingRepository.findByUserIdAndSchoolId(enrollment.getUser().getId(), schoolId);
                if (rating != null) {
                    ratingMap.put(schoolId, rating);
                }
            }
        }
        return ratingMap;
    }

    @Override
    public Enrollment findByUser_IdAndSchool_Id(Integer userId, Integer schoolId) {
        return enrollmentRepo.findByUser_IdAndSchool_Id(userId, schoolId);
    }

    @Override
    public Double getAverageRatingForSchool(Integer schoolId) {
        // Fetch all ratings for the given schoolId
        List<Rating> ratings = ratingRepository.findBySchoolId(schoolId);

        // Check if there are ratings for the school
        if (ratings.isEmpty()) {
            return 0.0; // Return 0.0 if no ratings are found
        }

        // Calculate the sum of all ratings
        double sumOfRatings = ratings.stream()
                .mapToDouble(Rating::getAvg)
                .sum();

        // Return the average rating
        return sumOfRatings / ratings.size();
    }

    @Override
    public Page<Enrollment> getAllEnrollmentsForCurrentUser(int page, int pageSize) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String currentEmail;
        if (principal instanceof UserDetails) {
            currentEmail = ((UserDetails) principal).getUsername();
        } else {
            currentEmail = principal.toString();
        }

        User currentUser = userRepository.findUserByEmail(currentEmail);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Order.desc("id")));
        return enrollmentRepository.findByUserId(currentUser.getId(), pageable);
    }

}
