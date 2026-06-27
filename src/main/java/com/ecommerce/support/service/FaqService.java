package com.ecommerce.support.service;

import com.ecommerce.support.dto.response.FaqResponse;
import com.ecommerce.support.mapper.EntityMapper;
import com.ecommerce.support.repository.FaqRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FaqService {

	private final FaqRepository faqRepository;
	private final EntityMapper entityMapper;

	@Transactional(readOnly = true)
	@Cacheable(value = "faqs", key = "#category != null ? #category : 'all'")
	public List<FaqResponse> getFaqs(String category) {
		if (category != null && !category.isBlank()) {
			return entityMapper.toFaqResponses(faqRepository.findByCategoryIgnoreCase(category));
		}
		return entityMapper.toFaqResponses(faqRepository.findAll());
	}
}
