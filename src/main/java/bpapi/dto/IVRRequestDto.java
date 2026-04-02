package bpapi.dto;

public abstract class IVRRequestDto {

	protected HeaderDto header;

	public HeaderDto getHeader() {
		return header;
	}

	public void setHeader(HeaderDto header) {
		this.header = header;
	}
	
	public abstract String toJson();
}
