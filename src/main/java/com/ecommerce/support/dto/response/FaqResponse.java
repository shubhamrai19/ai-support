package com.ecommerce.support.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FaqResponse {

	private final Long id;
	private final String category;
	private final String question;
	private final String answer;
}
