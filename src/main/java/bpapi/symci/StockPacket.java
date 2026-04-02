package bpapi.symci;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.w3c.dom.Document;

import bpapi.dto.HeaderDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.XMLHandler;

public class StockPacket {
	
	public static final char FD_GS = (char)0x1F;
	public static final char FD_FS = (char)0x1E;
	public static final char FD_IS = (char)0x7F;
	
	public static final char STX = (char)0x02;

	public static final String FID_JUSIK_SISE = "FID_JUSIK_SISE";
	public static final String FID_SIGANWHE_SISE = "FID_SIGANWHE_SISE";
	public static final String FID_ELW_SISE = "FID_ELW_SISE";
	public static final String FD_JONKMOKCODE_SEARCH = "FD_JONKMOKCODE_SEARCH";
	public static final String FD_JONKMOKCODE_SEARCH2 = "FD_JONKMOKCODE_SEARCH2";	
	public static final String FD_JONKMOKCODE_SEARCH3 = "FD_JONKMOKCODE_SEARCH3";
	public static final String FID_FOREIGN_JISU = "FID_FOREIGN_JISU";
	public static final String FID_OPTION_SISE = "FID_OPTION_SISE";
	public static final String FID_KOSPI_200 = "FID_KOSPI_200";
	public static final String FID_FUTURE_SISE = "FID_FUTURE_SISE";
	
	public PacketHeader header;
	public List<String> stockCodeList = new ArrayList<>();
	public String bodyStr;
	public byte[] bodyBytes;
	
	private Map<String, String> singleValues = new HashMap<>(); 
	private List<Map<String, String>> valueList = new ArrayList<>(); 
	
