
package bpapi.bpservice.ksc5601;

public class Hex {

    public static char[] encodeHex(byte data[])
    {
        int l = data.length;
        char out[] = new char[l << 1];
        int i = 0;
        int j = 0;
        for(; i < l; i++)
        {
            out[j++] = DIGITS[(240 & data[i]) >>> 4];
            out[j++] = DIGITS[15 & data[i]];
        }

        return out;
    }

    private static final char DIGITS[] = {
        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 
        'a', 'b', 'c', 'd', 'e', 'f'
    };
    
	protected static int toDigit(final char ch, final int index){
		final int digit = Character.digit(ch, 16);
		
		return digit;
	}
    
	public static byte[] decodeHex(char[] data){
		
		final int len = data.length;
		
		final byte[] out = new byte[len >> 1];

		// two characters form the hex value.
		for (int i = 0, j = 0; j < len; i++) {
			int f = toDigit(data[j], j) << 4;
			j++;
			f = f | toDigit(data[j], j);
			j++;
			out[i] = (byte) (f & 0xFF);
		}

		return out;
	}

}
