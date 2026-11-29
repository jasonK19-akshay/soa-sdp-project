	package com.klef.ms.sdp.controller;
	import java.util.List;
	
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.beans.factory.annotation.Value;
	import org.springframework.http.HttpStatus;
	import org.springframework.http.ResponseEntity;
	import org.springframework.validation.annotation.Validated;
	import org.springframework.web.bind.annotation.CrossOrigin;
	import org.springframework.web.bind.annotation.DeleteMapping;
	import org.springframework.web.bind.annotation.GetMapping;
	import org.springframework.web.bind.annotation.PathVariable;
	import org.springframework.web.bind.annotation.PostMapping;
	import org.springframework.web.bind.annotation.PutMapping;
	import org.springframework.web.bind.annotation.RequestBody;
	import org.springframework.web.bind.annotation.RequestMapping;
	import org.springframework.web.bind.annotation.RequestParam;
	import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.ContentRequest;
import com.klef.ms.sdp.dto.ContentResponse;
import com.klef.ms.sdp.service.ContentService;

import jakarta.validation.Valid;
	
	@RestController
	@Validated
	@RequestMapping("/content")
	@CrossOrigin("*")
	public class ContentController {
	
		@Autowired
		private ContentService service;
	
		@Value("${server.port}")
		private String port;
		
		
	
		@GetMapping("/")
		public String home() {
			return "Content Service Project";
		}
	
		@GetMapping("/instance")
		public String instance() {
			return "Content Service instance running on port: " + port;
		}


	
		@PostMapping("/add")
		public ResponseEntity<ContentResponse> saveContent(
				@Valid @RequestBody ContentRequest request) {
	
			return new ResponseEntity<>(
					service.saveContent(request),
					HttpStatus.CREATED);
		}
	
		@GetMapping("/displayall")
		public ResponseEntity<List<ContentResponse>> getAllContents() {
	
			return ResponseEntity.ok(service.getAllContents());
		}
	
		@GetMapping("/display/{id}")
		public ResponseEntity<ContentResponse> getContentById(
				@PathVariable Long id) {
	
			return ResponseEntity.ok(service.getContentById(id));
		}
	
		/*
		 * This endpoint is intended to be called by AccessService
		 * after the access permission has been verified.
		 *
		 * It retrieves the content and records an access activity
		 * in UsageService.
		 */
		@GetMapping("/access/{id}")
		public ResponseEntity<ContentResponse> accessContent(
				@PathVariable Long id,
				@RequestParam Long userId) {
	
			return ResponseEntity.ok(
					service.accessContent(id, userId));
		}
	
		@PutMapping("/update/{id}")
		public ResponseEntity<ContentResponse> updateContent(
				@PathVariable Long id,
				@Valid @RequestBody ContentRequest request) {
	
			return ResponseEntity.ok(
					service.updateContent(id, request));
		}
	
		@DeleteMapping("/delete/{id}")
		public ResponseEntity<String> deleteContent(
				@PathVariable Long id) {
	
			service.deleteContent(id);
	
			return ResponseEntity.ok(
					"Content deleted successfully.");
		}
	}