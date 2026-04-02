package bpapi.log;

import java.lang.reflect.Type;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

public class LogGrepSerializer implements JsonSerializer<LogGrep>{
	
	public JsonElement serialize(LogGrep result, Type type, JsonSerializationContext context) {
		
		JsonObject root = new JsonObject();
		
		JsonObject request = new JsonObject();
		root.add("request", request);
		
		request.addProperty("callid", result.callId);
		request.addProperty("date", result.date);
		request.addProperty("time", result.time);
		
		JsonObject response = new JsonObject();
		root.add("response", response);
		
		response.addProperty("code", result.code);
		response.addProperty("message", result.message);
		
		response.addProperty("server_ip", result.serverIp);
		response.addProperty("server_name", result.serverName);
		
		response.addProperty("log_file", result.logFile);
		
		JsonArray array = new JsonArray();
		response.add("grep_result", array);
		
		for(String str : result.grepResult) {
			array.add(str);
		}
		
		return root;
	}

}
