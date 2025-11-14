package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.District;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.DistrictRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/districts") // Đảm bảo route này tồn tại
public class DistrictController {
    private final DistrictRepository districtRepository;

    public DistrictController(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    @GetMapping
    public List<District> getDistrictsByCityProvince(@RequestParam("cityProvinceId") Long cityProvinceId) {
        return districtRepository.findByCityProvinceId(Math.toIntExact(cityProvinceId));
    }
}

