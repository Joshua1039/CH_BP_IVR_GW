package bpapi.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ErsDto extends IVRRequestDto {
	
	private Map<String, String> ersData = new HashMap<>();
	
	public ErsDto(HeaderDto header) {
		this.header = header;
	}
	
	public Map<String, String> getErsData(){
		return ersData;
	}
	
	public void setErsData(Map<String, String> ersData) {
		this.ersData = ersData;
	}
	
	public String get(String name) {
		
		try {
			Object value = ersData.get(name);
			return value.toString();
		}catch(Exception e) {
			return "";
		}
	}

	public ErsDto() {}
	
	private static final List<DateTimeFormatter> FORMATS = Arrays.asList(
			DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"), 
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
			DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"), 
			DateTimeFormatter.ofPattern("yyyyMMddHHmmss"),
			DateTimeFormatter.ofPattern("yyyy/MM/dd"), 
			DateTimeFormatter.ofPattern("yyyy-MM-dd"),
			DateTimeFormatter.ofPattern("MM/dd/yyyy"), 
			DateTimeFormatter.ofPattern("yyyyMMdd")
			);

	public static String formatToYYYYMMDDHHMMSS(String dateStr) {
		// 1. ISO 8601 형식 처리 (예: 2025-02-27T08:25:50.966Z)
	    if (dateStr.contains("T")) {
	        try {
	            Instant instant = Instant.parse(dateStr);
	            return DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
	                                    .withZone(ZoneId.systemDefault())
	                                    .format(instant);
	        } catch (Exception ignored) {}
	    }

        // 2. 미리 정의한 포맷으로 변환 시도
        for (DateTimeFormatter formatter : FORMATS) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);
                return dateTime.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            } catch (Exception ignored) {}
        }
		throw new IllegalArgumentException("지원하지 않는 날짜 형식: " + dateStr);
	}

	@Override
	public String toJson() {	
		
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	
    	obj.add("header", gson.toJsonTree(header));
    	obj.add("ersData", gson.toJsonTree(ersData));
    	
    	return gson.toJson(obj);
	}
	
}