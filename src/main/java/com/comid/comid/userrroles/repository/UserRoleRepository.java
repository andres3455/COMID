package com.comid.comid.userrroles.repository;

import com.comid.comid.userrroles.UserRoleId;
import com.comid.comid.userrroles.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    
    List<UserRole> findAllByUser_Id(Long userId);
    
    boolean existsByUser_IdAndRole_Id(Long userId, Short roleId);
}
