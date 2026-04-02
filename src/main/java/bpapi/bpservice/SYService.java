package bpapi.bpservice;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import bpapi.defaultset.IVRDefault;
import bpapi.dto.HeaderDto;
import bpapi.dto.SocketDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.symci.ArsBpPacket;
import bpapi.symci.ArsBpPacketLayout;
import bpapi.symci.ArsBpPacketLayoutDeserializer;
import bpapi.symci.MCIServerInfo;
import bpapi.symci.MultiRowElement;
import bpapi.symci.NODEJSServerInfo;
import bpapi.symci.PacketHeaderLayout;
import bpapi.symci.PacketHeaderLayoutDeserializer;
import bpapi.symci.SingleRowElement;
import bpapi.symci.StockPacket;
import bpapi.symci.neo.NeoPacketLayout;
import bpapi.symci.neo.NeoPacketLayoutDeserializer;
import bpapi.symci.neo.NeoPacketRequest;
import bpapi.symci.neo.NeoPacketResponse;
import bpapi.util.BPutil;
import bpapi.util.HttpRequestSender;
import bpapi.util.HttpResult;
import bpapi.util.XMLHandler;

 
@Service
public class SYService {
	
	public static final String JSON_ENCODING = "euc-kr";
	public static final String QRY_ENCODING = "utf-8";
	
