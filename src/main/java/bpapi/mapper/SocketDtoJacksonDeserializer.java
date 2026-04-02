package bpapi.mapper;

import java.io.IOException;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import bpapi.dto.SocketDto;

public class SocketDtoJacksonDeserializer extends JsonDeserializer<SocketDto>{

	@Override
	public SocketDto deserialize(JsonParser parser, DeserializationContext ctxt) throws IOException, JacksonException {

		
		
		return null;
	}
}
