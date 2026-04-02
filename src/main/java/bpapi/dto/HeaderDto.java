package bpapi.dto;

public class HeaderDto {
    private String ani;				// input
    private String dnis;			// input
    private String ucid;			// input
    private String serviceCode;		// input

	private String resultCode;		// output
    private String resultMessage;	// output

    // Getter & Setter
    public String getAni() { return ani; }
    public void setAni(String ani) { this.ani = ani; }

    public String getDnis() { return dnis; }
    public void setDnis(String dnis) { this.dnis = dnis; }

    public String getUcid() { return ucid; }
    public void setUcid(String ucid) { this.ucid = ucid; }
	public String getResultCode() {
		return resultCode;
	}
	public void setResultCode(String resultCode) {
		this.resultCode = resultCode;
	}
	public String getResultMessage() {
		return resultMessage;
	}
	public void setResultMessage(String resultMessage) {
		this.resultMessage = resultMessage;
	}
	
    public String getServiceCode() {
		return serviceCode;
	}
	public void setServiceCode(String serviceCode) {
		this.serviceCode = serviceCode;
	}
	
	@Override
	public String toString() {
		return ani + ":" + dnis + ":" + ucid + ":" + serviceCode;
	}
}
