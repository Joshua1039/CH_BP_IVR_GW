//import org.springframework.boot.test.context.SpringBootTest;
//
//import bpapi.Applications;
//
//
//@SpringBootTest(classes = Applications.class)
//public class LogTest {
//	
////	@Test
////	void logTest() {
////		
////		for (int i = 0; i < 50; i++) {
////			  int j = 0;
////			  Thread thread = new Thread(new Runnable() {
////	                @Override
////	              
////	                public void run() {
////	                    // 각 스레드가 실행할 작업
////	                	Random random = new Random();
////	                	int j = random.nextInt(1000);
////	                    System.out.println("Thread ID: " + Thread.currentThread().getId());
////	                    LogDto logdto = new LogDto();
////	        			headerDto hdto = new headerDto();
////	        			hdto.setAni("1");
////	        			hdto.setUcid(""+j);
////	        			hdto.setDnis("3");
////
////	        			logdto.setHeader(hdto);
////	        			logdto.setLogtext("END thread"+j);
////	        	     
////	        			LogService.log(BPutil.dtoToMap(logdto),LogType.USER, logdto.getLogtext());
////	                }
////	            });
////	            thread.start(); // 스레드 시작
////		}
////	}
//	/*
//	public static void main(String[] args) {
//		LogDto logdto = new LogDto();
//		headerDto hdto = new headerDto();
//
//		hdto.setAni("1");
//		double dValue = Math.random();
//		hdto.setUcid("" + (int) (dValue * 10));
//		hdto.setDnis("3");
//
//		logdto.setHeader(hdto);
//		logdto.setLogText("tttt");
//		LogService.infolog(logdto);
//	}
//	*/
//	
//}
