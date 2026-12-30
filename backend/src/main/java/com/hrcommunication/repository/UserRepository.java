package com.hrcommunication.repository;

import com.hrcommunication.entity.RoleName;
import com.hrcommunication.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "role")
    Optional<User> findWithRoleById(Long id);

    @EntityGraph(attributePaths = {"role", "department", "manager"})
    Optional<User> findByEmailOrEmployeeCode(String email, String employeeCode);

    @EntityGraph(attributePaths = {"role", "department", "manager"})
    List<User> findAllByOrderByFullName();

    Optional<User> findByEmail(String email);

    Optional<User> findByEmployeeCode(String employeeCode);

    List<User> findByActiveTrue();

    List<User> findByActiveTrueAndRoleName(RoleName role);

    boolean existsByActiveTrueAndRoleNameAndIdNot(RoleName role, Long id);

    long countByActiveTrue();

    long countByActiveTrueAndManagerId(Long managerId);

    List<User> findByActiveTrueAndManagerId(Long managerId);

    /** Holds the row until the transaction ends, so two requests of one user run one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(Long id);
}
