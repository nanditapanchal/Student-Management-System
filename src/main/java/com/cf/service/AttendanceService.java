package com.cf.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.cf.model.Attendance;
import com.cf.model.Enrollment;
import com.cf.model.UserDtls;

public interface AttendanceService {

	public List<Enrollment> getEnrolledStudents(Integer subjectId);
	
	
	public List<Attendance> getAttendanceRecords(Integer subjectId);

	public Boolean markAttendance(Integer subjectId, Map<Integer, Boolean> attendanceData);


	public List<Attendance> getStudentAttendance(Integer id, Integer subjectId);


	Map<Integer, Double> calculateOverallAttendance();


	Map<Integer, Double> calculateSubjectWiseAttendance(Integer subjectId);


	public double getOverallAttendance(Integer id);


	public Map<String, Double> getSubjectWiseAttendance(Integer id);
	 
}
