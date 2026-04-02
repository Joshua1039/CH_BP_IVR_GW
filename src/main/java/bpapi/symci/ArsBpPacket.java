package bpapi.symci;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import bpapi.bpservice.SYService;
import bpapi.dto.HeaderDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;

public class ArsBpPacket {
	
	public PacketHeader header;
	public PacketElement body;

	public ArsBpPacket(String packetCode, List<PacketField> headerFields, List<PacketField> bodyFields,String targetSystem) {
		this(packetCode, false, headerFields, bodyFields,targetSystem);
	}
	
	public ArsBpPacket(String packetCode, boolean nextKey, List<PacketField> headerFields, List<PacketField> bodyFields,String targetSystem) {
		
		if(bodyFields == null) {
			bodyFields = new ArrayList<>();
		}
		
		header = new PacketHeader(packetCode, nextKey, headerFields, bodyFields,targetSystem);
		
		if(hasDataLoop(bodyFields) == false) {
			
			body = new SingleRowElement(bodyFields);
			header.setPacketLength(header.getFieldLength() + body.getFieldLength() - 8);
			
		}else {
			body = new MultiRowElement(bodyFields);
			header.setPacketLength(header.getFieldLength() + body.getFieldLength() - 8);
		}
	}

	// for RESPONSE
	public ArsBpPacket(String packetCode, List<PacketField> headerFields, InputStream in) throws IOException {
		
		header = new PacketHeader(packetCode, headerFields, in);
		
//		IVRLog.log(getClass(), "HEADER:" + header.valueMap + " PACKETCODE 22:" + header.valueMap.get("22"));
		
		String layoutJson = BPutil.loadPacketJson(header.getPacketCode(), SYService.JSON_ENCODING);
		
		Gson gson = new GsonBuilder()
				.registerTypeAdapter(ArsBpPacketLayout.class, new ArsBpPacketLayoutDeserializer())
				.create();
		
		ArsBpPacketLayout layout = gson.fromJson(layoutJson, ArsBpPacketLayout.class);
		
		List<PacketField> bodyFields = layout.response;
		
		if(header.getValue("66").equals("N") && layout.loopResponse != null) {
			bodyFields = layout.loopResponse;
		}
		
		if(header.getBodyLength() == 0) {
			body = new SingleRowElement(new ArrayList<PacketField>());
			return;
		}
		
		if(hasDataLoop(bodyFields)) {
			body = new MultiRowElement(bodyFields, header, in);			
		}else {
			body = new SingleRowElement(bodyFields, in);
		}
	}
	
	public String getPacketCode() {
		return header.getPacketCode();
	}
	
	public void setValues(Map<String, Object> values) {
		
		if(body instanceof SingleRowElement) {
			((SingleRowElement)body).setValues(values);
		}else {
			((MultiRowElement)body).setValues(values);
			header.setPacketLength(header.getFieldLength() + body.getFieldLength() - 8);
		}
	}
	
	public byte[] getBytes() throws IOException {
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
			
			out.write(header.getBytes());
			out.write(body.getBytes());
			
			return out.toByteArray();
		}
	}
	
	public boolean hasDataLoop() {
		return hasDataLoop(body.fieldList);
	}

	private boolean hasDataLoop(List<PacketField> bodyFields) {
		
		for(int i = 0; i < bodyFields.size(); i++) {
			PacketField field = bodyFields.get(i);
			if(field.fieldType == FieldType.S
				|| field.fieldType == FieldType.L
				|| field.fieldType == FieldType.E) {
				return true;
			}
		}
		return false;
	}

	public boolean isBodyEmpty() {
		return body.hasEmptyValues();
	}

	public static ArsBpPacket sendPacket(HeaderDto header, MCIServerInfo info, ArsBpPacket request, ArsBpPacketLayout layout, int connTimeout, int readTimeout) throws IOException {
		
		IVRSession session = IVRSessionManager.getSession(header);
		
		try(Socket socket = new Socket();){

			InetSocketAddress addr = new InetSocketAddress(info.ip, info.port);
			
			socket.setSoTimeout(readTimeout);
			socket.connect(addr, connTimeout);
			
			try(InputStream in = socket.getInputStream();
				OutputStream out = socket.getOutputStream();){
				
				byte[] bytes = request.getBytes();
				
				if(request.body instanceof MultiRowElement) {
					IVRLog.log(session, ArsBpPacket.class, "SINGLE VALUE:" + ((MultiRowElement)request.body).singleValues.toString());
					IVRLog.log(session, ArsBpPacket.class, "MULTI VALUES:" + ((MultiRowElement)request.body).valueList.toString());
				}else {
					IVRLog.log(session, ArsBpPacket.class, ((SingleRowElement)request.body).valueMap.toString());
				}
				
				IVRLog.log(session, ArsBpPacket.class, "SEND:" + header + " " + info.toString() + " [" + new String(bytes, "euc-kr") + "]");
				IVRLog.log(session, ArsBpPacket.class, "BYTE LENGTH:" + bytes.length);
				
				out.write(bytes);
				out.flush();
				
				ArsBpPacket response = new ArsBpPacket(request.getPacketCode(), layout.header, in);
				
				bytes = response.getBytes();
				IVRLog.log(session, ArsBpPacket.class, "RECV:" + header + " " + info.toString() + "[" + new String(bytes, "euc-kr") + "]");
				
				return response;
			}
		}
	}
}