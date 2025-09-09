package com.cf.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.cf.model.Attendance;
import com.cf.model.Subject;
import com.cf.model.UserDtls;
import com.cf.repositoy.SessionRepository;
import com.cf.repositoy.SubjectRepository;
import com.cf.repositoy.UserRepository;
import com.cf.service.AttendanceService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AttendanceController {
	
    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRepository sessionRepository;

    // ADMIN: Select Session
    @GetMapping("/admin/select-session")
    public String selectSession(Model model) {
        model.addAttribute("sesss", sessionRepository.findAll());
        return "admin/select-session";
    }

    // ADMIN: Select Subject
    @GetMapping("/admin/select-subject")
    public String selectSubject(@RequestParam("sessionId") Integer sessionId, Model model) {
        model.addAttribute("subjects", subjectRepository.findBySessionId(sessionId));
        return "admin/select-subject";
    }

    // ADMIN: Mark Attendance Page
    @GetMapping("/admin/mark-attendance")
    public String markAttendancePage(@RequestParam("subjectId") Integer subjectId, Model model) {
        model.addAttribute("enrolledStudents", attendanceService.getEnrolledStudents(subjectId));
        model.addAttribute("subjectId", subjectId);
        return "admin/mark-attendance";
    }

    // ADMIN: Save Attendance
    @PostMapping("/admin/save")
    public String saveAttendance(@RequestParam(name = "subjectId") Integer subjectId, 
                                 @RequestParam Map<String, String> attendanceData, HttpSession session) {
        Map<Integer, Boolean> parsedAttendanceData = new HashMap<>();

        for (Map.Entry<String, String> entry : attendanceData.entrySet()) {
            try {
                String studentIdStr = entry.getKey().replaceAll("[^0-9]", ""); // Extract only numbers
                Integer studentId = Integer.parseInt(studentIdStr);
                Boolean status = Boolean.parseBoolean(entry.getValue());

                parsedAttendanceData.put(studentId, status);
            } catch (NumberFormatException e) {
                System.err.println("Skipping invalid student ID: " + entry.getKey());
            }
        }

        Boolean markAttendance = attendanceService.markAttendance(subjectId, parsedAttendanceData);
        if (markAttendance) {
            session.setAttribute("succMsg", "Saved successfully");
        } else {
            session.setAttribute("errorMsg", "Not saved! Internal Server Error");
        }
        return "redirect:/admin/select-session";
    }

    // USER: Select Session
    @GetMapping("/user/select-session")
    public String selectSessionUser(Model model) {
        model.addAttribute("sesss", sessionRepository.findAll());
        return "user/select-session";
    }

    // USER: Select Subject
    @GetMapping("/user/select-subject")
    public String selectSubjectUser(@RequestParam("sessionId") Integer sessionId, Model model) {
        model.addAttribute("subjects", subjectRepository.findBySessionId(sessionId));
        return "user/select-subject";
    }

    // USER: View Personal Attendance
    @GetMapping("/user/view")
    public String viewAttendanceUser(@RequestParam("subjectId") Integer subjectId, Model model, Principal p) {
        UserDtls student = userRepository.findByEmail(p.getName());
        if (student == null || !student.getRole().equals("ROLE_USER")) {
            return "redirect:/login"; // Redirect if not logged in as a student
        }

        List<Attendance> attendanceRecords = attendanceService.getStudentAttendance(student.getId(), subjectId);
        model.addAttribute("attendanceRecords", attendanceRecords);
        return "user/view-attendance";
    }

    // USER: Overall Attendance Report
    @GetMapping("/admin/overall-attendance")
    public String viewOverallAttendance(Model model) {
        Map<Integer, Double> overallAttendance = attendanceService.calculateOverallAttendance();
        model.addAttribute("overallAttendance", overallAttendance);
        return "admin/overall-attendance";
    }

    // USER: Subject-Wise Attendance Report
    @GetMapping("/admin/view-subject-attendance/{subjectId}")
    public String viewSubjectAttendance(@PathVariable Integer subjectId, Model model) {
        Map<Integer, Double> subjectAttendance = attendanceService.calculateSubjectWiseAttendance(subjectId);
        model.addAttribute("subjectAttendance", subjectAttendance);
        return "admin/view-subject-attendance";
    }
    
    
    
    @GetMapping("/user/overall-attendance")
    public String viewOverallAttendance(Model model, Principal principal) {
        UserDtls student = userRepository.findByEmail(principal.getName());
        if (student == null || !student.getRole().equals("ROLE_USER")) {
            return "redirect:/login"; // Redirect if not logged in as student
        }

        double overallAttendance = attendanceService.getOverallAttendance(student.getId());
        model.addAttribute("overallAttendance", overallAttendance);
        return "user/overall-attendance";
    }

    //Student View - Subject-wise Attendance
    @GetMapping("/user/subject-attendance")
    public String viewSubjectAttendance(Model model, Principal principal) {
        UserDtls student = userRepository.findByEmail(principal.getName());
        if (student == null || !student.getRole().equals("ROLE_USER")) {
            return "redirect:/login";
        }

        Map<String, Double> subjectAttendance = attendanceService.getSubjectWiseAttendance(student.getId());
        model.addAttribute("subjectAttendance", subjectAttendance);
        return "user/subject-attendance";
    }
   
}
