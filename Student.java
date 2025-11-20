import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Student extends User {
    private int progressLevel;
    private List<String> completedLessons;
    private List<String> vocabularyLearned;
    
    public Student() {
        super();
        this.progressLevel = 1;
        this.completedLessons = new ArrayList<>();
        this.vocabularyLearned = new ArrayList<>();
    }
    
    public Student(String firstName, String lastName, LocalDate dateOfBirth, 
                   String email, String username, String password) {
        super(firstName, lastName, dateOfBirth, email, username, password);
        this.progressLevel = 1;
        this.completedLessons = new ArrayList<>();
        this.vocabularyLearned = new ArrayList<>();
    }
    
    // Additional methods specific to Student
    public void increaseProgressLevel() {
        this.progressLevel++;
    }
    
    public void addCompletedLesson(String lesson) {
        this.completedLessons.add(lesson);
    }
    
    public void addVocabulary(String word) {
        this.vocabularyLearned.add(word);
    }
    
    // Getters
    public int getProgressLevel() { return progressLevel; }
    public List<String> getCompletedLessons() { return completedLessons; }
    public List<String> getVocabularyLearned() { return vocabularyLearned; }
    
    @Override
    public String toString() {
        return "Student{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", username='" + username + '\'' +
                ", progressLevel=" + progressLevel +
                ", completedLessons=" + completedLessons.size() +
                ", vocabularyLearned=" + vocabularyLearned.size() +
                '}';
    }
}