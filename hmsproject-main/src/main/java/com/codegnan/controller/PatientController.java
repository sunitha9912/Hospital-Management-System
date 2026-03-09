package com.codegnan.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.codegnan.dto.PatientDto;
import com.codegnan.dto.VisitDto;
import com.codegnan.exceptions.InvalidPatientIdException;
import com.codegnan.service.PatientService;
import com.codegnan.service.VisitService;

@RestController
@RequestMapping("/patients")
@CrossOrigin
public class PatientController {

	private static final Logger log =
			LoggerFactory.getLogger(PatientController.class);

	private final PatientService patientService;
	private final VisitService visitService;

	public PatientController(PatientService patientService, VisitService visitService) {
		this.patientService = patientService;
		this.visitService = visitService;
	}

	@GetMapping
	public List<PatientDto> getAllPatients() {
		log.info("GET /patients");
		return patientService.findAllPatients();
	}

	@GetMapping("/{id}")
	public PatientDto getPatientById(@PathVariable Integer id) {
		log.info("GET /patients/{}", id);
		return patientService.findPatientById(id);
	}

	@PostMapping
	public ResponseEntity<PatientDto> createPatient(
			@Valid @RequestBody PatientDto patientDto) {

		log.info("POST /patients");
		PatientDto saved = patientService.savePatient(patientDto);
		log.debug("Patient created with ID {}", saved.getPatientId());

		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@PutMapping("/{id}")
	public PatientDto updatePatient(
			@PathVariable Integer id,
			@Valid @RequestBody PatientDto patientDto) {

		log.info("PUT /patients/{}", id);

		if (patientDto.getPatientId() == null || !id.equals(patientDto.getPatientId())) {
			log.warn("Patient ID mismatch: path={}, body={}", id, patientDto.getPatientId());
			throw new InvalidPatientIdException("Patient ID in path and body must match");
		}
		return patientService.updatePatient(patientDto);
	}

	@DeleteMapping("/{id}")
	public PatientDto deletePatient(@PathVariable Integer id) {
		log.info("DELETE /patients/{}", id);
		return patientService.deletePatient(id);
	}

	@GetMapping("/{id}/visits")
	public List<VisitDto> getVisitsByPatient(@PathVariable Integer id) {
		log.info("GET /patients/{}/visits", id);
		return visitService.findVisitsByPatientId(id);
	}
}
