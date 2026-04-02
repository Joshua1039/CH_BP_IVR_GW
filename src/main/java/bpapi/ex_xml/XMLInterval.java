package bpapi.ex_xml;

import java.util.Date;

public class XMLInterval {

	public final int intervalSec;
	private long lastUpdateTime;
	
	public XMLInterval(int intervalSec) {
		
		this.intervalSec = intervalSec;
		
		lastUpdateTime = new Date().getTime();
	}
	
	public void updateLastUpdateTime() {
		lastUpdateTime = new Date().getTime();
	}
	
	public boolean isTimeToUpdate() {
		
		if(intervalSec < -1) return false;
		
		if(intervalSec == 0) return true;
		
		long now = new Date().getTime();
		long elapsedSec = (now - lastUpdateTime) / 1000;
		
		if(elapsedSec >= intervalSec) {
		
			return true;
		
		}else {
			
			return false;
		}
	}
}
