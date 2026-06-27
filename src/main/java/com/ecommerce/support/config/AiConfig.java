package com.ecommerce.support.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
@Profile("!test")
@RequiredArgsConstructor
public class AiConfig {

	private static final int MAX_MESSAGES = 20;
	private static final long MEMORY_TTL_HOURS = 24;

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;

	@Bean
	public ChatMemoryStore chatMemoryStore() {
		return new ResilientChatMemoryStore(
				new RedisChatMemoryStore(redisTemplate, objectMapper),
				new InMemoryChatMemoryStore());
	}

	@Bean
	public ChatMemoryProvider chatMemoryProvider(ChatMemoryStore chatMemoryStore) {
		return memoryId -> MessageWindowChatMemory.builder()
				.id(memoryId)
				.maxMessages(MAX_MESSAGES)
				.chatMemoryStore(chatMemoryStore)
				.build();
	}

	@Slf4j
	@RequiredArgsConstructor
	static class ResilientChatMemoryStore implements ChatMemoryStore {

		private final ChatMemoryStore primary;
		private final ChatMemoryStore fallback;
		private volatile boolean useFallback;

		@Override
		public List<ChatMessage> getMessages(Object memoryId) {
			if (useFallback) {
				return fallback.getMessages(memoryId);
			}
			try {
				return primary.getMessages(memoryId);
			} catch (RuntimeException ex) {
				if (isRedisFailure(ex)) {
					log.warn("Redis chat memory unavailable, using in-memory fallback: {}", ex.getMessage());
					useFallback = true;
					return fallback.getMessages(memoryId);
				}
				throw ex;
			}
		}

		@Override
		public void updateMessages(Object memoryId, List<ChatMessage> messages) {
			if (useFallback) {
				fallback.updateMessages(memoryId, messages);
				return;
			}
			try {
				primary.updateMessages(memoryId, messages);
			} catch (RuntimeException ex) {
				if (isRedisFailure(ex)) {
					log.warn("Redis chat memory unavailable, using in-memory fallback: {}", ex.getMessage());
					useFallback = true;
					fallback.updateMessages(memoryId, messages);
					return;
				}
				throw ex;
			}
		}

		@Override
		public void deleteMessages(Object memoryId) {
			if (useFallback) {
				fallback.deleteMessages(memoryId);
				return;
			}
			try {
				primary.deleteMessages(memoryId);
			} catch (RuntimeException ex) {
				if (isRedisFailure(ex)) {
					useFallback = true;
					fallback.deleteMessages(memoryId);
					return;
				}
				throw ex;
			}
		}

		private boolean isRedisFailure(RuntimeException ex) {
			Throwable current = ex;
			while (current != null) {
				if (current instanceof RedisConnectionFailureException) {
					return true;
				}
				String message = current.getMessage();
				if (message != null && message.toLowerCase().contains("redis")) {
					return true;
				}
				current = current.getCause();
			}
			return false;
		}
	}

	@RequiredArgsConstructor
	static class RedisChatMemoryStore implements ChatMemoryStore {

		private final StringRedisTemplate redisTemplate;
		private final ObjectMapper objectMapper;

		@Override
		public List<ChatMessage> getMessages(Object memoryId) {
			String key = key(memoryId);
			String json = redisTemplate.opsForValue().get(key);
			if (json == null || json.isBlank()) {
				return List.of();
			}
			return ChatMessageDeserializer.messagesFromJson(json);
		}

		@Override
		public void updateMessages(Object memoryId, List<ChatMessage> messages) {
			String key = key(memoryId);
			String json = ChatMessageSerializer.messagesToJson(messages);
			redisTemplate.opsForValue().set(key, json, MEMORY_TTL_HOURS, TimeUnit.HOURS);
		}

		@Override
		public void deleteMessages(Object memoryId) {
			redisTemplate.delete(key(memoryId));
		}

		private String key(Object memoryId) {
			return "chat:memory:" + memoryId;
		}
	}
}
