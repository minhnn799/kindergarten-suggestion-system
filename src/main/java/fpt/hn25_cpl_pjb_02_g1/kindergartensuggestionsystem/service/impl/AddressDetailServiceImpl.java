package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.AddressDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.AddressDetailRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.AddressDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressDetailServiceImpl implements AddressDetailService {
    private final AddressDetailRepository addressDetailRepository;

    @Override
    public AddressDetail findById(Integer id) {
        return addressDetailRepository.findById(id).orElseThrow(() -> new RuntimeException("AddressDetail not found"));
    }
}
