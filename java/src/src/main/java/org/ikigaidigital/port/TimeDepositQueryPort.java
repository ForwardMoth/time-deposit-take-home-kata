package org.ikigaidigital.port;

import org.ikigaidigital.dto.TimeDepositView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Read-side port for time deposit queries. */
public interface TimeDepositQueryPort {
    Page<TimeDepositView> findPage(Pageable pageable);
}
