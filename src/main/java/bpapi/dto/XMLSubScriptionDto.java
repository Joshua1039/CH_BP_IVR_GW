package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class XMLSubScriptionDto extends IVRRequestDto {
    
    private String dnis;			// input
    
    private String subScriptionYN;  // output	Y : 사용 , N : 사용안함	// default : "N"
    private String subscriptionCd;	// 이벤트코드						// default : ""
    
    
    // 기본 생성자 추가 (필수)
    public XMLSubScriptionDto() {}

    public XMLSubScriptionDto(HeaderDto header) {
    	this.header = header;
    }

    // Getter & Setter
    public HeaderDto getHeader() { return header; }
    public void setHeader(HeaderDto header) { this.header = header; }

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
    	obj.addProperty("subScriptionYN", subScriptionYN);
    	obj.addProperty("subscriptionCd", subscriptionCd);
    	return gson.toJson(obj);
	}

	public String getSubscriptionCd() {
		return subscriptionCd;
	}

	public void setSubscriptionCd(String subscriptionCd) {
		this.subscriptionCd = subscriptionCd;
	}

	public String getSubScriptionYN() {
		return subScriptionYN;
	}

	public void setSubScriptionYN(String subScriptionYN) {
		this.subScriptionYN = subScriptionYN;
	}


}
