
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author student
 */
public class Lab21 {
    public static void main(String[] args) {
        Complex a = new Complex(1.0, 2.0);
        Complex b = new Complex(3.0, 4.0);

        // Addition
        Complex c = new Complex(a);
        c.add(b);
        c.print();

        // Subtraction
        c = new Complex(a);
        c.minus(b);
        c.print();

        // Multiplication
        c = new Complex(a);
        c.multiply(b);
        c.print();

        // Division
        c = new Complex(a);
        c.divide(b);
        c.print();
    }
}

class Complex {
    private double r, i;

    Complex(double r, double i) {
        this.r = r;
        this.i = i;
    }

    Complex(Complex c) {
        this(c.r, c.i);
    }

    public void add(Complex c) {
        r += c.r;
        i += c.i;
    }

    public void minus(Complex c) {
        r -= c.r;
        i -= c.i;
    }

    public void multiply(Complex c) {
        double tmp1 = this.r * c.r - this.i * c.i;
        double tmp2 = this.r * c.i + this.i * c.r;
        this.r = tmp1;
        this.i = tmp2;
    }

    public void divide(Complex c) {
        double denom = c.r * c.r + c.i * c.i;
        double tmp1 = (this.r * c.r + this.i * c.i) / denom;
        double tmp2 = (this.i * c.r - this.r * c.i) / denom;
        this.r = tmp1;
        this.i = tmp2;
    }

    public void print() {
        if (i >= 0)
            System.out.println(r + " + " + i + "i");
        else
            System.out.println(r + " - " + (-i) + "i");
    }
}
