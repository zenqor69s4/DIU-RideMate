# DIU RideMate

A simple Java Swing GUI project for offering and booking campus carpool rides.

## Features

- Offer a new ride
- View all offered rides
- Search by Ride ID
- Update ride details
- Join a ride (book a seat)
- Update ride status (Open, Full, Completed)
- Delete a ride
- Select pickup point and destination

## OOP concepts demonstrated

- **Class and Object:** `Person`, `Student`, and `Ride`
- **Encapsulation:** private fields with getters and setters
- **Inheritance:** `Student` extends `Person`
- **Abstraction:** `Person` is an abstract class
- **Polymorphism:** `Student` overrides `displayDetails()`
- **Constructor:** used to create `Student` and `Ride` objects
- **ArrayList:** stores rides in `RideService`

## Requirements

- Java JDK 9 or later
- Eclipse, IntelliJ IDEA, or another Java IDE

## Run in Eclipse

1. Extract the ZIP file.
2. Open Eclipse and choose **File > Import > Existing Projects into Workspace** (or create a Java project and copy the `src` folder).
3. Make sure the source folder is named `src`.
4. Open `src/main/Main.java`.
5. Run it as a Java Application.

## Important note

This beginner version stores rides in an `ArrayList`. Data is kept only while the application is running. Closing the program clears the ride list. File or database storage can be added later.
