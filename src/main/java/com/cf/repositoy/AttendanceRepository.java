package com.cf.repositoy;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cf.model.Attendance;
import com.cf.model.Subject;
import com.cf.model.UserDtls;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
	 List<Attendance> findByStudent(UserDtls student);
	    List<Attendance> findBySubjectIdAndDate(Integer subject, LocalDate date);
		List<Attendance> findByStudentIdAndSubjectId(Integer studentId, Integer subjectId);
		
		// Overall attendance for all subjects
	    @Query("SELECT a.student.id, COUNT(a.id), SUM(CASE WHEN a.status = true THEN 1 ELSE 0 END) " +
	           "FROM Attendance a GROUP BY a.student.id")
	    List<Object[]> getOverallAttendance();

	    // Subject-wise attendance
	    @Query("SELECT a.subject.id, a.student.id, COUNT(a.id), SUM(CASE WHEN a.status = true THEN 1 ELSE 0 END) " +
	           "FROM Attendance a WHERE a.subject.id = :subjectId GROUP BY a.student.id")
	    List<Object[]> getSubjectWiseAttendance(@Param("subjectId") Integer subjectId);
	    
		List<Attendance> findByStudentId(Integer studentId);
}
