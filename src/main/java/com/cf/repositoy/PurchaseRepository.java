package com.cf.repositoy;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, String> {

	 List<Purchase> findByPaymentStatus(String status);

//	Purchase findByUserIdAndCourseId(long userId, long courseId);

//	Purchase findUniqueByUserIdAndCourseId(int userId, int courseId);

	List<Purchase> findByUserIdAndOnlinecourseId(int userId, int courseId);
	
	List<Purchase> findByUserId(int userId);
	
	Purchase findByTransactionId(String transationId);
}
