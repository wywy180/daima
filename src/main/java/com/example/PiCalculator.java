import java.io.*;
import java.math.BigInteger;

public class PiCalculator {
    public static void main(String[] args) {
        int digits = 1000000;
        if (args.length > 0) {
            try {
                digits = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("无效的数字参数，使用默认值1000000");
            }
        }
        
        try {
            System.out.println("开始计算圆周率前 " + digits + " 位...");
            long startTime = System.currentTimeMillis();
            
            String pi = calculatePiChudnovsky(digits);
            
            long endTime = System.currentTimeMillis();
            System.out.println("计算完成！耗时: " + (endTime - startTime) + " 毫秒");
            
            String filename = "pi_" + digits + "_digits.txt";
            writeToFile(filename, pi);
            System.out.println("已保存到文件: " + filename);
            System.out.println("文件大小: " + new File(filename).length() + " 字节");
            
            System.out.println("\n前100位圆周率:");
            System.out.println(pi.substring(0, Math.min(100, pi.length())));
            
        } catch (Exception e) {
            System.err.println("计算错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static String calculatePiChudnovsky(int digits) {
        int precision = digits + 50;
        int iterations = (int) Math.ceil((digits + 50) / 14.0);
        
        BigInteger one = BigInteger.ONE;
        BigInteger two = BigInteger.valueOf(2);
        BigInteger three = BigInteger.valueOf(3);
        BigInteger four = BigInteger.valueOf(4);
        BigInteger six = BigInteger.valueOf(6);
        BigInteger sixteen = BigInteger.valueOf(16);
        BigInteger C = BigInteger.valueOf(13591409);
        BigInteger D = BigInteger.valueOf(545140134);
        BigInteger K = BigInteger.valueOf(640320);
        BigInteger K3 = K.pow(3);
        
        BigInteger S = BigInteger.ZERO;
        BigInteger denominator = one;
        
        System.out.println("Chudnovsky算法，迭代次数: " + iterations);
        
        for (int i = 0; i < iterations; i++) {
            if (i % 100 == 0) {
                System.out.println("迭代进度: " + i + " / " + iterations);
            }
            
            BigInteger numerator = C.add(D.multiply(BigInteger.valueOf(i)));
            
            if (i % 2 != 0) {
                numerator = numerator.negate();
            }
            
            S = S.add(numerator.multiply(denominator));
            
            BigInteger three_i = three.pow(i);
            BigInteger factorial_i = factorial(i);
            BigInteger factorial_3i = factorial(3 * i);
            
            denominator = denominator.multiply(factorial_i).multiply(three_i).multiply(factorial_3i);
            
            if (i > 0) {
                denominator = denominator.divide(factorial(i - 1)).divide(three.pow(i - 1)).divide(factorial(3 * (i - 1)));
            }
        }
        
        BigInteger sqrtC = isqrt(K3.shiftRight(3));
        BigInteger A = K.multiply(sixteen).multiply(sqrtC);
        BigInteger B = K.pow(2);
        
        BigInteger result = A.multiply(S);
        
        String piStr = divide(result.toString(), B.toString(), precision);
        
        if (piStr.length() > digits + 1) {
            piStr = piStr.substring(0, digits + 1);
        }
        
        return piStr;
    }
    
    private static BigInteger factorial(int n) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }
    
    private static BigInteger isqrt(BigInteger n) {
        if (n.compareTo(BigInteger.ZERO) < 0) {
            throw new IllegalArgumentException("Square root of negative number");
        }
        if (n.compareTo(BigInteger.ONE) <= 0) {
            return n;
        }
        
        BigInteger x = n;
        BigInteger y = x.add(BigInteger.ONE).shiftRight(1);
        
        while (y.compareTo(x) < 0) {
            x = y;
            y = x.add(n.divide(x)).shiftRight(1);
        }
        
        return x;
    }
    
    private static String divide(String dividend, String divisor, int precision) {
        StringBuilder result = new StringBuilder();
        StringBuilder remainder = new StringBuilder();
        
        int index = 0;
        while (index < dividend.length() || remainder.length() > 0) {
            if (remainder.length() == 0 && index < dividend.length()) {
                remainder.append(dividend.charAt(index++));
            }
            
            String remStr = remainder.toString();
            if (remStr.length() > 0 && remStr.charAt(0) == '0' && remStr.length() > 1) {
                remainder = new StringBuilder(remStr.substring(1));
                remStr = remainder.toString();
            }
            
            BigInteger rem = new BigInteger(remStr.length() > 0 ? remStr : "0");
            BigInteger div = new BigInteger(divisor);
            
            if (rem.compareTo(div) < 0) {
                if (index < dividend.length() || result.length() > 0) {
                    result.append('0');
                }
                if (index < dividend.length()) {
                    remainder.append(dividend.charAt(index++));
                }
                continue;
            }
            
            int digit = 0;
            while (rem.compareTo(div) >= 0) {
                rem = rem.subtract(div);
                digit++;
            }
            
            result.append(digit);
            
            remainder = new StringBuilder();
            if (!rem.equals(BigInteger.ZERO)) {
                remainder.append(rem.toString());
            }
            
            if (index < dividend.length()) {
                remainder.append(dividend.charAt(index++));
            }
            
            if (result.length() - 1 >= precision) {
                break;
            }
        }
        
        while (result.length() <= 1) {
            result.insert(0, '0');
        }
        
        int decimalIndex = 1;
        StringBuilder finalResult = new StringBuilder();
        finalResult.append(result.charAt(0));
        finalResult.append('.');
        
        for (int i = 1; i < result.length() && finalResult.length() - 2 < precision; i++) {
            finalResult.append(result.charAt(i));
        }
        
        while (finalResult.length() - 2 < precision) {
            finalResult.append('0');
        }
        
        return finalResult.toString();
    }
    
    private static void writeToFile(String filename, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(content);
        }
    }
}
