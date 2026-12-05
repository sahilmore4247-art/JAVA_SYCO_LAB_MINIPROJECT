# 💰 Personal Expense Tracker

A GUI-based Personal Expense Tracker application developed using Java. This application helps users record, manage, delete and monitor their daily expenses through a simple graphical interface.

The project is developed using **Java Swing** in Eclipse IDE and uses file handling for storing expense records.

## 👨‍💻 Developer Information

- **Name:** Sahil N. More
- **Course:** S.Y. B.Tech – Computer Engineering
- **Division:** E
- **Roll No:** CO2533
- **College:** Zeal College of Engineering & Research, Pune

## 🚀 Features

1. **Add Expense:** Record expenses with date, description, category and amount.
2. **Expense Categories:** Select from Food, Transport, Education, Shopping, Bills, Entertainment and Other.
3. **View Expenses:** Display all recorded expenses in a table.
4. **Delete Expenses:** Remove selected expense records.
5. **Monthly Expense Calculation:** Automatically calculate the total expenses for the current month.
6. **Data Storage:** Save expense records in a CSV file.
7. **Input Validation:** Validate dates, amounts and descriptions.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Java Swing | Graphical User Interface |
| AWT | GUI layout and components |
| File Handling | Reading and writing expense records |
| CSV | Data storage |
| Eclipse IDE | Development environment |

## 📚 Java Concepts Implemented

- Classes and Objects
- Inheritance
- Exception Handling
- ArrayList and List
- File Handling
- Event Handling
- Java Swing Components
- LocalDate and YearMonth
- Input Validation

## 📂 Project Structure


MiniProject/
│
├── src/
│   └── MiniProject/
│       └── PersonalExpenseTracker.java
│
├── expenses.csv
├── .classpath
├── .project
├── README.md
│
└── bin/ (Generated compiled files)


## ▶️ How to Run

### Using Eclipse IDE

1. Open Eclipse IDE.
2. Import the MiniProject folder as an existing Java project.
3. Open src/MiniProject/PersonalExpenseTracker.java.
4. Right-click the Java file.
5. Select **Run As → Java Application**.
6. The Personal Expense Tracker GUI will open.

### Using Terminal

Compile and execute from the source directory:

javac -d . MiniProject/PersonalExpenseTracker.java
java MiniProject.PersonalExpenseTracker


## 💾 Data Storage

The application uses a CSV file named `expenses.csv` to store expense information.

Each record contains:

- Date
- Description
- Category
- Amount

The application loads previously saved records when started.

## 🎯 Project Objective

The main objective of this project is to develop a simple desktop-based expense management system while implementing Java programming concepts, GUI development, event handling and file handling.



**Developed with Java | Eclipse IDE**

⭐ Thank you for visiting my project!
