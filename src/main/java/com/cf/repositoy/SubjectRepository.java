package com.cf.repositoy;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Integer> {
	public Boolean existsByName(String name);

	List<Subject> findBySessionId(Integer sessionId);
}
