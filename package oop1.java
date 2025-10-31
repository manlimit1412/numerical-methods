import java.util.Scanner;
/**
 *
 * @author student
 */
public class Oop11 {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Enter : ");
        double fahrenheit = input.nextDouble();
        double celsius = (5.0/9.0) * (fahrenheit - 32);
        System.out.println("Celsius = " + celsius );
        
    }
    
}