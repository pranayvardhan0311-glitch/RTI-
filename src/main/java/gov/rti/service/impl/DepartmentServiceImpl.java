package gov.rti.service.impl;

import gov.rti.model.Department;
import gov.rti.repository.DepartmentRepository;
import gov.rti.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Override
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Override
    public Department getDepartmentById(UUID id) {
        return departmentRepository.findById(id).orElse(null);
    }

    @Override
    public Department createDepartment(Department department) {
        department.setCreatedAt(LocalDateTime.now());
        department.setUpdatedAt(LocalDateTime.now());
        return departmentRepository.save(department);
    }

    @Override
    public Department updateDepartment(UUID id, Department updated) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setNodalOfficerName(updated.getNodalOfficerName());
        existing.setNodalOfficerEmail(updated.getNodalOfficerEmail());
        existing.setContactPhone(updated.getContactPhone());
        existing.setAddress(updated.getAddress());
        existing.setUpdatedAt(LocalDateTime.now());
        return departmentRepository.save(existing);
    }

    @Override
    public void deleteDepartment(UUID id) {
        departmentRepository.deleteById(id);
    }
}
