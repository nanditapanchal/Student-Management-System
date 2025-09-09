package com.cf.service;

import java.util.List;

import com.cf.model.Subject;

public interface SubjectService {

	public Subject saveSubject(Subject subject);

	public List<Subject> getAllSubject();

	public Boolean deleteSubject(Integer id);

	public Subject getSubjectById(Integer id);
	
	public Boolean existSubject(String name);
}
