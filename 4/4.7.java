/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.ArrayList;
import java.util.Scanner;
public class MinTwoSetSimple {
         public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int n = scanner.nextInt();

        if (n < 3 || n >= 1000) {
            scanner.close();
            return;
        }

        ArrayList<Integer> weights = new ArrayList<>();
        int total_sum = 0;

        for (int i = 0; i < n; i++) {
            int current_weight = scanner.nextInt();

            if (weights.contains(current_weight)) {
                System.out.println("Error: Duplicate value found (" + current_weight + "). Please try again.");
                scanner.close();
                return;
            }

            weights.add(current_weight);
            total_sum += current_weight;
        }

        ArrayList<Integer> possible_sums = new ArrayList<>();
        possible_sums.add(0);

        for (int weight : weights) {
            ArrayList<Integer> new_sums_to_add = new ArrayList<>();
            for (int sum : possible_sums) {
                new_sums_to_add.add(sum + weight);
            }
            possible_sums.addAll(new_sums_to_add);
        }

        int min_difference = Integer.MAX_VALUE;
        for (int sum_a : possible_sums) {
            int current_difference = Math.abs(total_sum - 2 * sum_a);
            if (current_difference < min_difference) {
                min_difference = current_difference;
            }
        }

        System.out.println(min_difference);

        scanner.close();
    }
}