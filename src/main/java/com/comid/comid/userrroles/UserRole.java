package com.comid.comid.userrroles;

import com.comid.comid.roles.Role;
import com.comid.comid.users.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name = "USER_ROLES")

public class UserRole {
    
    @EmbeddedId 
    private UserRoleId id;
    @MapsId ("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    protected UserRole() {
    }

    public UserRole(User user, Role role) {
        this.user = user;
        this.role = role;
        this.id = new UserRoleId(user.getId(), role.getId());
    }

    @PrePersist 
    protected void onCreate(){
        if(assignedAt == null){
            assignedAt = LocalDateTime.now();
        }
    }

    public UserRoleId getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Role getRole() {
        return role;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

}
