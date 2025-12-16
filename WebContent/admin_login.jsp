<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8"> //supports all characters
        <title>Admin Login</title> //title on browser
    </head>
    <body>
        <h2>Admin Login</h2> //heading

        <form action="LoginServlet" method="post"> //form send data to LoginServlet "post" data sent securely
            <label>Username:</label>
            <input type="text" name="Username" required><br><br>

            <label>Password:</label>
            <input type="password" name="password" required><br><br>

            <button type="submit">Login</button>
        </form>

        <p style ="color:red;">
            <%= request.getAttribute("errorMessage") == null ? "": request.getAttribute("errorMessage") %> //error message area if error msg is null shows nothoing(empty) else display error msg in red 
        </p>
    </body>