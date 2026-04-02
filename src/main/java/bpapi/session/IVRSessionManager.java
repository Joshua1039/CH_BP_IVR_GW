package bpapi.session;

import java.io.File;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;

import bpapi.bpservice.ErsService;
import bpapi.defaultset.IVRDefault;
import bpapi.dto.ErsDto;
import bpapi.dto.HeaderDto;
import bpapi.log.IVRLog;
import bpapi.log.LogContext;
import bpapi.util.XMLHandler;

@Component
public class IVRSessionManager {
	
	public static final long SESSION_TIMEOUT = 1000 * 60 * 10; // 10 MIN
	public static final long LOG_CONTEXT_TIMEOUT = 1000 * 60 * 60; // 60 MIN

	private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	
	class IVRSessionManagerThread extends Thread {
		
		public IVRSessionManagerThread() {
			super("SESSION MANAGER THREAD");
		}
		
		@Override
		public void run() {
			
			while(true) {
				
				try {
					
					long now = new Date().getTime();
					
					IVRSessionManager.cleanseSessions();
					IVRSessionManager.cleanseLogContexts();

					long nextTime = getNextSessionCleasingTime();
					IVRLog.log(IVRSessionManager.class, getName() + " WILL AWAKE AT " + dateFormat.format(new Date(nextTime)));
					
					Thread.sleep(nextTime - now);
					
				}catch(Exception e) {
					IVRLog.error(IVRSessionManager.class, getName() + " STOPPED : " + e.toString(), e);
					IVRLog.error(IVRSessionManager.class, getName() + " SESSIONS WILL NOT BE MANAGED PROPERLY. PLEASE RESTART SPRING BOOT.");
				}
			}
		}
		
		public long getNextSessionCleasingTime() {
			
			Calendar cal = Calendar.getInstance();
			// NEXT 10, 20, ....
			cal.set(Calendar.SECOND, 0);
			cal.add(Calendar.MINUTE, 10);
			
			int minus = (cal.get(Calendar.MINUTE) % 10);
			
			cal.add(Calendar.MINUTE, -minus);

			return cal.getTimeInMillis();
		}
	}
	
	private static IVRSessionManager _instance;
	
	private Map<String, IVRSession> sessionMap = new ConcurrentHashMap<>();
	
	private IVRSessionManagerThread thread;
	
	private Map<String, LogContext> logContextMap = new ConcurrentHashMap<>();
	
	public IVRSessionManager() {
		
		thread = new IVRSessionManagerThread();
		
		thread.start();
		_instance = this;
	}
	
	public synchronized static IVRSession getSession(String ucid) {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		return _instance.sessionMap.get(ucid);
	}
	
	public synchronized static IVRSession getSession(HeaderDto header) {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		return _instance.sessionMap.get(header.getUcid());

	}
	
	public synchronized static void setSession(HeaderDto header, IVRSession session) {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		 _instance.sessionMap.put(header.getUcid(), session);
	}
	
	public synchronized static void removeSession(HeaderDto header) {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		IVRSession session = _instance.sessionMap.get(header.getUcid());
		
		if(session != null) {
			
			session.deleteTTS();	// 박종선 추가 20250801
			
			Date lastAccessTime = new Date();
			lastAccessTime.setTime(session.getLastAccessTime());
						
			IVRLog.log(session, IVRSessionManager.class, "CALL END");
			_instance.sessionMap.remove(header.getUcid());
		}
	}
	
	public synchronized static void cleanseSessions() {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
			return;
		}
		
		if(_instance.sessionMap.size() > 0) {
			IVRLog.log(IVRSessionManager.class, "CURRENTLY " + _instance.sessionMap.size() + " SESSION MANAGED.");
		}
		
		long now = new Date().getTime();
		
		Set<Entry<String, IVRSession>> entrySet = _instance.sessionMap.entrySet();
		
		List<IVRSession> expired = new ArrayList<>();
		
		for(Entry<String, IVRSession> entry : entrySet) {
			
			long accessTime = entry.getValue().getLastAccessTime();
			
			if(now - accessTime >= SESSION_TIMEOUT) {
				expired.add(entry.getValue());
			}
		}
		
