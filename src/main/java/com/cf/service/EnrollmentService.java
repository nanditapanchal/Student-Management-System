package com.cf.service;

import java.util.List;

import com.cf.model.Enrollment;
import com.cf.model.EnrollmentRequest;
import com.cf.model.UserDtls;

public interface EnrollmentService {
	public Boolean registerSubjects(EnrollmentRequest request);
	
	public void enrollStudent(Integer studentId, Integer subjectId);
	
	 public List<Enrollment> getEnrolledSubjects(Integer studentId);
	 
	 public List<UserDtls> getStudentsBySubject(Integer subjectId);
}
