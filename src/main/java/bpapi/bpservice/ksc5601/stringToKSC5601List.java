package bpapi.bpservice.ksc5601;

import java.util.ArrayList;

import java.util.StringTokenizer;
import java.util.regex.Pattern;

public class stringToKSC5601List {

	public static final int HANGLE = 1;
	public static final int MONEY = 2;
	public static final int DATE_YYYY = 3;
	public static final int DATE_YYYYMMDD = 4;
	public static final int DATE_MMDD = 5;
	public static final int DATE_YY = 6;
	public static final int DATE_MM = 7;
	public static final int DATE_DD = 8;
	public static final int TIME_HHMMSS = 9;
	public static final int TIME_HHMM = 10;
	public static final int DIGIT = 11;
	public static final int COUNT_HAN = 12;
	public static final int COUNT_GAE = 13;
	public static final int COUNT_NUMBER = 14;
	public static final int COUNT_PERCENT = 15;
	public static final int DATE_YYYYMM = 16;	
	public static final int ADDRESS = 17;
	
	
	private static String CHAR = null;
	
	public static ArrayList<String> playVoice(int pType, String pValue) throws Exception
	{
		ArrayList<String> arrVoice = null;
		
		pValue = pValue.trim();
		
		 switch(pType)
		 {
		 case HANGLE :
			 CHAR = "v";
			 arrVoice = Playhan(pValue);
			 break;
		 case MONEY :
			 CHAR = "c";
			 arrVoice = PlayMoney(pValue);
 			 break;
		 case DATE_YYYY:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break;
		 case DATE_YYYYMM:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break; 
		 case DATE_YYYYMMDD:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break;
		 case DATE_YY:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break;	 
		 case DATE_MM:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break;	
		 case DATE_DD:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break;	
		 case DATE_MMDD:
			 CHAR = "c";
			 arrVoice = PlayDate(pType, pValue);
			 break;
		 case TIME_HHMMSS:
			 CHAR = "c";
			 arrVoice = PlayTime(pType, pValue);
			 break;	 
		 case TIME_HHMM:
			 CHAR = "c";
			 arrVoice = PlayTime(pType, pValue);
			 break;
		 case DIGIT:
			 CHAR = "v";
			 arrVoice = PlayDigitNumber(pValue);
			 break;
		 case COUNT_HAN:
			 CHAR = "c";
			 arrVoice = PlayCountHan(pValue);
			 break;
		 case COUNT_GAE:
			 CHAR = "c";
			 arrVoice = PlayCountGae(pValue);
			 break;
		 case COUNT_NUMBER:
			 CHAR = "c";
			 arrVoice = PlayCountNumber(pValue);
			 break;
		 case COUNT_PERCENT:
			 CHAR = "c";
			 arrVoice = PlayCountPercent(pValue);
			 break;			 
		 case ADDRESS:
			 arrVoice = PlayAddress(pValue);
			 break;
			 
		 default:
			 throw new Exception("playVoice unknown type");
			 
		 }
		 return arrVoice;
	}
	
	private static String CharToHex(char pChar){
		
		return StringToHex(new Character(pChar).toString());
	}
	