		if(expired.size() > 0) {
		
			for(int i = 0; i < expired.size(); i++) {

				sendERSData(expired.get(i));
				expired.get(i).deleteTTS();	// 박종선 추가 20250801
				
				_instance.sessionMap.remove(expired.get(i).header.getUcid());
				
				Date lastAccessTime = new Date();
				lastAccessTime.setTime(expired.get(i).getLastAccessTime());
				
				IVRLog.error(expired.get(i), IVRSessionManager.class, "비정상 종료 : " + " LAST ACCESS TIME:" + dateFormat.format(lastAccessTime));
			}
			
			if(_instance.sessionMap.size() > 0) {
				
				IVRLog.log(IVRSessionManager.class, "AFTER CLEANSING, " + _instance.sessionMap.size() + " SESSION REMAINS.");
			}
		}
	}
	
	private static void sendERSData(IVRSession session) {
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
		String now = dateFormat.format(new Date());
		
		ErsDto ersDto = new ErsDto();
		ersDto.setHeader(session.getHeader());
		Map<String, String> data = new HashMap<>();
		data.put("reqAgt", "1");
		data.put("lastSvc", "");
		data.put("startDate", session.getMakeSessionTime());
		data.put("endDate", now);
		
		ersDto.setErsData(data);
		
		ErsService.sendCall(ersDto);
		
		data.put("type", "9");
		data.put("timestamp", now);
		
		ErsService.sendEvt(ersDto);
	}
	
	public synchronized static void cleanseLogContexts() {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
			return;
		}
		
		if(_instance.logContextMap.size() > 0) {
			IVRLog.log(IVRSessionManager.class, "CURRENTLY " + _instance.logContextMap.size() + " LOG CONTEXT MANAGED.");
		}
		
		long now = new Date().getTime();
		
		Set<Entry<String, LogContext>> entrySet = _instance.logContextMap.entrySet();
		
		List<LogContext> expired = new ArrayList<>();
		
		for(Entry<String, LogContext> entry : entrySet) {
			
			long accessTime = entry.getValue().getLastAccessTime();
			
			if(now - accessTime >= LOG_CONTEXT_TIMEOUT) {
				expired.add(entry.getValue());
			}
		}
		
		if(expired.size() > 0) {
		
			for(int i = 0; i < expired.size(); i++) {
				
				_instance.logContextMap.remove(expired.get(i).logDate);
				
				expired.get(i).obsolete();
				
				Date lastAccessTime = new Date();
				lastAccessTime.setTime(expired.get(i).getLastAccessTime());
				
				IVRLog.log(IVRSessionManager.class, "EXPIRED LOG CONTEXT: " + expired.get(i).logDate + " " + expired.get(i).logFullPath + " LAST ACCESS TIME:" + dateFormat.format(lastAccessTime));
			}
			
			if(_instance.logContextMap.size() > 0) {
				IVRLog.log(IVRSessionManager.class, "AFTER CLEANSING, " + _instance.logContextMap);
			}
		}
	}
	
	public synchronized static LogContext getLogContextInstance() {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		String today = getToday();
		
		return _instance.logContextMap.get(today);
	}
	
	public synchronized static LogContext getLogContext(Document ivrConfig) {
		
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String today = format.format(new Date());
		
		String logFullPath = _instance.getLogFullPath(ivrConfig);
		String errorFullPath = _instance.getErrorFullPath(ivrConfig);
		LogContext context = _instance.logContextMap.get(today);
		
		if(context == null) {
			context = new LogContext(today, logFullPath, errorFullPath);
			_instance.logContextMap.put(today, context);
		}
		
		context.updateLastAccessTime();
		return context;
	}
	
	public String getLogFullPath(Document ivrConfig) {
		
		String logDirStr = XMLHandler.getXmlStr(ivrConfig, "//LOG/PATH", IVRDefault.IVR_LOG_PATH);
		
		Calendar cal = Calendar.getInstance();
		int year = cal.get(Calendar.YEAR);
		int month = cal.get(Calendar.MONTH) + 1;
		int day = cal.get(Calendar.DAY_OF_MONTH);
		
		File logDir = new File(logDirStr, String.valueOf(year));
		
		if(logDir.exists() == false) {
			logDir.mkdirs();
		}
		
		String localAddr;
		
		try {
			localAddr = InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			localAddr = "localhost";
		}
		
		String fileName = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + localAddr + "']/NAME", IVRDefault.IVR_SERVER_NAME) + "_" + year + String.format("%02d", month) + String.format("%02d", day) + ".log";
		
		File logFullPath = new File(logDir, fileName);
		
		return logFullPath.getAbsolutePath();
	}
	
	public String getErrorFullPath(Document ivrConfig) {
		
		String logDirStr = XMLHandler.getXmlStr(ivrConfig, "//LOG/PATH", IVRDefault.IVR_LOG_PATH);
		
		Calendar cal = Calendar.getInstance();
		int year = cal.get(Calendar.YEAR);
		int month = cal.get(Calendar.MONTH) + 1;
		int day = cal.get(Calendar.DAY_OF_MONTH);
		
		File logDir = new File(logDirStr, String.valueOf(year));
		
		if(logDir.exists() == false) {
			logDir.mkdirs();
		}
		
		String localAddr;
		
		try {
			localAddr = InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			localAddr = "localhost";
		}
		
		String fileName = XMLHandler.getXmlStr(ivrConfig, "//IVRSERVER[@IP='" + localAddr + "']/NAME", IVRDefault.IVR_SERVER_NAME) + "_ERROR_" + year + String.format("%02d", month) + String.format("%02d", day) + ".log";
		
		File logFullPath = new File(logDir, fileName);
		
		return logFullPath.getAbsolutePath();
	}
	
	private static SimpleDateFormat contextDateFormat = new SimpleDateFormat("yyyyMMdd");
	
	public static String getToday() {
		return contextDateFormat.format(new Date());
	}
	
	public static int getSessionCount() {
		if(_instance == null) {
			_instance = new IVRSessionManager();
		}
		
		 return _instance.sessionMap.size();
	}
}
