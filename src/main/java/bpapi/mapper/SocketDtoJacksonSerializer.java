package bpapi.mapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;

import bpapi.dto.HeaderDto;
import bpapi.dto.SocketDto;

public class SocketDtoJacksonSerializer extends JsonSerializer<SocketDto>{

	@Override
	public void serialize(SocketDto dto, JsonGenerator gen, SerializerProvider serializers) throws IOException {
		
		gen.writeStartObject();
		gen.writeObjectField("header", dto.getHeader());
		gen.writeObjectField("requestHeader", dto.getRequestHeader());
		gen.writeObjectField("requestBody", dto.getRequestBody());
		
		if(dto.getResponseHeader() != null) {
			gen.writeObjectField("responseHeader", dto.getResponseHeader());
			gen.writeNumberField("ret", dto.getRet());
		}
		
		if(dto.getResponseBody() != null) {

			Map<String, Object> values = dto.getResponseBody();
			Set<Entry<String, Object>> entrySet = values.entrySet();
			
			for(Entry<String, Object> entry : entrySet) {
				gen.writeStringField(entry.getKey(), entry.getValue().toString());
			}
		}
		
		gen.writeEndObject();
	}
	
	public static void main(String[] args) throws JsonProcessingException {
		
		ObjectMapper mapper = new ObjectMapper();
		SimpleModule module = new SimpleModule();
		
		module.addSerializer(SocketDto.class, new SocketDtoJacksonSerializer());
		
		mapper.registerModule(module);
		
		SocketDto dto = new SocketDto();
		
		HeaderDto header = new HeaderDto();
		header.setAni("01068221153");
		header.setDnis("0022");
		header.setUcid("dkfajsd;fkajfdk;lsjfa;ksldf");
		
		Map<String, Object> reqHeader = new HashMap<>();
		reqHeader.put("header", "header");
		
		Map<String, Object> reqBody = new HashMap<>();
		reqBody.put("body", "body");
		
		Map<String, Object> resHeader = new HashMap<>();
		resHeader.put("0", "res");
		resHeader.put("1", "res");
		resHeader.put("2", "res");
		
		Map<String, Object> resBody = new HashMap<>();
		resBody.put("0", "body");
		resBody.put("1", "body");
		resBody.put("2", "body");
		resBody.put("3", "body");
		
		dto.setRet(-1);
		
		dto.setHeader(header);
		dto.setRequestHeader(reqHeader);
		dto.setRequestBody(reqBody);
		dto.setResponseHeader(resHeader);
		dto.setResponseBody(resBody);
		
		System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(dto));
		
	}
}
