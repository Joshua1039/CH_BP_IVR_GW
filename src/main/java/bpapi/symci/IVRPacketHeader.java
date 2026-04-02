package bpapi.symci;

public class IVRPacketHeader {
	
	public String ani;
	public String dnis;
	public String ucid;
	
	@Override
	public String toString() {
		return ani + ":" + dnis + ":" + ucid;
	}
}
