package com.cf.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Department;
import com.cf.repositoy.DepartmentRepository;
import com.cf.service.DepartmentService;

@Service
public class DepartmentServiceImpl implements DepartmentService {
	
	@Autowired
	private DepartmentRepository departmentRepository;

	@Override
	public Department saveDepartment(Department department) {
		return departmentRepository.save(department);
	}

	@Override
	public List<Department> getAllDepartment() {
		return departmentRepository.findAll();
	}

	@Override
	public Boolean deleteDepartment(Integer id) {
		Department department = departmentRepository.findById(id).orElse(null);
		if (!ObjectUtils.isEmpty(department)) {
			departmentRepository.delete(department);
			return true;
		}
		return false;
	}

	@Override
	public Department getDepartmentById(Integer id) {
		Department department = departmentRepository.findById(id).orElse(null);
		return department;
	}

	@Override
	public Boolean existDepartment(String name) {
		return departmentRepository.existsByName(name);
	}
	
}