	private static String StringToHex(String pString){
		char[] hexString = null;
		try {
			hexString = Hex.encodeHex(pString.getBytes("MS949"));
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally{
			if(hexString == null)
				hexString = Hex.encodeHex(pString.getBytes());
		}
		
		return String.format("%s%s", CHAR, new String(hexString).toUpperCase());
	}
	
	public static String HexToString(String pString){
		
		byte[] hexString = null;
		try {
			
			hexString = Hex.decodeHex(pString.toCharArray());
			
		} catch (Exception e) {
			e.printStackTrace();
		} 
		
		return String.format("%s", new String(hexString));
	}
	
	private static ArrayList<String> Playhan(String strValue )
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		String strTemp = "";
		
		int nIndex = 0, nNameSize=0;
		
		strTemp = strValue.replace(".", "쩜");
		
		strTemp = strTemp.toUpperCase();
		char[] arrTemp = strTemp.toCharArray();
		
		if ( strTemp.length() <= 0 )
			return arrVoice;
		else if ( strTemp.length() > 255 )
			return arrVoice;
		
		strTemp.trim();
		
		nNameSize = strTemp.length();

		
		while(nIndex < nNameSize){
			
			if ( arrTemp[nIndex] == ' ' ) {
				nIndex++;
			}
			else if ( arrTemp[nIndex] == '-' ) {
				arrVoice.add(CharToHex('다'));
				arrVoice.add(CharToHex('시'));
				
				nIndex++;
			}
			else if ( arrTemp[nIndex] >= '0' && arrTemp[nIndex] <= 'z' ) {
				arrVoice.add(CharToHex(arrTemp[nIndex]));
				nIndex++;
			}
			else {
				arrVoice.add(CharToHex(arrTemp[nIndex]));
				nIndex ++;
			}
		}
		return arrVoice;
	}
	
	private static ArrayList<String> PlayMoney(String strValue ) throws Exception
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		int nNumberSize, turn;
		String strTemp, strMoney, strOldNum;
		String[] arrTurn = new String[8];
	
		strValue = strValue.replace(",", "");

		if( strValue.length() == 0 )
			strValue = "0";
		
		try{
			double dTemp = Double.parseDouble(strValue);
			long iTemp = (long)dTemp;
			strMoney = String.valueOf(iTemp);
		}catch(Exception e){
			throw e;
		}
		
		nNumberSize = strMoney.length();
		
		if( (nNumberSize % 2) == 1 )
			strMoney = "0" + strMoney;

		turn = strMoney.length()/2;

		
		for(int i = 0; i < turn; i++)
		{
			arrTurn[i] = strMoney.substring(i*2, (i*2)+2);
	    }
		
		strOldNum = "00";
		turn = 0;
		
