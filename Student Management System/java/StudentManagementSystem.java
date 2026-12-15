import java.util.Scanner;

public class StudentManagementSystem {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String studentName = "";
        int rollNumber = 0;
        int subject1 = 0;
        int subject2 = 0;
        int subject3 = 0;
        boolean studentAdded = false;

        while (true) {
            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add / Update Student");
            System.out.println("2. View Student Details");
            System.out.println("3. Calculate Result");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter student name: ");
                    studentName = input.nextLine();

                    System.out.print("Enter roll number: ");
                    rollNumber = input.nextInt();

                    System.out.print("Enter marks of subject 1: ");
                    subject1 = input.nextInt();

                    System.out.print("Enter marks of subject 2: ");
                    subject2 = input.nextInt();

                    System.out.print("Enter marks of subject 3: ");
                    subject3 = input.nextInt();

                    if (subject1 < 0 || subject1 > 100 ||
                        subject2 < 0 || subject2 > 100 ||
                        subject3 < 0 || subject3 > 100) {
                        System.out.println("Invalid marks! Enter marks between 0 and 100.");
                        studentAdded = false;
                    } else {
                        studentAdded = true;
                        System.out.println("Student added successfully!");
                    }
                    break;

                case 2:
                    if (studentAdded) {
                        System.out.println("\n--------- STUDENT DETAILS ---------");
                        System.out.println("Name: " + studentName);
                        System.out.println("Roll Number: " + rollNumber);
                        System.out.println("Subject 1: " + subject1);
                        System.out.println("Subject 2: " + subject2);
                        System.out.println("Subject 3: " + subject3);
                        System.out.println("-----------------------------------");
                    } else {
                        System.out.println("Please add a student first.");
                    }
                    break;

                case 3:
                    if (studentAdded) {
                        int total = subject1 + subject2 + subject3;
                        double percentage = total / 3.0;

                        System.out.println("\n--------- STUDENT RESULT ---------");
                        System.out.println("Student: " + studentName);
                        System.out.println("Total: " + total + " / 300");
                        System.out.println("Percentage: " + percentage + "%");

                        if (subject1 >= 33 && subject2 >= 33 && subject3 >= 33) {
                            System.out.println("Result: PASS");
                        } else {
                            System.out.println("Result: FAIL");
                        }
                        System.out.println("----------------------------------");
                    } else {
                        System.out.println("Please add a student first.");
                    }
                    break;

                case 4:
                    System.out.println("Thank you for using Student Management System!");
                    input.close();
                    return;

                default:
                    System.out.println("Invalid choice. Please enter 1, 2, 3 or 4.");
            }
        }
    }
}
