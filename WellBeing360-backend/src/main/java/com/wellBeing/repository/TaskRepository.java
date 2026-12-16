package com.wellBeing.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wellBeing.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task,Long>{
	
    List<Task> findByUser_UserId(Long userId);



}
