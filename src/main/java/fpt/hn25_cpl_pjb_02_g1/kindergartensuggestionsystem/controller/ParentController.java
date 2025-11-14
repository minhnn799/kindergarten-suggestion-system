package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EnrollmentService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.ParentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@RequestMapping("/admin")
@Controller
@RequiredArgsConstructor
public class ParentController {
    private final ParentService parentService;
    private final SchoolRepository schoolRepository; // Inject SchoolRepository
    private final EnrollmentService enrollmentService;

    @GetMapping("/parents")
    public String listParents(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> parents = parentService.getAllParents(keyword, pageable);

        model.addAttribute("totalPages", parents.getTotalPages());
        model.addAttribute("parents", parents);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", page);
        model.addAttribute("size", size);

        return "admin/parent/view-search-parent";
    }

    @GetMapping("/parents/{id}")
    public String parentDetail(@PathVariable Integer id, Model model) {
        Optional<User> parent = parentService.getParentDetails(id);
        List<Enrollment> enrollments = parentService.getEnrollmentByUserId(id);

        Integer activeStatusId = 5;
        List<School> availableSchools = schoolRepository.findAvailableSchools(id, activeStatusId);

        if (parent.isPresent()) {
            model.addAttribute("parent", parent.get());
            model.addAttribute("enrollments", enrollments);
            model.addAttribute("schools", availableSchools);

            return "admin/parent/parent-detail";
        } else {
            return "redirect:/parents?error=notfound";
        }
    }



    @PostMapping("/enroll")
    public String enrollParent(@RequestParam Integer parentId,
                               @RequestParam Integer schoolId,
                               RedirectAttributes redirectAttributes) {
        boolean success = enrollmentService.enrollParent(parentId, schoolId);

        if (success) {
            redirectAttributes.addFlashAttribute("success", "Enrolled the parent successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Parent is already enrolled.");
        }

        return "redirect:/admin/parents/" + parentId;
    }

    @PostMapping("/unenroll")
    public String unenrollParent(@RequestParam Integer parentId,
                                 @RequestParam Integer schoolId,
                                 RedirectAttributes redirectAttributes) {
        boolean success = enrollmentService.unenrollParent(parentId, schoolId);

        if (success) {
            redirectAttributes.addFlashAttribute("success", "Unenrolled the parent successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to unenroll.");
        }

        return "redirect:/admin/parents/" + parentId;
    }
}
