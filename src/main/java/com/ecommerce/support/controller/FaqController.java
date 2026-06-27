package com.ecommerce.support.controller;

import com.ecommerce.support.dto.response.FaqResponse;
import com.ecommerce.support.service.FaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/faq")
@RequiredArgsConstructor
public class FaqController {

	private final FaqService faqService;

	@GetMapping
	public List<FaqResponse> getFaqs(@RequestParam(required = false) String category) {
		return faqService.getFaqs(category);
	}
}