	public StockPacket(String packetCode, List<PacketField> headerFields, String stockCodeStr, Document ivrConfig) throws UnsupportedEncodingException {
		
		String STOCK_MARKET = XMLHandler.getXmlStr(ivrConfig, "//MCI_SERVER/STOCK_MARKET", "J"); 
		
		header = new PacketHeader(packetCode, headerFields);
		
		String[] splits = stockCodeStr.split("\\,");
		
		for(int i = 0; i < splits.length; i++) {
			if(splits[i].trim().length() > 0) {
				stockCodeList.add(splits[i].trim());
			}
		}
		
		if(packetCode.equals(FID_JUSIK_SISE)) {
			
			if(stockCodeList.size() == 1) {
				
				bodyStr = FD_GS + "9004" + FD_IS + "1" + FD_FS + 
				        "9100" + FD_IS + STOCK_MARKET + FD_FS + 
				        "9030" + FD_IS + stockCodeList.get(0) + FD_FS +
				        "GID"  + FD_IS + "1000" + FD_FS +
				        "403" + FD_FS + "402" + FD_FS + "804" + FD_FS + "2" + FD_FS + "5" + FD_FS + 
				        "6" + FD_FS + "13" + FD_FS + "133" + FD_FS + "197" + FD_FS + "194" + FD_FS + 
				        "4" + FD_FS + "14" + FD_FS + "66" + FD_FS + "241" + FD_FS + "560" + FD_FS + 
				        "65" + FD_FS + "242" + FD_FS + "561" + FD_FS + "17" + FD_FS + "18" + FD_FS + "19" + 
				        FD_GS;
				
			}else {

				StringBuilder jString = new StringBuilder();
				StringBuilder stockCodes = new StringBuilder(); 
				
				for(int i = 0; i < stockCodeList.size(); i++) {
					jString.append(FD_IS + STOCK_MARKET);
					stockCodes.append(FD_IS + stockCodeList.get(i));
				}
				
				bodyStr = FD_GS + 
					    "9004" + FD_IS + "1" + FD_FS + 
					    "9100" + jString.toString() + FD_FS + 
					    "9041" + stockCodes.toString() + FD_FS + 
					    "GID" + FD_IS + "1200" + FD_FS + 
					    "$00000000" + "0040" + "0" + 40 + "   " + FD_FS + 
					    "403" + FD_FS + "402" + FD_FS + "804" + FD_FS + "2" + FD_FS + "5" + FD_FS + 
					    "6" + FD_FS + "13" + FD_FS + "133" + FD_FS + "197" + FD_FS + "194" + FD_FS + 
					    "4" + FD_FS + "14" + FD_FS + "66" + FD_FS + "241" + FD_FS + "560" + FD_FS + 
					    "65" + FD_FS + "242" + FD_FS + "561" + FD_FS + "17" + FD_FS + "18" + FD_FS + "19" + 
					    FD_GS;
			}
			
		}else if(packetCode.equals(FID_SIGANWHE_SISE)) {
			
			if(stockCodeList.size() == 0) {
				
				bodyStr = FD_GS + 
			            "9004" + FD_IS + "4" + FD_FS + 
			            "9100" + FD_IS + "U" + FD_IS + "U" + FD_IS + "U" + FD_FS + 
			            "9041" + FD_IS + "0001" + FD_IS + "2001" + FD_IS + "3001" + FD_FS + 
			            "GID" + FD_IS + "1200" + FD_FS + "$00000000" + "0040" + "0" + "@   " + FD_FS + 
			            "403" + FD_FS + "402" + FD_FS + "13" + FD_FS + "133" + FD_FS + "188" + FD_FS + 
			            "197" + FD_FS + "5" + FD_FS + "6" + FD_FS + "4" + FD_FS + "14" + FD_FS + 
			            "16" + FD_FS + "137" + FD_FS + "134" + FD_FS + "138" + FD_FS + "135" + FD_FS + 
			            "136" + FD_FS + "194" + FD_FS + "406" + FD_FS + "224" + FD_FS + "225" + 
			            FD_GS;
				
			}else {
			
				bodyStr = FD_GS + 
				        "9004" + FD_IS + "3" + FD_FS + 
				        "9100" + FD_IS + STOCK_MARKET + FD_FS + 
				        "9030" + FD_IS + stockCodeList.get(0) + FD_FS +
				        "GID"  + FD_IS + "1000" + FD_FS +
				        "403" + FD_FS + "402" + FD_FS + "2" + FD_FS + "66" + FD_FS + "241" + FD_FS + 
				        "65" + FD_FS + "242" + FD_FS + "54" + FD_FS + "193" + FD_FS + "53" + FD_FS + 
				        "4" + FD_FS + "56" + FD_FS + "576" + FD_FS + "570" + FD_FS + "665" + FD_FS + 
				        "579" + FD_FS + "573" + FD_FS + "666" + FD_FS + "804" + 
				        FD_GS;
			}
			                       
		}else if(packetCode.equals(FID_ELW_SISE)) {
			
			bodyStr = FD_GS + 
		            "9004" + FD_IS + "1" + FD_FS + 
		            "9100" + FD_IS + "W" + FD_FS + 
		            "9030" + FD_IS + stockCodeList.get(0) + FD_FS +
		            "GID"  + FD_IS + "1000" + FD_FS +
		            "403" + FD_FS + "402" + FD_FS + "2" + FD_FS + "5" + FD_FS + "6" + FD_FS + 
		            "13" + FD_FS + "133" + FD_FS + "197" + FD_FS + "194" + FD_FS + "4" + FD_FS + 
		            "14" + FD_FS + "66" + FD_FS + "241" + FD_FS + "560" + FD_FS + "65" + FD_FS + 
		            "242" + FD_FS + "561" + FD_FS + "17" + FD_FS + "18" + FD_FS + "19" +
		            FD_GS;
			
		}else if(packetCode.equals(FD_JONKMOKCODE_SEARCH)) {
			
			bodyStr = FD_GS + 
					"9004" + FD_IS + "1" + FD_FS + 
					"9100" + FD_IS + STOCK_MARKET + FD_FS + 
					"9030" + FD_IS + stockCodeList.get(0) + FD_FS +
					"GID"  + FD_IS + "1000" + FD_FS +
					"403" + FD_FS +
					"2" + FD_FS +
					FD_GS; 
			
		}else if(packetCode.equals(FD_JONKMOKCODE_SEARCH2)) {
			
			 bodyStr = FD_GS + 
	            "9004" + FD_IS + "1" + FD_FS + 
	            "9100" + FD_IS + "W" + FD_FS + 
	            "9030" + FD_IS + stockCodeList.get(0) + FD_FS +
	            "GID"  + FD_IS + "1000" + FD_FS +
	            "403" + FD_FS +
	            "2" + FD_FS +
	            FD_GS;
			
		}else if(packetCode.equals(FD_JONKMOKCODE_SEARCH3)) {
			
			bodyStr = FD_GS + 
		            "9004" + FD_IS + "1" + FD_FS + 
		            "9100" + FD_IS + STOCK_MARKET + FD_FS + 
		            "9030" + FD_IS + stockCodeList.get(0) + FD_FS +
		            "GID"  + FD_IS + "1000" + FD_FS +
		            "403" + FD_FS +
		            "2" + FD_FS +
		            "435" + FD_GS;
			 
		}else if(packetCode.equals(FID_FOREIGN_JISU)) {
			
			bodyStr = FD_GS + 
			        "9002" + FD_IS + "1" + "9004" + FD_IS + "1" + FD_FS + 
			        "9100" + FD_IS + "N" + FD_IS + "N" + FD_IS + "N" + FD_IS + "N" + FD_IS + "N" + FD_FS + 
			        "9041" + FD_IS + "I0101" + FD_IS + "I0102" + FD_IS + "I0108" + FD_IS + "I0203" + FD_IS + "I0201" + FD_FS + 
			        "GID" + FD_IS + "1200" + FD_FS + 
			        "$00000000" + "0040" + "0" + "@   " + FD_FS + 
			        "67" + FD_FS + "12" + FD_FS + "5" + FD_FS + "6" + FD_FS + "2" + FD_FS + "4" + 
			        FD_GS;
			
		}else if(packetCode.equals(FID_OPTION_SISE)) {
			
			bodyStr = FD_GS + 
		            "9004" + FD_IS + "5" + FD_FS + 
		            "9100" + FD_IS + "O" + FD_FS + 
		            "9030" + FD_IS + stockCodeList.get(0) + FD_FS + 
		            "GID" + FD_IS + "1000" + FD_FS + 
		            "403" + FD_FS + "402" + FD_FS + "73" + FD_FS + "13" + FD_FS + "404" + FD_FS + 
		            "133" + FD_FS + "5" + FD_FS + "6" + FD_FS + "4" + FD_FS + "14" + FD_FS + 
		            "116" + FD_FS + "66" + FD_FS + "241" + FD_FS + "65" + FD_FS + "242" + FD_FS + 
		            "17" + FD_FS + "18" + FD_FS + "19" + 
		            FD_GS;
		
		}else if(packetCode.equals(FID_KOSPI_200)) {
			
			bodyStr = FD_GS + 
			        "9004" + FD_IS + "4" + FD_FS + 
			        "9100" + FD_IS + "U" + FD_FS + 
			        "9030" + FD_IS + "2001" + FD_FS + 
			        "GID" + FD_IS + "1000" + FD_FS +
			        "403" + FD_FS + "402" + FD_FS + "13" + FD_FS + "5" + FD_FS + "6" + FD_FS + 
			        "4" + FD_FS + "14" + FD_FS + "16" + FD_FS + "197" + FD_FS + "194" + FD_FS + 
			        "406" + FD_FS + "224" + FD_FS + "225" + 
			        FD_GS;
			
		}else if(packetCode.equals(FID_FUTURE_SISE)) {
			
			bodyStr = FD_GS + 
		            "9004" + FD_IS + "5" + FD_FS + 
		            "9100" + FD_IS + "F" + FD_FS + 
		            "9030" + FD_IS + stockCodeList.get(0) + FD_FS + 
		            "GID" + FD_IS + "1000" + FD_FS +
		            "403" + FD_FS + "402" + FD_FS + "13" + FD_FS + "404" + FD_FS + "133" + FD_FS + 
		            "197" + FD_FS + "5" + FD_FS + "6" + FD_FS + "4" + FD_FS + "14" + FD_FS + 
		            "16" + FD_FS + "116" + FD_FS + "66" + FD_FS + "241" + FD_FS + "65" + FD_FS + 
		            "242" + FD_FS + "17" + FD_FS + "18" + FD_FS + "19" + 
		            FD_GS;
			
		}else {
			throw new IllegalArgumentException("unknown packetCode[" + packetCode + "]");
		}
		
		bodyBytes = bodyStr.getBytes(PacketElement.ENCODING);
		
		header.setPacketLength(header.getFieldLength() + bodyBytes.length - 8);
	}
	
