package bpapi.util;

import java.io.File;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.databind.ObjectMapper;

import bpapi.common.FunctionResult;
import bpapi.common.XMLDataStore;
import bpapi.dto.HeaderDto;
import bpapi.dto.TTSDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;



public class BPutil {

	private static final ObjectMapper objectMapper = new ObjectMapper();

	public static File ROOT_DIRECTORY_FILE;
	
	public static int MCI_SERVER_INDEX = 0;
	public static int NODEJS_SERVER_INDEX = 0;
	
    /**
     * 프로젝트 디렉토리 경로
     */
    public static String getRootDirectory() {
    	
    	if(ROOT_DIRECTORY_FILE == null) {
    		ROOT_DIRECTORY_FILE = Path.of(".").normalize().toFile();
    	}
    	
    	return ROOT_DIRECTORY_FILE.getAbsolutePath();
    }
	
    public synchronized static int getMCIServerIndex() {
    	return MCI_SERVER_INDEX;
    }
    

	public synchronized static int increaseMCIServerIndex(int serverCount) {
		MCI_SERVER_INDEX = (MCI_SERVER_INDEX + 1) % serverCount;
		return MCI_SERVER_INDEX;
	}
	
	
    public synchronized static int getNODEJSServerIndex(int serverCount) {
    	return NODEJS_SERVER_INDEX;
    }
    

	public synchronized static int increaseNODEJSServerIndex(int serverCount) {
		NODEJS_SERVER_INDEX = (NODEJS_SERVER_INDEX + 1) % serverCount;
		return NODEJS_SERVER_INDEX;
	}
	
	/**
	 * 현재 시간 및 날짜 가져오기
	 * @param format
	 * @return
	 */
	public static String getDate(String format) {
		Calendar cal = Calendar.getInstance();
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		return sdf.format(cal.getTime());
	}

	/**
	 * 랜덤 데이터 전달(유니크한 키를 만들기 위해 사용)
	 * @return
	 */
	public static int getRandomValue() {
		Random _random = new Random();
		int value = _random.nextInt();

		return Math.abs(value);
	}
	
