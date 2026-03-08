import java.util.*;
public class Main {
    private static HashMap<String, HashSet<String>> prereqs = new HashMap<>();
    private static HashMap<String, HashSet<String>> completed = new HashMap<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        printHelp();
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty())
                continue;
            // split into command and arguments
            String[] parts = input.split("\\s+");
            String command = parts[0].toUpperCase();
            String[] argsArray = Arrays.copyOfRange(parts, 1, parts.length);

            switch (command) {
                case "HELP":
                    printHelp();
                    break;
                case "ADD_COURSE":
                    handleAddCourse(argsArray);
                    break;
                case "ADD_PREREQ":
                    handleAddPrereq(argsArray);
                    break;
                case "PREREQS":
                    handlePrereqs(argsArray);
                    break;
                case "COMPLETE":
                    handleComplete(argsArray);
                    break;
                case "DONE":
                    handleDone(argsArray);
                    break;
                case "CAN_TAKE":
                    handleCanTake(argsArray);
                    break;
                case "EXIT":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Unknown command. Type HELP for available commands.");
            }
        }
    }

    private static void printHelp() {
        System.out.println("Course Enrollment Planner — Commands:");
        System.out.println("HELP");
        System.out.println("ADD_COURSE <C>");
        System.out.println("ADD_PREREQ <C> <P>");
        System.out.println("PREREQS <C>");
        System.out.println("COMPLETE <student> <C>");
        System.out.println("DONE <student>");
        System.out.println("CAN_TAKE <student> <C>");
        System.out.println("EXIT");
    }

    private static void handleAddCourse(String[] args) {
        if (!validateArgs(args, 1, "ADD_COURSE <C>"))
            return;

        String course = args[0];
        if (!isValidName(course))
            return;

        // if course already exists, do nothing
        if (!prereqs.containsKey(course)) {
            prereqs.put(course, new HashSet<>());
            System.out.println("Added course: " + course);
        } else {
            System.out.println("Course already exists: " + course);
        }
    }

    private static void handleAddPrereq(String[] args) {
        if (!validateArgs(args, 2, "ADD_PREREQ <C> <P>"))
            return;
        String course = args[0];
        String prereq = args[1];

        if (!isValidName(course) || !isValidName(prereq))
            return;

        // check if course tries to be its own prerequisite
        if (course.equals(prereq)) {
            System.out.println("A course cannot be its own prerequisite");
            return;
        }

        // auto-create courses if they don't exist
        if (!prereqs.containsKey(course)) {
            prereqs.put(course, new HashSet<>());
            System.out.println("Added course: " + course);
        }
        if (!prereqs.containsKey(prereq)) {
            prereqs.put(prereq, new HashSet<>());
            System.out.println("Added course: " + prereq);
        }

        // add the prerequisite
        prereqs.get(course).add(prereq);
        System.out.println("Added prereq: " + prereq + " -> " + course);

// simple cycle check
        if (prereqs.containsKey(prereq) && prereqs.get(prereq).contains(course)) {
            System.out.println("Warning: Potential cycle");
        }
    }

    private static void handlePrereqs(String[] args) {
        if (!validateArgs(args, 1, "PREREQS <C>"))
            return;
        String course = args[0];
        if (!prereqs.containsKey(course)) {
            System.out.println("Course not found");
            return;
        }

        HashSet<String> prereqSet = prereqs.get(course);
        System.out.println("Prereqs for " + course + ": " +
                (prereqSet.isEmpty() ? "[]" : prereqSet.toString()));
    }

    private static void handleComplete(String[] args) {
        if (!validateArgs(args, 2, "COMPLETE <student> <C>"))
            return;

        String student = args[0];
        String course = args[1];

        if (!isValidName(student) || !isValidName(course))
            return;

        // check if course exists
        if (!prereqs.containsKey(course)) {
            System.out.println("Course not found: " + course);
            return;
        }

        // create student if needed
        if (!completed.containsKey(student)) {
            completed.put(student, new HashSet<>());
        }

        // mark course as completed
        completed.get(student).add(course);
        System.out.println(student + " completed " + course);
    }

    private static void handleDone(String[] args) {
        if (!validateArgs(args, 1, "DONE <student>"))
            return;

        String student = args[0];

        if (!completed.containsKey(student)) {
            System.out.println("No record");
            return;
        }

        HashSet<String> studentCourses = completed.get(student);
        System.out.println(student + "'s completed courses: " +
                (studentCourses.isEmpty() ? "[]" : studentCourses.toString()));
    }

    private static void handleCanTake(String[] args) {
        if (!validateArgs(args, 2, "CAN_TAKE <student> <C>"))
            return;

        String student = args[0];
        String course = args[1];

        // if course doesn't exist, treat as having no prerequisites
        if (!prereqs.containsKey(course)) {
            System.out.println("Yes");
            return;
        }
        // get course prerequisites
        HashSet<String> coursePrereqs = prereqs.get(course);

        // no prerequisites -> can take
        if (coursePrereqs.isEmpty()) {
            System.out.println("Yes");
            return;
        }

        // get student's completed courses, empty set if student unknown
        HashSet<String> studentCompleted = completed.getOrDefault(student, new HashSet<>());

        // check if student has all prerequisites
        if (studentCompleted.containsAll(coursePrereqs)) {
            System.out.println("Yes");
        } else {
            System.out.println("No");
        }
    }

    // check if we have enough arguments
    private static boolean validateArgs(String[] args, int expected, String usage) {
        if (args.length < expected) {
            System.out.println("Error: Missing arguments. Usage: " + usage);
            return false;
        }
        return true;
    }

    // check if name contains only letters, digits, underscore
    private static boolean isValidName(String name) {
        if (name == null || name.isEmpty()) {
            System.out.println("Error: Empty identifier not allowed");
            return false;
        }
        if (!name.matches("[a-zA-Z0-9_]+")) {
            System.out.println("Error: Use only letters, digits, and underscore");
            return false;
        }
        return true;
    }
}