package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.CounsellingSchoolOwnerDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.CounsellingRequestService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CounsellingRequestServiceImpl implements CounsellingRequestService {

    private final CounsellingRequestRepository counsellingRequestRepository;
    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final RequestDetailRepository requestDetailRepository;
    private final RequestStatusRepository requestStatusRepository;

    @Override
    public List<CounsellingSchoolOwnerDTO> getCounsellingRequestsForSchoolOwner(String userEmail) {
        // Get the currently authenticated user from the session
        User schoolOwner = userRepository.findByEmail(userEmail).orElse(null);

        assert schoolOwner != null;
        if (schoolOwner.getRoles().stream().noneMatch(role -> role.getRoleName().equals("SchoolOwner"))) {
            throw new RuntimeException("User is not authorized to view this information.");
        }

        List<School> schoolsOwned = schoolRepository.findByOwner(schoolOwner);

        List<CounsellingRequest> counsellingRequests = counsellingRequestRepository.findBySchoolInOrderByRequestStatusIdAscIdDesc(schoolsOwned);

        List<CounsellingSchoolOwnerDTO> counsellingSchoolOwnerDTOs = new ArrayList<>();
        for (CounsellingRequest request : counsellingRequests) {
            CounsellingSchoolOwnerDTO dto = new CounsellingSchoolOwnerDTO();

            dto.setId(request.getId());
            dto.setParentName(request.getUser().getFullName());
            dto.setPhoneNumber(request.getUser().getPhoneNumber());
            dto.setParentEmail(request.getUser().getEmail());

            dto.setSchoolName(request.getSchool().getSchoolDetail().getSchoolName());
            dto.setStatusName(request.getRequestStatus().getRequestStatusName());
            dto.setTypeName(request.getRequestType().getRequestTypeName());
            counsellingSchoolOwnerDTOs.add(dto);
        }
        return counsellingSchoolOwnerDTOs;
    }

    @Override
    public CounsellingSchoolOwnerDTO getCounsellingRequestById(Integer requestId) {
        CounsellingRequest counsellingRequest = counsellingRequestRepository.findById(requestId).orElse(null);
        RequestDetail requestDetail = requestDetailRepository.findById(requestId).orElse(null);
        return new CounsellingSchoolOwnerDTO(counsellingRequest, requestDetail);
    }

    @Override
    public CounsellingRequest findRequestById(Integer requestId) {
        return counsellingRequestRepository.findById(requestId).orElse(null);
    }

    @Override
    public void updateCounsellingRequest(Integer requestId, CounsellingSchoolOwnerDTO counsellingSchoolOwnerDTO) {
        CounsellingRequest counsellingRequest = counsellingRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));

        if (counsellingSchoolOwnerDTO.getStatusId() != null) {
            RequestStatus newStatus = requestStatusRepository.findById(counsellingSchoolOwnerDTO.getStatusId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Status not found"));
            counsellingRequest.setRequestStatus(newStatus);
        }

        // Update the answer in the RequestDetail table
        RequestDetail requestDetail = requestDetailRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request detail not found"));
        requestDetail.setAnswers(counsellingSchoolOwnerDTO.getAnswer()); // Save the answers
        requestDetailRepository.save(requestDetail);

        counsellingSchoolOwnerDTO.setRequestDetail(requestDetail);

        // Save the updated counselling request
        counsellingRequestRepository.save(counsellingRequest);
    }

    @Override
    public List<CounsellingSchoolOwnerDTO> searchCounsellingRequests(Integer schoolId, Integer statusId, String userEmail) {
        // Fetch the currently logged-in user (SchoolOwner)
        User schoolOwner = userRepository.findByEmail(userEmail).orElse(null);

        if (schoolOwner == null || schoolOwner.getRoles().stream().noneMatch(role -> role.getRoleName().equals("SchoolOwner"))) {
            throw new RuntimeException("User is not authorized to view this information.");
        }

        // Get the list of schools owned by the logged-in user
        List<School> schoolsOwned = schoolRepository.findByOwner(schoolOwner);

        // Fetch all counselling requests for the schools owned by the user
        List<CounsellingRequest> counsellingRequests = counsellingRequestRepository.findBySchoolInOrderByRequestStatusIdAscIdDesc(schoolsOwned);

        // Filter by schoolId if provided
        if (schoolId != null) {
            counsellingRequests = counsellingRequests.stream()
                    .filter(request -> request.getSchool().getId().equals(schoolId))
                    .collect(Collectors.toList());
        }

        // Filter by statusId if provided
        if (statusId != null) {
            counsellingRequests = counsellingRequests.stream()
                    .filter(request -> request.getRequestStatus().getId().equals(statusId))
                    .collect(Collectors.toList());
        }

        // Create a list of DTOs to return
        List<CounsellingSchoolOwnerDTO> counsellingSchoolOwnerDTOs = new ArrayList<>();

        // Process each filtered request and populate the DTO
        for (CounsellingRequest request : counsellingRequests) {
            CounsellingSchoolOwnerDTO dto = new CounsellingSchoolOwnerDTO();

            // Populate the DTO with data from the CounsellingRequest
            dto.setId(request.getId());
            dto.setParentName(request.getUser().getFullName());
            dto.setPhoneNumber(request.getUser().getPhoneNumber());
            dto.setParentEmail(request.getUser().getEmail());
            dto.setSchoolName(request.getSchool().getSchoolDetail().getSchoolName());
            dto.setStatusName(request.getRequestStatus().getRequestStatusName());
            dto.setTypeName(request.getRequestType().getRequestTypeName());

            // Optionally fetch and set request details if necessary
            RequestDetail requestDetail = requestDetailRepository.findByCounsellingRequest(request);
            if (requestDetail != null) {
                dto.setNote(requestDetail.getNotes()); // Set notes if available
            }

            // Add the populated DTO to the list
            counsellingSchoolOwnerDTOs.add(dto);
        }

        return counsellingSchoolOwnerDTOs;
    }

}
