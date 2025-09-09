package com.cf.repositoy;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Course;
import com.cf.model.Session;

public interface SessionRepository extends JpaRepository<Session, Integer> {

	List<Session> findByCourse(Course course);

	Boolean existsByName(String name);
}
