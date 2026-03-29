import java.util.*;
import java.time.LocalDate;
import java.util.stream.Collectors;

// ======================================================
// SECTION 1: CONFIG (Singleton Pattern)
// ======================================================

final class AppConfig {
    private static volatile AppConfig instance;
    private final String dataPath;

    private AppConfig() {
        this.dataPath = System.getProperty("user.dir") + "/gym_data";
        System.out.println("Config Loaded. Data Path: " + dataPath);
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) {
                    instance = new AppConfig();
                }
            }
        }
        return instance;
    }

    public String getDataPath() {
        return dataPath;
    }
}

// ======================================================
// SECTION 2: DOMAIN (OOP Concepts)
// ======================================================

abstract class Person {
    private final String id;
    private String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return getRole() + " [ID: " + id + ", Name: " + name + "]";
    }
}

class Member extends Person {
    private final LocalDate joinDate;
    private double weight;
    private final List<String> workouts = new ArrayList<>();

    public Member(String id, String name, double weight) {
        super(id, name);
        this.weight = weight;
        this.joinDate = LocalDate.now();
    }

    @Override
    public String getRole() {
        return "Member";
    }

    public void addWorkout(String workout) {
        workouts.add(workout);
    }

    public List<String> getWorkouts() {
        return workouts;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }
}

// ======================================================
// SECTION 3: EXCEPTION
// ======================================================

class MembershipExpiredException extends RuntimeException {
    public MembershipExpiredException(String msg) {
        super(msg);
    }
}

// ======================================================
// SECTION 4: SERVICE LAYER
// ======================================================

class GymService {
    private final Map<String, Member> memberStore = new HashMap<>();

    public void addMember(Member m) {
        if (memberStore.containsKey(m.getId())) {
            throw new IllegalArgumentException("Member already exists!");
        }
        memberStore.put(m.getId(), m);
        System.out.println("Member added: " + m.getName());
    }

    public void assignWorkout(String id, String workout) {
        Member m = memberStore.get(id);
        if (m == null)
            throw new IllegalArgumentException("Member not found!");

        m.addWorkout(workout);
        System.out.println("Workout assigned to " + m.getName());
    }

    public void updateWeight(String id, double weight) {
        Member m = memberStore.get(id);
        if (m == null)
            throw new IllegalArgumentException("Member not found!");

        m.setWeight(weight);
        System.out.println("Weight updated.");
    }

    // Stream API example
    public List<Member> getFitMembers() {
        return memberStore.values().stream()
                .filter(m -> m.getWeight() < 80)
                .collect(Collectors.toList());
    }

    public void showAllMembers() {
        memberStore.values().forEach(System.out::println);
    }
}

// ======================================================
// SECTION 5: MAIN APPLICATION (CLI)
// ======================================================

public class GMSApplication {

    private final Scanner sc = new Scanner(System.in);
    private final GymService service = new GymService();

    public static void main(String[] args) {
        AppConfig config = AppConfig.getInstance();
        System.out.println("Data stored at: " + config.getDataPath());

        new GMSApplication().run();
    }

    public void run() {
        while (true) {
            System.out.println("\n--- GYM MANAGEMENT SYSTEM ---");
            System.out.println("1. Add Member");
            System.out.println("2. Assign Workout");
            System.out.println("3. Update Weight");
            System.out.println("4. Show All Members");
            System.out.println("5. Show Fit Members (<80kg)");
            System.out.println("6. Exit");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            try {
                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> assignWorkout();
                    case 3 -> updateWeight();
                    case 4 -> service.showAllMembers();
                    case 5 -> showFitMembers();
                    case 6 -> {
                        System.out.println("Exiting...");
                        return;
                    }
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addMember() {
        System.out.print("Enter ID: ");
        String id = sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Weight: ");
        double weight = sc.nextDouble();

        service.addMember(new Member(id, name, weight));
    }

    private void assignWorkout() {
        System.out.print("Enter Member ID: ");
        String id = sc.nextLine();

        System.out.print("Enter Workout: ");
        String workout = sc.nextLine();

        service.assignWorkout(id, workout);
    }

    private void updateWeight() {
        System.out.print("Enter Member ID: ");
        String id = sc.nextLine();

        System.out.print("Enter New Weight: ");
        double weight = sc.nextDouble();

        service.updateWeight(id, weight);
    }

    private void showFitMembers() {
        List<Member> list = service.getFitMembers();

        System.out.println("\n--- FIT MEMBERS ---");
        list.forEach(m -> System.out.println(m.getName() + " (" + m.getWeight() + " kg)"));
    }
}