	public StockPacket(String packetCode, List<PacketField> headerFields, InputStream in) throws IOException {
		
		header = new PacketHeader(packetCode, headerFields, in);
		
		if(header.getBodyLength() == 0) {
			
			bodyStr = "";
			
		}else {
			
			bodyBytes = readBytes(in, header.getBodyLength());
			
			if(bodyBytes[0] == '$') {
			
				try(ByteArrayInputStream bin = new ByteArrayInputStream(bodyBytes)){
				
					readBytes(bin, 1); // skip $
					Map<String, String> valueMap;
					
					String value;
					
					readBytes(bin, 8); // skip 8 bytes
					int totalCount = Integer.parseInt(new String(readBytes(bin, 4)));
					
					byte[] status = readBytes(bin, 1);
					
					if(status[0] == STX) {
					
						singleValues.put("STATUS",  "Y");
						int offset = Integer.parseInt(new String(readBytes(bin, 3)));
						singleValues.put("OFFSET", String.valueOf(offset));
						
						String key = new String(readBytes(bin, offset));
						singleValues.put("KEY", key);
						
						readBytes(bin, 4);
						value = new String(bin.readAllBytes(), PacketElement.ENCODING);
												
					}else {
					
						singleValues.put("STATUS", "N");
						readBytes(bin, 4);
						value = new String(bin.readAllBytes(), PacketElement.ENCODING);
					}
					
					IVRLog.log(StockPacket.class, "VALUE[" + value + "]");
					
					String[] splits = value.split("\\" + (char)0x1d);
					
					for(int i = 0; i < splits.length; i++) {
						
						valueMap = new HashMap<>();
						String[] splits2 = splits[i].split("\\" + (char)0x1e);
					
						if(splits2 == null || splits2.length == 0) {
							
							continue;
						}
						
						int index = splits2[splits2.length - 1].indexOf((char)0x1f);
						
						if(index != -1){
							splits2[splits2.length - 1] = splits2[splits2.length - 1].substring(0, index);
						}
						
						int valueLen = 0;
						
						for(int z = 0; z < splits2.length; z++) {
							
							String v = splits2[z].trim();
							valueLen += v.length();
							
							valueMap.put(String.valueOf(z), v);
						}
							
						if(valueLen > 0) {
							
							valueList.add(valueMap);
						}
					}
				}
				
			}else {
				
				Map<String, String> valueMap = new HashMap<>();

//				StringBuilder builder = new StringBuilder("[ ");
//				
//				for(int i = 0; i < bodyBytes.length; i++) {
//					builder.append(String.format("%02X", bodyBytes[i]) + " ");
//				}
//				
//				builder.append("]");
				
//				LogService.info(log, builder.toString());
				
				String value = "";
				
				if(bodyBytes[bodyBytes.length - 1] != 0x1f) {
					value = new String(bodyBytes, PacketElement.ENCODING);
				}else {
					value = new String(bodyBytes, 0, bodyBytes.length - 1, PacketElement.ENCODING);
				}
				
				String[] splits = value.split("\\" + (char)0x1e);
				
				for(int i = 0; i < splits.length; i++) {
					
					valueMap.put(String.valueOf(i), splits[i]);
					
					
//					if(splits[i].length() == 1 && splits[i].charAt(0) < 0x20) {
//						valueMap.put(String.valueOf(i), URLEncoder.encode(splits[i], PacketElement.ENCODING));
//					}else {
//					}
				}

				valueList.add(valueMap);
			}
		}
	}
	
