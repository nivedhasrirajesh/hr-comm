package com.hrcommunication.repository;

import com.hrcommunication.entity.Resignation;
import com.hrcommunication.entity.ResignationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ResignationRepository extends JpaRepository<Resignation, Long> {

    @EntityGraph(attributePaths = {"employee.department", "employee.manager", "history.approver"})
    List<Resignation> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"employee.department", "employee.manager", "history.approver"})
    List<Resignation> findByEmployeeIdOrderByIdDesc(Long employeeId);

    @EntityGraph(attributePaths = {"employee.department", "employee.manager", "history.approver"})
    List<Resignation> findByEmployeeManagerIdOrderByIdDesc(Long managerId);

    boolean existsByEmployeeIdAndStatusIn(Long employeeId, Collection<ResignationStatus> statuses);

    boolean existsByEmployeeIdAndStatusAndLastWorkingDayGreaterThanEqual(
            Long employeeId, ResignationStatus status, LocalDate day);

    @Query("""
            select r from Resignation r join fetch r.employee
            where r.status = com.hrcommunication.entity.ResignationStatus.APPROVED and r.lastWorkingDay < :today
              and not exists (select o.id from Offboarding o where o.resignation = r)
            order by r.id""")
    List<Resignation> findWithAccessToEnd(LocalDate today);

    List<Resignation> findByEmployeeIdAndStatus(Long employeeId, ResignationStatus status);

    long countByStatus(ResignationStatus status);

    long countByStatusAndEmployeeIdNot(ResignationStatus status, Long employeeId);

    long countByStatusAndEmployeeManagerId(ResignationStatus status, Long managerId);

    @EntityGraph(attributePaths = "employee")
    List<Resignation> findByStatusAndLastWorkingDayGreaterThanEqual(ResignationStatus status, LocalDate day);

    /** Holds the row until the transaction ends, so a request cannot be decided twice. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Resignation r where r.id = :id")
    Optional<Resignation> findByIdForUpdate(Long id);
}
