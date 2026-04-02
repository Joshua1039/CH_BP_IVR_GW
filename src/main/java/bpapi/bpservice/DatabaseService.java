package bpapi.bpservice;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;

import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import bpapi.dbcp.DBCPInfo;
import bpapi.dbcp.DBCPManager;
import bpapi.dto.HeaderDto;
import bpapi.dto.SocketDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;

@Service
public class DatabaseService {

	private static final String ERSDB = "ERS";
	private static final String GWAVEDB = "GWAVEDB";
	private static final String GWAVEDBTEST = "GWAVEDBTEST";
	private static final String APPDB 	= "APPDB";
	private static final String APPDBTEST 	= "APPDBTEST";

	public SocketDto selectAgent(SocketDto socketdto) {

		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
		
		DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(ERSDB);
		
		Object aniObject = socketdto.getRequestBody().get("ani");
		
		String ani = (aniObject == null) ? "" : aniObject.toString();
		
		if ("".equals(ani)) {
			IVRLog.error(session, getClass(), "파라미터 값이 들어있지 않습니다. : [ani] requestData : " + socketdto.toJson());
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
			return socketdto;
		}
		
		String strQuery = "select timestamp, ani, agtid, (select agtdn from esp_cc.u_agt where agtid = b.agtid) as dn from (\r\n"
				+ "SELECT TIMESTAMP, ANI, \r\n"
				+ "case when trim(ib_agtid) <> '' then ib_agtid\r\n"
				+ "else ob_agtid end as agtid\r\n"
				+ "FROM ESP_CC.C_DETAIL C\r\n"
				+ "WHERE ANI = ? AND TIMESTAMP > NOW() - INTERVAL 30 minute) b\r\n"
				+ "order by timestamp desc limit 1;";
		
		Connection conn 		= null;
		PreparedStatement stmt 	= null;
		ResultSet rs			= null;
		
		try {
			conn = DBCPManager.getConnection(ERSDB);
			stmt = conn.prepareStatement(strQuery);
			stmt.setQueryTimeout(dbcpinfo.maxWait);
			
			stmt.setString(1, ani);
			
			rs = stmt.executeQuery();
			
			Map<String, Object> dataMap = new HashMap<String, Object>();
			boolean i = false;
			while(rs.next()) {
				dataMap.put("TIMESTAMP", rs.getString(1) == null?"":rs.getString(1));
				dataMap.put("ANI", rs.getString(2) == null?"":rs.getString(2));
				dataMap.put("AGTID", rs.getString(3) == null?"":rs.getString(3));
				dataMap.put("DN", rs.getString(4) == null?"":rs.getString(4));
				i = true;
			}
			if(i == false) {
				dataMap.put("TIMESTAMP", "");
				dataMap.put("ANI", "");
				dataMap.put("AGTID", "");
				dataMap.put("DN", "");
			}

			socketdto.setResponseBody(dataMap);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
			IVRLog.log(session, getClass(), "직전 상담원 조회 결과 : [AGTID] : [" + socketdto.getResponseBody().get("AGTID") + "], [DN] : [" + socketdto.getResponseBody().get("DN") + "]");
		}catch(Exception e) {
			IVRLog.error(session, getClass(), "요청 데이터 : " + socketdto.toJson() + "error : " + e.toString(), e);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
		}finally{
			if(rs != null) try { rs.close(); } catch(SQLException ignored) {}
			if(stmt != null) try { stmt.close(); } catch(SQLException ignored) {}
			if(conn != null) try { conn.close(); } catch(SQLException ignored) {}
		}
		return socketdto;
	}
	
	
	
