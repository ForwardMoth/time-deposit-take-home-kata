package org.ikigaidigital.service;

import org.ikigaidigital.dto.PageResponse;
import org.ikigaidigital.dto.TimeDepositPageRequest;
import org.ikigaidigital.dto.TimeDepositView;
import org.ikigaidigital.port.TimeDepositQueryPort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/** Handles the read side of the time deposit API. */
@Service
@RequiredArgsConstructor
public class GetTimeDepositsQueryService {
    private final TimeDepositQueryPort queryPort;

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "timeDepositPages", key = "#request.page + ':' + #request.size")
    public PageResponse<TimeDepositView> getPage(TimeDepositPageRequest request) {
        int page = request.getPage();
        int size = request.getSize();
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size must be between 1 and 100");
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        var result = queryPort.findPage(pageable);
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
            result.getTotalElements(), result.getTotalPages());
    }
}
