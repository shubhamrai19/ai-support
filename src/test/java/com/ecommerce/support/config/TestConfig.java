package com.ecommerce.support.config;

import com.ecommerce.support.ai.CustomerSupportAgent;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("test")
@EnableAutoConfiguration(exclude = RedisAutoConfiguration.class)
public class TestConfig {

	@Bean
	public ChatMemoryStore chatMemoryStore() {
		return new InMemoryChatMemoryStore();
	}

	@Bean
	public ChatMemoryProvider chatMemoryProvider(ChatMemoryStore chatMemoryStore) {
		return memoryId -> MessageWindowChatMemory.builder()
				.id(memoryId)
				.maxMessages(20)
				.chatMemoryStore(chatMemoryStore)
				.build();
	}

	@Bean
	@Primary
	public ChatModel testChatModel() {
		return new ChatModel() {
			@Override
			public ChatResponse chat(dev.langchain4j.model.chat.request.ChatRequest request) {
				return ChatResponse.builder()
						.aiMessage(AiMessage.from("Test AI response"))
						.build();
			}
		};
	}

	@Bean
	@Primary
	public CustomerSupportAgent testCustomerSupportAgent() {
		return (userId, message) -> "Test AI response";
	}
}
