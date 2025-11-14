package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RatingRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RequestDetailRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolDetailRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RequestDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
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

@Service
@RequiredArgsConstructor
public class RequestDetailServiceImpl implements RequestDetailService {  // Thêm "implements RequestDetailService"
    private final RequestDetailRepository requestDetailRepository;
    private final SchoolDetailRepository schoolDetailRepository;
    private final RatingRepository ratingRepository;

    @Override
    public List<RequestDetail> getAllRequestsForCurrentUser() {
        // Lấy thông tin người dùng hiện tại
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String currentEmail;
        if (principal instanceof UserDetails) {
            currentEmail = ((UserDetails) principal).getUsername(); // Giả sử email được lưu trong username
        } else {
            currentEmail = principal.toString();
        }

        // Lọc danh sách yêu cầu theo email
        return requestDetailRepository.findByEmailOrderByRequestStatusIdDescAndRequestIdDesc(currentEmail);
    }

    @Override
    public RequestDetail findById(Integer id) {
        return requestDetailRepository.findById(id).orElseThrow(() -> new RuntimeException("RequestDetail not found"));
    }

    @Override
    public Double getAverageRatingForSchool(Integer schoolId) {
        // Fetch all ratings for the given schoolId
        List<Rating> ratings = ratingRepository.findBySchoolId(schoolId);

        // If no ratings are found, return 0.0
        if (ratings.isEmpty()) {
            return 0.0;
        }

        // Calculate the sum of ratings
        double sumOfRatings = ratings.stream()
                .mapToDouble(Rating::getAvg)
                .sum();

        // Return the average rating
        return sumOfRatings / ratings.size();
    }

    @Override
    public Page<RequestDetail> getAllRequestsForCurrentUser(int page, int pageSize) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String currentEmail;
        if (principal instanceof UserDetails) {
            currentEmail = ((UserDetails) principal).getUsername();
        } else {
            currentEmail = principal.toString();
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Order.desc("id"))); // Specify sort order
        return requestDetailRepository.findByEmailOrderByRequestStatusIdDescAndRequestIdDesc(currentEmail, pageable);
    }
    @Override
    public Map<Integer, SchoolDetail> getSchoolsForRequests(List<RequestDetail> requests) {
        Map<Integer, SchoolDetail> schoolMap = new HashMap<>();

        for (RequestDetail request : requests) {
            if (request.getCounsellingRequest() != null && request.getCounsellingRequest().getSchool() != null) {
                Integer schoolId = request.getCounsellingRequest().getSchool().getId();

                // Kiểm tra nếu schoolId không tồn tại
                schoolDetailRepository.findById(schoolId).ifPresent(schoolDetail -> schoolMap.put(schoolId, schoolDetail));

            }
        }
        return schoolMap;
    }


}
