package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.CreateRatingDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.GetRatingDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.RatingDTO2;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetailId;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/rating")
public class RatingController {
    private final UserService userService;
    private final RatingService ratingService;
    private final SchoolService schoolService;
    private final RatingDetailService ratingDetailService;
    private final RatingPropertyService ratingPropertyService;
    private final EnrollmentService enrollmentService;

//    @GetMapping("/{schoolId}/get-school-ratings")
//    public ResponseEntity<Page<GetRatingDTO>> getRatings(@PathVariable Integer schoolId,
//                                                         @RequestParam(required = false) Integer value,
//                                                         @RequestParam(defaultValue = "0") int page,
//                                                         @RequestParam(defaultValue = "10") int size
//    ) {
//        Page<Rating> ratings;
//
//        if (value != null) {
//            ratings = ratingService.findAllBySchool_IdAndAvgBetweenAndStatusOrderByCreatedAtDesc
//                    (schoolId, (double) value, value + 0.9, true, PageRequest.of(page, size));
//        } else {
//            ratings = ratingService.findAllBySchool_IdAndStatusOrderByCreatedAtDesc(schoolId, true, PageRequest.of(page, size));
//        }
//
//        var realRatings = ratings.map(rating -> {
//            var ratingDetails = ratingDetailService.findAllByRating_Id(rating.getId());
//            return new GetRatingDTO(
//                    rating.getUser().getFullName(),
//                    rating.getUser().getEmail(),
//                    rating.getAvg(),
//                    rating.getFeedback(),
//                    rating.getCreatedAt(),
//                    rating.getCreatedAt(),
//                    ratingDetails
//            );
//        });
//
//        return ResponseEntity.ok(realRatings);
//    }

    @GetMapping("/{schoolId}/get-school-ratings")
    public ResponseEntity<Page<RatingDTO2>> getRatings(@PathVariable Integer schoolId,
                                                       @RequestParam(required = false) Integer value,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size
    ) {
        Page<Rating> ratings;

        if (value != null) {
            ratings = ratingService.findAllBySchool_IdAndAvgBetweenAndStatusOrderByCreatedAtDesc
                    (schoolId, (double) value, value + 0.9, true, PageRequest.of(page, size));
        } else {
            ratings = ratingService.findAllBySchool_IdAndStatusOrderByCreatedAtDesc(schoolId, true, PageRequest.of(page, size));
        }

        var realRatings = ratings.map(rating -> {
            var ratingDetails = ratingDetailService.findAllByRating_Id(rating.getId());

            var properties = ratingDetails.stream()
                    .map(detail -> detail.getProperty().getPropertyName()) // assuming getName() gives property name
                    .toList();

            var values = ratingDetails.stream()
                    .map(RatingDetail::getValue)
                    .toList();

            return new RatingDTO2(
                    rating.getUser().getFullName(),
                    rating.getUser().getEmail(),
                    rating.getAvg(),
                    rating.getFeedback(),
                    rating.getCreatedAt(),
                    rating.getUpdatedAt(),
                    properties,
                    values
            );
        });
        return ResponseEntity.ok(realRatings);
    }

    @PostMapping("/{schoolId}/add-user-rating")
    public String createRating(@PathVariable Integer schoolId,
                               @ModelAttribute CreateRatingDTO createRatingDTO,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes
    ) {

//        var schoolId = createRatingDTO.getSchoolId();
        String email = authentication.getName();
        User user = userService.findUserByEmail(email);

        var sum = 0;
        for (var value : createRatingDTO.getValues()) {
            sum += value;
        }

        var avg = (double) sum / 5;

        var rating = new Rating();
        rating.setUser(user);
        rating.setSchool(schoolService.findById(schoolId));
        rating.setAvg(avg);
        rating.setFeedback(createRatingDTO.getFeedback());

        ratingService.addRating(rating);

        var ratingId = ratingService.findByUser_IdAndSchool_Id(user.getId(), schoolId).getId();

        var ratingProps = ratingPropertyService.findAll();

        for (int i = 0; i < 5; i++) {
            var ratingProp = ratingProps.get(i);
            var ratingPropId = ratingProp.getId();
            var value = createRatingDTO.getValues().get(i);

            var ratingDetail = new RatingDetail(
                    new RatingDetailId(ratingId, ratingPropId),
                    rating,
                    ratingProp,
                    value
            );

            ratingDetailService.save(ratingDetail);
        }

        redirectAttributes.addFlashAttribute("ratingSuccess", true);
        return "redirect:/public/school/" + schoolId;
    }

    @GetMapping("/{schoolId}/get-user-rating")
    public ResponseEntity<GetRatingDTO> viewMyRating(@PathVariable int schoolId,
                                                     Authentication authentication
    ) {
        String email = authentication.getName(); // Lấy email từ session
        User user = userService.findUserByEmail(email);

//        RatingId ratingId = new RatingId(user.getId(), schoolId);

        var rating = ratingService.findByUser_IdAndSchool_Id(user.getId(), schoolId);

//        var ratingDTO = GetRatingDTO.fromRating(rating);

        var ratingDetails = ratingDetailService.findAllByRating_Id(rating.getId());

        var ratingDTO = new GetRatingDTO(
                rating.getUser().getFullName(),
                email,
                rating.getAvg(),
                rating.getFeedback(),
                rating.getCreatedAt(),
                rating.getUpdatedAt(),
                ratingDetails
        );

        return new ResponseEntity<>(ratingDTO, HttpStatus.OK);
    }

    @GetMapping("/{schoolId}/can-user-rate")
    public ResponseEntity<Boolean> canRate(@PathVariable Integer schoolId,
                                           Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.findUserByEmail(email);
        var hasEnrolled = enrollmentService.findByUser_IdAndSchool_Id(user.getId(), schoolId);
        if (hasEnrolled != null) {
            return ResponseEntity.ok(true);
        }
        return ResponseEntity.ok(false);
    }

    @GetMapping("/{schoolId}/has-user-rated")
    public ResponseEntity<Boolean> hasRated(@PathVariable int schoolId,
                                            Authentication authentication
    ) {
        String email = authentication.getName(); // Lấy email từ session
        User user = userService.findUserByEmail(email);

        return ResponseEntity.ok(ratingService.existsByUser_IdAndSchool_Id(user.getId(), schoolId));
    }

}
