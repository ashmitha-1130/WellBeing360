
package com.wellBeing.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wellBeing.entity.PomodoroSession;
import com.wellBeing.entity.User;

@Repository
public interface PomodoroRepository
        extends JpaRepository<PomodoroSession, Long> {

    // Get all sessions of a user
    List<PomodoroSession> findByUser(User user);

    // Get sessions of a particular type
    List<PomodoroSession> findByUserAndSessionType(
            User user,
            PomodoroSession.SessionType sessionType
    );

    // Get focus sessions within a date and time range
    List<PomodoroSession> findByUserAndSessionTypeAndCompletedAtBetween(
    	    User user,
    	    PomodoroSession.SessionType sessionType,
    	    LocalDateTime startDate,
    	    LocalDateTime endDate
    	);
    
    List<PomodoroSession> findByUserAndSessionTypeAndTaskIsNotNull(
    	    User user,
    	    PomodoroSession.SessionType sessionType
    	);
    
    
}