	public SocketDto callBackInsert(SocketDto socketdto) {

		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
		
		DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(ERSDB);
		
		Object DNIS = socketdto.getRequestBody().get("DNIS");
		String dnis = (DNIS == null) ? "" : DNIS.toString();
		
		Object SERVICE_CODE = socketdto.getRequestBody().get("SERVICE_CODE");
		String serviceCode = (SERVICE_CODE == null) ? "" : SERVICE_CODE.toString();
		
		Object CUST_ID = socketdto.getRequestBody().get("CUST_ID");
		String custID = (CUST_ID == null) ? "" : CUST_ID.toString();
		
		Object CUST_TELNO = socketdto.getRequestBody().get("CUST_TELNO");
		String custTelNo = (CUST_TELNO == null) ? "" : CUST_TELNO.toString();
		
		
		if ("".equals(dnis)) {
			IVRLog.error(session, getClass(), "파라미터 값이 들어있지 않습니다. [DNIS] requestData : " + socketdto.toJson());
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
			return socketdto;
		}
		
		if ("".equals(custTelNo)) {
			IVRLog.error(session, getClass(), "파라미터 값이 들어있지 않습니다. [CUST_TELNO] requestData : " + socketdto.toJson());
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
			return socketdto;
		}
		
		String strQuery = "insert into ESP_CC.c_callback\r\n"
				+ "(THIS_DN, CALLBACK_DT, CALLBACK_TIME, SERVICE_CODE, CUST_ID, CUST_TELNO, PROC_YN)\r\n"
				+ "values \r\n"
				+ "(?, now(), to_char(now(), 'hh24miss'), ?, ?, ?, 'N');";
		
		Connection conn 		= null;
		PreparedStatement stmt 	= null;
		
		try {
			conn = DBCPManager.getConnection(ERSDB);
			stmt = conn.prepareStatement(strQuery);
			stmt.setQueryTimeout(dbcpinfo.maxWait);
			
			stmt.setString(1, dnis);
			stmt.setString(2, serviceCode);
			stmt.setString(3, custID);
			stmt.setString(4, custTelNo);
			
			int rs = stmt.executeUpdate();
			
			if(rs > 0) {
				//success
				socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
			}else {
				// fail
				IVRLog.error(session, getClass(), "insert 실패  : [DNIS] : " + dnis + ", [CUST_ID] : " + custID + ", [CUST_TELNO] : " + custTelNo + ", [SERVICE_CODE] : " + serviceCode);
				socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), "요청 데이터 : " + socketdto.toJson() + "error : " + e.toString(), e);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));			
		}finally{
			if(stmt != null) try { stmt.close(); } catch(SQLException ignored) {}
			if(conn != null) try { conn.close(); } catch(SQLException ignored) {}
		}
		return socketdto;
	}
	
	
	
	//어린이 재단 

	//new
	public SocketDto insertCallBack(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
				
		DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(GWAVEDB);

		Object custTelObj = socketdto.getRequestBody().get("custTel");
		String custTel = (custTelObj == null) ? "" : custTelObj.toString();
		
		Object serviceCodeObj = socketdto.getRequestBody().get("serviceCode");
		String serviceCode = (serviceCodeObj == null) ? "" : serviceCodeObj.toString();
		
		Object custNoObj = socketdto.getRequestBody().get("custNo");
		String custNo = (custNoObj == null) ? "" : custNoObj.toString();
		
		Object agentSkillObj = socketdto.getRequestBody().get("agentSkill");
		String agentSkill = (agentSkillObj == null) ? "" : agentSkillObj.toString();
		
		Object aniObj = socketdto.getRequestBody().get("ani");
		String ani = (custTelObj == null) ? "" : aniObj.toString();
		
		
	      if("".equals(serviceCode)|| "".equals(ani)) {      
	          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	          return socketdto;
	       }
	      
		
    	String strQuery = "INSERT INTO "
				+ "UC_PUB0103(SCHEDULEID, CONTID, GUBUN, RCLDATE, RCLTIME, TELNO, SERVICECD, SOCIALID, RESULTCD,CTIRP,ANI_NO) "
				+ "VALUES(UC_PUB0103_SEQ.NEXTVAL, 0, '2', TO_CHAR(SYSDATE, 'YYYYMMDD'),  TO_CHAR(SYSDATE, 'HH24MISS'), ? ,?, ? , '1',?,?)";
		
		Connection conn			= null;
		PreparedStatement stmt	= null;
		
		try {
			
			conn = DBCPManager.getConnection(GWAVEDB);
			stmt = conn.prepareStatement(strQuery);
			
			// 1. 기본 DB 연동 값 세팅
			stmt.setQueryTimeout(dbcpinfo.maxWait);

			
			// 2. 쿼리 파라미터 설정
			stmt.setString(1, custTel); 
			stmt.setString(2, serviceCode); 
			stmt.setString(3, custNo); 
			stmt.setString(4, agentSkill); 
			stmt.setString(5, ani);
			
			
            // 2. 쿼리 실행 및 결과 확인
            int rowsAffected = stmt.executeUpdate();
            
            // 3. 결과값 출력
            if (rowsAffected > 0) {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
            } else {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_INSERT_FAIL));
            }
		}catch(Exception e) {
			IVRLog.error(session, DatabaseService.class, "[insertCallBack] : " + e.toString(), e);
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
		}finally {
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}
				
		return socketdto;
	}
	
	
	
	//테스트용 insertCallBack_test 
		public SocketDto insertCallBack_test(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
			
			IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
					
			IVRLog.log(session, getClass(), "[테스트계] insertCallBack_test START");  
			DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(GWAVEDBTEST);

			Object custTelObj = socketdto.getRequestBody().get("custTel");
			String custTel = (custTelObj == null) ? "" : custTelObj.toString();
			
			Object serviceCodeObj = socketdto.getRequestBody().get("serviceCode");
			String serviceCode = (serviceCodeObj == null) ? "" : serviceCodeObj.toString();
			
			Object custNoObj = socketdto.getRequestBody().get("custNo");
			String custNo = (custNoObj == null) ? "" : custNoObj.toString();
			
			Object agentSkillObj = socketdto.getRequestBody().get("agentSkill");
			String agentSkill = (agentSkillObj == null) ? "" : agentSkillObj.toString();
			
			Object aniObj = socketdto.getRequestBody().get("ani");
			String ani = (custTelObj == null) ? "" : aniObj.toString();
			
			
		      if("".equals(serviceCode)|| "".equals(ani)) {      
		          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
		          return socketdto;
		       }
		      
			
	    	String strQuery = "INSERT INTO "
					+ "UC_PUB0103(SCHEDULEID, CONTID, GUBUN, RCLDATE, RCLTIME, TELNO, SERVICECD, SOCIALID, RESULTCD,CTIRP,ANI_NO) "
					+ "VALUES(UC_PUB0103_SEQ.NEXTVAL, 0, '2', TO_CHAR(SYSDATE, 'YYYYMMDD'),  TO_CHAR(SYSDATE, 'HH24MISS'), ? ,?, ? , '1',?,?)";
			
			Connection conn			= null;
			PreparedStatement stmt	= null;
			
			try {
				
				conn = DBCPManager.getConnection(GWAVEDBTEST);
				stmt = conn.prepareStatement(strQuery);
				
				// 1. 기본 DB 연동 값 세팅
				stmt.setQueryTimeout(dbcpinfo.maxWait);

				
				// 2. 쿼리 파라미터 설정
				stmt.setString(1, custTel); 
				stmt.setString(2, serviceCode); 
				stmt.setString(3, custNo); 
				stmt.setString(4, agentSkill); 
				stmt.setString(5, ani);
				
				
	            // 2. 쿼리 실행 및 결과 확인
	            int rowsAffected = stmt.executeUpdate();
	            
	            // 3. 결과값 출력
	            if (rowsAffected > 0) {
	            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
	            } else {
	            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_INSERT_FAIL));
	            }
			}catch(Exception e) {
				IVRLog.error(session, DatabaseService.class, "[insertCallBack] : " + e.toString(), e);
	        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
			}finally {
			    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
			    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
			}
					
			return socketdto;
		}
		
	
	//어린이 재단 

	//블랙리스트 콜백 전용 
	public SocketDto insertCallBackBL(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
				
		DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(GWAVEDB);

		Object custTelObj = socketdto.getRequestBody().get("custTel");
		String custTel = (custTelObj == null) ? "" : custTelObj.toString();
		
		Object serviceCodeObj = socketdto.getRequestBody().get("serviceCode");
		String serviceCode = (serviceCodeObj == null) ? "" : serviceCodeObj.toString();
		
		Object custNoObj = socketdto.getRequestBody().get("custNo");
		String custNo = (custNoObj == null) ? "" : custNoObj.toString();
		
		Object agentSkillObj = socketdto.getRequestBody().get("agentSkill");
		String agentSkill = (agentSkillObj == null) ? "" : agentSkillObj.toString();
		
		Object aniObj = socketdto.getRequestBody().get("ani");
		String ani = (custTelObj == null) ? "" : aniObj.toString();
		
		Object typeObj = socketdto.getRequestBody().get("type");
		String type = (typeObj == null) ? "" : typeObj.toString();
		
		
	      if("".equals(serviceCode)|| "".equals(ani)) {      
	          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	          return socketdto;
	       }
	      
		
    	String strQuery = "INSERT INTO "
				+ "UC_PUB0103(SCHEDULEID, CONTID, GUBUN, RCLDATE, RCLTIME, TELNO, SERVICECD, SOCIALID, RESULTCD,CTIRP,ANI_NO,TENDENCY_CODE) "
				+ "VALUES(UC_PUB0103_SEQ.NEXTVAL, 0, '2', TO_CHAR(SYSDATE, 'YYYYMMDD'),  TO_CHAR(SYSDATE, 'HH24MISS'), ? ,?, ? , '1',?,?,?)";
		
		Connection conn			= null;
		PreparedStatement stmt	= null;
		
		try {
			
			conn = DBCPManager.getConnection(GWAVEDB);
			stmt = conn.prepareStatement(strQuery);
			
			// 1. 기본 DB 연동 값 세팅
			stmt.setQueryTimeout(dbcpinfo.maxWait);

			
			// 2. 쿼리 파라미터 설정
			stmt.setString(1, custTel); 
			stmt.setString(2, serviceCode); 
			stmt.setString(3, custNo); 
			stmt.setString(4, agentSkill); 
			stmt.setString(5, ani);
			stmt.setString(6, type);
			
			
            // 2. 쿼리 실행 및 결과 확인
            int rowsAffected = stmt.executeUpdate();
            
            // 3. 결과값 출력
            if (rowsAffected > 0) {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
            } else {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_INSERT_FAIL));
            }
		}catch(Exception e) {
			IVRLog.error(session, DatabaseService.class, "[insertCallBack] : " + e.toString(), e);
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
		}finally {
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}
				
		return socketdto;
	}
	
	
	
	
	//테스트용 블랙리스트 콜백 전용 
	public SocketDto insertCallBackBL_test(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] insertCallBackBL_test START");		
		DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(GWAVEDBTEST);

		Object custTelObj = socketdto.getRequestBody().get("custTel");
		String custTel = (custTelObj == null) ? "" : custTelObj.toString();
		
		Object serviceCodeObj = socketdto.getRequestBody().get("serviceCode");
		String serviceCode = (serviceCodeObj == null) ? "" : serviceCodeObj.toString();
		
		Object custNoObj = socketdto.getRequestBody().get("custNo");
		String custNo = (custNoObj == null) ? "" : custNoObj.toString();
		
		Object agentSkillObj = socketdto.getRequestBody().get("agentSkill");
		String agentSkill = (agentSkillObj == null) ? "" : agentSkillObj.toString();
		
		Object aniObj = socketdto.getRequestBody().get("ani");
		String ani = (custTelObj == null) ? "" : aniObj.toString();
		
		Object typeObj = socketdto.getRequestBody().get("type");
		String type = (typeObj == null) ? "" : typeObj.toString();
		
		
	      if("".equals(serviceCode)|| "".equals(ani)) {      
	          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	          return socketdto;
	       }
	      
		
    	String strQuery = "INSERT INTO "
				+ "UC_PUB0103(SCHEDULEID, CONTID, GUBUN, RCLDATE, RCLTIME, TELNO, SERVICECD, SOCIALID, RESULTCD,CTIRP,ANI_NO,TENDENCY_CODE) "
				+ "VALUES(UC_PUB0103_SEQ.NEXTVAL, 0, '2', TO_CHAR(SYSDATE, 'YYYYMMDD'),  TO_CHAR(SYSDATE, 'HH24MISS'), ? ,?, ? , '1',?,?,?)";
		
		Connection conn			= null;
		PreparedStatement stmt	= null;
		
		try {
			
			conn = DBCPManager.getConnection(GWAVEDBTEST);
			stmt = conn.prepareStatement(strQuery);
			
			// 1. 기본 DB 연동 값 세팅
			stmt.setQueryTimeout(dbcpinfo.maxWait);

			
			// 2. 쿼리 파라미터 설정
			stmt.setString(1, custTel); 
			stmt.setString(2, serviceCode); 
			stmt.setString(3, custNo); 
			stmt.setString(4, agentSkill); 
			stmt.setString(5, ani);
			stmt.setString(6, type);
			
			
            // 2. 쿼리 실행 및 결과 확인
            int rowsAffected = stmt.executeUpdate();
            
            // 3. 결과값 출력
            if (rowsAffected > 0) {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
            } else {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_INSERT_FAIL));
            }
		}catch(Exception e) {
			IVRLog.error(session, DatabaseService.class, "[insertCallBack] : " + e.toString(), e);
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
		}finally {
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}
				
		return socketdto;
	}
	
	
	
	// new
	public SocketDto withdrawalAgree(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {

		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
		
		DBCPInfo dbcpinfo = DBCPManager.getDBCPInfo(GWAVEDB);
		String masterKey = socketdto.getRequestBody().get("masterKey").toString();
		
		 if("".equals(masterKey)) {      
	         socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	         return socketdto;
	      }

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs 			= null;
		
		String sql = "SELECT N_CUST_NAME, I_ACCOUNT, N_BANK, N_OWNER, I_OWNER_REGIST, Y_OTHER_ACCOUNT, REG_ID "
		           + "FROM FM_TMP_BANK_ACCT "
		           + "WHERE I_TEMP_ACC = ?";
		    
		    
		try {
			conn = DBCPManager.getConnection(GWAVEDB);
			stmt = conn.prepareStatement(sql);
			stmt.setString(1, masterKey);
			
			// 1. 기본 DB 연동 값 세팅
			stmt.setQueryTimeout(dbcpinfo.maxWait);
			
			rs = stmt.executeQuery();
			
			
			Map<String,Object> dataMap = new HashMap<String, Object>();

			// 결과 집합을 순회하며 데이터를 List에 저장
            while (rs.next()) {
        		dataMap.put("cust_name", rs.getString(1));
        		dataMap.put("account", rs.getString(2));
        		dataMap.put("bank", rs.getString(3));
        		dataMap.put("owner", rs.getString(4));
        		dataMap.put("owner_regist", rs.getString(5));
        		dataMap.put("other_account", rs.getString(6));
        		dataMap.put("reg_id", rs.getString(7));
            }
            // null, ""
    		socketdto.setResponseBody(dataMap);
            if(dataMap.get("cust_name") == null || "".equals(dataMap.get("cust_name"))|| dataMap.get("account") == null || "".equals(dataMap.get("account"))) {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.OUTPUT_PARAM_NULL));
            }else {
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));            	
            }
		}catch(Exception e) {
			IVRLog.error(session, DatabaseService.class, "[withdrawalAgree] : " + e.toString(), e);
		}finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}
		
		return socketdto;
	}
	
	
	// new 
	public SocketDto checkBlackList(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());

		DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDB);

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs			= null;

		String ani	= socketdto.getHeader().getAni();

        String strQuery = "SELECT * FROM eca.eca_cs_attention_tm where CUSTOMER_TEL = ?  AND ENTITY_STATUS <> 'DELETE'";
        String type = "";
        String status = "";
        boolean isBlacklisted = false;
        
        try {
        	conn = DBCPManager.getConnection(APPDB);
        	
        	stmt = conn.prepareStatement(strQuery);
        	stmt.setQueryTimeout(dbcpinfo.maxWait);
        	
        	stmt.setString(1, ani);

        	rs = stmt.executeQuery();
        	
        	if (rs.next()) {
                // 결과 셋에서 'is_blacklisted' 컬럼의 boolean 값을 가져옴
                type = rs.getString("TENDENCY_CODE");  // telnu 컬럼 값 가져오기
                status = rs.getString("ENTITY_STATUS");  // telnu 컬럼 값 가져오기
                isBlacklisted = true;
            }
        }catch(Exception e) {
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
            IVRLog.error(session, DatabaseService.class, "[checkBlackList] : " + e.toString(), e);
        }finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}
    	Map<String,Object> dataMap = new HashMap<String, Object>();
        if(isBlacklisted) {
    		dataMap.put("BlackYN", "Y");
    		dataMap.put("TENDENCY_CODE", type);
    		dataMap.put("ENTITY_STATUS", status);
        }else {
    		dataMap.put("BlackYN", "N");
    		dataMap.put("ENTITY_STATUS", status);
        }
		socketdto.setResponseBody(dataMap);
		socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
		return socketdto;
	}

	// 테스트용  
	public SocketDto checkBlackList_test(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());
		IVRLog.log(session, getClass(), "[테스트계] checkBlackList_test START");
		DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDBTEST);

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs			= null;

		String ani	= socketdto.getHeader().getAni();

        String strQuery = "SELECT * FROM eca.eca_cs_attention_tm where CUSTOMER_TEL = ?  AND ENTITY_STATUS <> 'DELETE'";
        String type = "";
        String status = "";
        boolean isBlacklisted = false;
        
        try {
        	conn = DBCPManager.getConnection(APPDBTEST);
        	
        	stmt = conn.prepareStatement(strQuery);
        	stmt.setQueryTimeout(dbcpinfo.maxWait);
        	
        	stmt.setString(1, ani);

        	rs = stmt.executeQuery();
        	
        	if (rs.next()) {
                // 결과 셋에서 'is_blacklisted' 컬럼의 boolean 값을 가져옴
                type = rs.getString("TENDENCY_CODE");  // telnu 컬럼 값 가져오기
                status = rs.getString("ENTITY_STATUS");  // telnu 컬럼 값 가져오기
                isBlacklisted = true;
            }
        }catch(Exception e) {
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
            IVRLog.error(session, DatabaseService.class, "[checkBlackList] : " + e.toString(), e);
        }finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}
    	Map<String,Object> dataMap = new HashMap<String, Object>();
        if(isBlacklisted) {
    		dataMap.put("BlackYN", "Y");
    		dataMap.put("TENDENCY_CODE", type);
    		dataMap.put("ENTITY_STATUS", status);
        }else {
    		dataMap.put("BlackYN", "N");
    		dataMap.put("ENTITY_STATUS", status);
        }
		socketdto.setResponseBody(dataMap);
		socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
		return socketdto;
	}
	
	

	// new 
	public SocketDto selectMasterKey(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());

		DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDB);

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs			= null;

		Object globalidObj = socketdto.getRequestBody().get("globalid");
		String globalid = (globalidObj == null) ? "" : globalidObj.toString();
		
	      if("".equals(globalid) ) {      
	          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	          return socketdto;
	       }

        String strQuery = "SELECT MASTERKEY FROM eca.eca_ivr_interface where GLOBALID = ? ORDER BY ENTITY_ID DESC LIMIT 1";
        		
        String masterkey = "";
        
        try {
        	conn = DBCPManager.getConnection(APPDB);
        	
        	stmt = conn.prepareStatement(strQuery);
        	stmt.setQueryTimeout(dbcpinfo.maxWait);
        	
        	stmt.setString(1, globalid);

        	rs = stmt.executeQuery();
        	
			Map<String,Object> dataMap = new HashMap<String, Object>();
        	if (rs.next()) {
        		masterkey = rs.getString("MASTERKEY");
        		dataMap.put("masterKey", masterkey);
            }
            if(dataMap.get("masterKey") == null || "".equals(dataMap.get("masterKey"))) {
            //	System.out.println(" app db selectMasterKey select ENTITY 조회 : No data found for GLOBALID ");
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.OUTPUT_PARAM_NULL));
            }else {
            //	System.out.println(" app db update 성공 : masterKey : " +rs.getString("MASTERKEY"));
            	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));            	
            	socketdto.setResponseBody(dataMap);
            }
        }catch(Exception e) {
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
        	    IVRLog.error(session, DatabaseService.class, "[selectMasterKey] : " + e.toString(), e);
        }finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}

        return socketdto;
	}

	
	

	// new 
	public SocketDto updateAgreeCheck(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
	IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());

		DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDB);

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs			= null;
		ResultSet selrs 		= null;
		PreparedStatement selectStmt = null;
		
		Object ACCOUNTNOObj = socketdto.getRequestBody().get("accountno");
		String ACCOUNTNO = (ACCOUNTNOObj == null) ? "" : ACCOUNTNOObj.toString();
		
		Object CUSTOMERINFOObj = socketdto.getRequestBody().get("customerinfo");
		String CUSTOMERINFO = (CUSTOMERINFOObj == null) ? "" : CUSTOMERINFOObj.toString();
		
		Object RESULTMSGObj = socketdto.getRequestBody().get("resultmsg");
		String RESULTMSG = (RESULTMSGObj == null) ? "" : RESULTMSGObj.toString();
		
		Object GLOBALIDObj = socketdto.getRequestBody().get("globalid");
		String GLOBALID = (GLOBALIDObj == null) ? "" : GLOBALIDObj.toString();
		
	      if("".equals(RESULTMSG) || "".equals(GLOBALID)) {      
	          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	          return socketdto;
	       }
		
		
	      
	      
		int length = CUSTOMERINFO.length();
		String strQuery = "";
		if (length == 6) { // 생년월일
			strQuery   = "UPDATE eca.eca_ivr_interface\r\n"
	        		+ "SET ACCOUNTNO = ?,CUSTBIRTH = ?, RESULTMSG = ?\r\n"
	        		+ "WHERE GLOBALID = ? AND ENTITY_ID = ?";
		} else {
			strQuery   = "UPDATE eca.eca_ivr_interface\r\n"
	        		+ "SET ACCOUNTNO = ?,CUSTBIZNO = ?, RESULTMSG = ?\r\n"
	        		+ "WHERE GLOBALID = ? AND ENTITY_ID = ?";
		} 
        		
        
		//  ENTITY ID 조회 쿼리문
		String selectQuery = 
		            "SELECT ENTITY_ID FROM eca.eca_ivr_interface " +
		            "WHERE GLOBALID = ? " +
		            "ORDER BY ENTITY_ID DESC LIMIT 1";
		
		
        try {
        	conn = DBCPManager.getConnection(APPDB);
        	
        	
        	selectStmt = conn.prepareStatement(selectQuery);
        	selectStmt.setQueryTimeout(dbcpinfo.maxWait);
        	selectStmt.setString(1, GLOBALID);
        	selrs = selectStmt.executeQuery();
        	
            if (!selrs.next()) {
            	     	IVRLog.log(session, getClass(), " app db updateAgreeCheck select ENTITY 조회 : No data found for GLOBALID " );
				// System.out.println(" app db updateAgreeCheck select ENTITY 조회 : No data found for GLOBALID ");
				socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_SQL_FAIL));
			}

            long ENTYTIID = selrs.getLong("ENTITY_ID");
            selrs.close();
            selectStmt.close();
            
            // 조회되 ENTITY ID 테이블에 데이터 UPDATE 진행
        	
        	stmt = conn.prepareStatement(strQuery);
        	stmt.setQueryTimeout(dbcpinfo.maxWait);
        	
        	stmt.setString(1, ACCOUNTNO);
        	stmt.setString(2, CUSTOMERINFO);
        	stmt.setString(3, RESULTMSG);
        	stmt.setString(4, GLOBALID);
        	stmt.setLong(5, ENTYTIID);

        	//IVRLog.log(session, getClass(), "######app db update stmt : " + stmt.toString());
        	
        	
        	 int affectedRows = stmt.executeUpdate();  // ✅ UPDATE용
        	    
        	    if (affectedRows > 0) {  // 영향받은 행이 1개 이상
        	    	IVRLog.log(session, getClass(), " app db update  updateAgreeCheck 성공 : " );
        	    	// System.out.println(" app db update 성공 : ENTYTIID : "+ ENTYTIID );

           		 socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
        	    } else {  // 0개 = 업데이트된 행 없음
        	        socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_SQL_FAIL));
        	    }
        	    
        	
        	
        }catch(Exception e) {
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
    	     IVRLog.error(session, DatabaseService.class, "[updateAgreeCheck] : " + e.toString(), e);
        }finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}

        return socketdto;
	}

	

	
	// new 
	public SocketDto updateCreditCard(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());

		DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDB);

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs			= null;
    	PreparedStatement selectStmt = null;
		ResultSet selrs			= null;
		
		Object CARDVALIDObj = socketdto.getRequestBody().get("cardvalid");
		String CARDVALID = (CARDVALIDObj == null) ? "" : CARDVALIDObj.toString();
		
		Object CUSTOMERINFOObj = socketdto.getRequestBody().get("customerinfo");
		String CUSTOMERINFO = (CUSTOMERINFOObj == null) ? "" : CUSTOMERINFOObj.toString();
		
		Object RESULTMSGObj = socketdto.getRequestBody().get("resultmsg");
		String RESULTMSG = (RESULTMSGObj == null) ? "" : RESULTMSGObj.toString();
		
		Object CARDNOObj = socketdto.getRequestBody().get("cardno");
		String CARDNO = (CARDNOObj == null) ? "" : CARDNOObj.toString();
		
		Object GLOBALIDObj = socketdto.getRequestBody().get("globalid");
		String GLOBALID = (GLOBALIDObj == null) ? "" : GLOBALIDObj.toString();

	     if("".equals(RESULTMSG) || "".equals(GLOBALID)) {      
	          socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.INPUT_PARAM_NULL));
	          return socketdto;
	       }
	     
		int length = CUSTOMERINFO.length();
		String strQuery = "";
		if (length == 6) { // 생년월일
			strQuery   = "UPDATE eca.eca_ivr_interface\r\n"
	        		+ "SET CARDVALID = ?,CUSTBIRTH = ?, RESULTMSG = ?,CARDNO = ?\r\n"
	        		+ "WHERE GLOBALID = ? AND ENTITY_ID = ?";
		} else {
			strQuery   = "UPDATE eca.eca_ivr_interface\r\n"
	        		+ "SET CARDVALID = ?,CUSTBIZNO = ?, RESULTMSG = ?,CARDNO = ?\r\n"
	        		+ "WHERE GLOBALID = ? AND ENTITY_ID = ?";
		} 
		
		
		
		//  ENTITY ID 조회 쿼리문
		String selectQuery = 
		            "SELECT ENTITY_ID FROM eca.eca_ivr_interface " +
		            "WHERE GLOBALID = ? " +
		            "ORDER BY ENTITY_ID DESC LIMIT 1";
		
		
		
		
        try {
        	conn = DBCPManager.getConnection(APPDB);
        	
        	
        	selectStmt = conn.prepareStatement(selectQuery);
        	selectStmt.setQueryTimeout(dbcpinfo.maxWait);
        	selectStmt.setString(1, GLOBALID);
        	selrs = selectStmt.executeQuery();
        	
            if (!selrs.next()) {
             	IVRLog.log(session, getClass(), " app db updateCreditCard select ENTITY 조회 : No data found for GLOBALID " );
             		//System.out.println(" app db update3ja select ENTITY 조회 : No data found for GLOBALID ");
             	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_SQL_FAIL));
            }

            long ENTYTIID = selrs.getLong("ENTITY_ID");
            selrs.close();
            selectStmt.close();
            
        	
        	
        	stmt = conn.prepareStatement(strQuery);
        	stmt.setQueryTimeout(dbcpinfo.maxWait);
        	
        	stmt.setString(1, CARDVALID);
        	stmt.setString(2, CUSTOMERINFO);
        	stmt.setString(3, RESULTMSG);
        	stmt.setString(4, CARDNO);
        	stmt.setString(5, GLOBALID);
        	stmt.setLong(6, ENTYTIID);

        	//IVRLog.log(session, getClass(), "######app db update stmt : " + stmt.toString());
        	
        	 int affectedRows = stmt.executeUpdate();  // ✅ UPDATE용
     	    
     	    if (affectedRows > 0) {  // 영향받은 행이 1개 이상
     	    	   	IVRLog.log(session, getClass(), " app db update updateCreditCard 성공  ");
     	    	//System.out.println(" app db update 성공 : ENTYTIID : "+ ENTYTIID );

        		 socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
     	    } else {  // 0개 = 업데이트된 행 없음
     	        socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_SQL_FAIL));
     	    }
     	    

        	
        }catch(Exception e) {
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
        	    IVRLog.error(session, DatabaseService.class, "[updateAgreeCheck] : " + e.toString(), e);
        }finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}

        return socketdto;
	}
	
	// new 
	public SocketDto update3ja(SocketDto socketdto) throws ParserConfigurationException, SAXException, IOException {
		
		IVRSession session = IVRSessionManager.getSession(socketdto.getHeader());

		DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDB);

		Connection conn			= null;
		PreparedStatement stmt	= null;
		ResultSet rs			= null;
		ResultSet selrs 		= null;
		
		Object RESULTMSGObj = socketdto.getRequestBody().get("resultmsg");
		String RESULTMSG = (RESULTMSGObj == null) ? "" : RESULTMSGObj.toString();
		
		Object AGREEYNObj = socketdto.getRequestBody().get("agreeyn");
		String AGREEYN = (AGREEYNObj == null) ? "" : AGREEYNObj.toString();
		
		Object GLOBALIDObj = socketdto.getRequestBody().get("globalid");
		String GLOBALID = (GLOBALIDObj == null) ? "" : GLOBALIDObj.toString();

		
		String strQuery   = "UPDATE eca.eca_ivr_interface\r\n"
        		+ "SET RESULTMSG = ?, AGREEYN = ?\r\n"
        		+ "WHERE GLOBALID = ? AND ENTITY_ID = ?";
		
		
		//  ENTITY ID 조회 쿼리문
		String selectQuery = 
		            "SELECT ENTITY_ID FROM eca.eca_ivr_interface " +
		            "WHERE GLOBALID = ? " +
		            "ORDER BY ENTITY_ID DESC LIMIT 1";
		
        try {
        	PreparedStatement selectStmt = null;
        	conn = DBCPManager.getConnection(APPDB);
        	
        	
        	selectStmt = conn.prepareStatement(selectQuery);
        	selectStmt.setQueryTimeout(dbcpinfo.maxWait);
        	selectStmt.setString(1, GLOBALID);
        	selrs = selectStmt.executeQuery();
        	
        	
            if (!selrs.next()) {
            	             	IVRLog.log(session, getClass(), " app db update3ja select ENTITY 조회 : No data found for GLOBALID " );
            //	System.out.println(" app db update3ja select ENTITY 조회 : No data found for GLOBALID ");
              	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_SQL_FAIL));
            }
        	
            long ENTYTIID = selrs.getLong("ENTITY_ID");
            selrs.close();
            selectStmt.close();
            
            // 조회되 ENTITY ID 테이블에 데이터 UPDATE 진행 
        	
        	stmt = conn.prepareStatement(strQuery);
        	stmt.setQueryTimeout(dbcpinfo.maxWait);
        	
        	stmt.setString(1, RESULTMSG);
        	stmt.setString(2, AGREEYN);
        	stmt.setString(3, GLOBALID);
        	stmt.setLong(4, ENTYTIID);
        	//IVRLog.log(session, getClass(), "######app db update stmt : " + stmt.toString());

        	 int affectedRows = stmt.executeUpdate();  // ✅ UPDATE용
     	    
     	    if (affectedRows > 0) {  // 영향받은 행이 1개 이상
     	    	   	IVRLog.log(session, getClass(), " app db update 성공 : " );
     	    //	System.out.println(" app db update 성공 : ENTYTIID : "+ ENTYTIID );
     	    	  	 socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.SUCCESS));
     	    } else {  // 0개 = 업데이트된 행 없음
     	        socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_SQL_FAIL));
     	    }
     	    
        }catch(Exception e) {
        	socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.EXCEPTION_ERROR));
        	       IVRLog.error(session, DatabaseService.class, "[updateAgreeCheck] : " + e.toString(), e);
        //	System.out.println( "[updateAgreeCheck] : " + e.toString());
        }finally {
		    if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
		    if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
		    if (conn != null) try { conn.close(); } catch (SQLException ignored) {} 
		}

        return socketdto;
	}
	
	
	public static void main(String[] args) throws SQLException {
		
		
		SocketDto socketdto = new SocketDto();
		DatabaseService ds = new DatabaseService();
		

			DBCPInfo dbcpinfo	= DBCPManager.getDBCPInfo(APPDB);

			Connection conn			= null;
			PreparedStatement stmt	= null;
			ResultSet rs			= null;

			String ani	= "01089505183";
			String  status = "";
	        String strQuery = "SELECT * FROM eca.eca_cs_attention_tm where CUSTOMER_TEL = ?  AND ENTITY_STATUS <> 'DELETE'";
	        String type = "";
	        boolean isBlacklisted = false;
	        
	        	conn = DBCPManager.getConnection(APPDB);
	        	
	        	stmt = conn.prepareStatement(strQuery);
	        	stmt.setQueryTimeout(dbcpinfo.maxWait);
	        	
	        	stmt.setString(1, ani);
	        	rs = stmt.executeQuery();
	        	// System.out.println("stmt.executeQuery() : "+stmt.toString());
	        	if (rs.next()) {
	                // 결과 셋에서 'is_blacklisted' 컬럼의 boolean 값을 가져옴
	                type = rs.getString("TENDENCY_CODE");  // telnu 컬럼 값 가져오기
	                status = rs.getString("ENTITY_STATUS");  // telnu 컬럼 값 가져오기
	                isBlacklisted = true;
	            }
	        if(isBlacklisted) {
	        	System.out.println("type: "+type+", status: "+status);
	        	System.out.println("DELETE 없음 조회 성공");
	        }else {
	        	System.out.println("DELETE 있음 조회 실패");
	        }
			
	        System.out.println("-------------");
	        System.out.println("-------------");
	        System.out.println("-------------");
			
		
		//String test = "update3ja";             // 3자 출금 동의 미동의
		//String test = "selectMasterkey";      // 3자 출금 동의 마스터키 조회
		  String test = "updateAgreeCheck";		// 자동이체 
		//String test = "updateCreditCard";     // 카드번호 
		
		
		
		if(test.equals("update3ja")) { // 3자 출금 동의 미동의
			try {
				Map<String, Object> requestBody = new HashMap<String, Object>();
				requestBody.put("resultmsg", "N");
				requestBody.put("agreeyn", "N");
				requestBody.put("globalid", "8420A16C-CDCF-45D0-807A-0BF8A9C67D62");
				socketdto.setRequestBody(requestBody);
				ds.update3ja(socketdto);
			} catch (ParserConfigurationException | SAXException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}else if(test.equals("selectMasterkey")) { // 3자 출금 동의 마스터키 조회
			try {
				Map<String, Object> requestBody = new HashMap<String, Object>();
				requestBody.put("globalid", "9D68C6F6-9F25-4C24-92CC-B3E996BBFE42");
				socketdto.setRequestBody(requestBody);
				ds.selectMasterKey(socketdto);
			} catch (ParserConfigurationException | SAXException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		}else if(test.equals("updateAgreeCheck")) { // 자동이체 
			try {
				Map<String, Object> requestBody = new HashMap<String, Object>();
				requestBody.put("accountno", "11111111111");
				requestBody.put("customerinfo", "870610");
				requestBody.put("resultmsg", "Y");
				requestBody.put("globalid", "A5F7F092-84BB-456F-9355-4027812333333");
				socketdto.setRequestBody(requestBody);
				ds.updateAgreeCheck(socketdto);
			} catch (ParserConfigurationException | SAXException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		}else if(test.equals("updateCreditCard")) { // 카드번호 
		
			try {
				Map<String, Object> requestBody = new HashMap<String, Object>();
				requestBody.put("cardvalid", "1125");
				requestBody.put("customerinfo", "1234567890");
				requestBody.put("resultmsg", "N");
				requestBody.put("cardno", "99999999999");
				requestBody.put("globalid", "D3FB9DCE-D0F5-46D0-8487-C67BA291D42C");
				socketdto.setRequestBody(requestBody);
				ds.updateCreditCard(socketdto);
			} catch (ParserConfigurationException | SAXException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
}

