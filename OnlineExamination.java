import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.TimeUnit; // Used for simulation and display

/**
 * 1. User Class: Holds user profile and authentication data.
 */
class User {
    private String userId;
    private String password;
    private String name;
    private String email;

    public User(String userId, String password, String name, String email) {
        this.userId = userId;
        this.password = password;
        this.name = name;
        this.email = email;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    // Setters for Profile Update
    public void setPassword(String password) { this.password = password; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return String.format("Name: %s\nEmail: %s\nUser ID: %s", name, email, userId);
    }
}

/**
 * 2. Question Class: Represents a single MCQ.
 */
class Question {
    private String text;
    private List<String> options;
    private char correctAnswer;

    public Question(String text, List<String> options, char correctAnswer) {
        this.text = text;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getText() { return text; }
    public List<String> getOptions() { return options; }
    public char getCorrectAnswer() { return correctAnswer; }

    public void displayQuestion(int number) {
        System.out.printf("%d. %s\n", number, text);
        char label = 'A';
        for (String option : options) {
            System.out.printf("   (%c) %s\n", label++, option);
        }
    }
}

/**
 * 3. ExamSession Class: Manages the actual test, timer, and scoring.
 */
class ExamSession {
    private List<Question> questions;
    private Map<Integer, Character> userAnswers;
    private long startTime;
    private static final long TIME_LIMIT_MINUTES = 2; // Total time limit for the exam
    private static final long TIME_LIMIT_MS = TimeUnit.MINUTES.toMillis(TIME_LIMIT_MINUTES);

    public ExamSession() {
        this.questions = new ArrayList<>();
        this.userAnswers = new HashMap<>();
        initializeQuestions();
    }

    private void initializeQuestions() {
        // Load dummy questions (MCQs)
        questions.add(new Question("Which Java keyword is used to prevent a class from being inherited?",
            List.of("static", "final", "abstract", "transient"), 'B'));
        questions.add(new Question("Which data structure is LIFO (Last In, First Out)?",
            List.of("Queue", "Array", "Stack", "List"), 'C'));
        questions.add(new Question("What is the default value of a boolean variable in Java?",
            List.of("true", "false", "0", "null"), 'B'));
        questions.add(new Question("Which method is used to start a thread in Java?",
            List.of("run()", "start()", "execute()", "init()"), 'B'));
        questions.add(new Question("What is the size of the short variable in Java?",
            List.of("8 bit", "16 bit", "32 bit", "64 bit"), 'B'));
    }

    public void startExam(Scanner scanner) {
        System.out.println("\n--- Starting Online Examination ---");
        System.out.printf("Total Questions: %d. Time Limit: %d minutes.\n", 
                          questions.size(), TIME_LIMIT_MINUTES);
        
        // Start the timer
        this.startTime = System.currentTimeMillis();
        long endTime = startTime + TIME_LIMIT_MS;

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            long timeRemaining = (endTime - System.currentTimeMillis());

            if (timeRemaining <= 0) {
                System.out.println("\n*** TIME IS UP! Auto-submitting the exam. ***");
                break;
            }

            System.out.println("\n-------------------------------------------");
            System.out.printf("Time Remaining: %d seconds\n", TimeUnit.MILLISECONDS.toSeconds(timeRemaining));
            q.displayQuestion(i + 1);

            char answer = readAnswer(scanner, i + 1);
            userAnswers.put(i + 1, answer);
        }
        
        System.out.println("\n*** Exam session concluded. Scoring results... ***");
        displayScore();
        userAnswers.clear(); // Reset for next session
    }

    /**
     * Helper method to read and validate the MCQ answer choice.
     */
    private char readAnswer(Scanner scanner, int qNum) {
        char choice = ' ';
        boolean valid = false;
        
        while (!valid) {
            System.out.print("Your answer (A, B, C, or D): ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.length() == 1 && input.charAt(0) >= 'A' && input.charAt(0) <= 'D') {
                choice = input.charAt(0);
                valid = true;
            } else {
                System.out.println("Invalid input. Please enter A, B, C, or D.");
            }
        }
        return choice;
    }

