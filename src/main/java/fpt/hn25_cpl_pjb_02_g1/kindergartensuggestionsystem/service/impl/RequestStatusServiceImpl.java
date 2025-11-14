package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestStatus;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RequestStatusRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RequestStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RequestStatusServiceImpl implements RequestStatusService {
    private final RequestStatusRepository requestStatusRepository;

    @Override
    public List<RequestStatus> findAllRequestStatus() {
        return requestStatusRepository.findAll();
    }

    @Override
    public RequestStatus findRequestStatusById(Integer id) {
        return requestStatusRepository.findById(id).orElse(null);
    }
}
