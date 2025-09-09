package com.cf.controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.cf.model.Category;
import com.cf.model.Course;
import com.cf.model.Department;
import com.cf.model.Onlinecourse;
import com.cf.model.Purchase;
import com.cf.model.Session;
import com.cf.model.Subject;
import com.cf.model.UserDtls;
import com.cf.model.Video;
import com.cf.repositoy.CourseRepository;
import com.cf.service.CategoryService;
import com.cf.service.CourseService;
import com.cf.service.DepartmentService;
import com.cf.service.OnlinecourseService;
import com.cf.service.PurchaseService;
import com.cf.service.SessionService;
import com.cf.service.SubjectService;
import com.cf.service.UserService;
import com.cf.service.VideoService;
import com.cf.util.CommonUtil;
import com.cf.util.PaymentStatus;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private DepartmentService departmentService;

	@Autowired
	private CourseService courseService;

	@Autowired
	private SubjectService subjectService;

	@Autowired
	private SessionService sessionService;

	@Autowired
	private OnlinecourseService onlinecourseService;

	@Autowired
	private UserService userService;

	@Autowired
	private PurchaseService purchaseService;

	@Autowired
	private VideoService videoService;

	@Autowired
	private CommonUtil commonUtil;

	@ModelAttribute
	public void getUserByEmail(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
		}
	}

	@GetMapping("/")
	public String index() {
		return "admin/index";
	}

	@GetMapping("/add-student")
	public String register(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("courses", courseService.getAllCourse());
			m.addAttribute("user", userDtls);
		}
		return "admin/register";
	}

	@PostMapping("/saveUser")
	public String saveUser(@ModelAttribute UserDtls user, @RequestParam("file") MultipartFile file, HttpSession session)
			throws IOException {

		Boolean existsEmail = userService.existsEmail(user.getEmail());
		if (existsEmail) {
			session.setAttribute("errorMsg", "Email is already exists...");
		} else {
			String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
			user.setProfileImage(imageName);
			user.setDepartment(user.getCourse().getDepartment());
			UserDtls saveUser = userService.saveUser(user);

			if (!ObjectUtils.isEmpty(saveUser)) {
				if (!file.isEmpty()) {

					File saveFile = new ClassPathResource("static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
							+ file.getOriginalFilename());

					Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				}
				session.setAttribute("succMsg", "Register Saved..");
			} else {
				session.setAttribute("errorMsg", "Something is wrong on server");
			}
		}

		return "redirect:/admin/add-student";
	}
	
	
	@GetMapping("/edit-student/{id}")
	public String editStudent(@PathVariable Integer id, Model m) {
	    UserDtls user = userService.getUserById(id);
	    if (user == null) {
	        return "redirect:/admin";
	    }
	    m.addAttribute("courses", courseService.getAllCourse());
	    m.addAttribute("user", user);
	    return "admin/edit_user";
	}

	@PostMapping("/updateUser")
	public String updateUser(@ModelAttribute UserDtls user, @RequestParam("file") MultipartFile file, HttpSession session)
	        throws IOException {

	    UserDtls existingUser = userService.getUserById(user.getId());
	    if (existingUser == null) {
	        session.setAttribute("errorMsg", "User not found.");
	        return "redirect:/admin";
	    }


	    existingUser.setName(user.getName());
	    existingUser.setMobileNumber(user.getMobileNumber());
	    existingUser.setEmail(user.getEmail());
	    existingUser.setAdmissionNo(user.getAdmissionNo());
	    existingUser.setEnrollmentNo(user.getEnrollmentNo());
	    existingUser.setRollNo(user.getRollNo());
	    existingUser.setDob(user.getDob());
	    existingUser.setCategory(user.getCategory());
	    existingUser.setReligion(user.getReligion());
	    existingUser.setState(user.getState());
	    existingUser.setDistrict(user.getDistrict());
	    existingUser.setAdmissionQuota(user.getAdmissionQuota());
	    existingUser.setYear(user.getYear());
	    existingUser.setAddress(user.getAddress());
	    existingUser.setAadharNo(user.getAadharNo());
	    existingUser.setPinCode(user.getPinCode());
	    existingUser.setHostel(user.getHostel());
	    existingUser.setTransportation(user.getTransportation());

	    // Update Course and Department
	    existingUser.setCourse(user.getCourse());
	    existingUser.setDepartment(user.getCourse().getDepartment());

	    // Handle profile image update
	    if (!file.isEmpty()) {
	        String imageName = file.getOriginalFilename();
	        existingUser.setProfileImage(imageName);

	        File saveFile = new ClassPathResource("static/img").getFile();
	        Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator + imageName);
	        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
	    }

	    userService.updateUser(existingUser);
	    session.setAttribute("succMsg", "User updated successfully.");

	    return "redirect:/admin/edit-student/" + user.getId();
	}



	@GetMapping("/loadAddOnlineCourse")
	public String loadAddProduct(Model m) {
		List<Category> categories = categoryService.getAllCategory();
		m.addAttribute("categories", categories);
		return "admin/add_onlinecourse";
	}

	@GetMapping("/category")
	public String category(Model m) {
		m.addAttribute("categories", categoryService.getAllCategory());
		return "admin/category";
	}

	@GetMapping("/department")
	public String department(Model m) {
		m.addAttribute("departments", departmentService.getAllDepartment());
		return "admin/department";
	}

	@GetMapping("/course")
	public String course(Model m) {
		List<Department> allDepartment = departmentService.getAllDepartment();
		m.addAttribute("departments", allDepartment);
		m.addAttribute("courses", courseService.getAllCourse());
		return "admin/course";
	}

	@GetMapping("/session")
	public String session(Model m) {
		List<Course> allCourse = courseService.getAllCourse();
		m.addAttribute("courses", allCourse);
		m.addAttribute("sesss", sessionService.getAll());
		return "admin/session";
	}

	@GetMapping("/subject")
	public String subject(Model m) {
		List<Session> allSession = sessionService.getAll();
		m.addAttribute("sesss", allSession);
		m.addAttribute("subjects", subjectService.getAllSubject());
		return "admin/subject";
	}

	@GetMapping("/profile")
	public String profile() {
		return "/admin/profile";
	}

	@PostMapping("/saveCategory")
	public String saveCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		String imageName = file != null ? file.getOriginalFilename() : "default.jpg";
		category.setImagename(imageName);

		Boolean existCategory = categoryService.existCategory(category.getName());
		if (existCategory) {
			session.setAttribute("errorMsg", "Category has empty & name is exist.");
		} else {
			Category saveCategory = categoryService.saveCategory(category);
			if (ObjectUtils.isEmpty(saveCategory)) {
				session.setAttribute("errorMsg", "Not save ! Internal Server Error");
			} else {
				if (!file.isEmpty()) {
					File saveFile = new ClassPathResource("static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
							+ file.getOriginalFilename());
					Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				}
				session.setAttribute("succMsg", "Saved successfully");
			}
		}
		return "redirect:/admin/category";
	}

	@PostMapping("/saveDepartment")
	public String saveDepartment(@ModelAttribute Department department, HttpSession session) throws IOException {

		Boolean existDepartment = departmentService.existDepartment(department.getName());
		if (existDepartment) {
			session.setAttribute("errorMsg", "Department has empty & name is exist.");
		} else {
			Department saveDepartment = departmentService.saveDepartment(department);
			if (ObjectUtils.isEmpty(saveDepartment)) {
				session.setAttribute("errorMsg", "Not save ! Internal Server Error");
			} else {
				session.setAttribute("succMsg", "Saved successfully");
			}
		}
		return "redirect:/admin/department";
	}

	@PostMapping("/saveCourse")
	public String saveCourse(@ModelAttribute Course course, HttpSession session) throws IOException {

		Boolean existCourse = courseService.existCourse(course.getTitle());
		if (existCourse) {
			session.setAttribute("errorMsg", "Course has empty & name is exist.");
		} else {
			Course saveCourse = courseService.saveCourse(course);
			if (ObjectUtils.isEmpty(saveCourse)) {
				session.setAttribute("errorMsg", "Not save ! Internal Server Error");
			} else {
				session.setAttribute("succMsg", "Saved successfully");
			}
		}
		return "redirect:/admin/course";
	}

	@PostMapping("/saveSubject")
	public String saveSubject(@ModelAttribute Subject subject, HttpSession session) throws IOException {

		Boolean existSubject = subjectService.existSubject(subject.getName());
		if (existSubject) {
			session.setAttribute("errorMsg", "Subject has empty & name is exist.");
		} else {
			Subject saveSubject = subjectService.saveSubject(subject);
			if (ObjectUtils.isEmpty(saveSubject)) {
				session.setAttribute("errorMsg", "Not save ! Internal Server Error");
			} else {
				session.setAttribute("succMsg", "Saved successfully");
			}
		}
		return "redirect:/admin/subject";
	}

	@PostMapping("/saveSession")
	public String saveSession(@ModelAttribute Session sess, HttpSession session) throws IOException {

		Boolean existSession = sessionService.existSession(sess.getName());
		if (existSession) {
			session.setAttribute("errorMsg", "Session has empty & name is exist.");
		} else {
			Session saveSession = sessionService.saveSession(sess);
			if (ObjectUtils.isEmpty(saveSession)) {
				session.setAttribute("errorMsg", "Not save ! Internal Server Error");
			} else {
				session.setAttribute("succMsg", "Saved successfully");
			}
		}
		return "redirect:/admin/session";
	}

	@GetMapping("/deleteDepartment/{id}")
	public String deleteDepartment(@PathVariable Integer id, HttpSession session) {
		Boolean department = departmentService.deleteDepartment(id);
		if (department) {
			session.setAttribute("succMsg", "Department Deleted...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}
		return "redirect:/admin/department";
	}

	@GetMapping("/deleteCourse/{id}")
	public String deleteCourse(@PathVariable Integer id, HttpSession session) {
		Boolean course = courseService.deleteCourse(id);
		if (course) {
			session.setAttribute("succMsg", "Course Deleted...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}
		return "redirect:/admin/course";
	}

	@GetMapping("/deleteSubject/{id}")
	public String deleteSubject(@PathVariable Integer id, HttpSession session) {
		Boolean subject = subjectService.deleteSubject(id);
		if (subject) {
			session.setAttribute("succMsg", "Subject Deleted...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}
		return "redirect:/admin/subject";
	}

	@GetMapping("/deleteSession/{id}")
	public String deleteSession(@PathVariable Integer id, HttpSession session) {
		Boolean sess = sessionService.deleteSession(id);
		if (sess) {
			session.setAttribute("succMsg", "Session Deleted...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}
		return "redirect:/admin/session";
	}

	@GetMapping("/deleteCategory/{id}")
	public String deleteCategory(@PathVariable int id, HttpSession session) {
		Boolean category = categoryService.deleteCategory(id);
		if (category) {
			session.setAttribute("succMsg", "Category Deleted...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}
		return "redirect:/admin/category";
	}

	@GetMapping("/loadEditCategory/{id}")
	public String loadEditCategory(@PathVariable int id, Model m) {
		m.addAttribute("category", categoryService.getCategoryById(id));
		return "admin/edit_category";
	}

	@GetMapping("/loadEditDepartment/{id}")
	public String loadEditDepartment(@PathVariable Integer id, Model m) {
		m.addAttribute("department", departmentService.getDepartmentById(id));
		return "admin/edit_department";
	}

	@GetMapping("/loadEditCourse/{id}")
	public String loadEditCourse(@PathVariable Integer id, Model m) {
		List<Department> allDepartment = departmentService.getAllDepartment();
		m.addAttribute("departments", allDepartment);
		m.addAttribute("course", courseService.getCourseById(id));
		return "admin/edit_course";
	}

	@GetMapping("/loadEditSession/{id}")
	public String loadEditSession(@PathVariable Integer id, Model m) {
		List<Course> allCourse = courseService.getAllCourse();
		m.addAttribute("courses", allCourse);
		m.addAttribute("sess", sessionService.getSessionById(id));
		return "admin/edit_session";
	}

	@GetMapping("/loadEditSubject/{id}")
	public String loadEditSubject(@PathVariable Integer id, Model m) {
		List<Session> allSession = sessionService.getAll();
		m.addAttribute("sesss", allSession);
		m.addAttribute("subject", subjectService.getSubjectById(id));
		return "admin/edit_subject";
	}

	@PostMapping("/updateCategory")
	public String updateCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		Category oldCategory = categoryService.getCategoryById(category.getId());

		String imageName = file.isEmpty() ? oldCategory.getImagename() : file.getOriginalFilename();

		if (!ObjectUtils.isEmpty(category)) {
			oldCategory.setName(category.getName());
			oldCategory.setIsActive(category.getIsActive());
			oldCategory.setImagename(imageName);
		}

		Category updateCategory = categoryService.saveCategory(oldCategory);

		if (!ObjectUtils.isEmpty(updateCategory)) {

			if (!file.isEmpty()) {

				File saveFile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
						+ file.getOriginalFilename());

				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			}

			session.setAttribute("succMsg", "Category Updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}

		return "redirect:/admin/loadEditCategory/" + category.getId();
	}

	@PostMapping("/updateDepartment")
	public String updateDepartment(@ModelAttribute Department department, HttpSession session) throws IOException {

		Department oldDepartment = departmentService.getDepartmentById(department.getId());

		if (!ObjectUtils.isEmpty(department)) {
			oldDepartment.setName(department.getName());
		}

		Department updateDepartment = departmentService.saveDepartment(oldDepartment);

		if (!ObjectUtils.isEmpty(updateDepartment)) {
			session.setAttribute("succMsg", "Department Updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}

		return "redirect:/admin/loadEditDepartment/" + department.getId();
	}

	@PostMapping("/updateCourse")
	public String updateCourse(@ModelAttribute Course course, HttpSession session) throws IOException {

		Course oldCourse = courseService.getCourseById(course.getId());

		if (!ObjectUtils.isEmpty(course)) {
			oldCourse.setTitle(course.getTitle());
		}

		Course updateCourse = courseService.saveCourse(oldCourse);

		if (!ObjectUtils.isEmpty(updateCourse)) {
			session.setAttribute("succMsg", "Course Updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}

		return "redirect:/admin/loadEditCourse/" + course.getId();
	}

	@PostMapping("/updateSession")
	public String updateSession(@ModelAttribute Session sess, HttpSession session) throws IOException {

		Session oldSession = sessionService.getSessionById(sess.getId());

		if (!ObjectUtils.isEmpty(sess)) {
			oldSession.setName(sess.getName());
		}

		Session updateSession = sessionService.saveSession(oldSession);

		if (!ObjectUtils.isEmpty(updateSession)) {
			session.setAttribute("succMsg", "Session Updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}

		return "redirect:/admin/loadEditSession/" + sess.getId();
	}

	@PostMapping("/updateSubject")
	public String updateSubject(@ModelAttribute Subject subject, HttpSession session) throws IOException {

		Subject oldSubject = subjectService.getSubjectById(subject.getId());

		if (!ObjectUtils.isEmpty(subject)) {
			oldSubject.setName(subject.getName());
		}

		Subject updateSubject = subjectService.saveSubject(oldSubject);

		if (!ObjectUtils.isEmpty(updateSubject)) {
			session.setAttribute("succMsg", "Subject Updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}

		return "redirect:/admin/loadEditSubject/" + subject.getId();
	}

	@PostMapping("/saveOnlineCourse")
	public String saveOnlineCourse(@ModelAttribute Onlinecourse onlineCourse, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {
		String imageName = file != null ? file.getOriginalFilename() : "default.jpg";
		onlineCourse.setImage(imageName);
		Onlinecourse saveCourse = onlinecourseService.saveCourse(onlineCourse);
		if (!ObjectUtils.isEmpty(saveCourse)) {
			if (!file.isEmpty()) {
				File saveFile = new ClassPathResource("static/img").getFile();
				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "course_img" + File.separator
						+ file.getOriginalFilename());
//			System.out.println(path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			}

			session.setAttribute("succMsg", "OnlineCourse Save Successfully..");
		} else {
			session.setAttribute("errorMsg", "Something is wrong in server...");
		}
		return "redirect:/admin/loadAddOnlineCourse";
	}

	@GetMapping("/onlinecourses")
	public String loadViewOnlineCourse(Model m, @RequestParam(name = "pageNo", defaultValue = "0") Integer pageNo,
			@RequestParam(name = "pageSize", defaultValue = "9") Integer pageSize,
			@RequestParam(defaultValue = "") String ch) {
		Page<Onlinecourse> page = null;
		if (ch != null && ch.length() > 0) {
			page = onlinecourseService.searchCoursesPagination(pageNo, pageSize, ch);
		} else {
			page = onlinecourseService.getAllCoursesPagination(pageNo, pageSize);
		}
		m.addAttribute("onlinecourses", page.getContent());

		m.addAttribute("pageNo", page.getNumber());
		m.addAttribute("pageSize", pageSize);
		m.addAttribute("totalElements", page.getTotalElements());
		m.addAttribute("totalPages", page.getTotalPages());
		m.addAttribute("isFirst", page.isFirst());
		m.addAttribute("isLast", page.isLast());
		return "/admin/onlinecourses";
	}

	@GetMapping("/deleteOnlineCourse/{id}")
	public String deleteOnlineCourse(@PathVariable int id, HttpSession session) {
		Boolean deleteCourse = onlinecourseService.deleteCourse(id);
		if (deleteCourse) {
			session.setAttribute("succMsg", "OnlineCourse Deleted..");
		} else {
			session.setAttribute("errorMsg", "Something is wrong on server..");
		}
		return "redirect:/admin/onlinecourses";
	}

	@GetMapping("/loadEditOnlineCourse/{id}")
	public String loadEditOnlineCourse(@PathVariable int id, Model m) {
		m.addAttribute("onlinecourse", onlinecourseService.getCourseById(id));
		m.addAttribute("categories", categoryService.getAllCategory());
		return "admin/edit_onlinecourse";
	}

	@PostMapping("/updateOnlineCourse")
	public String updateOnlineCourse(@ModelAttribute Onlinecourse onlineCourse,
			@RequestParam("file") MultipartFile file, HttpSession session) throws IOException {
		Onlinecourse oldCourse = onlinecourseService.getCourseById(onlineCourse.getId());

		String imageName = file.isEmpty() ? oldCourse.getImage() : file.getOriginalFilename();

		if (!ObjectUtils.isEmpty(onlineCourse)) {
			oldCourse.setTitle(onlineCourse.getTitle());
			oldCourse.setDescription(onlineCourse.getDescription());
			oldCourse.setCategory(onlineCourse.getCategory());
			oldCourse.setPrice(onlineCourse.getPrice());
			oldCourse.setStock(onlineCourse.getStock());
			oldCourse.setAccessDurationInMonths(onlineCourse.getAccessDurationInMonths());
			oldCourse.setIsActive(onlineCourse.getIsActive());
			oldCourse.setImage(imageName);
			oldCourse.setDiscount(onlineCourse.getDiscount());
			int discount = onlineCourse.getDiscount();
			Double price = onlineCourse.getPrice();
			oldCourse.setDiscountPrice(price - ((price * discount) / 100));

		}

		if (onlineCourse.getDiscount() < 0 || onlineCourse.getDiscount() > 100) {
			session.setAttribute("errorMsg", "Enter valid discount..");
		} else {

			Onlinecourse updateCourse = onlinecourseService.saveCourse(oldCourse);

			if (!ObjectUtils.isEmpty(updateCourse)) {
				if (!file.isEmpty()) {
					File saveFile = new ClassPathResource("static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "course_img" + File.separator
							+ file.getOriginalFilename());

					Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				}

				session.setAttribute("succMsg", "OnlineCourse Updated...");
			} else {
				session.setAttribute("erroeMsg", "Something id wrong in server...");
			}
		}

		return "redirect:/admin/loadEditOnlineCourse/" + onlineCourse.getId();
	}

	@GetMapping("/users")
	public String getAllUser(Model m) {
		List<UserDtls> users = userService.getUsers("ROLE_USER");
		m.addAttribute("users", users);
		return "/admin/users";
	}

	@GetMapping("/updateStatus")
	public String updateUserAccount(@RequestParam Boolean status, @RequestParam Integer id, HttpSession session) {
		Boolean f = userService.getUserByIdOrStatus(id, status);

		if (f) {
			session.setAttribute("succMsg", "Account is updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong on server");
		}
		return "redirect:/admin/users";
	}

	@GetMapping("/pending_payments")
	public String viewPendingPayments(Model m) {
		m.addAttribute("pendingPurchases", purchaseService.getAllPayments());
		return "/admin/pending_payments";
	}

	@GetMapping("/verify_payment")
	public String verifyPayment(@RequestParam String purchaseId, HttpSession session) {
		Purchase paymentVerified = purchaseService.verifyPayment(purchaseId);
//		try {
//			commonUtil.sendMailForPurchase(paymentVerified,
//					paymentVerified.getPaymentStatus() + ". Enjoy the course now...");
//		} catch (UnsupportedEncodingException e) {
//			e.printStackTrace();
//		} catch (MessagingException e) {
//			e.printStackTrace();
//		}
		if (!ObjectUtils.isEmpty(paymentVerified)) {
			session.setAttribute("succMsg", "Payment is verified...");
		} else if (purchaseService.getPurchaseById(purchaseId).get().getPaymentStatus()
				.equals(PaymentStatus.CANCELED.getName())) {
			session.setAttribute("errorMsg", "Transaction is cancelled by user...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong...");
		}
		return "redirect:/admin/pending_payments";
	}

	@GetMapping("/cancelPaymentStatus")
	public String cancelPaymentStatus(@RequestParam String id, @RequestParam Integer st, HttpSession session) {

		PaymentStatus[] values = PaymentStatus.values();
		String status = null;
		for (PaymentStatus paymentSt : values) {
			if (paymentSt.getId().equals(st)) {
				status = paymentSt.getName();
			}
		}

		Optional<Purchase> purchase = purchaseService.getPurchaseById(id);
		// Add the course to the user's purchased courses
		UserDtls user = purchase.get().getUser();
		user.getOnlinecourses().remove(purchase.get().getOnlinecourse());

		Purchase updateStatusByAdmin = purchaseService.updateStatusByUser(id, status);

//		try {
//			commonUtil.sendMailForPurchase(updateStatusByAdmin, status
//					+ ". Please try to purchase the course again and provide me with the transactionId once you have completed the transaction.");
//		} catch (UnsupportedEncodingException e) {
//			e.printStackTrace();
//		} catch (MessagingException e) {
//			e.printStackTrace();
//		}

		if (!ObjectUtils.isEmpty(updateStatusByAdmin)) {
			session.setAttribute("succMsg", "Payment Status Failed...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong...");
		}
		return "redirect:/admin/pending_payments";
	}

	// upload video

	@GetMapping("/onlinecourses_video")
	public String loadViewCourseForVideo(Model m) {
		m.addAttribute("courses", onlinecourseService.getAllCourse());
		return "/admin/onlinecourses_video";
	}

	@GetMapping("/upload_video")
	public String showUploadForm(@RequestParam("courseId") int id, Model m) {
		m.addAttribute("courseId", onlinecourseService.getCourseById(id));
		return "/admin/upload_video";
	}

	@PostMapping("/upload-video")
	public String uploadVideo(@RequestParam("courseId") int courseId,

			@RequestParam("title") String title,

			@RequestParam("description") String description,

			@RequestParam("file") MultipartFile file, HttpSession session) {

		// Check if the file is empty
		if (file.isEmpty()) {
			session.setAttribute("errorMsg", "Please select a video to upload.");
			return "redirect:/admin/upload_video?courseId=" + courseId; // Redirect back to the upload page
		}

		// Save video metadata to the database OnlineCourse courseById =
		Video uploadVideo = new Video();
		uploadVideo.setVideoId(UUID.randomUUID().toString());
		uploadVideo.setOnlinecourse(onlinecourseService.getCourseById(courseId));
		uploadVideo.setTitle(title);
		uploadVideo.setDescription(description);
		Video saveVideo = videoService.saveVideo(uploadVideo, file);
		if (!ObjectUtils.isEmpty(saveVideo)) {
			session.setAttribute("succMsg", "Video Upload Successfully..");
			return "redirect:/admin/upload_video?courseId=" + courseId;
		} else {
			session.setAttribute("errorMsg", "Something is wrong on server..");
			return null;
		}
	}

	@GetMapping("/add-admin")
	public String loadAddAdmin() {
		return "/admin/add_admin";
	}

	@PostMapping("/saveAdmin")
	public String saveAdmin(@ModelAttribute UserDtls user, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		Boolean existsEmail = userService.existsEmail(user.getEmail());
		if (existsEmail) {
			session.setAttribute("errorMsg", "Email is already exists...");
		} else {
			String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
			user.setProfileImage(imageName);
			UserDtls saveUser = userService.saveAdmin(user);

			if (!ObjectUtils.isEmpty(saveUser)) {
				if (!file.isEmpty()) {

					File saveFile = new ClassPathResource("static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
							+ file.getOriginalFilename());

					Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				}
				session.setAttribute("succMsg", "Admin Saved..");
			} else {
				session.setAttribute("errorMsg", "Something is wrong on server");
			}
		}

		return "redirect:/admin/add-admin";
	}

	@GetMapping("/add-teacher")
	public String loadAddTeacher() {
		return "/admin/add_teacher";
	}

	@PostMapping("/saveTeacher")
	public String saveTeacher(@ModelAttribute UserDtls user, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		Boolean existsEmail = userService.existsEmail(user.getEmail());
		if (existsEmail) {
			session.setAttribute("errorMsg", "Email is already exists...");
		} else {
			String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
			user.setProfileImage(imageName);
			UserDtls saveUser = userService.saveTeacher(user);

			if (!ObjectUtils.isEmpty(saveUser)) {
				if (!file.isEmpty()) {

					File saveFile = new ClassPathResource("static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
							+ file.getOriginalFilename());

					Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				}
				session.setAttribute("succMsg", "Teacher Saved..");
			} else {
				session.setAttribute("errorMsg", "Something is wrong on server");
			}
		}

		return "redirect:/admin/add-teacher";
	}

	@GetMapping("/admins")
	public String getAllAdmin(Model m) {
		List<UserDtls> users = userService.getUsers("ROLE_ADMIN");
		m.addAttribute("admins", users);
		return "/admin/admins";
	}

	@GetMapping("/teachers")
	public String getAllTeacher(Model m) {
		List<UserDtls> users = userService.getUsers("ROLE_TEACHER");
		m.addAttribute("teachers", users);
		return "/admin/teachers";
	}

	@GetMapping("/updateAdminStatus")
	public String updateAdminAccountStatus(@RequestParam Boolean status, @RequestParam Integer id,
			HttpSession session) {
		Boolean f = userService.getUserByIdOrStatus(id, status);

		if (f) {
			session.setAttribute("succMsg", "Account is updated...");
		} else {
			session.setAttribute("errorMsg", "Something is wrong on server");
		}
		return "redirect:/admin/admins";
	}

	@GetMapping("/search-transaction")
	public String searchProduct(@RequestParam String transactionId, Model m, HttpSession session) {
		Purchase purchaseByTransactionId = purchaseService.getPurchaseByTransactionId(transactionId);
		if (transactionId == "") {
			m.addAttribute("pendingPurchases", purchaseService.getAllPayments());
			return "/admin/pending_payments";
		} else if (ObjectUtils.isEmpty(purchaseByTransactionId)) {
			session.setAttribute("errorMsg", "Incorrect Transaction Id");
			return "/admin/pending_payments";
		} else {
			m.addAttribute("purchase", purchaseByTransactionId);
		}

		m.addAttribute("searchPurchase", true);
		return "/admin/pending_payments";

	}

}
