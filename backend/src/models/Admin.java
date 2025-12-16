package models;

public class Admin extends User{ //inheritence admin is child and user is the parent
    public Admin() {    //admin inherits all fields from user
        super();
    }////super() calls the parent constructor (User’s empty constructor).

    public Admin(int id,String username,String password, String name) //It calls the User constructor that takes 5 things
    {
        super(id, username,password,"admin", name); //Since an Admin always has role "admin", you pass it directly here
    }

    @Override

    public String toString() {  //Constructor
        return "Admin{id=" + getId() + ", username='" + getUsername() + " ', name='" + getName() + "'}";
    }
}