	/**
	 * 바이트로 전달 받은 데이터로 파일을 생성
	 * @param filename  = 파일명(path + filename)
	 * @param src		= 파일에 쓸 데이터 
	 * @param len		= 파일에 쓸 데이터 길이
	 */
	public static void writeBytesToFile(HeaderDto headerdto, String filename, byte[] src, int len) {

		IVRSession session = IVRSessionManager.getSession(headerdto);
		
		File outputFile = null;
		FileOutputStream out = null;
		
		if (src == null) {
		    IVRLog.error(session, BPutil.class, "오류: TTS 데이터가 null입니다! 저장 불가능. filename = " + filename);
		    return;
		}

		try {
			outputFile = new File(filename);
			out = new FileOutputStream(outputFile);
			out.write(src, 0, len);
			out.close();

		} catch (IOException e) {

			IVRLog.error(session, BPutil.class, "writeByteToFile() Exception(IOException):", e);

		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException e) {
					return;
				}
			}
		}
	}
	
	
	/**
	 * 바이트로 전달 받은 데이터로 파일을 생성 (세션 필요 없는 함수)
	 * @param filename  = 파일명(path + filename)
	 * @param src		= 파일에 쓸 데이터 
	 * @param len		= 파일에 쓸 데이터 길이
	 */
	public static void writeBytesToFile(String filename, byte[] src, int len) {

		File outputFile = null;
		FileOutputStream out = null;
		
		if (src == null) {
		    IVRLog.error(BPutil.class, "오류: TTS 데이터가 null입니다! 저장 불가능. filename = " + filename);
		    return;
		}

		try {
			outputFile = new File(filename);
			out = new FileOutputStream(outputFile);
			out.write(src, 0, len);
			out.close();

		} catch (IOException e) {

			IVRLog.error(BPutil.class, "writeByteToFile() Exception(IOException):", e);

		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException e) {
					return;
				}
			}
		}
	}
	
	
		
	/**
	 * 헤더로 전달 받은 데이터에 결과값 세팅
	 * @param HeaderDto  	= header dto
	 * @param errorCode		= errorCode enum 값
	 */
	public static HeaderDto headerSet(HeaderDto headerdto, errorCode errorcode) {

		try {
			headerdto.setResultCode(errorcode.getCode());
			headerdto.setResultMessage(errorcode.getMessage());			
		}catch(Exception e) {
			// Exception log check
			headerdto.setResultCode(errorCode.EXCEPTION_ERROR.getCode());
			headerdto.setResultMessage(errorCode.EXCEPTION_ERROR.getMessage());			
		}
		
		return headerdto;
	}
	
	/**
	 * 헤더로 전달 받은 데이터에 결과값 세팅
	 * @param HeaderDto  	= header dto
	 * @param errorCode		= errorCode enum 값
	 */
	public static HeaderDto headerSet(HeaderDto headerdto, errorCode errorcode,String returnMessage) {

		try {
			headerdto.setResultCode(errorcode.getCode());
			headerdto.setResultMessage(returnMessage);	
		}catch(Exception e) {
			// Exception log check
			headerdto.setResultCode(errorCode.EXCEPTION_ERROR.getCode());
			headerdto.setResultMessage(errorCode.EXCEPTION_ERROR.getMessage());			
		}
		
		return headerdto;
	}
	
    
	
	/**
	 * 헤더로 전달 받은 데이터값 체크
	 * @param HeaderDto  	= header dto
	 */
	public static boolean headerCheck(HeaderDto headerdto) {

		boolean result = true;
		try {
			if (headerdto != null) {
				if(headerdto.getAni() == null || headerdto.getAni().trim().isEmpty()) {
					result = false;
				}
				if(headerdto.getDnis() == null || headerdto.getDnis().trim().isEmpty()) {
					result = false;
				}
				if(headerdto.getUcid() == null || headerdto.getUcid().trim().isEmpty()) {
					result = false;
				}
			}else {
				result = false;
			}
		}catch(Exception e) {
			// Exception log check
			result = false;
		}

		return result;
	}
	
	/**
	 * map 형식의 데이터를 dto 형태로 변경
	 */
	public static <T> T mapToDto(Map<String, Object> map, Class<T> dtoClass) {
		return objectMapper.convertValue(map, dtoClass);
	}

	/**
	 * dto 형식의 데이터를 map 형태로 변경
	 */
	@SuppressWarnings("unchecked")
	public static Map<String, Object> dtoToMap(Object dto) {
		return objectMapper.convertValue(dto, Map.class);
	}
	
	public synchronized static Document getIvrConfig() throws ParserConfigurationException, SAXException, IOException {
		
		File ivrConfig = new File(getRootDirectory(), "/conf/IVRCONFIG.xml");
		
		if(ivrConfig.exists() == true) {
			
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(ivrConfig);
			
			return doc;
			
		} else {
			
			throw new FileNotFoundException(ivrConfig.getAbsolutePath() + " does not exist.");			
		}
	}
	

    /**
     * @param filepath	: 파일경로 + 파일명
     * 1. XML 파일 읽고 
     * 2. 검증 함수로 파일로 검증 후	(추가 기능)
     * 3. XMLDataStore 내부 XMLData 데이터 메모리 업데이트
     */
	public static synchronized FunctionResult<Document> openXML(File xmlFile, String xmlName) { // parma : file, xmlName
		Document result = null;

        try {
            if (xmlFile.exists()) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(xmlFile);
                result = doc;
    	    	
                XMLDataStore.updateData(xmlName, doc);
            }else {
            	// file path error
            	IVRLog.error(BPutil.class, "xmlFile update error : " + xmlName);
            }
		}catch(Exception e){
			IVRLog.error(BPutil.class, "error : ", e);
		}
        return FunctionResult.success(result);
	}
	
    /**
     * @param filepath	: 파일경로 + 파일명
     * 1. XML 파일 읽고 
     * 2. 검증 함수로 파일로 검증 후	(추가 기능)
     * 3. XMLDataStore 내부 XMLData 데이터 메모리 업데이트
     */
	public static FunctionResult<Document> openXML(HeaderDto headerdto, File xmlFile, String xmlName) {
		
		IVRSession session = IVRSessionManager.getSession(headerdto);
		
		Document result = null;

        try {
            if (xmlFile.exists()) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(xmlFile);
                result = doc;
    	    	
                XMLDataStore.updateData(xmlFile.getName(), doc);
            }else {
            	// file path error
            	IVRLog.error(BPutil.class, "xmlFile update error : " + xmlName);
            }
		}catch(Exception e){
			IVRLog.error(session, BPutil.class, "error : ", e);
		}
        return FunctionResult.success(result);
	}
	
	

	
    /**
     * @param doc	: xml File
     * @param expression: 표현식
     */
	public static String readXML(Document doc, String expression) {
        String result = "";
        
        try {
        	if (doc != null) {
                // XPath 설정
                XPathFactory xPathFactory = XPathFactory.newInstance();
                XPath xPath = xPathFactory.newXPath();

                // XPath 표현식 설정
                XPathExpression xPathExpression = xPath.compile(expression);

                // XPath를 이용하여 값 추출
                String xmlData = (String) xPathExpression.evaluate(doc, XPathConstants.STRING);

                // 결과 반환
                if (xmlData != null && !xmlData.isEmpty()) {
                	result = xmlData;
                }        		
        	}else {
        		IVRLog.log(BPutil.class, "document is null ");
        	}
		}catch(Exception e){
			IVRLog.error(BPutil.class, "error : ", e);
		}
		return result;
	}
	
	
    /**
     * @param doc	: xml File
     * @param expression: 표현식
     */
	public static String readXML(HeaderDto headerdto, Document doc, String expression) {
		
		IVRSession session = IVRSessionManager.getSession(headerdto);
		
        String result = "";
        
        try {
        	if (doc != null) {
                // XPath 설정
                XPathFactory xPathFactory = XPathFactory.newInstance();
                XPath xPath = xPathFactory.newXPath();

                // XPath 표현식 설정
                XPathExpression xPathExpression = xPath.compile(expression);

                // XPath를 이용하여 값 추출
                String xmlData = (String) xPathExpression.evaluate(doc, XPathConstants.STRING);

                // 결과 반환
                if (xmlData != null && !xmlData.isEmpty()) {
                	result = xmlData;
                }        		
        	}else {
        		IVRLog.error(session, BPutil.class, "document is null");
        	}
		}catch(Exception e){
			IVRLog.error(session, BPutil.class, "error : ", e);
		}
		return result;
	}
		
    /**
     * XML파일 내부 정보를 nodeList 리턴
     */
	public static NodeList getNodeList(Document doc, String xpath) {

		try {
			XPathFactory xPathFactory = XPathFactory.newInstance();
	        XPath xPath = xPathFactory.newXPath();

	        // XPath 표현식 설정
	        XPathExpression xPathExpression;

	        xPathExpression = xPath.compile(xpath);
	        // XPath를 이용하여 값 추출
	        return (NodeList) xPathExpression.evaluate(doc, XPathConstants.NODESET);
		} catch (Exception e) {
			IVRLog.error(BPutil.class, e.toString(), e);
			return null;
		}
	}
	
	public static Element getElement(Document doc, String xpath) {
		try {
			XPathFactory xPathFactory = XPathFactory.newInstance();
	        XPath xPath = xPathFactory.newXPath();

	        // XPath 표현식 설정
	        XPathExpression xPathExpression;

	        xPathExpression = xPath.compile(xpath);
	        // XPath를 이용하여 값 추출
	        return (Element) xPathExpression.evaluate(doc, XPathConstants.NODE);
	        
		} catch (Exception e) {
			IVRLog.error(BPutil.class, e.toString(), e);
			return null;
		}
	}
	
	public static String loadPacketJson(String packetID, String encoding) throws IOException {
		
		File dir = new File(getRootDirectory(), "packets");
		File file = new File(dir, packetID + ".json");
		
		byte[] content = Files.readAllBytes(file.toPath());
		
		return new String(content, encoding);
	}
	
	public static String loadPacketQry(String packetID, String encoding) throws IOException {
		
		File dir = new File(getRootDirectory(), "packets");
		File file = new File(dir, packetID + ".qry");
		
		byte[] content = Files.readAllBytes(file.toPath());
		
		return new String(content, encoding);
	}

    /**
     * pakcet 디렉토리 내부의 패킷 정의 파일 가져오는 함수
     */
	public static String openPacket(String packetName) {
		String packetPath = getRootDirectory() + "/packet/" + packetName;
		try {
			String fileString  = new String(Files.readAllBytes(Paths.get(packetPath)));
			return fileString;
		} catch (Exception e) {
			IVRLog.error(BPutil.class, e.toString(), e);
			return "";
		}
	}
	
	
    /**
     * 문자열을 지정된 길이만큼 공백을 추가하여 오른쪽 정렬하는 메서드
     */
	public static String StrPadRight(String str, int length) {
    	if(str == null) {
        	return String.format("%-" + length + "s", "");
    	}else {
    		if (str.length() > length) {
    			IVRLog.error(BPutil.class, "Length error : " + str + " length : " + length);
    		}
        	return String.format("%-" + length + "s", str);
    	}
    }
    
    /**
     * 문자열을 지정된 길이만큼 공백을 추가하여 왼쪽 정렬하는 메서드
     */
    public static String StrPadLeft(String str, int length) {
    	if (str == null) {
        	return String.format("%" + length + "s", "");
    	}else {
    		if (str.length() > length) {
    			IVRLog.error(BPutil.class, "Length error : " + str + " length : " + length);
    		}
        	return String.format("%" + length + "s", str);    		
    	}
    }
	
    /**
     * 문자열을 지정된 길이만큼 0을 추가하여 오른쪽 정렬하는 메서드
     * 123 -> 12300000
     */
    public static String IntPadRight(String str, int length) {
    	if (str == null) {
        	return String.format("%-" + length + "s", "").replace(' ', '0');
    	}else {
    		if (str.length() > length) {
    			IVRLog.error(BPutil.class, "Length error : " + str + " length : " + length);
    		}
        	return String.format("%-" + length + "s", str).replace(' ', '0');    		
    	}
    }
    
    /**
     * 문자열을 지정된 길이만큼 0을 추가하여 왼쪽 정렬하는 메서드
     * 123 -> 00000123
     */
    public static String IntPadLeft(String str, int length) {
        if (str == null) {
            // 길이만큼 0을 채운 문자열을 반환
            return String.format("%" + length + "s", "").replace(' ', '0');
        } else {
            // 문자열이 길이가 부족한 경우, 왼쪽에 0을 추가
            if (str.length() > length) {
            	IVRLog.error(BPutil.class, "Length error : " + str + " length : " + length);
            }
            return String.format("%" + length + "s", str).replace(' ', '0');
        }
    }
    
    /**
     * @param doc	: xml Document
     * @param expression	: XPath 표현식
     * @return NodeList	: 조건에 맞는 모든 노드
     */
    public static NodeList readXMLAsNodeList(Document doc, String expression) {
    	
    	try {
    		
    		if(doc != null) {
    			
    			XPathFactory xPathFactory = XPathFactory.newInstance();
    			XPath xPath = xPathFactory.newXPath();
    			
    			XPathExpression xPathExpression = xPath.compile(expression);
    			
    			//NodeSet으로 결과 받기
    			NodeList nodeList = (NodeList) xPathExpression.evaluate(doc, XPathConstants.NODESET);
    			
    			if (nodeList != null && nodeList.getLength() > 0) {
    				
    				return nodeList;
    				
    			} else {
    				return null;
    			}
    			
    		}else {
    			
    			IVRLog.log(BPutil.class, "document is null");
    			return null;
    			
    		}
    		
    	}catch (Exception e) {
    		
    		IVRLog.error(BPutil.class, "error: " + e.toString(), e);
    		return null;
    	}
    }
    
    /**
     * 주민번호 마스킹 (13자리)
     * 901234-1****** 형식으로 변환
     */
    public static String maskResidentNumber(String residentNumber) {
        if (residentNumber == null || residentNumber.isEmpty()) {
            return residentNumber;
        }
        
        String cleaned = residentNumber.replaceAll("-", "");
        
        if (cleaned.length() != 13) {
            return residentNumber;
        }
        
        return cleaned.substring(0, 6) + "-" + cleaned.charAt(6) + "******";
    }
    
    /**
     * 사업자번호 마스킹 (10자리)
     * 1234****** 형식으로 변환 (앞 4자리만 노출)
     */
    public static String maskBusinessNumber(String businessNumber) {
        if (businessNumber == null || businessNumber.isEmpty()) {
            return businessNumber;
        }
        
        String cleaned = businessNumber.replaceAll("-", "");
        
        if (cleaned.length() != 10) {
            return businessNumber;
        }
        
        return cleaned.substring(0, 4) + "******";
    }
    
    /**
     * 후원자번호/전화번호 마스킹 (11자리)
     * 01012****** 형식으로 변환 (앞 5자리, 뒤 ****처리)
     */
    public static String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return phoneNumber;
        }
        
        String cleaned = phoneNumber.replaceAll("-", "");
        String maskingNumber ="";
        
        if (cleaned.length() == 11) {
        	maskingNumber =  cleaned.substring(0, 5) + "******";
        }else if(cleaned.length() == 7) {
        	maskingNumber =  cleaned.substring(0, 3) + "****";
        }else if(cleaned.length() == 8) {
        	maskingNumber =  cleaned.substring(0, 4) + "****";
        }else if(cleaned.length() == 9) {
        	maskingNumber =  cleaned.substring(0, 4) + "*****";
        }
		return maskingNumber;
        
       
    }
    
    /**
     * 이메일 마스킹
     * honggildong@gmail.com → h***@g****.com 형식으로 변환
     */
    public static String maskEmail(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
      //  System.out.println("input : "+input);
        
        // HTML 엔티티 디코딩
        String decoded = input.replace("&lt;", "<")
                              .replace("&gt;", ">")
                              .replace("&quot;", "\"");
        
        // say-as 태그에서 이메일만 추출
        if (decoded.contains("<say-as") && decoded.contains("</say-as>")) {
            int startTag = decoded.indexOf(">") + 1;
            int endTag = decoded.indexOf("</say-as>");
            
            String email = decoded.substring(startTag, endTag);
            
            
            return maskEmailOnly(email);
        }
        
       
        return maskEmailOnly(decoded);
    }

    private static String maskEmailOnly(String email) {
    	
    	// 1. 실제 이메일 주소만 추출 (유효한 TLD만)
    	Pattern emailPattern = Pattern.compile("([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6})(?![a-zA-Z])");
    	Matcher emailMatcher = emailPattern.matcher(email);

    	if (!emailMatcher.find()) {
    	    return email;
    	}

    	String actualEmail = emailMatcher.group(1); // heayakr@naver.com

    	// 2. 추출한 이메일 마스킹
    	Pattern pattern = Pattern.compile("^(.+)@(.+)\\.(.+)$");
    	Matcher matcher = pattern.matcher(actualEmail);

    	if (!matcher.matches()) {
    	    return email;
    	}

    	String localPart = matcher.group(1);
    	String domain = matcher.group(2);
    	String topLevel = matcher.group(3);

    	StringBuilder maskedLocal = new StringBuilder();
    	maskedLocal.append(localPart.charAt(0));
    	for (int i = 1; i < localPart.length(); i++) {
    	    maskedLocal.append("*");
    	}

    	StringBuilder maskedDomain = new StringBuilder();
    	maskedDomain.append(domain.charAt(0));
    	for (int i = 1; i < domain.length(); i++) {
    	    maskedDomain.append("*");
    	}

    	return maskedLocal.toString() + "@" + maskedDomain.toString() + "." + topLevel;
    }
    /**
     * 주소 마스킹
     * "address: " 문구가 있으면 공백 제외 실제 문자 8자만 노출하고 나머지는 * 처리
     * address: 문구는 제거됨
     */
    public static String maskAddress(String address) {
        if (address == null || address.isEmpty()) {
            return address;
        }
        
        // 공백 제외한 실제 문자 수 카운트
        String withoutSpaces = address.replaceAll("\\s+", "");
        if (withoutSpaces.length() <= 8) {
            return address; // address: 제거된 상태로 반환
        }
        
        // 공백 제외하고 8자까지 노출
        StringBuilder result = new StringBuilder();
        int charCount = 0;
        int visibleEndIndex = 0;
        
        for (int i = 0; i < address.length(); i++) {
            char c = address.charAt(i);
            if (!Character.isWhitespace(c)) {
                charCount++;
                if (charCount == 8) {
                    visibleEndIndex = i + 1;
                    break;
                }
            }
        }
        
        // 노출 부분 추가
        result.append(address.substring(0, visibleEndIndex));
        
        // 나머지 문자 수만큼 * 처리 (공백 제외)
        int remainingChars = withoutSpaces.length() - 8;
        result.append("*".repeat(remainingChars));
        
     //   System.out.println(result.toString());
        return result.toString();
    }
    
    
    /**
     * ACS / 3자 출금동의 고객정보 치환
     * withdrawal: 고객정보를 -> 출금동의 고객정보 TTS안내 로 변경
     */
    public static String maskWithdrawal(String withdrawal) {
        if (withdrawal == null || withdrawal.isEmpty()) {
            return withdrawal;
        }
        
        String reusltStr = "출금동의 고객정보 TTS안내 진행";
      //  System.out.println(reusltStr.toString());
        return reusltStr.toString();
    }
    
    
    /**
     *  3자 자동이체 계좌번호 치환
     * account: 계좌정보 -> 계자정보 TTS안내 로 변경
     */
    public static String maskAccount(String account) {
        if (account == null || account.isEmpty()) {
            return account;
        }
        
        String reusltStr = "자동이체 계좌번호 TTS안내 진행";
      //  System.out.println(reusltStr.toString());
        return reusltStr.toString();
    }
    
    
    /**
     *3자 신용카드 카드번호 치환 
     * cardno: 카드정보를 -> 카드정보  TTS안내 로 변경
     */
    public static String maskCardNo(String cardno) {
        if (cardno == null || cardno.isEmpty()) {
            return cardno;
        }
        
        String reusltStr = "신용카드 등록 카드번호 TTS안내 진행";
      //  System.out.println(reusltStr.toString());
        return reusltStr.toString();
    }
    
    
    /**
     * 생년월일 마스킹 (6자리)
     * 87**** 형식으로 변환 (앞 2자리만 노출)
     */
    public static String maskBirthDate(String birthDate) {
        if (birthDate == null || birthDate.isEmpty()) {
            return birthDate;
        }
        
        String cleaned = birthDate.replaceAll("[^0-9]", "");
        
        if (cleaned.length() != 6) {
            return birthDate;
        }
     //   System.out.println(cleaned.substring(0, 2) + "****");
        return cleaned.substring(0, 2) + "****";
    }
    
    /**
     * 13자리 이상 숫자 마스킹
     * 12345********** 형식으로 변환 (앞 5자리만 노출)
     */
    public static String maskLongNumber(String number) {
        if (number == null || number.isEmpty()) {
            return number;
        }
        
        // 숫자만 추출
        String cleaned = number.replaceAll("[^0-9]", "");
        
        // 원본이 숫자로만 구성되어 있고 13자리 이상인 경우만 처리
        if (!number.matches("\\d+") || cleaned.length() < 13) {
            return number;
        }
     //   System.out.println(cleaned.substring(0, 5) + "*".repeat(cleaned.length() - 5));
        return cleaned.substring(0, 5) + "*".repeat(cleaned.length() - 5);
    }
    
    /**
     * 통합 마스킹 처리 함수
     * 입력 문자열을 분석하여 적절한 마스킹 적용
     * 우선순위: address > 생년월일 > 주민번호 > 사업자번호 > 전화번호 > 13자리이상숫자 > 이메일
     */
    public static String maskPrivacyInfo(String ttsMent,TTSDto ttsDto) {
        if (ttsMent == null || ttsMent.isEmpty()) {
            return ttsMent;
        }
        
        // 1. 주소 체크 (최우선)
        if (ttsMent.toLowerCase().startsWith("address:")) {
        	String prefix = "address:";
        	String result = ttsMent.startsWith(prefix) ? ttsMent.substring(prefix.length()).trim() : ttsMent;
        	ttsDto.setTtsMent(result);
            return maskAddress(result);
        }
        // 2. 출금동의 관련 TTS 안내 문구 치환 (최우선)
        if (ttsMent.contains("withdrawal:")) {
        	String prefix = "withdrawal:";
        	String result = ttsMent.startsWith(prefix) ? ttsMent.substring(prefix.length()).trim() : ttsMent;
        	ttsDto.setTtsMent(result);
        	return maskWithdrawal(result);
        }
        // 3. 계좌번호 
        if (ttsMent.contains("account:")) {
        	String prefix = "account:";
        	String result = ttsMent.startsWith(prefix) ? ttsMent.substring(prefix.length()).trim() : ttsMent;
        	ttsDto.setTtsMent(result);
        	return maskAccount(result);
        }
    
        // 4. 신용카드
        if (ttsMent.contains("cardno:")) {
        	String prefix = "cardno:";
        	String result = ttsMent.startsWith(prefix) ? ttsMent.substring(prefix.length()).trim() : ttsMent;
        	ttsDto.setTtsMent(result);
        	return maskCardNo(result);
        }
    
        
        
        String input = "";
        input = ttsMent;
    //    input =  extractData(ttsMent);
        
      //  System.out.println("input : "+input);
        // 8. 이메일 체크
        if (input.contains("@") && input.contains(".")) {
            return maskEmail(input);
        }
        
        
        
        // 하이픈/공백 콤마 제거한 문자열
        String cleaned = input.replaceAll("[-\\s,]", "");
     // 숫자만 허용 (문자 모두 제거)
        cleaned = cleaned.replaceAll("[^0-9]", "");
        
        // TTS Tag 데이터 제거 
        if (cleaned.startsWith("234") || cleaned.startsWith("244") || 
        	    cleaned.startsWith("344") || cleaned.startsWith("334")) {
        	cleaned = cleaned.substring(3);
        	} 
      //  System.out.println("cleaned : "+cleaned);
        
        // 2. 생년월일 체크 (6자리 숫자) - 주민번호보다 우선
        if (cleaned.matches("\\d{6}")) {
            return maskBirthDate(cleaned);
        }
        
        // 3. 7 ~ 9자리 전화번호 체크
        if (cleaned.matches("\\d{7,9}")) {
            return maskPhoneNumber(cleaned); 
        }
        
        // 4. 주민번호 체크 (13자리 숫자)
        if (cleaned.matches("\\d{13}")) {
            return maskResidentNumber(cleaned);
        }
        
        // 5. 사업자번호 체크 (10자리 숫자)
        if (cleaned.matches("\\d{10}")) {
            return maskBusinessNumber(cleaned);
        }
        
        // 6. 전화번호 체크 (11자리 숫자)
        if (cleaned.matches("\\d{11}")) {
            return maskPhoneNumber(cleaned);
        }
        
        // 7. 13자리 이상 숫자 체크
        if (cleaned.matches("\\d{13,}")) {
            return maskLongNumber(cleaned);
        }
        
        
        // 해당 사항 없으면 원본 반환
        return ttsMent;
    }
    
    public static String extractData(String ttsMent) {
    	
        
        // XML 태그를 제거하고 텍스트만 추출하는 정규식
        Pattern TAG_PATTERN = 
            Pattern.compile(">([^<]+)<");
        
        
        //  태그 제거하고 텍스트만 추출
        Matcher tagMatcher = TAG_PATTERN.matcher(ttsMent);
        
        StringBuilder result = new StringBuilder();
        while (tagMatcher.find()) {
            String data = tagMatcher.group(1).trim();
            if (!data.isEmpty()) {
                result.append(data);
            }
        }
        
        return result.toString();
    }

    
    public static void main(String[] args) {
    	String ttsMent6 = "&lt;say-as interpret-as=&quot;vtml:number&quot; format=&quot;phone&quot; detail=&quot;3 4 4&quot;01089505183&gt;&lt;/say-as&gt;";
    	//String ttsMent6 = "&lt;say-as interpret-as=&quot;vxml:digits&quot;&gt;myiooi@hanmail.net&lt;/say-as&gt;";
    	//String ttsMent7 = "1,2,3,4,5,6,5,5,6,2,3,4,5,6,7";
    	//String ttsMent8 = "2025";
    	String ttsMent9 = "lt;say-as interpret-as=&quot;test@gmail.comlt;say-as interpret-as=&quot;";
    	//String ttsMent1 = "address: 서울시강서구 화곡동123123";
    	//String ttsMent2 = "withdrawal: 서울시강서구 화곡동123123";
    	//String ttsMent3 = "account: 서울시강서구 화곡동123123";
    //	String ttsMent4 = "cardno: 서울시강서구 화곡동123123";
    //	String ttsMent5 = "myiooi@hanmail.net";
    	
   // 	maskPrivacyInfo(ttsMent1, null);
 //   	maskPrivacyInfo(ttsMent2, null);
   // 	maskPrivacyInfo(ttsMent3, null);
    //	maskPrivacyInfo(ttsMent4, null);
    //	maskPrivacyInfo(ttsMent5, null);
    //	System.out.println("email : "+maskPrivacyInfo(ttsMent9, null));
    	System.out.println(maskPrivacyInfo(ttsMent6, null).toCharArray());
    //	System.out.println(maskPrivacyInfo(ttsMent7, null).toCharArray());
    //	System.out.println(maskPrivacyInfo(ttsMent8, null).toCharArray());
    //	System.out.println(maskPrivacyInfo(ttsMent9, null).toCharArray());
    	
    	
	}
}
