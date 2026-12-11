# Course Recovery System (CRS)

A Java desktop application that helps a university manage students who have
failed courses: recovery plans, eligibility checks, performance reports and
email notifications.

Built for **CT038-3-2-OODJ (Object Oriented Development with Java)** at
Asia Pacific University of Technology & Innovation (Group 12).

## Features

- **User management:** login, registration, account deactivation, role-based
  dashboards (Admin and Officer), password change, reset and email recovery,
  audit log of logins and logouts
- **Course recovery plans:** list failed components, add, update and delete
  recommendations and resit action plans, record resit grades, third-resit
  policy
- **Eligibility and enrolment:** list eligible and non-eligible students and
  register eligible students
- **Academic performance reports:** generate reports, export to PDF, send by
  email
- **Email notifications:** account update and recovery emails, plus a GUI for
  sending custom emails
- **Validation and error handling** for file I/O, data parsing and grade input

## OOP concepts demonstrated

Encapsulation, inheritance (an abstract `User` class extended by `Admin` and
`Officer`), polymorphism, abstraction (service interfaces), packages and
modular design (`crs.Academic`, `crs.Eligibility`, `crs.Recovery`,
`crs.service`, `crs.usermanagement`).

## Tech stack

- Java 24 (any recent JDK should work), Swing GUI
- JavaMail (`javax.mail.jar`, `javax.activation`) for email
- iText 5 (`itextpdf-5.5.13.4.jar`) for PDF export
- Plain text files for storage

The required jars are in the `lib/` folder.

## Running it

1. Clone the repo and open it in IntelliJ IDEA (or any Java IDE).
2. Mark `src` as the sources root and add every jar in `lib/` to the
   project libraries.
3. Make sure the working directory is the project root, because the app reads
   the `.txt` data files from there.
4. Run `crs.usermanagement.LoginWindow`.

### Demo logins (sample data)

| Role | Username | Password |
|---|---|---|
| Admin | `admin01` | `Admin@Secure01` |
| Officer | `officer02` | `Officer@Secure02` |

All names, students and grades in the `.txt` files are made-up sample data.

### Enabling email (optional)

Email credentials are **not** stored in the code. To send emails, set these
environment variables before running, using a Gmail address and a Google
[app password](https://support.google.com/accounts/answer/185833):

```
CRS_EMAIL_ADDRESS=your.address@gmail.com
CRS_EMAIL_APP_PASSWORD=your-16-character-app-password
```

Without them, everything else still works; only email sending will fail.

## Limitations

File-based storage with plain-text passwords (acceptable for a coursework
demo, not for production), desktop-only interface, basic email with no
delivery confirmation, and fixed report formats.

## Team (Group 12)

- Maia Elbanna: Course Recovery module, documentation, data files
- Abdelrahman Saleh: [role]
- Hawari Saleh: Eligibility and enrolment
- Omar Misbah: Academic performance reporting
- Yousuf Hathout: [role]

Student coursework project.
