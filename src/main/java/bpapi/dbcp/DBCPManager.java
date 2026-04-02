package bpapi.dbcp;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.tomcat.dbcp.dbcp2.ConnectionFactory;
import org.apache.tomcat.dbcp.dbcp2.DriverManagerConnectionFactory;
import org.apache.tomcat.dbcp.dbcp2.PoolableConnection;
import org.apache.tomcat.dbcp.dbcp2.PoolableConnectionFactory;
import org.apache.tomcat.dbcp.dbcp2.PoolingDriver;
import org.apache.tomcat.dbcp.pool2.impl.GenericObjectPool;
import org.apache.tomcat.dbcp.pool2.impl.GenericObjectPoolConfig;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import bpapi.log.IVRLog;
import bpapi.util.BPutil;
import bpapi.util.XMLHandler;

public class DBCPManager {
	
	private Map<String, DBCPInfo> dbcpMap = new ConcurrentHashMap<>();
	
	private static DBCPManager _instance;
	
	private DBCPManager() {
		
		try {
			
			Document ivrConfig = BPutil.getIvrConfig();
			
			NodeList nodeList = XMLHandler.getNodeList(ivrConfig, "/IVRCONFIG/DBCP");

			for(int i = 0; i < nodeList.getLength(); i++) {
				
				Element elem = (Element) nodeList.item(i);
				
				DBCPInfo dbcpInfo = new DBCPInfo(elem);
				
				try {
					
					registerDBCP(dbcpInfo);
					IVRLog.log(getClass(), "REGISTER :" + dbcpInfo.name);
					
				} catch (ClassNotFoundException | SQLException e) {
					IVRLog.error(getClass(), "cannot register dbcp : " + dbcpInfo, e);
				}
			}
			
		} catch (ParserConfigurationException | SAXException | IOException e) {
			IVRLog.error(getClass(), "cannot load ivr config.", e);
		}
	}
	
	private synchronized void registerDBCP(DBCPInfo dbcpInfo) throws SQLException, ClassNotFoundException {
				
		DBCPInfo current = dbcpMap.get(dbcpInfo.name);
		
		if(current == null || current.equals(dbcpInfo) == false) {
			
			PoolingDriver driver = null;
			
			if(current != null) {
				driver = (PoolingDriver)DriverManager.getDriver("jdbc:apache:commons:dbcp:");
				driver.closePool(dbcpInfo.name);
			}
			
			ConnectionFactory connFactory = new DriverManagerConnectionFactory(dbcpInfo.url, dbcpInfo.userName, dbcpInfo.password);
			PoolableConnectionFactory poolableConnFactory = new PoolableConnectionFactory(connFactory, null);
			GenericObjectPoolConfig<PoolableConnection> poolConfig = new GenericObjectPoolConfig<>();
			
			poolConfig.setMaxTotal(dbcpInfo.maxActive);
			poolConfig.setMaxIdle(dbcpInfo.maxIdle);
			poolConfig.setMaxWait(Duration.ofMillis(dbcpInfo.maxWait));
			
			//20250905 추가 : 커넥션 유효성 검사용 SQL (DBCPConfig에 없으면 기본 SELECT 1 사용)
			if (dbcpInfo.validationQuery != null && !dbcpInfo.validationQuery.isEmpty()) {
				
				poolableConnFactory.setValidationQuery(dbcpInfo.validationQuery);
				
			}else {
				
				poolableConnFactory.setValidationQuery("SELECT 1");
			}
			
			//20250905 추가 : 커넥션 풀에서 꺼낼 때 유효성 검사 실행
			poolConfig.setTestOnBorrow(true);
			
			//20250905 추가 : 풀 안에서 유휴 상태인 커넥션도 주기적으로 검사
			poolConfig.setTestWhileIdle(true);
			
			//20250905 추가 : 유휴 커넥션 검사 주기
			poolConfig.setTimeBetweenEvictionRuns(Duration.ofSeconds(30));
			
			//20250905 추가 : 최소 유휴 상태로 유지되는 시간 (5분 지나면 제거 가능)
//			poolConfig.setMinEvictableIdleDuration(Duration.ofMinutes(5));
			
			GenericObjectPool<PoolableConnection> pool = new GenericObjectPool<>(poolableConnFactory, poolConfig);
			
			poolableConnFactory.setPool(pool);
			
			Class.forName(dbcpInfo.driver);
			
			Class.forName("org.apache.tomcat.dbcp.dbcp2.PoolingDriver");
			
			driver = (PoolingDriver)DriverManager.getDriver("jdbc:apache:commons:dbcp:");
			driver.registerPool(dbcpInfo.name, pool);
			
			dbcpMap.put(dbcpInfo.name, dbcpInfo);
			
		//	IVRLog.log(getClass(), "DBCP CREATED. " + dbcpInfo);
			IVRLog.log(getClass(), "DBCP CREATED. " + dbcpInfo.name);
		}
	}
	

	public synchronized static boolean isRegistered(String dbcpName) {
		
		if(_instance == null) {
			_instance = new DBCPManager();
		}
		
		if(_instance.dbcpMap.get(dbcpName) == null) {
			return false;
		}else {
			return true;
		}
		
	}
	
	public synchronized static DBCPInfo getDBCPInfo(String dbcpName) {

		if(_instance == null) {
			_instance = new DBCPManager();
		}
		
		return _instance.dbcpMap.get(dbcpName);
	}
	
	
	public synchronized static Connection getConnection(String dbcpName) throws SQLException {
		
		if(_instance == null) {
			_instance = new DBCPManager();
		}
		
		return DriverManager.getConnection("jdbc:apache:commons:dbcp:" + dbcpName, _instance.dbcpMap.get(dbcpName).props);
	}
}
