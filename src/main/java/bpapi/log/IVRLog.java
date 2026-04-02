package bpapi.log;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import bpapi.dto.HeaderDto;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;

@SuppressWarnings("rawtypes")
public class IVRLog {

	private static final String LOG_DELEMITER = " : ";
	
	public static String getStackTrace(Throwable t){
		
		try(StringWriter strWriter = new StringWriter();
			PrintWriter writer = new PrintWriter(strWriter)){
			t.printStackTrace(writer);
			return strWriter.toString();
			
		} catch (IOException e) {
			return "";
		}
	}
	
	public static final int MAX_STACK_ELEM_COUNT = 5;
	
	public static String getInlineStackTrace(Throwable t) {
		
		StringBuilder builder = new StringBuilder();
		
		StackTraceElement[] stack = t.getStackTrace();
		
		builder.append(t.getClass().getCanonicalName() + ": " + t.getMessage() + " ");
		
		for(int i = 0; i < stack.length; i++) {
			builder.append("> " + stack[i].getClassName() + "." + stack[i].getMethodName() + "(" + stack[i].getLineNumber() + ")");
			if(i >= MAX_STACK_ELEM_COUNT) break;
		}
		
		return builder.toString();
	}
	
	public synchronized static void error(IVRSession session, Class caller, String log) {
		error(session, caller, log, null);
	}
	
	public synchronized static void error(IVRSession session, Class caller, String log, Throwable t) {
		
		HeaderDto header 		= session.getHeader();
		LogContext logContext 	= session.getLogContext();
		
		String callKey 		= header.getUcid(); 
		String dnis 		= header.getDnis(); 
		String ani 			= header.getAni();
		String serviceCode	= (header.getServiceCode() == null?"    ":header.getServiceCode());

		String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
					 	callKey + LOG_DELEMITER + 
					 	dnis + LOG_DELEMITER + 
						maskAni(ani) + LOG_DELEMITER + 
					 	serviceCode + LOG_DELEMITER + 
					 	0 + LOG_DELEMITER + 
					 	LogType.ERROR + LOG_DELEMITER + 
					 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

		try {
			writeLog(logContext.error, logMsg);
			
			if(t != null) {
				writeLog(logContext.error, getStackTrace(t));
			}
		}catch(Exception e) {
			logContext.error = null;
		}
			
		try {
			writeLog(logContext.out, logMsg + (t != null ? " " + getInlineStackTrace(t) : ""));
		} catch (IOException e) {
			logContext.out = null;
		}
	}
	
	public synchronized static void error(IVRSession session, String depth, Class caller, LogType logType, String log, Throwable t) {

		HeaderDto header 		= session.getHeader();
		LogContext logContext 	= session.getLogContext();
		
		String callKey 		= header.getUcid(); 
		String dnis 		= header.getDnis(); 
		String ani 			= header.getAni();
		String serviceCode	= (header.getServiceCode() == null?"    ":header.getServiceCode());

		String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
					 	callKey + LOG_DELEMITER + 
					 	dnis + LOG_DELEMITER + 
					 	maskAni(ani) + LOG_DELEMITER + 
					 	serviceCode + LOG_DELEMITER + 
					 	depth + LOG_DELEMITER + 
					 	logType + LOG_DELEMITER + 
					 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

		try {
			writeLog(logContext.error, logMsg);
			
			if(t != null) {
				writeLog(logContext.error, getStackTrace(t));
			}
		}catch(Exception e) {
			logContext.error = null;
		}
		
		try {
			writeLog(logContext.out, logMsg + (t != null ? " " + getInlineStackTrace(t) : ""));
		} catch (Exception e) {
			logContext.error = null;
		}
	}

	public static void error(Class caller, String log) {
		
		LogContext logContext = IVRSessionManager.getLogContextInstance();
		error(logContext, caller, log);
	}
	
	public synchronized static void error(LogContext logContext, Class caller, String log) { 
		
		if(logContext != null) {
			
			String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	"    " + LOG_DELEMITER + 
				 	0 + LOG_DELEMITER + 
				 	LogType.USER + LOG_DELEMITER + 
				 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

			try {
				writeLog(logContext.error, logMsg);
			} catch (Exception e) {
				logContext.error = null;
			}
			
			try {
				writeLog(logContext.out, logMsg);
			} catch (IOException e) {
				logContext.error = null;
			}
			
		}else {
			
			System.out.println(caller.getSimpleName() + " " + log);
		}
	}
	
