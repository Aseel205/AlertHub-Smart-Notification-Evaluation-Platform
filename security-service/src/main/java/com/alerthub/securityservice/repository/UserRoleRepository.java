package com.alerthub.securityservice.repository;

import com.alerthub.securityservice.entity.Role;
import com.alerthub.securityservice.entity.User;
import com.alerthub.securityservice.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    List<UserRole> findAllByUser(User user);


    boolean existsByUserAndRole(User admin, Role adminRole);


    int deleteByUserIdAndRoleName(Long userId, String roleName);

    void deleteAllByUserId(Long userId);

    boolean existsByUserIdAndRoleId(Long id, long l);
}
