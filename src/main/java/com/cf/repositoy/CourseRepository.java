package com.cf.repositoy;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Course;

public interface CourseRepository extends JpaRepository<Course, Integer> {

	public Boolean existsByTitle(String name);
	
	public List<Course> findByDepartmentId(Integer id);
}
