package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import java.time.Instant;
import java.util.List;

public record RatingDTO2 (String userName,
                          String userEmail,
                          double avg,
                          String feedback,
                          Instant createdAt,
                          Instant updatedAt,
                          List<String> properties,
                          List<Byte> values
) {

}
