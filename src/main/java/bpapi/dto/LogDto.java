package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class LogDto extends IVRRequestDto {
	
	private String depth;
	private String logType;
	private String log;
	
	public LogDto() {}
	
    public LogDto(HeaderDto header) {
    	this.header = header;
    }

	public String getDepth() {
		return depth;
	}

	public void setDepth(String depth) {
		this.depth = depth;
	}

	public String getLogType() {
		return logType;
	}

	public void setLogType(String logType) {
		this.logType = logType;
	}

	public String getLog() {
		return log;
	}

	public void setLog(String log) {
		this.log = log;
	}

	@Override
	public String toJson() {
		
		Gson gson = new GsonBuilder().create();
		
		JsonObject obj = new JsonObject();
		obj.add("header", gson.toJsonTree(header));
		obj.addProperty("depth", depth);
		obj.addProperty("logType", logType);
		obj.addProperty("log", log);
		return gson.toJson(obj);
	}
}