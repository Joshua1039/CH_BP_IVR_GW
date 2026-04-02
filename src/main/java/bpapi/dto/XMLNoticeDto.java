package bpapi.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class XMLNoticeDto extends IVRRequestDto {
    
    private String dnis;			// input

	private String playYN;			// output	공지사항 플레이 여부
    private String noticeAction;	// output	IVR 종료여부(전화종료: Y, 계속전화: N)
    private String contents;    	// output	내용
    
    // 기본 생성자 추가 (필수)
    public XMLNoticeDto() {}

    public XMLNoticeDto(HeaderDto header) {
    	this.header = header;
    }

    // Getter & Setter
    public HeaderDto getHeader() { return header; }
    public void setHeader(HeaderDto header) { this.header = header; }
    
    public String getPlayYN() {
		return playYN;
	}

	public void setPlayYN(String playYN) {
		this.playYN = playYN;
	}

	public String getDnis() {
		return dnis;
	}

	public void setDnis(String dnis) {
		this.dnis = dnis;
	}

	public String getNoticeAction() {
		return noticeAction;
	}

	public void setNoticeAction(String noticeAction) {
		this.noticeAction = noticeAction;
	}

	public String getContents() {
		return contents;
	}

	public void setContents(String contents) {
		this.contents = contents;
	}


	@Override
	public String toJson() {
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("dnis", dnis);
    	obj.addProperty("playYN", playYN);
    	obj.addProperty("noticeAction", noticeAction);
    	obj.addProperty("contents", contents);
    	return gson.toJson(obj);
	}


}
