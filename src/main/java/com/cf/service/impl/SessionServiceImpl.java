package com.cf.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Course;
import com.cf.model.Session;
import com.cf.repositoy.CourseRepository;
import com.cf.repositoy.SessionRepository;
import com.cf.service.CourseService;
import com.cf.service.SessionService;

@Service
public class SessionServiceImpl implements SessionService{
	
	@Autowired
	private SessionRepository sessionRepository;

	@Override
	public Session saveSession(Session session) {
		return sessionRepository.save(session);
	}

	@Override
	public List<Session> getAllSession(Course course) {
		return sessionRepository.findByCourse(course);
	}
	
	@Override
	public List<Session> getAll() {
		return sessionRepository.findAll();
	}

	@Override
	public Boolean deleteSession(Integer id) {
		Session session = sessionRepository.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(session)) {
			sessionRepository.delete(session);
			return true;
		}
		return false;
	}

	@Override
	public Session getSessionById(Integer id) {
		Session session = sessionRepository.findById(id).orElse(null);
		return session;
	}

	@Override
	public Boolean existSession(String name) {
		return sessionRepository.existsByName(name);
	}

}
