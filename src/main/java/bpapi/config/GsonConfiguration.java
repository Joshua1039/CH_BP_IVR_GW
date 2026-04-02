package bpapi.config;

import org.springframework.boot.autoconfigure.gson.GsonBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import bpapi.dto.SocketDto;
import bpapi.mapper.SocketDtoDeserializer;
import bpapi.mapper.SocketDtoSerializer;

@Configuration
public class GsonConfiguration {

	@Bean
	public GsonBuilderCustomizer typeAdapterRegistration() {
		return builder -> builder.registerTypeAdapter(SocketDto.class, new SocketDtoSerializer())
				.registerTypeAdapter(SocketDto.class, new SocketDtoDeserializer());
	}
}
