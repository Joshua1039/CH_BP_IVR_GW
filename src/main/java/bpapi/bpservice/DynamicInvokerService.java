package bpapi.bpservice;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import bpapi.dto.DynamicDto;
import bpapi.exception.errorCode;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.util.BPutil;

@Service
public class DynamicInvokerService {
	
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String DYNAMIC_PATH = "isiClient.";
    private static final String NEW_DYNAMIC_PATH = "bpapi.bpservice.DynamicInvokerService";
    
	public DynamicDto invokeMethod(DynamicDto dynamicdto) {
		
		IVRSession session = IVRSessionManager.getSession(dynamicdto.getHeader());
		
		try {
			String className = DYNAMIC_PATH + dynamicdto.getClassName();
			
	        // 1. 클래스 로드
            Class<?> clazz = Class.forName(className);
            Object instance = clazz.getDeclaredConstructor().newInstance();

            // 2. 메서드 탐색
            Method targetMethod = Arrays.stream(clazz.getMethods())
            	    .filter(m -> m.getName().equals(dynamicdto.getMethodName()))
            	    .filter(m -> m.getParameterCount() == dynamicdto.getInputData().size())
            	    .findFirst()
            	    .orElseThrow(() -> new NoSuchMethodException("Method not found: " + dynamicdto.getMethodName()));

            // 3. 파라미터 타입 확인 및 inputData 매핑
        	Class<?>[] paramTypes = targetMethod.getParameterTypes();
        	Object[] args = new Object[paramTypes.length];

        	// 4. 순서대로 String → 실제 타입으로 변환
        	for (int i = 0; i < paramTypes.length; i++) {
        	    String rawValue = (String) dynamicdto.getInputData().get(String.valueOf(i));
        	    args[i] = convertStringToType(rawValue, paramTypes[i]);
        	}

        	// 5. 메서드 호출
        	Object result = targetMethod.invoke(instance, args);

			IVRLog.log(session, getClass(), "result : " + result.toString());
        	
        	dynamicdto.setOutputData(result.toString());
        	
        	// 6. 결과 직렬화
//        	String responseJson = objectMapper.writeValueAsString(result);
//        	dynamicdto.setResponseData(responseJson);
        	
			dynamicdto.setHeader(BPutil.headerSet(dynamicdto.getHeader(), errorCode.SUCCESS));
            return dynamicdto;            
		}catch(Exception e) {
			IVRLog.error(session, getClass(), e.toString(), e);
			dynamicdto.setHeader(BPutil.headerSet(dynamicdto.getHeader(), errorCode.EXCEPTION_ERROR,e.toString()));
		}
		
		return dynamicdto;
    }
	
	
    private static Object convertStringToType(String value, Class<?> targetType) throws Exception {
        if (targetType == String.class) {
            return value;
        } else if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(value);
        } else if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(value);
        } else if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(value);
        } else if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(value);
        } else if (targetType == float.class || targetType == Float.class) {
            return Float.parseFloat(value);
        } else if (targetType == Map.class) {
            return objectMapper.readValue(value, Map.class);
        } else if (targetType == Hashtable.class) {
            // String → JSON 파싱 → Hashtable
            Map<String, String> tempMap = objectMapper.readValue(value, Map.class);
            return new Hashtable<>(tempMap);
        } else {
            // DTO 등 복합 객체
            return objectMapper.readValue(value, targetType);
        }
    }

}
