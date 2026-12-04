package pharmacy_management.service;

import org.springframework.stereotype.Service;
import pharmacy_management.entity.role;
import pharmacy_management.repository.RoleRepository;

import java.util.List;
import java.util.Optional;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public role createRole(role newRole) {
        return roleRepository.save(newRole);
    }

    public List<role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Optional<role> getRoleByName(String roleName) {
        return roleRepository.findByRoleName(roleName);
    }
}