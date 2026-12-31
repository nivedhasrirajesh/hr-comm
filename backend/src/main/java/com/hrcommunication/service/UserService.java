package com.hrcommunication.service;

import com.hrcommunication.dto.UserDtos.DepartmentResponse;
import com.hrcommunication.dto.UserDtos.RoleResponse;
import com.hrcommunication.dto.UserDtos.UserRequest;
import com.hrcommunication.dto.UserDtos.UserResponse;
import com.hrcommunication.entity.PasswordResetRequest;
import com.hrcommunication.entity.Resignation;
import com.hrcommunication.entity.ResignationStatus;
import com.hrcommunication.entity.RoleName;
import com.hrcommunication.entity.User;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.UserMapper;
import com.hrcommunication.repository.DepartmentRepository;
import com.hrcommunication.repository.PasswordResetRequestRepository;
import com.hrcommunication.repository.ResignationRepository;
import com.hrcommunication.repository.RoleRepository;
import com.hrcommunication.repository.UserRepository;
import com.hrcommunication.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final ResignationRepository resignationRepository;
    private final PasswordResetRequestRepository resetRequestRepository;
    private final ResignationService resignationService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        Map<Long, LocalDateTime> resetRequests = resetRequestRepository.findAll().stream()
                .collect(Collectors.toMap(r -> r.getUser().getId(), PasswordResetRequest::getCreatedAt));
        Map<Long, LocalDate> lastWorkingDays = resignationRepository
                .findByStatusAndLastWorkingDayGreaterThanEqual(ResignationStatus.APPROVED, LocalDate.now()).stream()
                .collect(Collectors.toMap(r -> r.getEmployee().getId(), Resignation::getLastWorkingDay, (a, b) -> b));
        return userRepository.findAllByOrderByFullName().stream()
                .map(user -> UserMapper.toResponse(user, resetRequests.get(user.getId()),
                        lastWorkingDays.get(user.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findDepartments() {
        return departmentRepository.findAll(Sort.by("name")).stream()
                .map(d -> new DepartmentResponse(d.getId(), d.getName())).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> findRoles() {
        return roleRepository.findAll(Sort.by("id")).stream()
                .map(r -> new RoleResponse(r.getName(), r.getDescription())).toList();
    }

    public UserResponse create(UserRequest request) {
        String password = Texts.emptyToNull(request.password());
        if (password == null) {
            throw ApiException.invalidField("password", "Enter a password for the new user");
        }
        User user = new User();
        applyRequest(user, request);
        user.setActive(true);
        setPassword(user, request.password());
        return UserMapper.toResponse(userRepository.save(user));
    }

    public UserResponse update(Long id, UserRequest request, Long currentUserId) {
        User user = userRepository.findById(id).orElseThrow(() -> ApiException.notFound("The employee"));
        // HR cannot lock itself out. This also means that at least one HR administrator always remains.
        if (id.equals(currentUserId) && (!request.active() || request.role() != RoleName.HR_ADMIN)) {
            throw ApiException.conflict("You cannot deactivate your own account or change your own role.");
        }
        boolean stopsManaging = !request.active() || request.role() != RoleName.MANAGER;
        long teamSize = userRepository.countByActiveTrueAndManagerId(id);
        if (user.getRole().getName() == RoleName.MANAGER && stopsManaging && teamSize > 0) {
            throw ApiException.conflict(
                    "%s still manages active employees (%d). Assign them to another manager first."
                            .formatted(user.getFullName(), teamSize));
        }
        applyRequest(user, request);
        if (Texts.emptyToNull(request.password()) != null) {
            setPassword(user, request.password());
            user.setTokenVersion(user.getTokenVersion() + 1);
            resetRequestRepository.deleteByUserId(id);
        }
        if (user.getManager() == null) {
            resignationService.moveToHrReview(user);
        }
        return UserMapper.toResponse(user);
    }

    private void applyRequest(User user, UserRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        String code = request.employeeCode().strip().toUpperCase(Locale.ROOT);
        userRepository.findByEmail(email).filter(other -> !other.getId().equals(user.getId())).ifPresent(other -> {
            throw ApiException.conflict("email", "Another employee already uses this email address");
        });
        userRepository.findByEmployeeCode(code).filter(other -> !other.getId().equals(user.getId())).ifPresent(other -> {
            throw ApiException.conflict("employeeCode", "Another employee already uses this ID");
        });
        User manager = findManager(request.managerId(), user.getId());

        user.setEmployeeCode(code);
        user.setFullName(request.fullName().strip());
        user.setEmail(email);
        user.setDesignation(request.designation().strip());
        user.setJoiningDate(request.joiningDate());
        user.setRole(roleRepository.findByName(request.role()).orElseThrow(() -> ApiException.notFound("The role")));
        user.setDepartment(departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> ApiException.invalidField("departmentId", "Choose a department from the list")));
        user.setManager(manager);
        user.setActive(request.active());
    }

    private User findManager(Long managerId, Long userId) {
        if (managerId == null) {
            return null;
        }
        return userRepository.findById(managerId)
                .filter(m -> m.isActive() && m.getRole().getName() == RoleName.MANAGER && !m.getId().equals(userId))
                .orElseThrow(() -> ApiException.invalidField("managerId", "Choose an active manager from the list"));
    }

    private void setPassword(User user, String password) {
        Texts.checkPassword("password", password);
        user.setPasswordHash(passwordEncoder.encode(password));
    }
}
