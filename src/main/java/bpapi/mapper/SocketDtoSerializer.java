package bpapi.mapper;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.springframework.boot.jackson.JsonComponent;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import bpapi.dto.SocketDto;

@JsonComponent
public class SocketDtoSerializer implements JsonSerializer<SocketDto>{

	@Override
	public JsonElement serialize(SocketDto dto, Type typeOfSrc, JsonSerializationContext context) {

		JsonObject root = new JsonObject();
		
		root.add("header", context.serialize(dto.getHeader()));
		root.add("requestHeader", context.serialize(dto.getRequestHeader()));
		root.add("requestBody", context.serialize(dto.getRequestBody()));
		
		root.add("responseHeader", context.serialize(dto.getResponseHeader()));
		
		Map<String, Object> values = dto.getResponseBody();
		
		if(values != null) {
			Set<Entry<String, Object>> entrySet = values.entrySet();
			
			for(Entry<String, Object> entry : entrySet) {
				root.add(entry.getKey(), context.serialize(entry.getValue()));
			}
		}
		
		return root;
	}
}
