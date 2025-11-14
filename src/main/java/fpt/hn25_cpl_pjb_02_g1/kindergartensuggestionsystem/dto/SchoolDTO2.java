package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import java.sql.Timestamp;

public record SchoolDTO2(Integer schoolId, String schoolName, String fullAddress, String phoneNumber,
                         String email, Timestamp createdAt, String statusName) {
}