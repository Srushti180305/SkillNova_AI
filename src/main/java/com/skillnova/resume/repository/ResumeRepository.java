package com.skillnova.resume.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillnova.auth.entity.User;
import com.skillnova.resume.entity.Resume;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long>{
	
	public List<Resume> findByUser(User user); 

}
