package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Address;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.AddressRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {
    private final AddressRepository addressRepository;

    @Override
    public Address findById(Integer id) {
        return addressRepository.findById(id).orElseThrow(() -> new RuntimeException("Address not found"));
    }
}
