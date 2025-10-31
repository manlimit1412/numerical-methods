package lab8n3;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Polygon;
import javax.swing.JFrame;
import javax.swing.JPanel;


    abstract class AbstractDrawFunction extends JPanel{
        private Polygon p = new Polygon();
        protected AbstractDrawFunction ()
        {
            drawFunction();
            setBackground(Color.white);
        }
        public abstract double f(double x);
        public void drawFunction()
        {
            for (int x = -150; x <= 150; x++){
                p.addPoint(x+200, 200-(int)f(x));
            }
        }
        @Override
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            g.drawLine(10, 200, 390, 200);
            g.drawLine(200,30, 200, 390);
            g.drawLine(390, 200, 370, 190);
            g.drawLine(390, 200, 370, 210);
            g.drawLine(200, 30, 190, 50);
            g.drawLine(200, 30, 210, 50);
            g.drawString("X", 370, 170);
            g.drawString("Y", 220, 40);
            g.drawPolyline(p.xpoints, p.ypoints, p.npoints);
        }
    }
    class DrawSquare extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return x*x/100;
        }
    }
    
    class DrawSine extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return Math.sin(Math.toRadians(x))*20;
        }
    }
    class DrawCos extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return Math.cos(Math.toRadians(x))*20;
        }
    }
    class DrawTan extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return Math.tan(Math.toRadians(x));
        }
    }
    class DrawCosXSin extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return (Math.cos(Math.toRadians(x)) + 5*Math.sin(Math.toRadians(x)))*5;
        }
    }
    class DrawXCosSin extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return (5*Math.cos(Math.toRadians(x)) + Math.sin(Math.toRadians(x)))*5;
        }
    }
    class DrawLogSq extends AbstractDrawFunction{
        @Override
        public double f(double x) {
            return (Math.log(Math.toRadians(x)) + x*x)/100;
        }
    }
 class Lab8n3 extends JFrame
    {
        public Lab8n3()
            {
            getContentPane().setLayout(new GridLayout(2, 4, 5, 5));
            getContentPane().add(new DrawSquare());
            getContentPane().add(new DrawSine());
            getContentPane().add(new DrawCos());
            getContentPane().add(new DrawTan());
            getContentPane().add(new DrawCosXSin());
            getContentPane().add(new DrawXCosSin());
            getContentPane().add(new DrawLogSq());
            }
        public static void main(String[] args)
            {
                Lab8n3 frame = new Lab8n3();
                frame.setSize(400, 400);                
                frame.setTitle("Exercise 10.10");
                frame.setVisible(true);
            }
    }   
 