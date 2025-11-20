import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static Student currentUser = null;
    
    public static void main(String[] args) {
        System.out.println("=== Welcome to English Learning App ===");
        
        while (true) {
            if (currentUser == null) {
                showMainMenu();
            } else {
                showLearningMenu();
            }
        }
    }
    
    private static void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                register();
                break;
            case 2:
                login();
                break;
            case 3:
                System.out.println("Thank you for using English Learning App. Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private static void showLearningMenu() {
        System.out.println("\n=== Learning Center ===");
        System.out.println("Welcome, " + currentUser.getFirstName() + "!");
        System.out.println("Progress Level: " + currentUser.getProgressLevel());
        System.out.println("1. Learn Vocabulary");
        System.out.println("2. Practice Pronunciation (IPA)");
        System.out.println("3. Modern World Preparation");
        System.out.println("4. View Progress");
        System.out.println("5. Logout");
        System.out.print("Choose an option: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                learnVocabulary();
                break;
            case 2:
                practicePronunciation();
                break;
            case 3:
                modernWorldPreparation();
                break;
            case 4:
                viewProgress();
                break;
            case 5:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private static void register() {
        System.out.println("\n=== User Registration ===");
        
        // Get user input with validation
        String firstName = getValidatedInput("Enter First Name: ", Validator::isValidName, 
                                           "Invalid first name. Use letters only.");
        String lastName = getValidatedInput("Enter Last Name: ", Validator::isValidName, 
                                          "Invalid last name. Use letters only.");
        
        LocalDate dateOfBirth = null;
        while (dateOfBirth == null) {
            System.out.print("Enter Date of Birth (YYYY-MM-DD): ");
            String dobStr = scanner.nextLine();
            dateOfBirth = Validator.parseDate(dobStr);
            if (dateOfBirth == null) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
        
        String email = getValidatedInput("Enter Email: ", Validator::isValidEmail, 
                                       "Invalid email format.");
        
        String username = getValidatedInput("Enter Username: ", Validator::isValidUsername, 
                                          "Invalid username. Use 3-20 letters, numbers, or underscores.");
        
        if (FileHandler.userExists(username)) {
            System.out.println("Username already exists. Please choose another one.");
            return;
        }
        
        String password = getValidatedInput("Enter Password (min 6 characters): ", 
                                          Validator::isValidPassword, 
                                          "Password must be at least 6 characters long.");
        
        // Create new student
        Student newStudent = new Student(firstName, lastName, dateOfBirth, email, username, password);
        
        // Save to file
        if (FileHandler.saveUser(newStudent)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. Please try again.");
        }
    }
    
    private static void login() {
        System.out.println("\n=== User Login ===");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        
        Student student = FileHandler.loadUser(username);
        if (student != null && student.getPassword().equals(password)) {
            currentUser = student;
            System.out.println("Login successful! Welcome back, " + student.getFirstName() + "!");
        } else {
            System.out.println("Invalid username or password.");
        }
    }
    
     private static void learnVocabulary() {
        System.out.println("\n=== Vocabulary Learning ===");
        
        // Load vocabulary categories
        Map<String, List<String[]>> vocabularyCategories = loadVocabularyData();
        
        if (vocabularyCategories.isEmpty()) {
            System.out.println("No vocabulary data found. Please check vocabulary_data.txt file.");
            return;
        }
        
        // Display available categories
        System.out.println("Available Categories:");
        String[] categories = vocabularyCategories.keySet().toArray(new String[0]);
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }
        
        System.out.print("Choose a category (or 0 to go back): ");
        int choice = getIntInput();
        
        if (choice == 0) return;
        
        if (choice < 1 || choice > categories.length) {
            System.out.println("Invalid choice.");
            return;
        }
        
        String selectedCategory = categories[choice - 1];
        List<String[]> words = vocabularyCategories.get(selectedCategory);
        
        // Learn words in the category
        learnWordsInCategory(selectedCategory, words);
    }
    
    private static Map<String, List<String[]>> loadVocabularyData() {
        Map<String, List<String[]>> categories = new HashMap<>();
        
        try {
            List<String> lines = Files.readAllLines(Paths.get("vocabulary_data.txt"));
            String currentCategory = null;
            List<String[]> currentWords = new ArrayList<>();
            
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("BEGIN_CATEGORY:")) {
                    // Save previous category if exists
                    if (currentCategory != null) {
                        categories.put(currentCategory, new ArrayList<>(currentWords));
                    }
                    // Start new category
                    currentCategory = line.substring("BEGIN_CATEGORY:".length());
                    currentWords.clear();
                } else if (line.startsWith("END_CATEGORY")) {
                    // End current category
                    if (currentCategory != null) {
                        categories.put(currentCategory, new ArrayList<>(currentWords));
                    }
                    currentCategory = null;
                    currentWords.clear();
                } else if (line.contains(":") && currentCategory != null) {
                    // Add word:meaning pair
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        currentWords.add(new String[]{parts[0].trim(), parts[1].trim()});
                    }
                }
            }
            
            // Add the last category if exists
            if (currentCategory != null && !currentWords.isEmpty()) {
                categories.put(currentCategory, currentWords);
            }
            
        } catch (IOException e) {
            System.out.println("Error loading vocabulary data: " + e.getMessage());
        }
        
        return categories;
    }
    
    private static void learnWordsInCategory(String category, List<String[]> words) {
        System.out.println("\n=== Learning: " + category + " ===");
        Scanner scanner = new Scanner(System.in);
        
        for (int i = 0; i < words.size(); i++) {
            String[] wordData = words.get(i);
            System.out.println("\nWord " + (i + 1) + "/" + words.size() + ": " + wordData[0]);
            System.out.println("Meaning: " + wordData[1]);
            System.out.println("Example sentence: " + generateExampleSentence(wordData[0]));
            
            // Add to user's learned vocabulary
            currentUser.addVocabulary(wordData[0]);
            
            if (i < words.size() - 1) {
                System.out.print("Press Enter for next word (or 'q' to quit): ");
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("q")) {
                    break;
                }
            }
        }
        
        currentUser.addCompletedLesson(category + " Vocabulary");
        currentUser.increaseProgressLevel();
        System.out.println("\n🎉 Congratulations! You've completed the " + category + " category!");
        System.out.println("Words learned: " + words.size());
    }
    
    private static String generateExampleSentence(String word) {
        // Simple example sentence generation
        Map<String, String> examples = new HashMap<>();
        examples.put("hello", "I say 'hello' to my friends every morning.");
        examples.put("goodbye", "We waved 'goodbye' as the train left.");
        examples.put("thank you", "She said 'thank you' for the beautiful gift.");
        examples.put("please", "Can you pass the salt, 'please'?");
        examples.put("sorry", "I'm 'sorry' for being late to the meeting.");
        examples.put("eat", "I like to 'eat' fruits and vegetables.");
        examples.put("drink", "It's important to 'drink' plenty of water.");
        examples.put("sleep", "I need to 'sleep' for 8 hours every night.");
        examples.put("read", "I love to 'read' books in my free time.");
        examples.put("write", "Students 'write' essays for their homework.");
        
        return examples.getOrDefault(word.toLowerCase(), 
            "Try using '" + word + "' in your own sentence!");
    }
    
    private static void practicePronunciation() {
    System.out.println("\n=== Pronunciation Practice with JSAPI ===");
    
    // Initialize JSAPI TTS
    TTSManager tts = new TTSManager();
    
    if (!tts.isInitialized()) {
        System.out.println("⚠️  TTS not available. Using simulation mode.");
        practicePronunciationSimulated();
        return;
    }
    
    // Using arrays instead of custom class
    String[][] lessons = {
        // Each row: soundName, words (comma separated), sentences (comma separated), tip
        {"TH Sound", "think,thank,three,birthday", 
         "I think about three things,Thank you for the gift,I have three brothers", 
         "Place your tongue between your teeth and blow air out"},
         
        {"SH Sound", "ship,wish,special,ocean", 
         "She sells seashells,I wish for happiness,This is a special occasion", 
         "Round your lips and push air through without vocal cords vibrating"},
         
        {"CH Sound", "chat,watch,future,nature", 
         "Let's chat about the future,Watch the beautiful nature,Which chair should I choose?", 
         "Start with 't' position and quickly move to 'sh' position"},
         
        {"R Sound", "red,car,rain,friend", 
         "Round the rugged rock,The red car in the rain,My friend drives a red car", 
         "Curl tongue tip up but don't touch roof of mouth"},
         
        {"L Sound", "light,ball,hello,yellow", 
         "Lily loves yellow lilies,Say hello to the ball,The light is yellow", 
         "Tongue tip touches alveolar ridge behind upper teeth"}
    };
    
    Scanner scanner = new Scanner(System.in);
    int totalScore = 0;
    int maxScore = lessons.length * 10;
    
    System.out.println("🎯 Pronunciation Practice - You'll be rated on each sound (1-10)");
    System.out.println("Listen carefully and repeat after the audio!\n");
    
    for (int i = 0; i < lessons.length; i++) {
        String[] lesson = lessons[i];
        String soundName = lesson[0];
        String[] words = lesson[1].split(",");
        String[] sentences = lesson[2].split(",");
        String tip = lesson[3];
        
        int lessonScore = conductPronunciationLesson(tts, soundName, words, sentences, tip, i + 1, lessons.length, scanner);
        totalScore += lessonScore;
        
        // Add learned words to user's vocabulary
        for (String word : words) {
            currentUser.addVocabulary(word);
        }
    }
    
    // Calculate final score
    double finalPercentage = (double) totalScore / maxScore * 100;
    System.out.println("\n📊 Pronunciation Practice Completed!");
    System.out.printf("Final Score: %d/%d (%.1f%%)%n", totalScore, maxScore, finalPercentage);
    
    if (finalPercentage >= 80) {
        System.out.println("🎉 Excellent pronunciation skills!");
    } else if (finalPercentage >= 60) {
        System.out.println("👍 Good job! Keep practicing!");
    } else {
        System.out.println("💪 Practice makes perfect! Don't give up!");
    }
    
    tts.cleanup();
    currentUser.addCompletedLesson("JSAPI Pronunciation Practice");
    currentUser.increaseProgressLevel();
}