	public String bytesToHex(String str) throws UnsupportedEncodingException {
		
		byte[] bytes = str.getBytes(PacketElement.ENCODING);
		
		StringBuilder builder = new StringBuilder();
		
		for(int i = 0; i < bytes.length; i++) {
			builder.append(String.format("%02X", bytes[i]) + " ");
		}
		
		return builder.toString();
	}
	
	public List<String> getStockCodeList(){
		return stockCodeList;
	}
	
	private byte[] readBytes(InputStream in, int length) throws IOException {
		
		int data;
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
			
			while((data = in.read()) != -1) {
				
				out.write((byte)(data & 0x00ff));
				
				if(out.size() == length) {
					return out.toByteArray();
				}
			}
			
			throw new IOException("cannot read data length=" + length);
		}
	}
	
	public byte[] getBytes() throws IOException {
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
			
			out.write(header.getBytes());
			out.write(bodyBytes);
			
			return out.toByteArray();
		}
	}
	
	public Map<String, Object> getValues(){
		
		Map<String, Object> result = new HashMap<>();
		
		Set<Entry<String, String>> entrySet = singleValues.entrySet();
		for(Entry<String, String> entry : entrySet) {
			result.put(entry.getKey(), entry.getValue());
		}
		
		result.put("count", valueList.size());
		result.put("array", valueList);
		
		return result;
	}

	public String getPacketCode() {
		return header.getPacketCode();
	}
	
	public static StockPacket sendPacket(HeaderDto header, MCIServerInfo info, StockPacket request, PacketHeaderLayout layout, int connTimeout, int readTimeout) throws IOException {

		IVRSession session = IVRSessionManager.getSession(header);
		
		try(Socket socket = new Socket();){

			InetSocketAddress addr = new InetSocketAddress(info.ip, info.port);
			
			socket.setSoTimeout(readTimeout);
			socket.connect(addr, connTimeout);
			
			try(InputStream in = socket.getInputStream();
				OutputStream out = socket.getOutputStream();){
				
				byte[] bytes = request.getBytes();
				
				IVRLog.log(session, StockPacket.class, "SEND:" + header + " " + info.toString() + " [" + new String(bytes, "euc-kr") + "]");
				IVRLog.log(session, StockPacket.class, "BYTE LENGTH:" + bytes.length);
				
				out.write(bytes);
				out.flush();
				
				StockPacket response = new StockPacket(request.getPacketCode(), layout.layout, in);
				
				bytes = response.getBytes();
				IVRLog.log(session, StockPacket.class, "RECV:" + header + " " + info.toString() + "[" + new String(bytes, "euc-kr") + "]");

				return response;
			}
		}
	}
	
	public static void main(String[] args) {
			
		Calendar cal = Calendar.getInstance();
		// NEXT 10, 20, ....
		cal.set(Calendar.SECOND, 0);
		cal.add(Calendar.MINUTE, 10);
		
		int minus = (cal.get(Calendar.MINUTE) % 10);
		
		cal.add(Calendar.MINUTE, -minus);

		SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		System.out.println(format.format(new Date()));
		System.out.println(format.format(cal.getTime()));
	}
}
