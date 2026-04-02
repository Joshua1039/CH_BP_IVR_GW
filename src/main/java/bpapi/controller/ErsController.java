package bpapi.controller;

import java.io.File;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.net.InetAddress;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.annotation.JsonRawValue;
import bpapi.bpservice.ErsService;
import bpapi.common.XMLDataStore;
import bpapi.defaultset.IVRDefault;
import bpapi.dto.ErsDto;
import bpapi.ex_xml.DB_XML;
import bpapi.log.IVRLog;
import bpapi.log.LogGrep;
import bpapi.util.BPutil;
import bpapi.util.XMLHandler;

@RestController
@RequestMapping("/ivrbridge")
@ResponseBody 

/*
10.0.6.238:7080/ers
{
    "header": {
        "ucid": "123456789",
        "dnis": "69000",
        "ani": "01088300684"
    },
    "sysname": "IVR01", // IVRLOG 파일을 생성 하기 위한 값, 없으면 IVR99 로 생성
	"starttime": "{{now}}" // 콜 시작 시간, 필수
    "ersid": "svc", // ers 타입, 필수
	"sysno": "4444",//ers 와 정의 된 값
    "type": "4", // ers 와 정 의된 값 
    "chno": "1", // ers 와 정의 된 값
    "event": "CONN", //ers 와 정의 된 값 (evt 전문 발송시)
    "svc-userdata1": "SVC전문 테스트 데이터",
	"servicecodeseq": "2", // svc 전문 발송시 필요
    "call-userdata1": "CALL전문 테스트 데이터"

	//svc-userdata 혹은 call-userdata 는 1~10까지 셋팅 가능하며, 값이 없으면 ers에 공백("")으로 보낸다.
}


10.0.6.238:7080/ers/svc 로 호출하고 "ersid": "svc" 빼도 됨.
10.0.6.238:7080/ers/evt 로 호출하고 "ersid": "evt" 빼도 됨.
10.0.6.238:7080/ers/call 로 호출하고 "ersid": "call" 빼도 됨.
*/

public class ErsController {
	
	public static final String ERS_ENCODING = "UTF-8";
	
    public ErsController() {
    }
	
	@PostMapping("/evt")
	public ResponseEntity<String> sendErsEvt(@RequestBody ErsDto ersDto) {
		return ErsService.sendEvt(ersDto);
	}

	@PostMapping("/svc")
	public ResponseEntity<String> sendErsSvc(@RequestBody ErsDto ersDto) {
		return ErsService.sendSvc(ersDto);
	}
	
	@PostMapping("/call")
	public ResponseEntity<String> sendErsCall(@RequestBody ErsDto ersDto) {
		return ErsService.sendCall(ersDto);
	}
	
	@GetMapping("/cfgupt")
	public ResponseEntity<String> updateConfig(@RequestParam(required = false) String type) {		

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);
		
		try {
			Document ivrConfig = BPutil.getIvrConfig();
			
			if(type == null || type.trim().length() == 0) {
				
				String expression = String.format("/IVRCONFIG/DB_XML"); // 규격 세팅
				
				NodeList result = BPutil.readXMLAsNodeList(ivrConfig, expression);
				if (result != null) {
					for(int i = 0 ; i < result.getLength() ; i++) {
						Element element = (Element) result.item(i);
						type = element.getAttribute("NAME");
						
						String configFile = type;
						
						Element exXMLElem = (Element) XMLHandler.getSingleNode(ivrConfig, "//DB_XML[@NAME='" + configFile + "']");
						
						DB_XML dbXML = new DB_XML(exXMLElem);
						
						Document exXML = dbXML.generateXML();
						
						dbXML.writeXML();
						
						XMLDataStore.updateData(type.replaceAll("\\.xml$", ""), exXML);
						printXML(exXML);
					}				
				}else {
					IVRLog.error(ErsController.class, "[ERROR][Exception][updateConfig] IVRCONFIG 에 DB_XML 이 존재하지 않습니다. 심각한 에러");
				}
				return new ResponseEntity<>("OK", headers, HttpStatus.OK);
				
			}else {
				
				 if(type.equals("HOLIDAY")) {
					 type = "HOLIDAYS";
	     		}
	        	 
	            String configFile = type + ".xml";
	            
	            Element exXMLElem = (Element) XMLHandler.getSingleNode(ivrConfig, "//DB_XML[@NAME='" + configFile + "']");
	            
	            DB_XML dbXML = new DB_XML(exXMLElem);
	            
	            Document exXML = dbXML.generateXML();
	            
	            dbXML.writeXML();
	            
	            XMLDataStore.updateData(type, exXML);
	            
	            printXML(exXML);
				
				return new ResponseEntity<>("OK", headers, HttpStatus.OK);
			}
		}catch(Exception e) {
			IVRLog.error(getClass(), "cannot make external xml : " , e);
			return new ResponseEntity<>("CANNOT MAKE EXTERNAL XML : " + e.toString(), headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	private void printXML(Document doc) {
		
		try {
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.setOutputProperty(OutputKeys.METHOD, "xml");
			transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
			
			StringWriter stringWriter = new StringWriter();
			transformer.transform(new DOMSource(doc), new StreamResult(stringWriter));
			
			IVRLog.log(getClass(), stringWriter.toString());
			
		}catch(Exception e) {
			IVRLog.error(getClass(), e.toString(), e);
		}
	}

	@GetMapping("/edown")
	public void download(@RequestParam String date, @RequestParam String part, HttpServletResponse response) {

		if (date == null || date.trim().length() != 8) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "date must be specified.");
		}

		if (part == null || part.trim().length() == 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "part must be specified.");
		}

