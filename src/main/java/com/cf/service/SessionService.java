package com.cf.service;

import java.util.List;

import com.cf.model.Course;
import com.cf.model.Session;

public interface SessionService {
	public Session saveSession(Session session);

	public List<Session> getAllSession(Course course);
	
	public List<Session> getAll();

	public Boolean deleteSession(Integer id);

	public Session getSessionById(Integer id);
	
	public Boolean existSession(String name);
}
