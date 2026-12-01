package org.ikigaidigital.controller.command;

import org.ikigaidigital.service.UpdateBalancesCommandService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/** HTTP adapter for time deposit balance update commands. */
@RestController
@RequestMapping("/api/time-deposits")
@RequiredArgsConstructor
public class TimeDepositCommandController implements TimeDepositCommandApi {
    private final UpdateBalancesCommandService commandService;

    @Override
    public void updateBalances() {
        commandService.updateBalances();
    }
}
