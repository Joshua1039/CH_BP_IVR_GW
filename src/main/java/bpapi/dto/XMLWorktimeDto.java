package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class XMLWorktimeDto extends IVRRequestDto {
    
    private String dnis;			// input
    
    private String worktime;    	// output	Y : 근무시간, N : 근무시간 아님	// default : "N"
    private String holiday;			// output	휴일명						// default : ""
    
    
    // 기본 생성자 추가 (필수)
    public XMLWorktimeDto() {}

    public XMLWorktimeDto(HeaderDto header) {
    	this.header = header;
    }

    // Getter & Setter
    public HeaderDto getHeader() { return header; }
    public void setHeader(HeaderDto header) { this.header = header; }

	public String getWorktime() {
		return worktime;
	}

	public void setWorktime(String worktime) {
		this.worktime = worktime;
	}
	
	public String getHoliday() {
		return holiday;
	}

	public void setHoliday(String holiday) {
		this.holiday = holiday;
	}
	
	public String getdnis() {
		return dnis;
	}

	public void setdnis(String dnis) {
		this.dnis = dnis;
	}

	@Override
	public String toJson() {
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("dnis", dnis);
    	obj.addProperty("worktime", worktime);
    	obj.addProperty("holiday", holiday);
    	return gson.toJson(obj);
	}


}
