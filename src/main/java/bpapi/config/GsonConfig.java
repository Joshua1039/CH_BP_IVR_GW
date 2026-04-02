package bpapi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import bpapi.dto.SocketDto;
import bpapi.mapper.SocketDtoDeserializer;
import bpapi.mapper.SocketDtoSerializer;

public class GsonConfig {

	public static Gson gson() {
		return new GsonBuilder()
				.registerTypeAdapter(SocketDto.class, new SocketDtoSerializer())
				.registerTypeAdapter(SocketDto.class, new SocketDtoDeserializer())
				.create();
	}
}
