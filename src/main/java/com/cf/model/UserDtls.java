package com.cf.model;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;

import com.cf.enums.AdmissionQuota;
import com.cf.enums.Category;
import com.cf.enums.District;
import com.cf.enums.Religion;
import com.cf.enums.State;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class UserDtls {

	public UserDtls(Integer id) {
		this.id=id;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	private String admissionNo;

	private String enrollmentNo;

	private String rollNo;

	private String mobileNumber;

	@DateTimeFormat(pattern = "yyyy-MM-dd") // Specify the date format
	@Temporal(TemporalType.DATE) // Ensure Hibernate stores only the date
	private Date dob;

	@Column(unique = true)
	private String email;

	 @ManyToMany
	    @JoinTable(
	        name = "user_online_courses",
	        joinColumns = @JoinColumn(name = "user_id"),
	        inverseJoinColumns = @JoinColumn(name = "course_id")
	    )
	private Set<Onlinecourse> onlinecourses = new HashSet<>();

	private String password;

	private String profileImage;

	@Enumerated(EnumType.STRING)
	private Category category;

	@Enumerated(EnumType.STRING)
	private Religion religion;

	private String aadharNo;

	private String address;

	@Enumerated(EnumType.STRING)
	private State state;

	@Enumerated(EnumType.STRING)
	private District district;

	private Integer pinCode;

	private Integer year;

	@Enumerated(EnumType.STRING)
	private AdmissionQuota admissionQuota;

	private Boolean hostel;

	private Boolean transportation;
	
	@ManyToOne
	@JoinColumn(name = "department_id")
	private Department department;

	@ManyToOne
	@JoinColumn(name = "course_id")
	private Course course;

	private String role;

	private Boolean isEnable;

	private Boolean accountNonLocked;

	private Integer failedAttempt;

	private Date lockTime;

	private String resetToken;
}
