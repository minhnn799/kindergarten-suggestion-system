package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.ChildReceiving;

public interface ChildReceivingService {
    ChildReceiving findBySchool_Id(Integer schoolId);

    void saveChildReceiving(ChildReceiving childReceiving);
}