// Updated method to work with arrays instead of PronunciationLesson class
private static int conductPronunciationLesson(TTSManager tts, String soundName, String[] words, 
                                            String[] sentences, String tip, int current, 
                                            int total, Scanner scanner) {
    System.out.printf("\n%d/%d - 🔊 %s Sound%n", current, total, soundName);
    System.out.println("Tip: " + tip);
    
    // Practice words
    System.out.println("\n📝 Practice Words:");
    for (String word : words) {
        System.out.println("  • " + word);
    }
    
    // Listen to words
    System.out.println("\n👂 Listen to the words:");
    for (String word : words) {
        System.out.println("🔊 Speaking: " + word);
        tts.speakWithDelay(word, 1500);
    }
    
    // Practice sentences
    System.out.println("\n📝 Practice Sentences:");
    for (String sentence : sentences) {
        System.out.println("  • " + sentence);
    }
    
    // Listen to sentences
    System.out.println("\n👂 Listen to the sentences:");
    for (String sentence : sentences) {
        System.out.println("🔊 Speaking: " + sentence);
        tts.speakWithDelay(sentence, 2000);
    }
    
    // User practice time
    System.out.println("\n🎤 Your turn to practice!");
    System.out.println("Practice saying the words and sentences aloud.");
    System.out.print("Press Enter when you're ready to continue...");
    scanner.nextLine();
    
    // Self-assessment
    System.out.println("\n📊 Self-Assessment:");
    System.out.println("How would you rate your pronunciation of the " + soundName + " sound?");
    System.out.println("1 - Needs lots of work");
    System.out.println("5 - Average");
    System.out.println("10 - Perfect!");
    
    int confidence;
    while (true) {
        System.out.print("Enter your rating (1-10): ");
        confidence = getIntInput();
        if (confidence >= 1 && confidence <= 10) {
            break;
        }
        System.out.println("Please enter a number between 1 and 10.");
    }
    
    // Additional practice option
    if (confidence < 7) {
        System.out.print("Would you like to hear the words again? (y/n): ");
        String choice = scanner.nextLine();
        if (choice.equalsIgnoreCase("y")) {
            System.out.println("Repeating words...");
            for (String word : words) {
                tts.speakWithDelay(word, 1000);
            }
        }
    }
    
    return confidence;
}

