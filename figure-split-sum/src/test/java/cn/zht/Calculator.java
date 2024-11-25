package cn.zht;

import java.util.Scanner;

public class Calculator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("请输入一个算式（如 3 + 2），或输入 'exit' 退出：");
            String input = scanner.nextLine();
            
            if (input.equalsIgnoreCase("exit")) {
                System.out.println("退出计算器...");
                break;
            }
            
            try {
                String[] tokens = input.split(" ");
                if (tokens.length != 3) {
                    System.out.println("输入格式错误，请按照 '数字 运算符 数字' 的格式输入。");
                    continue;
                }

                double num1 = Double.parseDouble(tokens[0]);
                double num2 = Double.parseDouble(tokens[2]);
                String operator = tokens[1];

                double result = 0;
                switch (operator) {
                    case "+":
                        result = num1 + num2;
                        break;
                    case "-":
                        result = num1 - num2;
                        break;
                    case "*":
                        result = num1 * num2;
                        break;
                    case "/":
                        if (num2 == 0) {
                            System.out.println("除数不能为0！");
                            continue;
                        }
                        result = num1 / num2;
                        break;
                    default:
                        System.out.println("不支持的运算符，请使用 +, -, *, / 中的一种。");
                        continue;
                }
                result = Math.round(result * 100.0) / 100.0;

                System.out.println("结果: " + result);
            } catch (NumberFormatException e) {
                System.out.println("输入的数字无效，请重新输入。");
            } catch (Exception e) {
                System.out.println("发生错误，请检查输入格式。");
            }
        }
        scanner.close();
    }
}
