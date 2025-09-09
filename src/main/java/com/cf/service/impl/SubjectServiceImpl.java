package com.cf.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.cf.model.Subject;
import com.cf.repositoy.SubjectRepository;
import com.cf.service.SubjectService;

@Service
public class SubjectServiceImpl implements SubjectService {
	
	@Autowired
	private SubjectRepository repository;

	@Override
	public Subject saveSubject(Subject subject) {
		return repository.save(subject);
	}

	@Override
	public List<Subject> getAllSubject() {
		return repository.findAll();
	}

	@Override
	public Boolean deleteSubject(Integer id) {
		Subject subject = repository.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(subject)) {
			repository.delete(subject);
			return true;
		}
		return false;
	}

	@Override
	public Subject getSubjectById(Integer id) {
		Subject subject = repository.findById(id).orElse(null);
		return subject;
	}

	@Override
	public Boolean existSubject(String name) {
		return repository.existsByName(name);
	}

}
