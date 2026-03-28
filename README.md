# 🎓 Placement Management System

A Java-based desktop application designed to streamline the campus placement process for students and administrators. This system helps manage job postings, student applications, and placement tracking efficiently.

---

##  Features

### Student Module
- View available job opportunities
- Apply for jobs with skill matching
- View application status (Pending / Accepted / Rejected)
- Placement prediction dashboard 
- Skill-based job recommendations 
- Application progress tracking using progress bars
- Undo (withdraw) applications

###  Admin Module
- Add / Update / Delete job postings
- View all student applications
- Update application status
- Manage student records

---

## 🧠Smart Features

- **Skill Matching Algorithm**
  - Matches student skills with job requirements
  - Calculates percentage score

- **AI-Based Job Recommendation**
  - Highlights best-fit jobs (≥60% match)

- **Placement Prediction**
  - Predicts placement chance based on:
    - Total applications
    - Accepted offers

- **Dashboard Analytics**
  - Visual representation of:
    - Applications
    - Placements

---

## Technologies Used

- Java (Swing GUI)
- JDBC (Database Connectivity)
- MySQL Database
- IntelliJ IDEA

---

##  Database Tables

- `users` (students & admin)
- `jobs`
- `applications`

---

## ⚙️ How to Run

1. Clone the repository
   ```bash
   git clone https://github.com/Rashmitha2509/placementgui.git
   
2.Open in IntelliJ IDEA

3.Configure MySQL database

Update DB credentials in DBConnection.java

4.Run the project

5.Start with LoginUI.java

## Screens (Optional)

Student Dashboard

Job Listings

Application Tracker

Placement Prediction Panel

## Future Enhancements

Real-time email notifications 
Resume upload system

Interview scheduling

Advanced analytics dashboard

AI-based career suggestions

## Contribution

Feel free to fork and contribute to improve the system.

## License

This project is for educational purposes.

## Author
G S Rashmitha

Aspiring Java developer
