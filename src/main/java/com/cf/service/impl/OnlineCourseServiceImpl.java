package com.cf.service.impl;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Onlinecourse;
import com.cf.repositoy.OnlineCourseRepository;
import com.cf.service.OnlinecourseService;

@Service
public class OnlineCourseServiceImpl implements OnlinecourseService {
	
	@Autowired
	private OnlineCourseRepository onlineCourseRepository;

	@Override
	public Onlinecourse saveCourse(Onlinecourse onlineCourse) {
		return onlineCourseRepository.save(onlineCourse);
		
	}

	@Override
	public List<Onlinecourse> getAllCourse() {
		return onlineCourseRepository.findAll();
	}
	
	@Override
	public Page<Onlinecourse> getAllCoursesPagination(Integer pageNo, Integer pageSize) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		return onlineCourseRepository.findAll(pageable);
	}


	@Override
	public Boolean deleteCourse(int id) {
		Onlinecourse onlineCourse = onlineCourseRepository.findById(id).orElse(null);
		if (!ObjectUtils.isEmpty(onlineCourse)) {
			onlineCourseRepository.deleteById(id);
			return true;
		}
		return false;
	}

	@Override
	public Onlinecourse getCourseById(int id) {
		Onlinecourse onlineCourse = onlineCourseRepository.findById(id).orElse(null);
		 return onlineCourse;
	}

	@Override
	public List<Onlinecourse> getAllActiveCourse(String category) {
		List<Onlinecourse> onlineCourses;
		if(ObjectUtils.isEmpty(category)) {
			onlineCourses = onlineCourseRepository.findByIsActiveTrue();
		} else {
			onlineCourses = onlineCourseRepository.findByCategory(category);
		}
		return onlineCourses;
	}

	
	
	

	@Override
	public Page<Onlinecourse> getAllActiveCoursePagination(Integer pageNo, Integer pageSize, String category) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		Page<Onlinecourse> pageCourse = null;

		if (ObjectUtils.isEmpty(category)) {
			pageCourse = onlineCourseRepository.findByIsActiveTrue(pageable);
		} else {
			pageCourse = onlineCourseRepository.findByCategory(pageable, category);
		}
		return pageCourse;
	}

	@Override
	public Page<Onlinecourse> searchActiveCoursePagination(Integer pageNo, Integer pageSize, String category, String ch) {
		Page<Onlinecourse> pageCourse = null;
		Pageable pageable = PageRequest.of(pageNo, pageSize);

		pageCourse = onlineCourseRepository.findByisActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch,
				ch, pageable);

//		if (ObjectUtils.isEmpty(category)) {
//			pageProduct = productRepository.findByIsActiveTrue(pageable);
//		} else {
//			pageProduct = productRepository.findByCategory(pageable, category);
//		}
		return pageCourse;
	}

	@Override
	public Page<Onlinecourse> searchCoursesPagination(Integer pageNo, Integer pageSize, String ch) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		return onlineCourseRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, pageable);
	}

	/*
	 * @Override public List<OnlineCourse> searchCourse(String ch) { return
	 * onlineCourseRepository.
	 * findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch); }
	 */
	

	

}