	public static void error(Class caller, String log, Throwable t) {
		
		LogContext logContext = IVRSessionManager.getLogContextInstance();
		error(logContext, caller, log, t);
	}
	
	public synchronized static void error(LogContext logContext, Class caller, String log, Throwable t) {
		
		if(logContext != null) {
			
			String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	"    " + LOG_DELEMITER + 
				 	0 + LOG_DELEMITER + 
				 	LogType.USER + LOG_DELEMITER + 
				 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

			try {
				writeLog(logContext.error, logMsg);
				if(t != null) {
					writeLog(logContext.error, getStackTrace(t));
				}
			}catch(Exception e) {
				logContext.error = null;
			}
			
			try {
				writeLog(logContext.out, logMsg + (t != null ? " " + getInlineStackTrace(t) : ""));
			} catch (Exception e) {
				logContext.out = null;
			}
			
		}else {
			
			System.out.println(caller.getSimpleName() + " " + log);
		}
	}
	
	public static void log(Class caller, String log) {
		
		LogContext logContext = IVRSessionManager.getLogContextInstance();
		log(logContext, caller, log);
	}
	
	public synchronized static void log(LogContext logContext, Class caller, String log) {
		
		
		if(logContext != null) {
			
			String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	" " + LOG_DELEMITER + 
				 	"    " + LOG_DELEMITER + 
				 	0 + LOG_DELEMITER + 
				 	LogType.USER + LOG_DELEMITER + 
				 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

			try {
				writeLog(logContext.out, logMsg);
			} catch (Exception e) {
				logContext.out = null;
			}
			
		}else {
			
			System.out.println(caller.getSimpleName() + " " + log);
		}
	}
	
	public synchronized static void log(IVRSession session, Class caller, String log) {

		HeaderDto header 		= session.getHeader();
		LogContext logContext 	= session.getLogContext();
		
		String callKey 		= header.getUcid(); 
		String dnis 		= header.getDnis(); 
		String ani 			= header.getAni();
		String serviceCode	= (header.getServiceCode() == null?"    ":header.getServiceCode());

		String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
			 	callKey + LOG_DELEMITER + 
			 	dnis + LOG_DELEMITER + 
			 	maskAni(ani) + LOG_DELEMITER + 
			 	serviceCode + LOG_DELEMITER + 
			 	0 + LOG_DELEMITER + 
			 	LogType.USER + LOG_DELEMITER + 
			 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

		try {
			writeLog(logContext.out, logMsg);
		} catch (Exception e) {
			logContext.out = null;
		}	
	}
	
	public synchronized static void log(IVRSession session, String depth, Class caller, LogType logType, String log) {

		HeaderDto header 		= session.getHeader();
		LogContext logContext 	= session.getLogContext();
		
		String callKey 		= header.getUcid(); 
		String dnis 		= header.getDnis(); 
		String ani 			= header.getAni();
		String serviceCode	= (header.getServiceCode() == null?"    ":header.getServiceCode());

		String logMsg = getDate("yyyy-MM-dd HH:mm:ss.SSS") + LOG_DELEMITER + 
			 	callKey + LOG_DELEMITER + 
			 	dnis + LOG_DELEMITER + 
			 	maskAni(ani) + LOG_DELEMITER + 
			 	serviceCode + LOG_DELEMITER + 
			 	depth + LOG_DELEMITER + 
			 	logType + LOG_DELEMITER + 
			 	caller.getSimpleName() + LOG_DELEMITER + " " + log + "\n";

		try {
			writeLog(logContext.out, logMsg);
		} catch (Exception e) {
			logContext.out = null;
		}	
	}
	
	private static void writeLog(OutputStream out, String log) throws IOException {

		try {

			byte[] bytes = log.getBytes("UTF-8");

			out.write(bytes);
			out.flush();

		} catch (IOException e) {
			
			e.printStackTrace();
			System.err.append(log);
			
			throw e;
		}
	}
	
	public static String getDate(String pattern) {
		
		Date currentDate;
		SimpleDateFormat dFormat = new SimpleDateFormat(pattern);
		currentDate = new Date();
		
		return dFormat.format(currentDate);
	}
	
	 public static String maskAni(String ani) {
	        if (ani == null ||ani.length() < 7) {
	            return ani;
	        }
	        
	        int len = ani.length();
	        String prefix = ani.substring(0, len - 4);
	        return prefix + "****";
	    }
	
	
	public static void main(String[] args) {
		
		System.out.println(IVRLog.getStackTrace(new Exception("hi")));
		System.out.println(IVRLog.getInlineStackTrace(new Exception("hi")));
		
	}
}
