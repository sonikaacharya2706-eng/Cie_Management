package data;
public class Person {
    private String name;
    private String id; 

    public Person(String name, String id) {
        this.name = name;
        this.id = id;
    }

    // New: Add necessary getters
    public String getName() { return name; }
    public String getId() { return id; }
    
    // New: Base display method
    public void displayBaseInfo() {
        System.out.printf("Name: %s, ID: %s", name, id);
    }
}