package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetail;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GetRatingDTO {
    private String userName;
    private String userEmail;
    private double avg;
    private String feedback;
    private Instant createdAt;
    private Instant updatedAt;
    private List<RatingDetail> ratingDetails;
}
