package com.comid.comid.roles.controller;

import com.comid.comid.roles.service.RoleService;
import com.comid.comid.roles.dto.RoleResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/roles")

public class RoleController {

    private final RoleService roleService;
    
    public RoleController(RoleService roleService){
        this.roleService = roleService;

    }

    @GetMapping 
    public ResponseEntity<List<RoleResponse>> findAll(){
        return ResponseEntity.ok(roleService.findAll());
    }

    @GetMapping ("/{name}")
    public ResponseEntity<RoleResponse> findByName(
        @PathVariable String name
    ){
        return ResponseEntity.ok(roleService.findByName(name));
    }
    
}
