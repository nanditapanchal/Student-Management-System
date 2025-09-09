package com.cf.repositoy;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import com.cf.model.Onlinecourse;

public interface OnlineCourseRepository extends JpaRepository<Onlinecourse, Integer> {

	List<Onlinecourse> findByIsActiveTrue();
	
	List<Onlinecourse> findByCategory(String category);
	
	List<Onlinecourse> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2);

	Page<Onlinecourse> findByIsActiveTrue(Pageable pageable);

	Page<Onlinecourse> findByCategory(Pageable pageable, String category);

	Page<Onlinecourse> findByisActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2,
			Pageable pageable);

	Page<Onlinecourse> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2,
			Pageable pageable);

}
