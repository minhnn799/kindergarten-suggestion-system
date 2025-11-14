package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.CounsellingSchoolOwnerDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.CounsellingRequestService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RequestStatusService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/owner/counselling-management")
@RequiredArgsConstructor
public class CounsellingSchoolOwnerController {
    private final CounsellingRequestService counsellingRequestService;
    private final RequestStatusService requestStatusService;
    private final SchoolService schoolService;

    @GetMapping("/list")
    public String viewCounsellingList(Model model) {
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        List<CounsellingSchoolOwnerDTO> requests = counsellingRequestService.getCounsellingRequestsForSchoolOwner(currentUser);

        model.addAttribute("requests", requests);
        model.addAttribute("schools", schoolService.getSchoolsOwnedByUser(currentUser));
        model.addAttribute("statuses", requestStatusService.findAllRequestStatus());

        return "school-owner/counseling-request/view-list-counseling-request";
    }


    @GetMapping("/detail/{requestId}")
    public String viewCounsellingDetail(Model model, @PathVariable Integer requestId) {
        try {
            CounsellingSchoolOwnerDTO counsellingSchoolOwnerDTO = counsellingRequestService.getCounsellingRequestById(requestId);
            model.addAttribute("counsellingSchoolOwnerDTO", counsellingSchoolOwnerDTO);
            System.out.println(counsellingSchoolOwnerDTO.getRequestDetail().getNotes());
            return "school-owner/counseling-request/request-detail";
        } catch (ResponseStatusException e) {
            System.out.println(e.getMessage());
            return "error";
        }
    }

    @PostMapping("/change-status/{requestId}")
    public String changeRequestStatus(@PathVariable Integer requestId,
                                      @ModelAttribute CounsellingSchoolOwnerDTO counsellingSchoolOwnerDTO,
                                      @RequestParam(value = "response", required = false) String response,
                                      RedirectAttributes redirectAttributes
    ) {
        // Check if the response is not null and set the response field in the DTO
        if (response != null && !response.trim().isEmpty()) {
            counsellingSchoolOwnerDTO.setAnswer(response);  // Assuming `setAnswer` is the method to set answers
        }

        // Find the counselling request and update it
//        CounsellingRequest counsellingRequest = counsellingRequestService.findRequestById(requestId);
        var newStatus = requestStatusService.findRequestStatusById(6); // Resolved status ID


        // Update the status and answer
        counsellingSchoolOwnerDTO.setStatusId(newStatus.getId());
        counsellingRequestService.updateCounsellingRequest(requestId, counsellingSchoolOwnerDTO);
        redirectAttributes.addFlashAttribute("resolveSuccess", true);
        return "redirect:/owner/counselling-management/detail/" + requestId;
    }

    @PostMapping("/list")
    public String searchCounsellingRequests(@RequestParam(value = "schoolName", required = false) Integer schoolId,
                                            @RequestParam(value = "statusName", required = false) Integer statusId,
                                            Model model) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        List<CounsellingSchoolOwnerDTO> filteredRequests = counsellingRequestService.searchCounsellingRequests(schoolId, statusId, userEmail);
        model.addAttribute("requests", filteredRequests);
        // Add dropdown data to the model
        model.addAttribute("schools", schoolService.getSchoolsOwnedByUser(SecurityContextHolder.getContext().getAuthentication().getName()));
        model.addAttribute("statuses", requestStatusService.findAllRequestStatus());
        return "school-owner/counseling-request/view-list-counseling-request";
    }

}
