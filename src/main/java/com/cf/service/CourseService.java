package com.cf.service;

import java.util.List;

import com.cf.model.Course;

public interface CourseService {
	public Course saveCourse(Course course);

	public List<Course> getAllCourse();

	public Boolean deleteCourse(Integer id);

	public Course getCourseById(Integer id);
	
	public Boolean existCourse(String name);

	public List<Course> getCoursesByDepartment(Integer departmentId);
}
