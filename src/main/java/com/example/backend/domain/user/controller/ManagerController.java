package com.example.backend.domain.user.controller;

import com.example.backend.domain.user.dto.ManagerResponse;
import com.example.backend.domain.user.service.ManagerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/managers")
public class ManagerController {
    private final ManagerService managerService;

    public ManagerController(ManagerService managerService) {
        this.managerService = managerService;
    }

    @GetMapping
    public List<ManagerResponse> getSiteManagers() {
        return managerService.getSiteManagers();
    }
}
