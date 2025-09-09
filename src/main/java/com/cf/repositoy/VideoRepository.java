package com.cf.repositoy;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cf.model.Video;

public interface VideoRepository extends JpaRepository<Video, String> {

	Optional<Video> findByTitle(String title);

	List<Video> findByOnlinecourseId(int courseId);
}
