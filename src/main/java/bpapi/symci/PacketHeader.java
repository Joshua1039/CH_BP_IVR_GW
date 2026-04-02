package bpapi.symci;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

import bpapi.log.IVRLog;

public class PacketHeader extends SingleRowElement {

	private String packetCode;
	// exclude first 8 bytes of PacketHeader
	private int packetLength = -1;
	
	private boolean nextKey;
	
	// FOR SISE
	public PacketHeader(String packetCode, List<PacketField> fieldList) {
		
		super(fieldList);

		this.packetCode = packetCode;
		
		putValue("1", "0");
		putValue("2", "0");
		putValue("3", "0");
		putValue("4", "1");
		putValue("5", "1");
		
		putValue("8", getUUID());
		putValue("11", "030");
		putValue("12", "0");
		putValue("13", "82");
		
		putValue("14", "1");
		putValue("15", "5");
		putValue("16", "1");
		
		// packetCode 22
		byte[] bytes = packetCode.getBytes();
		putValue("22", (bytes.length > fieldList.get(22).length ? new String(bytes, 0, fieldList.get(22).length) : packetCode));

		putValue("33", "0228");
		putValue("35", "0476");
		putValue("37", "0");
		putValue("37", "0");
		
		// total length...
		putValue("39", "0");
		putValue("40", "0");
		
		putValue("41", "ARS");
		
		putValue("44", getToday());
		
		putValue("56", "0");
		putValue("57", "0");
	}
	
	
	// FOR ARSBP
	public PacketHeader(String packetCode, boolean nextKey, List<PacketField> fieldList, List<PacketField> bodyFieldList ) {
		
		super(fieldList);

		this.packetCode = packetCode;
		this.nextKey = nextKey;
		
		putValue("1", "0");
		putValue("2", "0");
		putValue("3", "0");
		putValue("4", "1");
		putValue("5", "1");
		
		putValue("8", getUUID());
		putValue("11", "030");
		putValue("12", "0");
		putValue("13", "82");
		
		// FOR SEND
		putValue("14", "9");
//		putValue("14", "M");
		
		putValue("15", "5");
		putValue("16", "0");
		
		// packetCode 22
		putValue("22", packetCode);
		putValue("33", "0228");
		
		if(nextKey == false) {
			
			putValue("34", "0000");
			IVRLog.log(getClass(), "NORMAL CASE LENGTH:" + getFieldLength() + " ::: " + 476);
			putValue("35", getPaddedNumber(476, fieldList.get(35).length)); // 476 + nextKey
			// NEXT KEY
			putValue("66", "0"); // N
			
		}else {
		
			putValue("34", "0476"); // 0476, 66=N
			
			// NEXT OFFSET
			int nextOffset = 476 + getRfieldOffset(bodyFieldList);
			IVRLog.log(getClass(), "NEXTKEY CASE LENGTH:" + nextOffset);
			putValue("35", getPaddedNumber(nextOffset, fieldList.get(35).length)); // 476 + nextKey
			// NEXT KEY
			putValue("66", "N"); // N 
		}
		
		// total length...
		putValue("39", "0");
		putValue("40", "0");
		
		putValue("41", "NARS");
		putValue("42", getLocalIpAddr());
		putValue("43", getLocalIpAddr());
		
		putValue("44", getToday());
		
		putValue("56", "0");
		putValue("57", "0");
	}
	
	
	// FOR ARSBP
		public PacketHeader(String packetCode, boolean nextKey, List<PacketField> fieldList, List<PacketField> bodyFieldList,String targetSystem ) {
			
			super(fieldList);

			this.packetCode = packetCode;
			this.nextKey = nextKey;
			
			putValue("1", "0");
			putValue("2", "0");
			putValue("3", "0");
			putValue("4", "1");
			putValue("5", "1");
			
			putValue("8", getUUID());
			putValue("11", "030");
			putValue("12", "0");
			putValue("13", "82");
			
			// FOR SEND  업무:9  마스터:M
			putValue("14", targetSystem);
			
			putValue("15", "5");
			putValue("16", "0");
			
			// packetCode 22
			putValue("22", packetCode);
			putValue("33", "0228");
			
			if(nextKey == false) {
				
				putValue("34", "0000");
				IVRLog.log(getClass(), "NORMAL CASE LENGTH:" + getFieldLength() + " ::: " + 476);
				putValue("35", getPaddedNumber(476, fieldList.get(35).length)); // 476 + nextKey
				// NEXT KEY
				putValue("66", "0"); // N
				
			}else {
			
				putValue("34", "0476"); // 0476, 66=N
				
				// NEXT OFFSET
				int nextOffset = 476 + getRfieldOffset(bodyFieldList);
				IVRLog.log(getClass(), "NEXTKEY CASE LENGTH:" + nextOffset);
				putValue("35", getPaddedNumber(nextOffset, fieldList.get(35).length)); // 476 + nextKey
				// NEXT KEY
				putValue("66", "N"); // N 
			}
			
			// total length...
			putValue("39", "0");
			putValue("40", "0");
			
			putValue("41", "NARS");
			putValue("42", getLocalIpAddr());
			putValue("43", getLocalIpAddr());
			
			putValue("44", getToday());
			
			putValue("56", "0");
			putValue("57", "0");
		}
		
	
	private int getRfieldOffset(List<PacketField> fieldList) {
		
		int offset = 0;
		
		for(int i = 0; i < fieldList.size(); i++) {
			if(fieldList.get(i).Rfield == true) {
				offset += fieldList.get(i).length;
			}
		}
		
		return offset;
	}

	public String getPacketCode() {
		return packetCode;
	}
	
	private String getUUID() {
		UUID uuid = UUID.randomUUID();
		return uuid.toString().replaceAll("\\-", "");
	}
	
	public PacketHeader(String packetCode, List<PacketField> fieldList, InputStream in) throws IOException {
		super(fieldList, in);
		this.packetCode = packetCode;
		packetLength = Integer.parseInt(valueMap.get("0").toString()) + 8;
	}

	public void setPacketLength(int packetLength) {
		this.packetLength = packetLength;
		valueMap.put("0", getPaddedNumber(packetLength, fieldList.get(0).length));
		valueMap.put("39", getPaddedNumber(packetLength, fieldList.get(39).length));
		valueMap.put("40", getPaddedNumber(packetLength, fieldList.get(40).length));
	}
	
	public int getPacketLength() {
		if(packetLength == -1) {
			throw new IllegalStateException("packet length is not set.");
		}else {
			return packetLength;
		}
	}

	public int getBodyLength() {
		if(packetLength == -1) {
			throw new IllegalStateException("packet length is not set.");
		}else {
			return packetLength - (fieldLength);
		}
	}
	
	@Override
	public byte[] getBytes() throws IOException {
		
		if(packetLength == -1) {
			throw new IllegalStateException("packet length is not set.");
		}

		return super.getBytes();
	}
}
