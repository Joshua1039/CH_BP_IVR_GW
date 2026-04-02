package test;

public class test {

	public static void main(String[] args) {
		String custId = "1234567890";
		System.out.println(custId.substring(0, 5) + "*".repeat(custId.length() - 5));
	}

}
