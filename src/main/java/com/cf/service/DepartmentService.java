package com.cf.service;


import java.util.List;

import com.cf.model.Department;

public interface DepartmentService {

	public Department saveDepartment(Department department);
	
	public List<Department> getAllDepartment();
	
	public Boolean deleteDepartment(Integer id);
	
	public Department getDepartmentById(Integer id);
	
	public Boolean existDepartment(String name);
}
