package bpapi.log;

import java.lang.reflect.Type;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class LogGrepDeserializer implements JsonDeserializer<LogGrep>{
	
	public LogGrep deserialize(JsonElement rootElem, Type type, JsonDeserializationContext context) throws JsonParseException {
		
		LogGrep logGrep = new LogGrep();
		
		JsonObject root = rootElem.getAsJsonObject();
		
		Set<Entry<String, JsonElement>> entrySet = root.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {
			
			if(entry.getKey().equals("request")) {
				
				JsonObject request = entry.getValue().getAsJsonObject();
				root.add("request", request);
				
				logGrep.callId = getAsString(request.get("callid"));
				logGrep.date = getAsString(request.get("date"));
				logGrep.time = getAsString(request.get("time"));
				
			}else if(entry.getKey().equals("response")) {
				
				JsonObject response = entry.getValue().getAsJsonObject();
				root.add("response", response);
				
				logGrep.code = getAsInt(response.get("code"));
				logGrep.message = getAsString(response.get("message"));
				
				logGrep.serverIp = getAsString(response.get("server_ip"));
				logGrep.serverName = getAsString(response.get("server_name"));
				
				logGrep.logFile = getAsString(response.get("log_file"));
				
				JsonElement listElem = response.get("grep_result");
				
				if(listElem != null) {
					
					JsonArray arr = listElem.getAsJsonArray();
					
					Iterator<JsonElement> iter = arr.iterator();
					
					while(iter.hasNext()) {
						logGrep.grepResult.add(iter.next().getAsString());
					}
				}
			}
		}
		
		return logGrep;
	}
	
	private String getAsString(JsonElement elem) {
		
		if(elem == null) return "";
		else return elem.getAsString();
	}
	
	private int getAsInt(JsonElement elem) {
		
		if(elem == null) return 0;
		else return elem.getAsInt();
	}
}
