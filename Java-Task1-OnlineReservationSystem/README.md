\# Online Reservation System



A Java-based Online Reservation System developed as part of the Oasis Infobyte Java Development Internship.



\## Overview



The Online Reservation System is a desktop application built using Java Swing and MySQL. It allows users to register, log in, search for train details, book reservations, check reservation information, and cancel bookings.



\## Features



\- User registration and login

\- Train information and enquiry

\- Reservation and ticket booking

\- PNR generation and reservation lookup

\- Ticket cancellation

\- MySQL database integration

\- JDBC-based database connectivity

\- Graphical user interface using Java Swing



\## Technologies Used



\- Java 21

\- Java Swing

\- JDBC

\- MySQL

\- Maven

\- IntelliJ IDEA



\## Project Structure



```text

Java-Task1-OnlineReservationSystem/

├── database/

│   └── schema.sql

├── src/

│   ├── main/

│   │   ├── java/

│   │   │   └── com/oasis/reservation/

│   │   └── resources/

│   │       └── db.properties.example

│   └── test/

├── .gitignore

├── pom.xml

└── README.md

```



\## Prerequisites



\- JDK 21 or later

\- MySQL Server

\- Maven

\- IntelliJ IDEA or another Java IDE



\## Database Setup



1\. Start your MySQL Server.

2\. Create the database using the SQL script in `database/schema.sql`.

3\. Copy `db.properties.example` to `db.properties` in `src/main/resources/`.

4\. Update the copied `db.properties` with your local MySQL username and password.



\*\*Important:\*\* Never upload your actual `db.properties` file or database credentials to GitHub.



\## Running the Project



1\. Clone the repository:



&#x20;  ```bash

&#x20;  git clone https://github.com/sagar-m1/OIBSIP.git

&#x20;  ```



2\. Open the project folder `Java-Task1-OnlineReservationSystem` in IntelliJ IDEA.

3\. Configure the database as described above.

4\. Reload the Maven project.

5\. Run the application's main Java class from IntelliJ IDEA.



\## Learning Outcomes



\- Java application development

\- Object-oriented programming

\- Java Swing GUI development

\- JDBC database connectivity

\- MySQL database management

\- Maven project management

\- Implementing reservation and cancellation workflows



\## Internship



\*\*Organization:\*\* Oasis Infobyte  

\*\*Domain:\*\* Java Development  

\*\*Task:\*\* Online Reservation System



\---



\*Developed as part of the Oasis Infobyte Java Development Internship.\*

