package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface RequestStatusService {
    List<RequestStatus> findAllRequestStatus();

    RequestStatus findRequestStatusById(Integer id);

}
