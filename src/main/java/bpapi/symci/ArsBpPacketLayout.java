package bpapi.symci;

import java.util.List;

public class ArsBpPacketLayout {
	
	public List<PacketField> header;
	public List<PacketField> request;
	public List<PacketField> loopRequest;
	public List<PacketField> response;
	public List<PacketField> loopResponse;
}
