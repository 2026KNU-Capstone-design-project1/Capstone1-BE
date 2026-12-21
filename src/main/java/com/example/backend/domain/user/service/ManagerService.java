package com.example.backend.domain.user.service;

import com.example.backend.domain.user.dto.ManagerResponse;
import com.example.backend.domain.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ManagerService {
    private final UserRepository userRepository;

    public ManagerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ManagerResponse> getSiteManagers() {
        return userRepository.findByRoleIgnoreCaseOrderByIdAsc("SITE_MANAGER")
                .stream()
                .map(user -> new ManagerResponse(
                        user.getId(), user.getLoginId(), user.getName(), user.getEmail()))
                .toList();
    }
}
