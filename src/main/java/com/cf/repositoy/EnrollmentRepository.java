package com.cf.repositoy;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Enrollment;
import com.cf.model.UserDtls;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

	 List<Enrollment> findByStudentId(Integer studentId);
	    List<Enrollment> findBySubjectId(Integer subjectId);
	    boolean existsByStudentIdAndSubjectId(Integer studentId, Integer subjectId);
}
