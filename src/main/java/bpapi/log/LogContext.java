package bpapi.log;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;

public class LogContext {
	
	public String logDate;

	public String logFullPath;
	public String errorFullPath;
	
	public long lastAccessTime;
		
	public FileOutputStream out;
	public FileOutputStream error;

	public LogContext(String logDate, String logFullPath, String errorFullPath) {

		this.logDate = logDate;
		
		this.logFullPath = logFullPath;
		
		try {
			out = new FileOutputStream(logFullPath, true);
		} catch (FileNotFoundException ignore) {
			ignore.printStackTrace();
		}

		this.errorFullPath = errorFullPath;
		
		try {
			error = new FileOutputStream(errorFullPath, true);
		} catch (FileNotFoundException ignore) {
			ignore.printStackTrace();
		}
		
		lastAccessTime = System.currentTimeMillis();
	}

	public void obsolete() {
		try { if(out != null) out.close(); }catch(Exception ignore) {}
		try { if(error != null) error.close(); }catch(Exception ignore) {}
	}
	
	public void updateLastAccessTime() {
		lastAccessTime = System.currentTimeMillis();
	}

	public long getLastAccessTime() {
		return lastAccessTime;
	}
	
	@Override
	public String toString() {
		return logFullPath + "[" + out + "] " + lastAccessTime;
	}
}
