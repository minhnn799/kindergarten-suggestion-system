package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateRatingDTO {
    private Integer schoolId;

    private List<Byte> values = new ArrayList<>(List.of(
            (byte) 0,
            (byte) 0,
            (byte) 0,
            (byte) 0,
            (byte) 0
    ));

    private String feedback;
}
