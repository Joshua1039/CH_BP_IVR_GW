package bpapi.log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class LogGrep {
	
	public static SimpleDateFormat REQ_TIME_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");
	public static SimpleDateFormat LOG_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
	
	public String callId;
	public String date;
	public String time;
	
	public Date logDate;
	
	public int code;
	public String message = "";
	
	public String serverIp = "";
	public String serverName = "";
	
	public String logFile = "";
	
	public List<String> grepResult = new ArrayList<>();
	
	protected LogGrep() {}
	
	public LogGrep(String callKey, String date) throws ParseException {
		
		this.callId = callKey;
		this.date = date;
		this.time = "00000000";
		
		logDate = REQ_TIME_FORMAT.parse(date + time);
	}
	
	public void setLogDate() throws ParseException {
		logDate = REQ_TIME_FORMAT.parse(date + time);
	}
	
	public String getLogTimeStr() {
		return LOG_TIME_FORMAT.format(logDate);
	}
	
	public void setResult(int code) {
		this.code = code;
	}
	
	public void setResult(int code, String message) {
		this.code = code;
		this.message = message;
	}
	
	@SuppressWarnings({ "null", "unchecked" })
	public void setGrepResult(List<String> grepResult) {
		
		if(grepResult == null && grepResult.size() == 0) {
			
			code = 404;
			message = "grep result not found.";
			this.grepResult = (List<String>) (grepResult == null ? new ArrayList<>() : grepResult);
			
		}else {
			
			code = 200;
			message = "total " + grepResult.size() + " rows found.";
			this.grepResult = grepResult;
		}
	}
	
	public String toJson() {
		return toJson(true);
	}
	
	public String toJson(boolean prettyPrinting) {
		
		GsonBuilder builder = new GsonBuilder()
				.registerTypeAdapter(LogGrep.class, new LogGrepSerializer())
				.registerTypeAdapter(LogGrep.class, new LogGrepDeserializer());
		
		if(prettyPrinting) {
			builder.setPrettyPrinting();
		}
		
		Gson gson = builder.create();
		
		return gson.toJson(this);
	}
	
	public static LogGrep fromJson(String json) {
		
		GsonBuilder builder = new GsonBuilder()
				.registerTypeAdapter(LogGrep.class, new LogGrepSerializer())
				.registerTypeAdapter(LogGrep.class, new LogGrepDeserializer());
		
		Gson gson = builder.create();
		
		return gson.fromJson(json, LogGrep.class);
	}

	public void setServerInfo(String localIp, String serverName) {
		this.serverIp = localIp;
		this.serverName = serverName;
	}

}