		switch(strMoney.length()) {
		case 16:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 14:
			if( strOldNum.equals("00") ||  arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".j"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 12:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 10:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".a"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 8:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 6:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".m"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 4:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 2:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".won"));			
			} else if( arrTurn[turn].equals("00") )
			{
				if(arrVoice.size() <= 0) {
					strTemp = "00";
					arrVoice.add(StringToHex(strTemp));			// ��
					strTemp = "00";
					arrVoice.add(StringToHex(strTemp+".won"));	// ��
				} else {
					arrVoice.add(StringToHex("00.won"));
				}
			}
			
			break;
		default : break;
		}
		
		
		return arrVoice;
	}
	
	private static ArrayList<String> PlayDate(int pType, String strValue ) throws Exception
	{
		String strTemp;
		
		strValue = strValue.replace("/", "");
		
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		switch(pType) {
		case DATE_YYYY:
			if( strValue.length() == 4 ) {
				strTemp = strValue.substring(0,2);
				arrVoice.add(StringToHex(strTemp+".b"));
				strTemp = strValue.substring(2,4);
				arrVoice.add(StringToHex(strTemp+".yea"));
			} else{
				throw new Exception("DATE_YYYY length error [" + strValue +"]");
			}
			break;
		case DATE_YYYYMMDD:
			if( strValue.length() == 8 ) {
				strTemp = strValue.substring(0,2);
				arrVoice.add(StringToHex(strTemp+".b"));
				strTemp = strValue.substring(2,4);
				arrVoice.add(StringToHex(strTemp+".yea"));
				strTemp = strValue.substring(4, 6);
				arrVoice.add(StringToHex(strTemp+".mon"));
				strTemp = strValue.substring(6, 8);
				arrVoice.add(StringToHex(strTemp+".day"));
			}else {
				throw new Exception("DATE_YYYYMMDD length error [" + strValue +"]");
			}
			break;
		case DATE_YYYYMM:
			if( strValue.length() == 6 ) {
				strTemp = strValue.substring(0,2);
				arrVoice.add(StringToHex(strTemp+".b"));
				strTemp = strValue.substring(2,4);
				arrVoice.add(StringToHex(strTemp+".yea"));
				strTemp = strValue.substring(4, 6);
				arrVoice.add(StringToHex(strTemp+".mon"));
			}else {
				throw new Exception("DATE_YYYYMM length error [" + strValue +"]");
			}
			break;
		case DATE_MMDD:
			if( strValue.length() == 4 ) {
				strTemp = strValue.substring(0, 2);
				arrVoice.add(StringToHex(strTemp+".mon"));
				strTemp = strValue.substring(2, 4);
				arrVoice.add(StringToHex(strTemp+".day"));
			} else {
				throw new Exception("DATE_MMDD length error [" + strValue +"]");
			}	
			break;
		case DATE_YY:
			if( strValue.length() == 2 ) {
				strTemp = strValue.substring(0, 2);
				arrVoice.add(StringToHex(strTemp+".yea"));
			} else {
				throw new Exception("DATE_YY length error [" + strValue +"]");
			}	
			break;
		case DATE_MM:
			if( strValue.length() == 2 ) {
				strTemp = strValue.substring(0, 2);
				arrVoice.add(StringToHex(strTemp+".mon"));
			} else {
				throw new Exception("DATE_MM length error [" + strValue +"]");
			}	
			break;
		case DATE_DD:
			if( strValue.length() == 2 ) {
				strTemp = strValue.substring(0, 2);
				arrVoice.add(StringToHex(strTemp+".day"));
			} else {
				throw new Exception("DATE_DD length error [" + strValue +"]");
			}	
			break;
		}
		
		return arrVoice;
		
	}
	
	private static ArrayList<String> PlayTime(int pType, String strValue ) throws Exception
	{
		int nHour, nMin, nSec;
		
		String strTemp;
		
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		switch(pType) {
		case TIME_HHMMSS:
			if( strValue.length() == 6 ) {
				strTemp = strValue.substring(0,2);
				nHour = Integer.parseInt(strTemp);
				if( 0 <= nHour && nHour <= 23 )
					arrVoice.add(StringToHex(strTemp+".hou"));
				strTemp = strValue.substring(2,4);
				nMin = Integer.parseInt(strTemp);
				if( 1<= nMin && nMin <=59)
					arrVoice.add(StringToHex(strTemp+".min"));
				strTemp = strValue.substring(4,6);
				nSec = Integer.parseInt(strTemp);
				if( 1<= nSec && nSec <= 59 )
					arrVoice.add(StringToHex(strTemp+".sec"));
			} else {
				throw new Exception("TIME_HHMMSS length error [" + strValue +"]");
			}	
			break;
		case TIME_HHMM:
			if( strValue.length() == 4 ) {
				strTemp = strValue.substring(0,2);
				nHour = Integer.parseInt(strTemp);
				if( 0 <= nHour && nHour <= 23 )
					arrVoice.add(StringToHex(strTemp+".hou"));
				strTemp = strValue.substring(2,4);
				nMin = Integer.parseInt(strTemp);
				if( 1<= nMin && nMin <=59)
					arrVoice.add(StringToHex(strTemp+".min"));
			} else {
				throw new Exception("TIME_HHMM length error [" + strValue +"]");
			}	
			break;
		
		}
		
		return arrVoice;
		
	}
	
	private static ArrayList<String> PlayDigitNumber(String strValue ) throws Exception
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		char[] arrTemp = strValue.toCharArray();
		
		for(int i=0 ; i<strValue.length() ; i++)
		{
			try {
				if( Integer.parseInt(String.valueOf(arrTemp[i])) >= 0 && Integer.parseInt(String.valueOf(arrTemp[i]) ) <= 9) 
					arrVoice.add(CharToHex(arrTemp[i]));
			}catch(Exception e) {
				throw new Exception("PlayDigitNumber() Invalid number");
			}
			
		}
		
		return arrVoice;
	}
	
	private static ArrayList<String> PlayCountHan( String strValue ) throws Exception
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		int nNumberSize, turn;
		String strTemp, strMoney, strOldNum;
		String[] arrTurn = new String[8];
		
	
		try{
			long iTemp = Long.parseLong(strValue);
			strMoney = String.valueOf(iTemp);
		}catch(Exception e){
			throw e;
		}
		
		nNumberSize = strMoney.length();
		
		if( (nNumberSize % 2) == 1 )
			strMoney = "0" + strMoney;

		turn = strMoney.length()/2;

		
		for(int i = 0; i < turn; i++)
		{
			arrTurn[i] = strMoney.substring(i*2, (i*2)+2);
	    }
		
		strOldNum = "00";
		turn = 0;
		
		switch(strMoney.length()) {
		case 16:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 14:
			if( strOldNum.equals("00") ||  arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".j"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 12:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 10:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".a"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 8:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 6:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".m"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 4:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 2:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".han"));
			} else if( arrTurn[turn].equals("00") )
			{
				if(Long.parseLong(strValue) == 0) {
					strTemp = "00";
					arrVoice.add(StringToHex(strTemp));			// ��
				}
				
			}
			
			break;
		default : break;
		}
		
		
		return arrVoice;
	}
	
	private static ArrayList<String> PlayCountGae( String strValue ) throws Exception
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		int nNumberSize, turn;
		String strTemp, strMoney, strOldNum;
		String[] arrTurn = new String[8];
		
	
		try{
			long iTemp = Long.parseLong(strValue);
			strMoney = String.valueOf(iTemp);
		}catch(Exception e){
			throw e;
		}
		
		nNumberSize = strMoney.length();
		
		if( (nNumberSize % 2) == 1 )
			strMoney = "0" + strMoney;

		turn = strMoney.length()/2;

		
		for(int i = 0; i < turn; i++)
		{
			arrTurn[i] = strMoney.substring(i*2, (i*2)+2);
	    }
		
		strOldNum = "00";
		turn = 0;
		
		switch(strMoney.length()) {
		case 16:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 14:
			if( strOldNum.equals("00") ||  arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".j"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 12:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 10:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".a"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 8:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 6:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".m"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 4:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 2:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".doz"));
			} else if( arrTurn[turn].equals("00") )
			{
				if(arrVoice.size() <= 0) {
					strTemp = "00";
					arrVoice.add(StringToHex(strTemp));			// ��
					strTemp = "00";
					arrVoice.add(StringToHex(strTemp+".doz"));	// 媛�
				} else {
					arrVoice.add(StringToHex("00.doz"));
				}
			}
			
			break;
		default : break;
		}
		
		
		return arrVoice;
	}
	
	private static ArrayList<String> PlayCountNumber( String strValue ) throws Exception
	{	
	
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		int nNumberSize, turn;
		String strTemp, strMoney, strOldNum;
		String[] arrTurn = new String[8];
		
		strValue = strValue.replace(",", "");

		try{
			double dTemp = Double.parseDouble(strValue);
			long iTemp = (long)dTemp;
			strMoney = String.valueOf(iTemp);
		}catch(Exception e){
			throw e;
		}
		
		nNumberSize = strMoney.length();
		
		if( (nNumberSize % 2) == 1 )
			strMoney = "0" + strMoney;

		turn = strMoney.length()/2;

		
		for(int i = 0; i < turn; i++)
		{
			arrTurn[i] = strMoney.substring(i*2, (i*2)+2);
	    }
		
		strOldNum = "00";
		turn = 0;
		
		switch(strMoney.length()) {
		case 16:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 14:
			if( strOldNum.equals("00") ||  arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".j"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 12:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 10:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".a"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 8:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 6:
			if( !strOldNum.equals("00") ||  !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".m"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 4:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				arrVoice.add(StringToHex(strTemp+".b"));
			}
			strOldNum = arrTurn[turn];
			turn++;
		case 2:
			if( !arrTurn[turn].equals("00") )
			{
				strTemp = strMoney.substring(turn*2, (turn*2)+2);
				//arrVoice.add(StringToHex(strTemp));
				arrVoice.add(StringToHex(strTemp+".s"));
			} else if( arrTurn[turn].equals("00") )
			{
				if(Double.parseDouble(strValue) == 0) {
					strTemp = "00";
					arrVoice.add(StringToHex(strTemp));			// ��
				}
			}
			
			break;
		default : break;
		}
	
		return arrVoice;
	}
	
	
	private static ArrayList<String> PlayCountPercent( String strValue ) throws Exception
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		String strConValue = null, strHeadTemp = null, strTailTemp = null;
		
		try{
			float iTemp = Float.parseFloat(strValue);
			strConValue = String.valueOf(iTemp);
		}catch(Exception e){
			throw e;
		}
		
		if( !strValue.contains(".") ) {
		
			arrVoice = PlayCountNumber(strConValue);
		
		} else {
			
			StringTokenizer stringTokenizer = new StringTokenizer(strConValue, ".");
			while(stringTokenizer.hasMoreElements()) {
				strHeadTemp = stringTokenizer.nextToken();
				strTailTemp = stringTokenizer.nextToken();
			}
			arrVoice.addAll(PlayCountNumber(strHeadTemp));
			
			if( strTailTemp.length() > 0 && Integer.parseInt(strTailTemp) > 0){
				CHAR = "v";
				arrVoice.addAll(Playhan("쩜"));
				CHAR = "c";				
				
				arrVoice.addAll(PlayDigitNumber(strTailTemp));
			}
			
		}
		
		if( arrVoice.size() > 0 ){
			CHAR = "v";
			arrVoice.addAll(Playhan("퍼센트"));
		}
		
		return arrVoice;
	}
	
	/**
	 * 二쇱냼瑜��깆옄 �뚮젅���쒕떎.
	 * @param strValue : 二쇱냼
	 * @return : ArrayList Ments
	 * @throws Exception
	 */
	private static ArrayList<String> PlayAddress( String strValue ) throws Exception
	{
		ArrayList<String> arrVoice = new ArrayList<String>();
		
		boolean bNumberChk = false;
		boolean bCharChk = false; 
		
		String szTempBuff = "";
		
		for (int i = 0; i < strValue.length(); i++) {
			
			String szTemp = String.valueOf(strValue.charAt(i));
			
			if (Pattern.matches("[0-9]", szTemp)){
				
				if( bCharChk){
					for (String szMent : playVoice(stringToKSC5601List.HANGLE, szTempBuff))
						arrVoice.add(szMent);
					
					szTempBuff = "";
				}
				
				bNumberChk = true;
				bCharChk = false;
				
			}else if (Pattern.matches("[A-Z]", szTemp)
					|| Pattern.matches("[a-z]", szTemp)
					|| Pattern.matches("[媛���", szTemp)
					|| szTemp.equals("-")) {
				
				if( bNumberChk ){
					for (String szMent : playVoice(stringToKSC5601List.COUNT_NUMBER, szTempBuff))
						arrVoice.add(szMent);
					
					szTempBuff = "";
				}
				
				bNumberChk = false;	
				bCharChk = true;	
			}
			
			szTempBuff = szTempBuff.concat(szTemp);
		}
		
		if( szTempBuff.length() > 0){
			if(bNumberChk){
				for (String szMent : playVoice(stringToKSC5601List.COUNT_NUMBER, szTempBuff))
					arrVoice.add(szMent);
			}
			
			if( bCharChk){
				for (String szMent : playVoice(stringToKSC5601List.HANGLE, szTempBuff))
					arrVoice.add(szMent);
			}
		}
		return arrVoice;
	}
	
}

