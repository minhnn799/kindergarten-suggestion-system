package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Ward;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.WardRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wards") // Đảm bảo route này tồn tại
public class WardController {
    private final WardRepository wardRepository;

    public WardController(WardRepository wardRepository) {
        this.wardRepository = wardRepository;
    }

    @GetMapping
    public List<Ward> getWardsByDistrict(@RequestParam("districtId") Long districtId) {
        return wardRepository.findByDistrictId(Math.toIntExact(districtId));
    }
}
