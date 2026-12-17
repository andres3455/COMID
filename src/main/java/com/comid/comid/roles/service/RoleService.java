package com.comid.comid.roles.service;

import com.comid.comid.roles.dto.RoleResponse;

import java.util.List;

public interface RoleService {
    List<RoleResponse> findAll();

    RoleResponse findByName(String name);
}
