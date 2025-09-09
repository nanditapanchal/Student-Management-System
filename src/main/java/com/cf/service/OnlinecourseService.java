package com.cf.service;


import java.util.List;

import org.springframework.data.domain.Page;

import com.cf.model.Onlinecourse;

public interface OnlinecourseService {

	public Onlinecourse saveCourse(Onlinecourse onlineCourse);
	
	public List<Onlinecourse> getAllCourse();
	
	public Boolean deleteCourse(int id);
	
	public Onlinecourse getCourseById(int id);
	
	public List<Onlinecourse> getAllActiveCourse(String category);

	/* public List<OnlineCourse> searchCourse(String ch); */

	public Page<Onlinecourse> getAllActiveCoursePagination(Integer pageNo, Integer pageSize, String category);

	public Page<Onlinecourse> searchActiveCoursePagination(Integer pageNo, Integer pageSize, String category, String ch);

	Page<Onlinecourse> getAllCoursesPagination(Integer pageNo, Integer pageSize);

	Page<Onlinecourse> searchCoursesPagination(Integer pageNo, Integer pageSize, String ch);
	
	
}
