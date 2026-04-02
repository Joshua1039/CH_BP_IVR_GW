package bpapi.controller;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.xml.sax.SAXException;

import bpapi.bpservice.DatabaseService;
import bpapi.dto.SocketDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;

@RestController
@RequestMapping("/db")
public class DatabaseController {

	private final DatabaseService databaseService;

    public DatabaseController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }
    
    
    @PostMapping("/selectagent")
    public SocketDto selectagent(@RequestBody SocketDto requestData) {

    	IVRSession session = IVRSessionManager.getSession(requestData.getHeader());

    	SocketDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				responseData = databaseService.selectAgent(requestData);		// service 실행
			}else {
				// header not setting error
				IVRLog.log(session, getClass(), "헤더 값이 들어있지 않습니다.");   
				responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_HEADER_NULL));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
			
		}
		return responseData;
	}
    
    
    @PostMapping("/callbackinsert")
    public SocketDto callBackinsert(@RequestBody SocketDto requestData) {

    	IVRSession session = IVRSessionManager.getSession(requestData.getHeader());
  
    	SocketDto responseData = requestData;
    	
		try {
			if (BPutil.headerCheck(requestData.getHeader())) {
				responseData = databaseService.callBackInsert(requestData);		// service 실행
			}else {
				// header not setting error
				IVRLog.log(session, getClass(), "헤더 값이 들어있지 않습니다.");   
				responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.INPUT_HEADER_NULL));
			}
		}catch(Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			responseData.setHeader(BPutil.headerSet(responseData.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
		}
		IVRLog.log(session, getClass(), "콜백 저장 결과 : [" + responseData.getHeader().getResultMessage() + "]");
		return responseData;
	}
        
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     		"custTel":"",
     *     		"serviceCode":"",
     *     		"custNo":"",
     *     		"agentSkill":"",
     *     		"ani":""
     *     },
     *     "responseBody":{
     *     								// map 형태
     *     }
     * }
     */
    @PostMapping("/gwave/callBack")
    public SocketDto insertCallBack(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.insertCallBack(socketdto);
		} catch (Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		} 
        
		
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    
    //테스트용 callBack
    @PostMapping("/gwave/callBack_test")
    public SocketDto insertCallBack_test(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
      	IVRLog.log(session, getClass(), "[테스트계] callBack_test START");  
		try {
			databaseService.insertCallBack_test(socketdto);
		} catch (Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		} 
        
		
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     		"custTel":"",
     *     		"serviceCode":"",
     *     		"custNo":"",
     *     		"agentSkill":"",
     *     		"ani":""
     *     },
     *     "responseBody":{
     *     								// map 형태
     *     }
     * }
     */
    @PostMapping("/gwave/callBackBL")
    public SocketDto insertCallBackBL(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.insertCallBackBL(socketdto);
		} catch (Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		} 
        
		
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    
    /**
      테스트계 테스트용 callBackBL
     */
    @PostMapping("/gwave/callBackBL_test")
    public SocketDto insertCallBackBL_test(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	IVRLog.log(session, getClass(), "[테스트계] callBackBL_test START");
		try {
			databaseService.insertCallBackBL_test(socketdto);
		} catch (Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		} 
        
		
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     		"masterKey":""
     *     },
     *     "responseBody":{
     *     		"cust_name":"",
     *     		"account":"",
     *     		"bank":"",
     *     		"owner":"",
     *     		"owner_regist":"",
     *     		"other_account":""
     *     }
     * }
     */
    @PostMapping("/gwave/agree")
    public SocketDto withdrawalAgree(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.withdrawalAgree(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
        
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     },
     *     "responseBody":{
     *     		"BlackYN":""
     *     }
     * }
     */
    @PostMapping("/app/blackList")
    public SocketDto checkBlackList(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.checkBlackList(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		}
        
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    /**
     테스트계 테스트용 blackList
     */
    @PostMapping("/app/blackList_test")
    public SocketDto checkBlackList_test(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	IVRLog.log(session, getClass(), "[테스트계] blackList_test START");
		try {
			databaseService.checkBlackList_test(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		}
        
		 IVRLog.log(session, getClass(), "[TEST] ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     		"globalid":""
     *     },
     *     "responseBody":{
     *     		"masterKey":""
     *     }
     * }
     */
    @PostMapping("/app/selectMasterkey")
    public SocketDto selectMasterkey(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.selectMasterKey(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		}
        
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
       // IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }

    
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     		"senariotype":"",
     *     		"accountno":"",
     *          "customerinfo":"",
     *          "resultmsg":"",
     *          "globalid":""
     *     },
     *     "responseBody":{
     *     }
     * }
     */
    @PostMapping("/app/updateAgreeCheck")
    public SocketDto updateAgreeCheck(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.updateAgreeCheck(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		}
        
        IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    /**
     * @param request data : JSON (SocketDto)
     * {
     * 		"header":{
     * 			"ani":"01075761807",
     * 			"dnis":"1300",
     * 			"ucid":"abc101010101"
     * 			"resultCode":"",		// 결과코드
     * 			"resultMessage":""		//결과 메시지
     * 		},
     *     "requestBody":{
     *     		"senariotype":"",
     *     		"cardvalid":"",
     *          "customerinfo":"",
     *          "resultmsg":"",
     *     		"cardno":"",
     *     		"globalid":""
     *     },
     *     "responseBody":{
     *     }
     * }
     */
    @PostMapping("/app/updateCreditCard")
    public SocketDto updateCreditCard(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.updateCreditCard(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		}
        
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());
      //  IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
    
    @PostMapping("/app/update3ja")
    public SocketDto update3ja(@RequestBody SocketDto socketdto) {
    	
    	IVRSession	session	= IVRSessionManager.getSession(socketdto.getHeader());
    	
		try {
			databaseService.update3ja(socketdto);
		} catch (ParserConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (SAXException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.FILE_NOT_FOUND));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			socketdto.setHeader(BPutil.headerSet(socketdto.getHeader(), errorCode.ERR_CONNECTION_REFUSED));
		}
		
		 IVRLog.log(session, getClass(), "ResultCode: " +socketdto.getHeader().getResultCode() +" ResultMessage:  "+ socketdto.getHeader().getResultMessage());  
    //    IVRLog.log(session, getClass(), socketdto.toJson());
        // getTTSFile 실행하여 결과 반환
        return socketdto;
    }
}
