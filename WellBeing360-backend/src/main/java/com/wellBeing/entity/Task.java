package com.wellBeing.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Task {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private String task;

	    private boolean completed;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id")

	    private User user;
}
