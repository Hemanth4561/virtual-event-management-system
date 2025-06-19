
package com.ve.eventservice.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Title is mandatory")
	private String title;

	@NotBlank(message = "Description is mandatory")
	private String description;

	@Future(message = "Start time must be in the future")
	@NotNull(message = "Start time is required")
	private LocalDateTime startTime;

	@Future(message = "End time must be in the future")
	@NotNull(message = "End time is required")
	private LocalDateTime endTime;
	
	@NotBlank(message = "Location is required")
	private String location;
	
	@Column(name = "organizer_id", nullable = false)
	private Long organizerId;

	@Min(value = 1, message = "Capacity must be at least 1")
	private int capacity;
}
