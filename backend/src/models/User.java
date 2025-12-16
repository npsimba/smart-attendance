package models; //file belongs to models folder

public class User {                //properties in private use getters and setters to access them
    private int id;                 //private variables ENCAPSULATION
    private String username;         //Encapsulation hides sensitive data using private variables
    private String password;
    private String role;
    private String name;

    public User() {}  //empty constructor or no-argument constructor

    public User(int id, String username, String password , String role,String name) //full constructor
    {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role=role;
        this.name=name;

    }

    public int getId() { return id; } //getter lets you read id
    public void setId(int id) { this.id = id; } //setters lets you change the id

    public String getUsername() { return username; }
    public void setUsername( String username ) { this.username= username; }

    public String getPassword() { return password; }
    public void setPassword(String password ) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role =role; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override //Override toString() to get meaningful, human-readable output instead of garbage text.
    public String toString() {  //toString() method
        return "User{id=" + id + ", username=' " + username + " ' , role='"+ role + "', name='" +name + "'}";
    }
}
