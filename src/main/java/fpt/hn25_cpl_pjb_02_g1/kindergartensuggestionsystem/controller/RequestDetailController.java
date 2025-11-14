package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RequestDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/my-requests")
public class RequestDetailController {
    private final RequestDetailService requestDetailService;

    @Autowired
    public RequestDetailController(RequestDetailService requestDetailService) {
        this.requestDetailService = requestDetailService;
    }

    @GetMapping
    public String listRequests(@RequestParam(defaultValue = "1") int page, Model model) {
        int pageSize = 5;
        Page<RequestDetail> requestPage = requestDetailService.getAllRequestsForCurrentUser(page, pageSize);

        int totalPages = requestPage.getTotalPages();
        List<RequestDetail> requests = requestPage.getContent();

        // Gọi service để lấy đúng danh sách school theo request
        Map<Integer, SchoolDetail> schoolDetails = requestDetailService.getSchoolsForRequests(requests);

        Map<Integer, Double> averageRatings = new HashMap<>();
        for(RequestDetail requestDetail : requests) {
            Integer schoolId = requestDetail.getCounsellingRequest().getSchool().getId();
            if (!averageRatings.containsKey(schoolId)) {
                Double avgRating = requestDetailService.getAverageRatingForSchool(schoolId);
                averageRatings.put(schoolId, avgRating);
            }
        }

        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("requests", requests);
        model.addAttribute("schoolDetails", schoolDetails);
        model.addAttribute("requestCount", requests.size());
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", page);

        return "requests";
    }

}