	public SocketDto sendArsBp(SocketDto socketDto) {
		
		try{
		
			return sendArsBp(socketDto, getMCIServerInfo());
			
		}catch(Exception e) {
			
			IVRLog.error(IVRSessionManager.getSession(socketDto.getHeader()), getClass(), "통신에러 : " + e.toString(), e);
			socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.EXCEPTION_ERROR));
			return socketDto;
		}
	}

	public static Map<String, Object> convertMap(Map<String, Object> data) throws UnsupportedEncodingException{
		
		Map<String, Object> result = new HashMap<>();

		Set<Entry<String, Object>> entrySet = data.entrySet();
		
		for(Entry<String, Object> entry : entrySet) {
			
			result.put(entry.getKey(), entry.getValue());
//			result.put(entry.getKey(), URLDecoder.decode(entry.getValue(), "UTF-8"));
//			if(entry.getKey().equals("4")) {
//				String value = (String) result.get("4");
//				LogService.info(log, "4[" + value + "]" + value.length());
//				
//				for(int i = 0; i < value.length(); i++) {
//					LogService.info(log, i + "):" + (int)value.charAt(i)); 
//				}
//			}
		}

		return result;
	}
	
	
	public SocketDto sendArsBp(SocketDto socketDto, MCIServerInfo info) {
		
		IVRSession session = IVRSessionManager.getSession(socketDto.getHeader());
		Document ivrConfig = session.getIVRConfig();

		try {
			
			Map<String, Object> reqBody = socketDto.getRequestBody();
			
			IVRLog.log(session, getClass(), "REQ:" + socketDto.toJson());
			
			String packetID = reqBody.get("packetID").toString();
			
			
			String targetSystem;
			
			if(null!=reqBody.get("targetSystem")&&!("").equals(reqBody.get("targetSystem"))) {
				targetSystem =  reqBody.get("targetSystem").toString();
			}else {
				targetSystem = "9";
			}
						
			String layoutHeaderJson = BPutil.loadPacketJson("header", JSON_ENCODING);
			String layoutJson = BPutil.loadPacketJson( packetID, JSON_ENCODING);
			
			Gson gson = new GsonBuilder()
					.registerTypeAdapter(PacketHeaderLayout.class, new PacketHeaderLayoutDeserializer())
					.registerTypeAdapter(ArsBpPacketLayout.class, new ArsBpPacketLayoutDeserializer())
					.create();
			
			PacketHeaderLayout headerLayout = gson.fromJson(layoutHeaderJson, PacketHeaderLayout.class);
			ArsBpPacketLayout layout = gson.fromJson(layoutJson, ArsBpPacketLayout.class);

			layout.header = headerLayout.layout;

			ArsBpPacket request = null;
			
			if(reqBody.get("nextKey") == null || Boolean.parseBoolean(reqBody.get("nextKey").toString()) == false) {
				request = new ArsBpPacket(packetID, false, layout.header, layout.request,targetSystem);
			}else {
				IVRLog.log(session, getClass(), "NEXTKEY TRUE CASE... :" + layout.loopRequest);
				request = new ArsBpPacket(packetID, true, layout.header, layout.loopRequest,targetSystem);
			}
			
			request.setValues(reqBody);
			
			try {

				ArsBpPacket response = ArsBpPacket.sendPacket(socketDto.getHeader(), info, request, layout, 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/CONNTIMEOUT", IVRDefault.MCI_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/READTIMEOUT", IVRDefault.MCI_READTIMEOUT));

				if(response.hasDataLoop() == false) {
					
					SingleRowElement singleRow = (SingleRowElement) response.body;
					socketDto.setResponseHeader(response.header.getValues());
					socketDto.setResponseBody(singleRow.getValues());
					
				}else {
					
					MultiRowElement multiRow = (MultiRowElement) response.body;
					socketDto.setResponseHeader(response.header.getValues());
					socketDto.setResponseBody(multiRow.getValues());
				}
				
				// in case of MCI error, only header is transferred. body length is zero.
				if(response.header.getBodyLength() == 0) {
					IVRLog.log(getClass(), "SET -1 " + response.header.getBodyLength());
					socketDto.setRet(-1);
				}
				
				socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.SUCCESS));
				
				return socketDto;
				
			}catch(IOException ex) {
	
				IVRLog.error(session, getClass(), "통신에러 -2 : " + ex.toString(), ex);
				increaseMCIServerIndex();
				socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.ERR_RECV_PACKET));
				socketDto.setRet(-2);
				return socketDto;
			}
			
		}catch(Exception e) {
			
			IVRLog.error(session, getClass(), "통신에러 -3 : " + e.toString(), e);
			socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.EXCEPTION_ERROR));
			socketDto.setRet(-3);
			return socketDto;
			
		}finally {
			
			IVRLog.log(session, getClass(), "RES:" + socketDto.toJson());
		}
	}
	
	public SocketDto sendSISE(SocketDto socketDto) {
		try{
			
			return sendSISE(socketDto, getMCIServerInfo());
			
		}catch(Exception e) {
			
			IVRLog.error(IVRSessionManager.getSession(socketDto.getHeader()), getClass(), e.toString(), e);
			socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.EXCEPTION_ERROR));
			return socketDto;
		}
	}
	
	public SocketDto sendSISE(SocketDto socketDto, MCIServerInfo info) {
		
		IVRSession session = IVRSessionManager.getSession(socketDto.getHeader());
		Document ivrConfig = session.getIVRConfig();
		
		try {
			
			Map<String, Object> reqBody = socketDto.getRequestBody();
			
			IVRLog.log(session, getClass(), "REQ:" + socketDto.toJson());
			
			String packetID = reqBody.get("packetID").toString();
			String stockCodes = reqBody.get("stockCodes").toString();
			
			String layoutJson = BPutil.loadPacketJson("header", JSON_ENCODING);
			
			Gson gson = new GsonBuilder()
					.registerTypeAdapter(PacketHeaderLayout.class, new PacketHeaderLayoutDeserializer())
					.create();
			
			PacketHeaderLayout layout = gson.fromJson(layoutJson, PacketHeaderLayout.class);
			
			StockPacket request = new StockPacket(packetID, layout.layout, (stockCodes == null ? "" : stockCodes), ivrConfig);
			
			try {

				StockPacket response = StockPacket.sendPacket(socketDto.getHeader(), info, request, layout, 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/CONNTIMEOUT", IVRDefault.MCI_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/READTIMEOUT", IVRDefault.MCI_READTIMEOUT));
				socketDto.setResponseHeader(response.header.getValues());
				socketDto.setResponseBody(response.getValues());
				
				// in case of MCI error, only header is transferred. body length is zero.
				if(response.header.getBodyLength() == 0) {
					socketDto.setRet(-1);
				}
				
				return socketDto;
				
			}catch(Exception ex) {
	
				IVRLog.error(session, getClass(), ex.toString(), ex);
				increaseMCIServerIndex();
				socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.ERR_RECV_PACKET));
				socketDto.setRet(-2);
				return socketDto;
			}
			
		}catch(Exception e) {
			
			IVRLog.error(session, getClass(), e.toString(), e);
			socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.EXCEPTION_ERROR));
			socketDto.setRet(-3);
			return socketDto;
			
		}finally {
			
			IVRLog.log(session, getClass(), "RES:" + socketDto.toJson());
		}
	}
	
	public SocketDto sendNodeJs(SocketDto socketDto) {
		
		try{
		
			IVRSession session = IVRSessionManager.getSession(socketDto.getHeader());
			return sendNodeJs(socketDto, getNodeJSServerInfo());
			
		}catch(Exception e) {
			
			IVRLog.error(IVRSessionManager.getSession(socketDto.getHeader()), getClass(), "통신에러 : " + e.toString(), e);
			socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.EXCEPTION_ERROR));
			return socketDto;
		}
	}
	
	public SocketDto sendNodeJs(SocketDto socketDto, NODEJSServerInfo info) {
		
		IVRSession session = IVRSessionManager.getSession(socketDto.getHeader());
		Document ivrConfig = session.getIVRConfig();

		try {
			
			Map<String, Object> reqBody = socketDto.getRequestBody();
			
			IVRLog.log(session, getClass(), "REQ:" + socketDto.toJson());
			
			String packetID = reqBody.get("packetID").toString();
			boolean nextBlock = (reqBody.get("nextBlock") == null ? false : Boolean.parseBoolean(reqBody.get("nextBlock").toString()));
			
			String layoutJson = BPutil.loadPacketQry(packetID, QRY_ENCODING);
			
			Gson gson = new GsonBuilder()
					.registerTypeAdapter(NeoPacketLayout.class, new NeoPacketLayoutDeserializer())
					.create();
			
			NeoPacketLayout layout = gson.fromJson(layoutJson, NeoPacketLayout.class);

			NeoPacketRequest request = new NeoPacketRequest(packetID, layout, nextBlock);
			request.setValues(reqBody);
			
			try {	
				// "http://172.26.14.131:7795/query"
				NeoPacketResponse response = NeoPacketRequest.sendPacket(socketDto.getHeader(), info, request, layout, 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/CONNTIMEOUT", IVRDefault.MCI_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/READTIMEOUT", IVRDefault.MCI_READTIMEOUT));
								
				if(response.errorData.errFlag.equals("0") == false) {
					IVRLog.log(session, getClass(), "errFlag 가 0이 아님, errFlag : " + response.errorData.errFlag);
					// SocketDto에서 ret값을 errorData.errFlag로 세팅해주고있음
//					socketDto.setRet(-1);
				}
				
				socketDto.setNeoResponseBody(response);
				socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.SUCCESS));

				return socketDto;
				
			}catch(Exception ex) {
	
				IVRLog.error(session, getClass(), "통신에러 -2 : " + ex.toString(), ex);
				increaseNODEJSServerIndex();
				socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.ERR_RECV_PACKET));
				socketDto.setRet(-2);
				return socketDto;
			}
			
		}catch(Exception e) {
			
			IVRLog.error(session, getClass(), "통신에러 -3 : " + e.toString(), e);
			socketDto.setHeader(BPutil.headerSet(socketDto.getHeader(), errorCode.EXCEPTION_ERROR));
			socketDto.setRet(-3);
			return socketDto;
			
		}finally {
			
			IVRLog.log(session, getClass(), "RES:" + socketDto.toJson());
		}
	}
	
	public JsonObject sendNodeJsRaw(HeaderDto header, JsonObject req) {
		
		IVRSession session = IVRSessionManager.getSession(header);
		Document ivrConfig = session.getIVRConfig();
		
		Gson gson = new GsonBuilder().create();

		try {
			
			IVRLog.log(session, getClass(), "REQ:" + req);
			
			URI uri = new URI(XMLHandler.getXmlStr(ivrConfig, "//NODEJS_URL", IVRDefault.NODE_URL));
			String json = gson.toJson(req);
			
			HttpPost post = new HttpPost(uri);
			post.addHeader("Content-Type", "application/json");
			post.setEntity(new StringEntity(gson.toJson(req), "utf-8"));

			IVRLog.log(session, NeoPacketRequest.class, "[" + uri +  "] SEND:" + json);
					
			HttpResult result = HttpRequestSender.sendHttpRequest(
						post, 
						"utf-8", 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/CONNTIMEOUT", IVRDefault.MCI_CONNTIMEOUT), 
						XMLHandler.getXmlInt(ivrConfig, "//MCI_SERVER/READTIMEOUT", IVRDefault.MCI_READTIMEOUT));

			IVRLog.log(session, NeoPacketRequest.class, "RECV:" + result.body);
			
			JsonObject resp = gson.fromJson(result.body, JsonElement.class).getAsJsonObject();
			
			/*
			 * HEADER
			 */
			JsonObject headerObj = resp.get("header").getAsJsonObject();
			
			headerObj.addProperty("ani", header.getAni());
			headerObj.addProperty("dnis", header.getDnis());
			headerObj.addProperty("ucid", header.getUcid());
			
			headerObj.addProperty("resultCode", errorCode.SUCCESS.getCode());
			headerObj.addProperty("resultMessage", errorCode.SUCCESS.getMessage());
			
			/*
			 * BODY COUNT
			 */
			JsonObject bodyObj = resp.get("body").getAsJsonObject();
			Set<Entry<String, JsonElement>> entrySet = bodyObj.entrySet();
			
			for(Entry<String, JsonElement> entry : entrySet) {
				
				if(entry.getKey().startsWith("OutBlock") && entry.getValue().isJsonArray()) {
					JsonArray arr = entry.getValue().getAsJsonArray();
					resp.addProperty(entry.getKey() + "Count", arr.size());
				}
			}
			
			/*
			 * ERROR DATA
			 */
			JsonObject errorData = resp.get("errorData").getAsJsonObject();
			
			if(errorData.get("errFlag").getAsString().equals("0") == false) {
				IVRLog.log(session, getClass(), "errFlag 가 0이 아님, errFlag : " + errorData.get("errFlag").getAsString());
				// SocketDto에서 ret값을 errorData.errFlag로 세팅해주고있음
//				resp.addProperty("ret", -1);
			}else {
				resp.addProperty("ret", "0");
			}
			
			IVRLog.log(session, getClass(), "RES:" + gson.toJson(resp));
			
			return resp;
			
		}catch(Exception ex) {
			
			IVRLog.error(session, getClass(), "통신에러 -2 : " + ex.toString(), ex);
			increaseMCIServerIndex();
			
			JsonObject headerObj = req.get("header").getAsJsonObject();
			
			headerObj.addProperty("resultCode", errorCode.ERR_RECV_PACKET.getCode());
			headerObj.addProperty("resultMessage", errorCode.ERR_RECV_PACKET.getMessage());
			
			req.addProperty("ret", -2);
			
			IVRLog.log(session, getClass(), "RES:" + gson.toJson(req));
			return req;
		}
	}
	
	/*
	 * <MCI_SERVER>
	 * 		<IP></IP>
	 *  	<PORT></PORT>
	 * </MCI_SERVER> 
	 */
	private synchronized MCIServerInfo getMCIServerInfo() throws ParserConfigurationException, SAXException, IOException {
		
		NodeList nodeList = BPutil.getNodeList(BPutil.getIvrConfig(), "//MCI_SERVER");

		int index = BPutil.getMCIServerIndex();

		Element elem = (Element) nodeList.item(index);
		
		MCIServerInfo info = new MCIServerInfo();
		info.ip = elem.getElementsByTagName("IP").item(0).getTextContent();
		info.port = Integer.parseInt(elem.getElementsByTagName("PORT").item(0).getTextContent());
		
		return info;
	}
	
	public synchronized void increaseMCIServerIndex() {
		int serverCount = 0;
		try {
			serverCount = BPutil.getNodeList(BPutil.getIvrConfig(), "//MCI_SERVER").getLength();
		}catch(Exception e) {}

		BPutil.increaseMCIServerIndex(serverCount);
	}
	
	
	
	
	/*
	 * <NODEJS_SERVER>
	 * 		<IP></IP>
	 *  	<PORT></PORT>
	 * </NODEJS_SERVER> 
	 */
	
	private synchronized NODEJSServerInfo getNodeJSServerInfo() throws ParserConfigurationException, SAXException, IOException {
		
		Document ivrConfig = BPutil.getIvrConfig();
		NodeList nodeList = BPutil.getNodeList(ivrConfig, "//NODEJS_SERVER");
		
		int index = BPutil.getNODEJSServerIndex(nodeList.getLength());
		Element elem = (Element) nodeList.item(index);
		
		NODEJSServerInfo info = new NODEJSServerInfo();
		info.scheme = elem.getElementsByTagName("SCHEME").item(0).getTextContent();
		info.ip 	= elem.getElementsByTagName("IP").item(0).getTextContent();
		info.port 	= Integer.parseInt(elem.getElementsByTagName("PORT").item(0).getTextContent());
		info.path 	= elem.getElementsByTagName("PATH").item(0).getTextContent();
		
		return info;
	}
	
	public synchronized void increaseNODEJSServerIndex() {
		int serverCount = 0;
		try {
			serverCount = BPutil.getNodeList(BPutil.getIvrConfig(), "//NODEJS_SERVER").getLength();
		}catch(Exception e) {}
		
		BPutil.increaseNODEJSServerIndex(serverCount);
	}
}
