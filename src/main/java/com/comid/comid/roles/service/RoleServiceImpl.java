package com.comid.comid.roles.service;

import com.comid.comid.roles.dto.RoleResponse;
import com.comid.comid.common.exception.ResourceNotFoundException;

import com.comid.comid.roles.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.comid.comid.roles.Role;


import java.util.List;
import java.util.Locale;

@Service 
public class RoleServiceImpl implements RoleService{
    private final RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return roleRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse findByName(String name) {
        String normalizedName = name.trim().toUpperCase(Locale.ROOT);

        Role role = roleRepository.findByName(normalizedName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el rol: " + normalizedName
                ));

        return toResponse(role);
    }

    private RoleResponse toResponse(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription()
        );
    }
}