    public void displayScore() {
        int correctCount = 0;
        int totalAttempted = 0;

        for (int i = 0; i < questions.size(); i++) {
            int qNum = i + 1;
            Question q = questions.get(i);
            
            if (userAnswers.containsKey(qNum)) {
                totalAttempted++;
                char userAnswer = userAnswers.get(qNum);
                if (userAnswer == q.getCorrectAnswer()) {
                    correctCount++;
                }
            }
        }

        System.out.println("\n=============================================");
        System.out.println("                EXAM RESULTS                 ");
        System.out.println("=============================================");
        System.out.printf("Total Questions:    %d\n", questions.size());
        System.out.printf("Attempted:          %d\n", totalAttempted);
        System.out.printf("Correct Answers:    %d\n", correctCount);
        System.out.printf("Final Score:        %d / %d\n", correctCount, questions.size());
        System.out.println("=============================================");
    }
}

/**
 * 4. OnlineExamination Class: Main application flow, menu, and login.
 */
public class OnlineExamination {
    
    private Scanner scanner = new Scanner(System.in);
    private Map<String, User> userDatabase = new HashMap<>();
    private User currentUser = null;
    private ExamSession examSession = new ExamSession();

    public static void main(String[] args) {
        // --- COMMAND LINE INSTRUCTIONS FOR RUNNING ---
        // 1. Navigate to the directory containing OnlineExamination.java in your CMD.
        // 2. Compile: javac OnlineExamination.java
        // 3. Run: java -cp . OnlineExamination
        // ---------------------------------------------
        OnlineExamination app = new OnlineExamination();
        app.initializeData();
        app.run();
    }

    private void initializeData() {
        // Setup initial user (Login)
        userDatabase.put("student1", new User("student1", "pass123", "Alice Smith", "alice.s@test.com"));
        userDatabase.put("testuser", new User("testuser", "testpin", "Bob Johnson", "bob.j@test.com"));
        
        System.out.println("--- Welcome to the Online Examination System ---");
        System.out.println("Test Credentials: student1/pass123 or testuser/testpin");
    }

    public void run() {
        loginForm();

        if (currentUser == null) {
            System.out.println("System Shutdown.");
            scanner.close();
            return;
        }

        mainMenu();
        scanner.close();
    }

    // ===================================
    // Login Module
    // ===================================
    private void loginForm() {
        int attempts = 0;
        while (attempts < 3 && currentUser == null) {
            System.out.println("\n--- Login ---");
            System.out.print("Enter User ID: ");
            String userId = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            User user = userDatabase.get(userId);

            if (user != null && user.getPassword().equals(password)) {
                currentUser = user;
                System.out.println("\nLogin Successful! Welcome, " + currentUser.getName() + ".");
            } else {
                attempts++;
                System.out.println("Invalid credentials. Attempts left: " + (3 - attempts));
            }
        }
    }

    // ===================================
    // Main Menu Handler
    // ===================================
    private void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Start Examination");
            System.out.println("2. Update Profile");
            System.out.println("3. Update Password");
            System.out.println("4. Logout and Exit (Closing Session)");
            System.out.print("Enter choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        examSession.startExam(scanner);
                        break;
                    case 2:
                        updateProfile();
                        break;
                    case 3:
                        updatePassword();
                        break;
                    case 4:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numerical choice.");
                scanner.nextLine(); // Clear the invalid input
            }
        }
        System.out.println("\nSession closed. Thank you.");
    }

    // ===================================
    // Update Profile and Password
    // ===================================
    private void updateProfile() {
        System.out.println("\n--- Update Profile (Current) ---");
        System.out.println(currentUser);

        System.out.print("Enter New Name (or press Enter to skip): ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) {
            currentUser.setName(newName);
            System.out.println("Name updated.");
        }

        System.out.print("Enter New Email (or press Enter to skip): ");
        String newEmail = scanner.nextLine().trim();
        if (!newEmail.isEmpty()) {
            currentUser.setEmail(newEmail);
            System.out.println("Email updated.");
        }
        
        System.out.println("\nProfile update complete.");
    }

    private void updatePassword() {
        System.out.println("\n--- Update Password ---");
        System.out.print("Enter Current Password: ");
        String currentPass = scanner.nextLine();

        if (currentPass.equals(currentUser.getPassword())) {
            System.out.print("Enter New Password: ");
            String newPass = scanner.nextLine();
            
            System.out.print("Confirm New Password: ");
            String confirmPass = scanner.nextLine();

            if (newPass.equals(confirmPass) && !newPass.isEmpty()) {
                currentUser.setPassword(newPass);
                System.out.println("Password successfully updated!");
            } else {
                System.out.println("Error: New passwords do not match or are empty. Password NOT changed.");
            }
        } else {
            System.out.println("Error: Incorrect Current Password.");
        }
    }
}