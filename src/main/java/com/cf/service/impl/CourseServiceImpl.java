package com.cf.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Course;
import com.cf.repositoy.CourseRepository;
import com.cf.service.CourseService;

@Service
public class CourseServiceImpl implements CourseService{
	
	@Autowired
	private CourseRepository courseRepository;

	@Override
	public Course saveCourse(Course course) {
		return courseRepository.save(course);
	}

	@Override
	public List<Course> getAllCourse() {
		return courseRepository.findAll();
	}

	@Override
	public Boolean deleteCourse(Integer id) {
		Course course = courseRepository.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(course)) {
			courseRepository.delete(course);
			return true;
		}
		return false;
	}

	@Override
	public Course getCourseById(Integer id) {
		Course course = courseRepository.findById(id).orElse(null);
		return course;
	}

	@Override
	public Boolean existCourse(String name) {
		return courseRepository.existsByTitle(name);
	}

	@Override
	public List<Course> getCoursesByDepartment(Integer departmentId) {
		return courseRepository.findByDepartmentId(departmentId);
	}

}