		try {

			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
			Date logDate = dateFormat.parse(date);

			Calendar cal = Calendar.getInstance();
			cal.setTime(logDate);

			int year = cal.get(Calendar.YEAR);
			int month = cal.get(Calendar.MONTH) + 1;

			Document ivrConfig = BPutil.getIvrConfig();
			String localIP = InetAddress.getLocalHost().getHostAddress();

			String sysNum = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + localIP + "']/NUM", IVRDefault.IVR_SERVER_NUM);

			File logDir = new File(
					XMLHandler.getXmlStr(ivrConfig, "//ERS/PATH", IVRDefault.ERS_LOG_PATH));
			File logFile = new File(logDir, year + String.format("%02d", month) + File.separator + "IVR" + part + "_"
					+ sysNum + "_" + date + ".log");

			if (logFile.exists() == false) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, logFile.getAbsolutePath() + " not found.");
			}

			response.setStatus(200);

			try (FileInputStream in = new FileInputStream(logFile);
					ServletOutputStream out = response.getOutputStream()) {

				response.setContentType("text/plain;charset=utf-8");
				response.setContentLength((int) logFile.length());

				response.setHeader("Content-disposition", "attachment; filename=" + logFile.getName());

				byte[] buffer = new byte[4090];
				int readLen;

				while ((readLen = in.read(buffer)) != -1) {

					out.write(buffer, 0, readLen);
					out.flush();
				}
			}

		}catch(ResponseStatusException e) {
			throw e;
		}catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
		}
	}
	
	
	
	
	@GetMapping(value="/lgrep", produces=MediaType.APPLICATION_JSON_VALUE)
    @JsonRawValue
	public String grep(@RequestParam String callid, @RequestParam String date, HttpServletResponse response) {
		
		try {
			
			LogGrep grep = new LogGrep(callid, date);
			
			Document ivrConfig = BPutil.getIvrConfig();
			String localIP = InetAddress.getLocalHost().getHostAddress();
			String serverName = BPutil.readXML(ivrConfig, "//IVRSERVER[@IP='" + localIP + "']/NAME");
			
			grep.setServerInfo(localIP, serverName);			
			
			if(callid == null || callid.trim().length() == 0) {
				grep.code = 400;
				grep.message = "callid must be specified.";
				
				return grep.toJson();
			}
			
			String logDir = XMLHandler.getXmlStr(ivrConfig, "//LOG/PATH", IVRDefault.IVR_LOG_PATH);
			
			grepLog(logDir, grep);
			
			return grep.toJson();
				
		}catch(ParseException e) {
			
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid date time format.");
	
		}catch(ParserConfigurationException | SAXException | IOException e) {
			
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "cannot load IVRCONFIG.xml");
			
		}
	}
	
	private void grepLog(String logDir, LogGrep grep) throws ParseException, IOException {
		
		String fullPath = getLogFullPath(logDir, grep.serverName, grep.date, grep.time, getToday());
		File logFile = new File(fullPath);
		
		if(logFile.exists() == false) {
		
			grep.setResult(404, "log file[" + fullPath + "] not found.");
		
		}else {
			
			grep.logFile = logFile.getName();
			
			try(FileInputStream in = new FileInputStream(logFile)){
				grep.setGrepResult(grepStream(in, grep, "UTF-8"));
			}
		}
	}
	
	private List<String> grepStream(InputStream in, LogGrep grep, String encoding) throws IOException {
		
		String logTime = grep.getLogTimeStr();
		
		List<String> result = new ArrayList<>();
		
		byte[] buffer = new byte[8192];
		StringBuilder prevLine = new StringBuilder();
		int readLen, startIndex, endIndex, tokenIndex;
		boolean grepStart = false;
		
		while((readLen = in.read(buffer)) != -1) {
			
			String contents = new String(buffer, 0, readLen, encoding);
			
			if(contents.indexOf("\n") == -1) {
				
				prevLine.append(contents);
				continue;
				
			}else {
				
				prevLine.append(contents);
				contents = prevLine.toString();
				prevLine.setLength(0);
				
				if(contents.charAt(contents.length() - 1) != '\n') {
					
					int index = findLastLineIndex(contents);
					prevLine.append(contents.substring(0, index));
				}
				
				if(grepStart == false) {
					
					endIndex = 0;
					
					while((tokenIndex = contents.indexOf(logTime, endIndex)) != -1 ) {
						
						startIndex = findTokenStartIndex(contents, tokenIndex);
						endIndex = findTokenEndIndex(contents, tokenIndex);
						
						String line = contents.substring(startIndex, endIndex);
						
						if(line.contains(grep.callId) == true) {
							grepStart = true;
							result.add(line);
						}
					}
				}else {
					
					grepCallId(result, contents, grep.callId);
				}
			}
		}
		
		if(prevLine.length() > 0) {
			
			String contents = prevLine.toString();
			
			endIndex = 0;
			
			while((tokenIndex = contents.indexOf(grep.callId, endIndex)) != -1) {
				
				startIndex = findTokenStartIndex(contents, tokenIndex);
				endIndex = findTokenEndIndex(contents, tokenIndex);
				
				String currLine = contents.substring(startIndex, endIndex);
				
				if(currLine.indexOf(logTime) != -1) {
					result.add(contents.substring(startIndex, endIndex));
				}
			}
		}
		
		return result;
	}
	
	private void grepCallId(List<String> result, String contents, String callId) {
		grepCallId(result, contents, callId, 0);
	}
	
	private void grepCallId(List<String> result, String contents, String callId, int fromIndex) {
		
		int endIndex = fromIndex;
		int tokenIndex, startIndex;
		
		while((tokenIndex = contents.indexOf(callId, endIndex)) != -1) {
			
			startIndex = findTokenStartIndex(contents, tokenIndex);
			endIndex = findTokenEndIndex(contents, tokenIndex);
			
			if(startIndex > 0 && contents.length() > endIndex + 1) {
				
				if((contents.charAt(startIndex - 1) == ' ' ||
					contents.charAt(startIndex - 1) == '\t') &&
					(contents.charAt(endIndex + 1) == ' ' ||
					contents.charAt(endIndex + 1) == '\t')) {
					System.out.println("......");
					result.add(contents.substring(startIndex, endIndex));
				}
			}
		}
	}
	
	private int findTokenStartIndex(String contents, int tokenIndex) {
		
		for(int i = tokenIndex; i >= 0; i--) {
			
			if(contents.charAt(i) == '\n') {
				return i + 1;
			}
		}
		
		return 0;
	}
	
	private int findTokenEndIndex(String contents, int tokenIndex) {
		
		int length = contents.length();
		
		for(int i = tokenIndex; i < length; i++) {
			
			if(contents.charAt(i) == '\n') {
				return i;
			}
		}
		
		return length;
	}
	
	private int findLastLineIndex(String contents) {
		
		int length = contents.length();
		
		for(int i = length - 1; i >= 0; i--) {
			
			if(contents.charAt(i) == '\n') {
				return i + 1;
			}
		}
		
		return 0;
	}
	
	private String getToday() {
		
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		return format.format(new Date());
	}
	
	private String getLogFullPath(String logDirStr, String serverName, String date, String time, String today) throws ParseException {
		
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
		
		Calendar cal = Calendar.getInstance();
		cal.setTime(format.parse(date + time));
		
		if(date.equals(today)) {
			
			File logDir = new File(logDirStr);
			
			format.applyPattern("yyyyMMdd");
			return logDir.getAbsolutePath() + File.separator + serverName + ".log";
			
		}else {
		
			int year = cal.get(Calendar.YEAR);
			
			File logDir = new File(logDirStr, String.valueOf(year));
			
			if(logDir.exists() == false) {
				logDir.mkdirs();
			}
			
			format.applyPattern("yyyyMMdd");
			return logDir.getAbsolutePath() + File.separator + serverName + "_" + format.format(cal.getTime()) + ".log";
		}
	}
}