// Fallback method if TTS fails
private static void practicePronunciationSimulated() {
    System.out.println("Using simulated pronunciation practice...");
    // Your original simulation code here
    String[][] pronunciationLessons = {
        {"TH Sound", "think", "θɪŋk", "thank", "θæŋk", "Voiceless dental fricative"},
        {"SH Sound", "ship", "ʃɪp", "wish", "wɪʃ", "Voiceless postalveolar fricative"},
        // ... rest of your original data
    };
    
    // Your original simulation logic
    Scanner scanner = new Scanner(System.in);
    for (String[] lesson : pronunciationLessons) {
        System.out.println("\n🔊 " + lesson[0] + " - " + lesson[5]);
        System.out.println("Word 1: " + lesson[1] + " | IPA: " + lesson[2]);
        System.out.println("Word 2: " + lesson[3] + " | IPA: " + lesson[4]);
        
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
}
    
    private static void displayPronunciationTip(String sound) {
        Map<String, String> tips = new HashMap<>();
        tips.put("TH Sound", "Place your tongue between your teeth and blow air out.");
        tips.put("SH Sound", "Round your lips and push air through without vocal cords vibrating.");
        tips.put("CH Sound", "Start with 't' position and quickly move to 'sh' position.");
        tips.put("NG Sound", "Back of tongue touches soft palate, air flows through nose.");
        tips.put("R Sound", "Curl tongue tip up but don't touch roof of mouth.");
        tips.put("L Sound", "Tongue tip touches alveolar ridge behind upper teeth.");
        
        System.out.println(tips.getOrDefault(sound, "Listen and repeat after native speakers."));
    }
    
    // Simple text-to-speech simulation (actual TTS requires external libraries)
    private static void simulateTextToSpeech(String text) {
        System.out.println("🔊 Speaking: \"" + text + "\"");
        System.out.println("(In a full version, this would play audio)");
        
        // Simulate audio playback delay
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void modernWorldPreparation() {
        System.out.println("\n=== Modern World Preparation ===");
        String[] topics = {
            "Job Interview Phrases",
            "Email Writing Skills",
            "Social Media Vocabulary",
            "Business Communication",
            "Technology Terms"
        };
        
        System.out.println("Essential topics for the modern world:");
        for (int i = 0; i < topics.length; i++) {
            System.out.println((i + 1) + ". " + topics[i]);
        }
        currentUser.addCompletedLesson("Modern World Preparation");
        System.out.println("\nExplore these topics to prepare for the modern world!");
    }
    
    private static void viewProgress() {
        System.out.println("\n=== Your Progress ===");
        System.out.println("Name: " + currentUser.getFirstName() + " " + currentUser.getLastName());
        System.out.println("Progress Level: " + currentUser.getProgressLevel());
        System.out.println("Completed Lessons: " + currentUser.getCompletedLessons().size());
        System.out.println("Vocabulary Learned: " + currentUser.getVocabularyLearned().size());
    }
    
    private static void logout() {
        System.out.println("Goodbye, " + currentUser.getFirstName() + "!");
        currentUser = null;
    }
    
    // Utility methods
    private static String getValidatedInput(String prompt, 
                                          java.util.function.Predicate<String> validator, 
                                          String errorMessage) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine();
            if (validator.test(input)) {
                return input;
            }
            System.out.println(errorMessage);
        }
    }
    
    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
}