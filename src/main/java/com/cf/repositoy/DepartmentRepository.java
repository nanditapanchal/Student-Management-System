package com.cf.repositoy;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {
	public Boolean existsByName(String name);
}
