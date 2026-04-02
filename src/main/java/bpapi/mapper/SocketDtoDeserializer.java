package bpapi.mapper;

import java.util.List;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import bpapi.dto.HeaderDto;
import bpapi.dto.SocketDto;

public class SocketDtoDeserializer implements JsonDeserializer<SocketDto> {

	@Override
	public SocketDto deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
		
		SocketDto dto = new SocketDto();
		
		JsonObject jobj = json.getAsJsonObject();
		
		Set<Entry<String, JsonElement>> entrySet = jobj.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {
			
			if(entry.getKey().equals("header")) {
				dto.setHeader(context.deserialize(entry.getValue(), HeaderDto.class));		
			}else if(entry.getKey().equals("requestHeader")) {
				dto.setRequestHeader(context.deserialize(entry.getValue(), Map.class));
			}else if(entry.getKey().equals("requestBody")) {
				dto.setRequestBody(context.deserialize(entry.getValue(), Map.class));
			}else if(entry.getKey().equals("responseHeader")) {
				dto.setResponseHeader(context.deserialize(entry.getValue(), Map.class));
			}else if(entry.getKey().equals("ret")) {
				dto.setRet(entry.getValue().getAsInt());
			}else if(entry.getKey().equals("array")) {
				dto.putResponseBodyValue(entry.getKey(), context.deserialize(entry.getValue(), List.class));
			}else {
				dto.putResponseBodyValue(entry.getKey(), entry.getValue().getAsString());
			}
		}
		
		return dto;
	}
}
