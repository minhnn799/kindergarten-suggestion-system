package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.CounsellingRequestDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/counselling")
public class CounsellingRequestController {
    private final CounsellingRequestRepository counsellingRequestRepository;
    private final RequestDetailRepository requestDetailRepository;
    private final UserRepository userRepository;
    private final SchoolDetailRepository schoolDetailRepository;
    private final RequestStatusRepository requestStatusRepository;
    private final RequestTypeRepository requestTypeRepository;

    public CounsellingRequestController(
            CounsellingRequestRepository counsellingRequestRepository,
            RequestDetailRepository requestDetailRepository,
            UserRepository userRepository,
            SchoolDetailRepository schoolDetailRepository,
            RequestStatusRepository requestStatusRepository,
            RequestTypeRepository requestTypeRepository) {
        this.counsellingRequestRepository = counsellingRequestRepository;
        this.requestDetailRepository = requestDetailRepository;
        this.userRepository = userRepository;
        this.schoolDetailRepository = schoolDetailRepository;
        this.requestStatusRepository = requestStatusRepository;
        this.requestTypeRepository = requestTypeRepository;
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestCounselling(@RequestBody CounsellingRequestDTO requestDTO, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not logged in");
        }

        String email = authentication.getName(); // Lấy email từ session
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not logged in");
        }

        Optional<SchoolDetail> schoolDetail = schoolDetailRepository.findById(Math.toIntExact(requestDTO.getSchoolId()));

        Optional<RequestStatus> status = requestStatusRepository.findById(requestDTO.getRequestStatusId());
        Optional<RequestType> type = requestTypeRepository.findById(requestDTO.getRequestTypeId());


        if (schoolDetail.isEmpty() || status.isEmpty() || type.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid request data");
        }

        // 1️⃣ Tạo đối tượng `CounsellingRequest`
        CounsellingRequest request = new CounsellingRequest();
        request.setUser(user.get());
        request.setSchool(schoolDetail.get().getSchool());
        request.setRequestStatus(status.get());
        request.setRequestType(type.get());

        // 2️⃣ Lưu `CounsellingRequest` trước
        CounsellingRequest savedRequest = counsellingRequestRepository.save(request);
        counsellingRequestRepository.flush(); // Đảm bảo ID được sinh ra ngay lập tức

        // 3️⃣ Tạo `RequestDetail` với ID hợp lệ
        RequestDetail requestDetail = new RequestDetail();
        requestDetail.setCounsellingRequest(savedRequest);
        requestDetail.setRequestDate(Instant.now());
        requestDetail.setNotes(requestDTO.getNotes());
        requestDetail.setFullName(requestDTO.getFullName());
        requestDetail.setEmail(requestDTO.getEmail());
        requestDetail.setPhoneNumber(requestDTO.getPhoneNumber());
        // 4️⃣ Lưu `RequestDetail`
        requestDetailRepository.save(requestDetail);

        return ResponseEntity.ok("Request submitted successfully");
    }

    @GetMapping("/check-request-status")
    public ResponseEntity<?> checkRequestStatus(@RequestParam Integer schoolId, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not logged in");
        }

        String email = authentication.getName();
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        List<CounsellingRequest> requests = counsellingRequestRepository.findByUserAndSchoolId(user.get(), schoolId);

        // Check if any request has the status "Open"
        boolean hasOpenRequest = requests.stream()
                .anyMatch(request -> request.getRequestStatus().getRequestStatusName().equals("Open"));

        // Return "Open" if there's any "Open" request, otherwise "Closed"
        return ResponseEntity.ok(hasOpenRequest ? "Open" : "Closed");
    }

}
