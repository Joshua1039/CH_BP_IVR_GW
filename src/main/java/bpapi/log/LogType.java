package bpapi.log;

public enum LogType {

	SYSTEM("S"), USER("U"), PACKET("P"), ERROR("E"), AUDIO("A"), CALL("C"), DTMF("D"), MENU("M"), ERS("R"), MISC("I") ;
	
	private final String acronym;
	
	private LogType(String acronym) {
		this.acronym = acronym;
	}
	
	public String getLogType() {
		return acronym;
	}
	
	@Override
	public String toString() {
		return acronym;
	}
}
