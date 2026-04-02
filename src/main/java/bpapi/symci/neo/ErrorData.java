package bpapi.symci.neo;

public class ErrorData {
	
	public String trName;
	public String errFlag;
	public String errMsgCode;
	public String errMainMsg;
	public String errSubMsg;
	
	@Override
	public String toString() {
		return trName + ":" + errFlag + ":" + errMsgCode + ":" + errMainMsg + ":" + errSubMsg;
	}
}
