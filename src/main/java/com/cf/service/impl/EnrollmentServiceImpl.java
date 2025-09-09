package com.cf.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Enrollment;
import com.cf.model.EnrollmentRequest;
import com.cf.model.Subject;
import com.cf.model.UserDtls;
import com.cf.repositoy.EnrollmentRepository;
import com.cf.repositoy.SubjectRepository;
import com.cf.repositoy.UserRepository;
import com.cf.service.EnrollmentService;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private SubjectRepository subjectRepository;

	@Autowired
	private EnrollmentRepository enrollmentRepository;

	@Override
	public Boolean registerSubjects(EnrollmentRequest request) {
		UserDtls user = userRepository.findById(request.getStudentId())
				.orElseThrow(() -> new RuntimeException("Student not found"));

		List<Subject> subjects = subjectRepository.findAllById(request.getSubjectIds());
		Enrollment save = null;
		for (Subject subject : subjects) {
			Enrollment enrollment = new Enrollment();
			enrollment.setStudent(user);
			enrollment.setSubject(subject);
			save = enrollmentRepository.save(enrollment);

		}
		if (!ObjectUtils.isEmpty(save)) {
			return true;

		}
		return false;

	}

	@Override
	public void enrollStudent(Integer studentId, Integer subjectId) {
		if (!enrollmentRepository.existsByStudentIdAndSubjectId(studentId, subjectId)) {
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(userRepository.findById(studentId).orElseThrow());
            enrollment.setSubject(subjectRepository.findById(subjectId).orElseThrow());
            enrollmentRepository.save(enrollment);
        }
	}

	@Override
	public List<Enrollment> getEnrolledSubjects(Integer studentId) {
		return enrollmentRepository.findByStudentId(studentId);
	}

	@Override
	public List<UserDtls> getStudentsBySubject(Integer subjectId) {
		return enrollmentRepository.findBySubjectId(subjectId)
                .stream()
                .map(Enrollment::getStudent)
                .collect(Collectors.toList());
	}

	
}
