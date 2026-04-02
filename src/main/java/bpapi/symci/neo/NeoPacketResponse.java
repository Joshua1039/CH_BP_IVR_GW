package bpapi.symci.neo;

import java.util.ArrayList;
import java.util.List;

public class NeoPacketResponse {

	public String packetCode;
	public NeoPacketLayout layout;
	
	public List<BlockValue> outValues = new ArrayList<>();

	public ErrorData errorData;
	
	protected NeoPacketResponse() {}
	
	public NeoPacketResponse(String packetCode, NeoPacketLayout layout) {
		this.packetCode = packetCode;
		this.layout = layout;
	}
	
	@Override
	public String toString() {
		return packetCode + ":" + outValues + ":" + errorData;
	}
}
