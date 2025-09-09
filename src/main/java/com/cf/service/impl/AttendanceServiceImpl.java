package com.cf.service.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Attendance;
import com.cf.model.Enrollment;
import com.cf.model.Subject;
import com.cf.model.UserDtls;
import com.cf.repositoy.AttendanceRepository;
import com.cf.repositoy.EnrollmentRepository;
import com.cf.repositoy.SubjectRepository;
import com.cf.repositoy.UserRepository;
import com.cf.service.AttendanceService;

@Service
public class AttendanceServiceImpl implements AttendanceService {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private SubjectRepository subjectRepository;
	
	@Autowired
	private AttendanceRepository attendanceRepository;
	
	@Autowired
	private EnrollmentRepository enrollmentRepository;

	@Override
	public List<Enrollment> getEnrolledStudents(Integer subjectId) {
		return enrollmentRepository.findBySubjectId(subjectId);
	}

	@Override
	public Boolean markAttendance(Integer subjectId, Map<Integer, Boolean> attendanceData) {
	    LocalDate today = LocalDate.now();
	    Subject subject = subjectRepository.findById(subjectId)
	            .orElseThrow(() -> new RuntimeException("Subject not found"));
        Attendance save = null;
	    for (Map.Entry<Integer, Boolean> entry : attendanceData.entrySet()) {
	        Integer studentId = entry.getKey();
	        boolean status = entry.getValue();

	        // Create and save attendance record
	        Attendance attendance = new Attendance();
	        attendance.setDate(today);
	        attendance.setStudent(new UserDtls(studentId)); // Ensure UserDtls exists with this ID
	        attendance.setSubject(subject);
	        attendance.setStatus(status);

	        save = attendanceRepository.save(attendance);
	    }
	    if(!ObjectUtils.isEmpty(save)) {
	    	return true;
	    }
		return false;
	}



	@Override
	public List<Attendance> getAttendanceRecords(Integer subjectId) {
		return attendanceRepository.findBySubjectIdAndDate(subjectId, LocalDate.now());
	}
	
	public List<Attendance> getStudentAttendance(Integer studentId, Integer subjectId) {
	    return attendanceRepository.findByStudentIdAndSubjectId(studentId, subjectId);
	}
	
	 
	// Calculate overall attendance percentage for all students
	@Override
    public Map<Integer, Double> calculateOverallAttendance() {
        List<Object[]> results = attendanceRepository.getOverallAttendance();
        Map<Integer, Double> attendancePercentage = new HashMap<>();

        for (Object[] row : results) {
            Integer studentId = (Integer) row[0]; // Student ID
            Long totalClasses = (Long) row[1]; // Total attendance records
            Long presentCount = (Long) row[2]; // Present count

            double percentage = (presentCount * 100.0) / totalClasses;
            attendancePercentage.put(studentId, percentage);
        }

        return attendancePercentage;
    }

    // Calculate subject-wise attendance percentage
	@Override
    public Map<Integer, Double> calculateSubjectWiseAttendance(Integer subjectId) {
        List<Object[]> results = attendanceRepository.getSubjectWiseAttendance(subjectId);
        Map<Integer, Double> attendancePercentage = new HashMap<>();

        for (Object[] row : results) {
            Integer studentId = (Integer) row[1]; // Student ID
            Long totalClasses = (Long) row[2]; // Total attendance records
            Long presentCount = (Long) row[3]; // Present count

            double percentage = (presentCount * 100.0) / totalClasses;
            attendancePercentage.put(studentId, percentage);
        }

        return attendancePercentage;
    }

	
	 //over all attendance for a  user
    public double getOverallAttendance(Integer studentId) {
        List<Attendance> totalRecords = attendanceRepository.findByStudentId(studentId);
        long presentCount = totalRecords.stream().filter(Attendance::isStatus).count();

        if (totalRecords.isEmpty()) return 0.0;  // Avoid division by zero

        return (presentCount * 100.0) / totalRecords.size();
    }

    // Subject-Wise Attendance for a user
    public Map<String, Double> getSubjectWiseAttendance(Integer studentId) {
        List<Attendance> attendanceRecords = attendanceRepository.findByStudentId(studentId);
        Map<String, Integer> subjectTotal = new HashMap<>();
        Map<String, Integer> subjectPresent = new HashMap<>();

        for (Attendance record : attendanceRecords) {
            String subjectName = record.getSubject().getName(); 

            subjectTotal.put(subjectName, subjectTotal.getOrDefault(subjectName, 0) + 1);
            if (record.isStatus()) {
                subjectPresent.put(subjectName, subjectPresent.getOrDefault(subjectName, 0) + 1);
            }
        }

        Map<String, Double> subjectAttendance = new HashMap<>();
        for (String subject : subjectTotal.keySet()) {
            double percentage = (subjectPresent.getOrDefault(subject, 0) * 100.0) / subjectTotal.get(subject);
            subjectAttendance.put(subject, percentage);
        }
        return subjectAttendance;
    }

	
	
}
