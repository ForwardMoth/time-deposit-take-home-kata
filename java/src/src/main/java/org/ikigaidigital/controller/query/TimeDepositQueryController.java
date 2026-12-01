package org.ikigaidigital.controller.query;

import org.ikigaidigital.dto.PageResponse;
import org.ikigaidigital.dto.TimeDepositPageRequest;
import org.ikigaidigital.dto.TimeDepositView;
import org.ikigaidigital.service.GetTimeDepositsQueryService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/** HTTP adapter for read-only time deposit queries. */
@RestController
@RequestMapping("/api/time-deposits")
@RequiredArgsConstructor
public class TimeDepositQueryController implements TimeDepositQueryApi {
    private final GetTimeDepositsQueryService queryService;

    @Override
    public PageResponse<TimeDepositView> getPage(TimeDepositPageRequest request) {
        return queryService.getPage(request);
    }
}
